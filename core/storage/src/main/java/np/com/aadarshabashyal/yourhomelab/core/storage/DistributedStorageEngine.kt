package np.com.aadarshabashyal.yourhomelab.core.storage

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import np.com.aadarshabashyal.yourhomelab.core.database.dao.DeviceNodeDao
import np.com.aadarshabashyal.yourhomelab.core.database.dao.FileStorageDao
import np.com.aadarshabashyal.yourhomelab.core.database.entity.ChunkPlacementEntity
import np.com.aadarshabashyal.yourhomelab.core.database.entity.FileChunkEntity
import np.com.aadarshabashyal.yourhomelab.core.database.entity.FileMetadataEntity
import np.com.aadarshabashyal.yourhomelab.core.model.AppResult
import np.com.aadarshabashyal.yourhomelab.core.model.FileCategory
import np.com.aadarshabashyal.yourhomelab.core.model.NodeStatus
import np.com.aadarshabashyal.yourhomelab.core.security.CryptoManager
import np.com.aadarshabashyal.yourhomelab.core.security.EncryptedPayload
import np.com.aadarshabashyal.yourhomelab.core.security.KeystoreManager
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.util.Base64
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DistributedStorageEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cryptoManager: CryptoManager,
    private val keystoreManager: KeystoreManager,
    private val fileStorageDao: FileStorageDao,
    private val deviceNodeDao: DeviceNodeDao
) {
    private val localChunkDir: File by lazy {
        File(context.filesDir, "homelab_chunks").apply { mkdirs() }
    }

    suspend fun ingestAndDistributeFile(
        inputStream: InputStream,
        fileName: String,
        mimeType: String,
        folderId: String?,
        ownerNodeId: String,
        isSharedWithFamily: Boolean,
        replicationFactor: Int
    ): AppResult<FileMetadataEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val fileId = UUID.randomUUID().toString()
            val fileKey = cryptoManager.generateAes256Key()
            val wrappedKey = keystoreManager.wrapKey(fileKey.encoded)
            val wrappedKeyBase64 = Base64.getEncoder().encodeToString(
                wrappedKey.iv + wrappedKey.ciphertext
            )

            val nodes = deviceNodeDao.getAllNodesOnce()
                .filter { it.status == NodeStatus.ONLINE.name || it.isLocalDevice }
            if (nodes.isEmpty()) {
                return@withContext AppResult.Error("No online storage nodes available.")
            }

            val chunks = mutableListOf<FileChunkEntity>()
            val placements = mutableListOf<ChunkPlacementEntity>()
            val fullFileDigest = java.security.MessageDigest.getInstance("SHA-256")

            val buffer = ByteArray(CHUNK_SIZE_BYTES)
            var chunkIndex = 0
            var totalPlainBytes = 0L
            var totalEncryptedBytes = 0L

            while (true) {
                val bytesRead = inputStream.read(buffer)
                if (bytesRead <= 0) break
                val plainChunk = buffer.copyOf(bytesRead)
                fullFileDigest.update(plainChunk)
                totalPlainBytes += bytesRead

                val encrypted = cryptoManager.encryptAesGcm(plainChunk, fileKey)
                val chunkHash = cryptoManager.sha256Hex(encrypted.ciphertext)
                val chunkId = "${fileId}_${chunkIndex}_${chunkHash.take(12)}"

                // Store chunk locally on this node
                File(localChunkDir, "$chunkId.enc").writeBytes(encrypted.ciphertext)
                totalEncryptedBytes += encrypted.ciphertext.size

                chunks.add(
                    FileChunkEntity(
                        chunkId = chunkId,
                        fileId = fileId,
                        chunkIndex = chunkIndex,
                        plainSizeBytes = bytesRead,
                        encryptedSizeBytes = encrypted.ciphertext.size,
                        chunkHash = chunkHash,
                        ivBase64 = Base64.getEncoder().encodeToString(encrypted.iv)
                    )
                )

                // Plan replication placements across available nodes
                val targetNodes = nodes.take(replicationFactor.coerceAtLeast(1))
                val now = System.currentTimeMillis()
                targetNodes.forEach { node ->
                    placements.add(
                        ChunkPlacementEntity(
                            chunkId = chunkId,
                            nodeId = node.nodeId,
                            isVerified = true,
                            storedAt = now,
                            lastVerifiedAt = now
                        )
                    )
                }
                chunkIndex++
            }

            val sha256Hex = fullFileDigest.digest().joinToString("") { "%02x".format(it) }
            val now = System.currentTimeMillis()
            val metadata = FileMetadataEntity(
                fileId = fileId,
                folderId = folderId,
                fileName = fileName,
                mimeType = mimeType,
                category = categorizeMime(mimeType, fileName).name,
                logicalSizeBytes = totalPlainBytes,
                encryptedSizeBytes = totalEncryptedBytes,
                chunkCount = chunks.size,
                replicationFactor = replicationFactor,
                sha256Hash = sha256Hex,
                ownerNodeId = ownerNodeId,
                isSharedWithFamily = isSharedWithFamily,
                wrappedFileKeyBase64 = wrappedKeyBase64,
                createdAt = now,
                updatedAt = now
            )

            fileStorageDao.upsertFile(metadata)
            fileStorageDao.insertChunks(chunks)
            fileStorageDao.insertPlacements(placements)
            metadata
        }.fold(
            onSuccess = { AppResult.Success(it) },
            onFailure = { AppResult.Error(it.message ?: "Failed to distribute file", it) }
        )
    }

    suspend fun reconstructFile(fileId: String): AppResult<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            val metadata = fileStorageDao.getFile(fileId)
                ?: return@withContext AppResult.Error("File metadata not found.")
            val chunks = fileStorageDao.getChunksForFile(fileId)
            if (chunks.isEmpty()) {
                return@withContext AppResult.Error("No chunks found for file.")
            }

            val wrappedBytes = Base64.getDecoder().decode(metadata.wrappedFileKeyBase64)
            val iv = wrappedBytes.copyOfRange(0, 12)
            val ciphertext = wrappedBytes.copyOfRange(12, wrappedBytes.size)
            val rawKey = keystoreManager.unwrapKey(EncryptedPayload(iv, ciphertext))
            val fileKey = javax.crypto.spec.SecretKeySpec(rawKey, "AES")

            val output = ByteArrayOutputStream()
            for (chunk in chunks) {
                val chunkFile = File(localChunkDir, "${chunk.chunkId}.enc")
                if (!chunkFile.exists()) {
                    return@withContext AppResult.Error("Missing chunk ${chunk.chunkIndex}. Peer recovery required.")
                }
                val encBytes = chunkFile.readBytes()
                val actualHash = cryptoManager.sha256Hex(encBytes)
                if (actualHash != chunk.chunkHash) {
                    return@withContext AppResult.Error("Chunk ${chunk.chunkIndex} integrity check failed.")
                }
                val chunkIv = Base64.getDecoder().decode(chunk.ivBase64)
                val plain = cryptoManager.decryptAesGcm(EncryptedPayload(chunkIv, encBytes), fileKey)
                output.write(plain)
            }
            output.toByteArray()
        }.fold(
            onSuccess = { AppResult.Success(it) },
            onFailure = { AppResult.Error(it.message ?: "Failed to reconstruct file", it) }
        )
    }

    suspend fun canSafelyRemoveNode(nodeId: String): Boolean {
        val placements = fileStorageDao.getPlacementsOnNode(nodeId)
        for (placement in placements) {
            val allReplicas = fileStorageDao.getPlacementsForChunk(placement.chunkId)
            if (allReplicas.size <= 1) {
                return false // Never delete the only available copy
            }
        }
        return true
    }

    private fun categorizeMime(mimeType: String, fileName: String): FileCategory {
        return when {
            mimeType.startsWith("image/") -> FileCategory.PHOTO
            mimeType.startsWith("video/") -> FileCategory.VIDEO
            mimeType.startsWith("audio/") -> FileCategory.AUDIO
            mimeType == "application/pdf" || fileName.endsWith(".pdf", true) -> FileCategory.PDF
            mimeType == "application/vnd.android.package-archive" || fileName.endsWith(".apk", true) -> FileCategory.APK
            mimeType.contains("zip") || mimeType.contains("tar") || mimeType.contains("rar") -> FileCategory.ARCHIVE
            mimeType.startsWith("text/") || mimeType.contains("document") || mimeType.contains("word") -> FileCategory.DOCUMENT
            else -> FileCategory.OTHER
        }
    }

    companion object {
        const val CHUNK_SIZE_BYTES = 512 * 1024 // 512 KB
    }
}

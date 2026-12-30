package np.com.aadarshabashyal.yourhomelab.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "network_identity")
data class NetworkIdentityEntity(
    @PrimaryKey val networkId: String,
    val networkName: String,
    val createdAt: Long,
    val coordinatorNodeId: String,
    val backupCoordinatorNodeId: String?,
    val defaultReplicationFactor: Int,
    val isLocalOnly: Boolean
)

@Entity(
    tableName = "device_nodes",
    indices = [Index("status"), Index("role")]
)
data class DeviceNodeEntity(
    @PrimaryKey val nodeId: String,
    val displayName: String,
    val deviceModel: String,
    val androidVersion: String,
    val role: String,
    val status: String,
    val ipAddress: String?,
    val port: Int,
    val publicKeyBase64: String,
    val contributedStorageBytes: Long,
    val usedStorageBytes: Long,
    val reservedSpaceBytes: Long,
    val connectivityType: String,
    val lastSeenAt: Long,
    val joinedAt: Long,
    val isLocalDevice: Boolean
)

@Entity(
    tableName = "pairing_sessions",
    indices = [Index("expiresAt")]
)
data class PairingSessionEntity(
    @PrimaryKey val sessionId: String,
    val pairingTokenHash: String,
    val createdAt: Long,
    val expiresAt: Long,
    val isConsumed: Boolean,
    val pairedNodeId: String?
)

@Entity(tableName = "folders")
data class FolderMetadataEntity(
    @PrimaryKey val folderId: String,
    val parentFolderId: String?,
    val name: String,
    val ownerNodeId: String,
    val isSharedFamilyLibrary: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "files",
    indices = [Index("folderId"), Index("category"), Index("ownerNodeId")]
)
data class FileMetadataEntity(
    @PrimaryKey val fileId: String,
    val folderId: String?,
    val fileName: String,
    val mimeType: String,
    val category: String,
    val logicalSizeBytes: Long,
    val encryptedSizeBytes: Long,
    val chunkCount: Int,
    val replicationFactor: Int,
    val sha256Hash: String,
    val ownerNodeId: String,
    val isSharedWithFamily: Boolean,
    val wrappedFileKeyBase64: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "file_chunks",
    foreignKeys = [
        ForeignKey(
            entity = FileMetadataEntity::class,
            parentColumns = ["fileId"],
            childColumns = ["fileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("fileId"), Index("chunkHash")]
)
data class FileChunkEntity(
    @PrimaryKey val chunkId: String,
    val fileId: String,
    val chunkIndex: Int,
    val plainSizeBytes: Int,
    val encryptedSizeBytes: Int,
    val chunkHash: String,
    val ivBase64: String
)

@Entity(
    tableName = "chunk_placements",
    primaryKeys = ["chunkId", "nodeId"],
    indices = [Index("nodeId"), Index("chunkId")]
)
data class ChunkPlacementEntity(
    val chunkId: String,
    val nodeId: String,
    val isVerified: Boolean,
    val storedAt: Long,
    val lastVerifiedAt: Long
)

@Entity(
    tableName = "transfer_jobs",
    indices = [Index("status"), Index("fileId")]
)
data class TransferJobEntity(
    @PrimaryKey val transferId: String,
    val fileId: String,
    val fileName: String,
    val transferType: String,
    val status: String,
    val totalBytes: Long,
    val transferredBytes: Long,
    val targetNodeId: String?,
    val errorMessage: String?,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val conversationId: String,
    val title: String,
    val isGroup: Boolean,
    val lastMessagePreview: String?,
    val lastMessageAt: Long,
    val unreadCount: Int
)

@Entity(
    tableName = "group_memberships",
    primaryKeys = ["conversationId", "nodeId"],
    indices = [Index("nodeId")]
)
data class GroupMembershipEntity(
    val conversationId: String,
    val nodeId: String,
    val isAdmin: Boolean,
    val joinedAt: Long
)

@Entity(
    tableName = "messages",
    indices = [Index("conversationId"), Index("deliveryStatus"), Index("timestamp")]
)
data class MessageEntity(
    @PrimaryKey val messageId: String,
    val conversationId: String,
    val senderNodeId: String,
    val recipientNodeId: String?,
    val encryptedContentBase64: String,
    val ivBase64: String,
    val plainPreviewForLocalUi: String,
    val deliveryStatus: String,
    val timestamp: Long,
    val deliveredAt: Long?,
    val acknowledgedAt: Long?
)

@Entity(
    tableName = "monitoring_snapshots",
    indices = [Index("nodeId"), Index("timestamp")]
)
data class MonitoringSnapshotEntity(
    @PrimaryKey val snapshotId: String,
    val nodeId: String,
    val cpuUsagePercent: Float?,
    val ramUsedBytes: Long,
    val ramTotalBytes: Long,
    val internalStorageTotalBytes: Long,
    val internalStorageAvailableBytes: Long,
    val batteryLevelPercent: Int,
    val isCharging: Boolean,
    val batteryTemperatureCelsius: Float?,
    val rxBytesPerSec: Long,
    val txBytesPerSec: Long,
    val uptimeMillis: Long,
    val timestamp: Long
)

@Entity(
    tableName = "notifications",
    indices = [Index("isRead"), Index("timestamp")]
)
data class NotificationEntity(
    @PrimaryKey val notificationId: String,
    val title: String,
    val message: String,
    val category: String,
    val isRead: Boolean,
    val timestamp: Long
)

@Entity(
    tableName = "security_events",
    indices = [Index("severity"), Index("timestamp")]
)
data class SecurityEventEntity(
    @PrimaryKey val eventId: String,
    val eventType: String,
    val severity: String,
    val description: String,
    val nodeId: String?,
    val timestamp: Long
)

@Entity(
    tableName = "analytics_events",
    indices = [Index("eventName"), Index("timestamp")]
)
data class AnalyticsEventEntity(
    @PrimaryKey val eventId: String,
    val eventName: String,
    val metricValue: Double,
    val timestamp: Long
)

package np.com.aadarshabashyal.yourhomelab.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import np.com.aadarshabashyal.yourhomelab.core.database.entity.*

@Dao
interface NetworkDao {
    @Query("SELECT * FROM network_identity LIMIT 1")
    fun observeNetwork(): Flow<NetworkIdentityEntity?>

    @Query("SELECT * FROM network_identity LIMIT 1")
    suspend fun getNetwork(): NetworkIdentityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNetwork(network: NetworkIdentityEntity)

    @Query("DELETE FROM network_identity")
    suspend fun clearNetwork()
}

@Dao
interface DeviceNodeDao {
    @Query("SELECT * FROM device_nodes ORDER BY isLocalDevice DESC, joinedAt ASC")
    fun observeAllNodes(): Flow<List<DeviceNodeEntity>>

    @Query("SELECT * FROM device_nodes WHERE nodeId = :nodeId")
    fun observeNode(nodeId: String): Flow<DeviceNodeEntity?>

    @Query("SELECT * FROM device_nodes WHERE nodeId = :nodeId")
    suspend fun getNode(nodeId: String): DeviceNodeEntity?

    @Query("SELECT * FROM device_nodes")
    suspend fun getAllNodesOnce(): List<DeviceNodeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNode(node: DeviceNodeEntity)

    @Query("UPDATE device_nodes SET status = :status, lastSeenAt = :lastSeenAt WHERE nodeId = :nodeId")
    suspend fun updateNodeStatus(nodeId: String, status: String, lastSeenAt: Long)

    @Query("UPDATE device_nodes SET contributedStorageBytes = :bytes WHERE nodeId = :nodeId")
    suspend fun updateStorageContribution(nodeId: String, bytes: Long)

    @Query("DELETE FROM device_nodes WHERE nodeId = :nodeId")
    suspend fun deleteNode(nodeId: String)
}

@Dao
interface FileStorageDao {
    @Query("SELECT * FROM folders WHERE parentFolderId IS :parentId ORDER BY name ASC")
    fun observeFolders(parentId: String?): Flow<List<FolderMetadataEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(folder: FolderMetadataEntity)

    @Query("DELETE FROM folders WHERE folderId = :folderId")
    suspend fun deleteFolder(folderId: String)

    @Query("SELECT * FROM files WHERE folderId IS :folderId ORDER BY updatedAt DESC")
    fun observeFilesInFolder(folderId: String?): Flow<List<FileMetadataEntity>>

    @Query("SELECT * FROM files WHERE isSharedWithFamily = 1 ORDER BY updatedAt DESC")
    fun observeFamilyLibraryFiles(): Flow<List<FileMetadataEntity>>

    @Query("SELECT * FROM files ORDER BY updatedAt DESC")
    fun observeAllFiles(): Flow<List<FileMetadataEntity>>

    @Query("SELECT * FROM files WHERE fileId = :fileId")
    suspend fun getFile(fileId: String): FileMetadataEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFile(file: FileMetadataEntity)

    @Query("UPDATE files SET fileName = :newName, updatedAt = :updatedAt WHERE fileId = :fileId")
    suspend fun renameFile(fileId: String, newName: String, updatedAt: Long)

    @Query("DELETE FROM files WHERE fileId = :fileId")
    suspend fun deleteFile(fileId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChunks(chunks: List<FileChunkEntity>)

    @Query("SELECT * FROM file_chunks WHERE fileId = :fileId ORDER BY chunkIndex ASC")
    suspend fun getChunksForFile(fileId: String): List<FileChunkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlacements(placements: List<ChunkPlacementEntity>)

    @Query("SELECT * FROM chunk_placements WHERE chunkId = :chunkId")
    suspend fun getPlacementsForChunk(chunkId: String): List<ChunkPlacementEntity>

    @Query("SELECT * FROM chunk_placements WHERE nodeId = :nodeId")
    suspend fun getPlacementsOnNode(nodeId: String): List<ChunkPlacementEntity>

    @Query("DELETE FROM chunk_placements WHERE nodeId = :nodeId")
    suspend fun deletePlacementsOnNode(nodeId: String)
}

@Dao
interface TransferDao {
    @Query("SELECT * FROM transfer_jobs ORDER BY updatedAt DESC")
    fun observeTransfers(): Flow<List<TransferJobEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransfer(job: TransferJobEntity)

    @Query("UPDATE transfer_jobs SET status = :status, transferredBytes = :transferredBytes, updatedAt = :updatedAt, errorMessage = :error WHERE transferId = :transferId")
    suspend fun updateTransferProgress(transferId: String, status: String, transferredBytes: Long, updatedAt: Long, error: String? = null)

    @Query("DELETE FROM transfer_jobs WHERE status IN ('COMPLETED', 'CANCELLED')")
    suspend fun clearFinishedTransfers()
}

@Dao
interface MessagingDao {
    @Query("SELECT * FROM conversations ORDER BY lastMessageAt DESC")
    fun observeConversations(): Flow<List<ConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConversation(conversation: ConversationEntity)

    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun observeMessages(conversationId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE deliveryStatus = 'QUEUED_OFFLINE'")
    suspend fun getQueuedOfflineMessages(): List<MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(message: MessageEntity)

    @Query("UPDATE messages SET deliveryStatus = :status, deliveredAt = :deliveredAt, acknowledgedAt = :acknowledgedAt WHERE messageId = :messageId")
    suspend fun updateMessageStatus(messageId: String, status: String, deliveredAt: Long?, acknowledgedAt: Long?)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroupMembers(members: List<GroupMembershipEntity>)

    @Query("SELECT * FROM group_memberships WHERE conversationId = :conversationId")
    fun observeGroupMembers(conversationId: String): Flow<List<GroupMembershipEntity>>
}

@Dao
interface MonitoringDao {
    @Query("SELECT * FROM monitoring_snapshots WHERE nodeId = :nodeId ORDER BY timestamp DESC LIMIT 1")
    fun observeLatestSnapshot(nodeId: String): Flow<MonitoringSnapshotEntity?>

    @Query("SELECT * FROM monitoring_snapshots ORDER BY timestamp DESC LIMIT 100")
    fun observeRecentSnapshots(): Flow<List<MonitoringSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: MonitoringSnapshotEntity)

    @Query("DELETE FROM monitoring_snapshots WHERE timestamp < :cutoff")
    suspend fun pruneOldSnapshots(cutoff: Long)
}

@Dao
interface NotificationAndSecurityDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    @Query("SELECT * FROM security_events ORDER BY timestamp DESC LIMIT 100")
    fun observeSecurityEvents(): Flow<List<SecurityEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSecurityEvent(event: SecurityEventEntity)

    @Query("SELECT * FROM analytics_events ORDER BY timestamp DESC LIMIT 200")
    fun observeAnalyticsEvents(): Flow<List<AnalyticsEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalyticsEvent(event: AnalyticsEventEntity)
}

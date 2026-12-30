package np.com.aadarshabashyal.yourhomelab.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import np.com.aadarshabashyal.yourhomelab.core.database.dao.*
import np.com.aadarshabashyal.yourhomelab.core.database.entity.*

@Database(
    entities = [
        NetworkIdentityEntity::class,
        DeviceNodeEntity::class,
        PairingSessionEntity::class,
        FolderMetadataEntity::class,
        FileMetadataEntity::class,
        FileChunkEntity::class,
        ChunkPlacementEntity::class,
        TransferJobEntity::class,
        ConversationEntity::class,
        GroupMembershipEntity::class,
        MessageEntity::class,
        MonitoringSnapshotEntity::class,
        NotificationEntity::class,
        SecurityEventEntity::class,
        AnalyticsEventEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class HomeLabDatabase : RoomDatabase() {
    abstract fun networkDao(): NetworkDao
    abstract fun deviceNodeDao(): DeviceNodeDao
    abstract fun fileStorageDao(): FileStorageDao
    abstract fun transferDao(): TransferDao
    abstract fun messagingDao(): MessagingDao
    abstract fun monitoringDao(): MonitoringDao
    abstract fun notificationAndSecurityDao(): NotificationAndSecurityDao
}

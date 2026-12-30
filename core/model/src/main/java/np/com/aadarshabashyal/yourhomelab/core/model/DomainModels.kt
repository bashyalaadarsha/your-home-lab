package np.com.aadarshabashyal.yourhomelab.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class NodeRole {
    COORDINATOR,
    BACKUP_COORDINATOR,
    MEMBER,
    GUEST_LIMITED
}

@Serializable
enum class NodeStatus {
    ONLINE,
    OFFLINE,
    SYNCING,
    DEGRADED,
    REVOKED,
    REMOVING
}

@Serializable
enum class ConnectivityType {
    LOCAL_WIFI,
    MOBILE_HOTSPOT,
    WIFI_DIRECT,
    UNKNOWN
}

@Serializable
enum class FileCategory {
    PHOTO,
    VIDEO,
    AUDIO,
    DOCUMENT,
    PDF,
    APK,
    ARCHIVE,
    OTHER
}

@Serializable
enum class TransferType {
    UPLOAD,
    DOWNLOAD,
    REBALANCE,
    REPLICATION
}

@Serializable
enum class TransferStatus {
    QUEUED,
    IN_PROGRESS,
    PAUSED,
    COMPLETED,
    FAILED,
    VERIFYING,
    CANCELLED
}

@Serializable
enum class MessageDeliveryStatus {
    QUEUED_OFFLINE,
    SENT,
    DELIVERED,
    ACKNOWLEDGED,
    FAILED
}

@Serializable
enum class SecurityEventSeverity {
    INFO,
    WARNING,
    CRITICAL
}

@Serializable
data class NetworkIdentity(
    val networkId: String,
    val networkName: String,
    val createdAt: Long,
    val coordinatorNodeId: String,
    val backupCoordinatorNodeId: String?,
    val defaultReplicationFactor: Int = 2,
    val isLocalOnly: Boolean = true
)

@Serializable
data class DeviceNode(
    val nodeId: String,
    val displayName: String,
    val deviceModel: String,
    val androidVersion: String,
    val role: NodeRole,
    val status: NodeStatus,
    val ipAddress: String?,
    val port: Int,
    val publicKeyBase64: String,
    val contributedStorageBytes: Long,
    val usedStorageBytes: Long,
    val reservedSpaceBytes: Long,
    val connectivityType: ConnectivityType,
    val lastSeenAt: Long,
    val joinedAt: Long,
    val isLocalDevice: Boolean = false
)

@Serializable
data class StorageCapacitySummary(
    val theoreticalTotalBytes: Long,
    val replicationOverheadBytes: Long,
    val encryptionAndMetadataOverheadBytes: Long,
    val reservedSafetyBufferBytes: Long,
    val usableCapacityBytes: Long,
    val usedLogicalBytes: Long,
    val availableUsableBytes: Long,
    val onlineNodeCount: Int,
    val totalNodeCount: Int,
    val replicationFactor: Int
)

@Serializable
data class DeviceTelemetry(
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

@Serializable
data class PairingPayload(
    val networkId: String,
    val networkName: String,
    val coordinatorNodeId: String,
    val coordinatorIp: String,
    val coordinatorPort: Int,
    val pairingToken: String,
    val ephemeralPublicKeyBase64: String,
    val expiresAt: Long
)

package np.com.aadarshabashyal.yourhomelab.core.storage

import np.com.aadarshabashyal.yourhomelab.core.model.DeviceNode
import np.com.aadarshabashyal.yourhomelab.core.model.NodeStatus
import np.com.aadarshabashyal.yourhomelab.core.model.StorageCapacitySummary
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StorageCapacityCalculator @Inject constructor() {

    fun calculate(
        nodes: List<DeviceNode>,
        usedLogicalBytes: Long,
        replicationFactor: Int
    ): StorageCapacitySummary {
        val effectiveReplication = replicationFactor.coerceAtLeast(1)
        val theoreticalTotal = nodes.sumOf { it.contributedStorageBytes.coerceAtLeast(0L) }
        val onlineNodes = nodes.filter { it.status == NodeStatus.ONLINE || it.isLocalDevice }
        val onlineContributed = onlineNodes.sumOf { it.contributedStorageBytes.coerceAtLeast(0L) }

        // 10% safety buffer reserved per node policy
        val reservedBuffer = (onlineContributed * RESERVED_BUFFER_RATIO).toLong()
        // ~3% encryption (GCM tag + IV) and chunk metadata overhead
        val encryptionOverhead = (onlineContributed * ENCRYPTION_METADATA_RATIO).toLong()

        val netPhysicalOnline = (onlineContributed - reservedBuffer - encryptionOverhead).coerceAtLeast(0L)
        val usableCapacity = if (onlineNodes.size >= effectiveReplication) {
            netPhysicalOnline / effectiveReplication
        } else if (onlineNodes.isNotEmpty()) {
            // Degraded mode: cannot guarantee full replication factor across distinct nodes
            netPhysicalOnline / onlineNodes.size
        } else {
            0L
        }

        val replicationOverhead = (netPhysicalOnline - usableCapacity).coerceAtLeast(0L)
        val availableUsable = (usableCapacity - usedLogicalBytes).coerceAtLeast(0L)

        return StorageCapacitySummary(
            theoreticalTotalBytes = theoreticalTotal,
            replicationOverheadBytes = replicationOverhead,
            encryptionAndMetadataOverheadBytes = encryptionOverhead,
            reservedSafetyBufferBytes = reservedBuffer,
            usableCapacityBytes = usableCapacity,
            usedLogicalBytes = usedLogicalBytes,
            availableUsableBytes = availableUsable,
            onlineNodeCount = onlineNodes.size,
            totalNodeCount = nodes.size,
            replicationFactor = effectiveReplication
        )
    }

    companion object {
        const val RESERVED_BUFFER_RATIO = 0.10
        const val ENCRYPTION_METADATA_RATIO = 0.03
    }
}

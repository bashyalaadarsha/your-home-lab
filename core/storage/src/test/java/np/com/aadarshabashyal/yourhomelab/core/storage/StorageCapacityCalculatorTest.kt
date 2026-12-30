package np.com.aadarshabashyal.yourhomelab.core.storage

import np.com.aadarshabashyal.yourhomelab.core.model.*
import org.junit.Assert.*
import org.junit.Test

class StorageCapacityCalculatorTest {

    private val calculator = StorageCapacityCalculator()

    @Test
    fun calculatesUsableCapacityAccountingForReplicationAndBuffers() {
        val gb = 1024L * 1024L * 1024L
        val nodes = listOf(
            makeNode("n1", 10 * gb, NodeStatus.ONLINE),
            makeNode("n2", 20 * gb, NodeStatus.ONLINE),
            makeNode("n3", 25 * gb, NodeStatus.ONLINE),
            makeNode("n4", 5 * gb, NodeStatus.ONLINE),
            makeNode("n5", 10 * gb, NodeStatus.ONLINE)
        )
        val summary = calculator.calculate(nodes, usedLogicalBytes = 2 * gb, replicationFactor = 2)
        assertEquals(70 * gb, summary.theoreticalTotalBytes)
        assertTrue(summary.usableCapacityBytes < summary.theoreticalTotalBytes / 2)
        assertEquals(summary.usableCapacityBytes - 2 * gb, summary.availableUsableBytes)
    }

    private fun makeNode(id: String, contributed: Long, status: NodeStatus) = DeviceNode(
        nodeId = id,
        displayName = id,
        deviceModel = "Test",
        androidVersion = "14",
        role = NodeRole.MEMBER,
        status = status,
        ipAddress = "192.168.1.2",
        port = 48721,
        publicKeyBase64 = "pk",
        contributedStorageBytes = contributed,
        usedStorageBytes = 0L,
        reservedSpaceBytes = 0L,
        connectivityType = ConnectivityType.LOCAL_WIFI,
        lastSeenAt = 0L,
        joinedAt = 0L
    )
}

package np.com.aadarshabashyal.yourhomelab.core.network

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import np.com.aadarshabashyal.yourhomelab.core.database.dao.DeviceNodeDao
import np.com.aadarshabashyal.yourhomelab.core.database.dao.NetworkDao
import np.com.aadarshabashyal.yourhomelab.core.database.dao.NotificationAndSecurityDao
import np.com.aadarshabashyal.yourhomelab.core.database.entity.DeviceNodeEntity
import np.com.aadarshabashyal.yourhomelab.core.database.entity.NetworkIdentityEntity
import np.com.aadarshabashyal.yourhomelab.core.model.NodeRole
import np.com.aadarshabashyal.yourhomelab.core.model.NodeStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class CoordinatorFailoverManagerTest {

    @Test
    fun promotesBackupCoordinatorWhenPrimaryTimesOut() = runTest {
        val networkDao = mockk<NetworkDao>(relaxed = true)
        val nodeDao = mockk<DeviceNodeDao>(relaxed = true)
        val securityDao = mockk<NotificationAndSecurityDao>(relaxed = true)

        val now = 100_000L
        coEvery { networkDao.getNetwork() } returns NetworkIdentityEntity(
            networkId = "net1",
            networkName = "Home",
            createdAt = 1L,
            coordinatorNodeId = "coord1",
            backupCoordinatorNodeId = "backup1",
            defaultReplicationFactor = 2,
            isLocalOnly = true
        )
        coEvery { nodeDao.getAllNodesOnce() } returns listOf(
            DeviceNodeEntity("coord1", "Phone A", "M", "14", NodeRole.COORDINATOR.name, NodeStatus.ONLINE.name, null, 48721, "pk", 10L, 0L, 0L, "LOCAL_WIFI", lastSeenAt = 10_000L, joinedAt = 1L, isLocalDevice = false),
            DeviceNodeEntity("backup1", "Phone B", "M", "14", NodeRole.BACKUP_COORDINATOR.name, NodeStatus.ONLINE.name, null, 48721, "pk", 10L, 0L, 0L, "LOCAL_WIFI", lastSeenAt = now, joinedAt = 2L, isLocalDevice = true)
        )

        val manager = CoordinatorFailoverManager(networkDao, nodeDao, securityDao)
        val promoted = manager.evaluateAndPerformFailover(nowMillis = now)

        assertEquals("backup1", promoted)
        coVerify { networkDao.upsertNetwork(match { it.coordinatorNodeId == "backup1" }) }
    }
}

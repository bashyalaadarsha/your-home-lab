package np.com.aadarshabashyal.yourhomelab.core.network

import np.com.aadarshabashyal.yourhomelab.core.database.dao.DeviceNodeDao
import np.com.aadarshabashyal.yourhomelab.core.database.dao.NetworkDao
import np.com.aadarshabashyal.yourhomelab.core.database.dao.NotificationAndSecurityDao
import np.com.aadarshabashyal.yourhomelab.core.database.entity.SecurityEventEntity
import np.com.aadarshabashyal.yourhomelab.core.model.NodeRole
import np.com.aadarshabashyal.yourhomelab.core.model.NodeStatus
import np.com.aadarshabashyal.yourhomelab.core.model.SecurityEventSeverity
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CoordinatorFailoverManager @Inject constructor(
    private val networkDao: NetworkDao,
    private val deviceNodeDao: DeviceNodeDao,
    private val securityDao: NotificationAndSecurityDao
) {
    /**
     * Evaluates whether the current coordinator is unreachable beyond [NetworkConstants.COORDINATOR_TIMEOUT_MS].
     * If so, promotes the designated backup coordinator or the longest-standing online member.
     * Returns the new coordinator nodeId if failover occurred, or null otherwise.
     */
    suspend fun evaluateAndPerformFailover(nowMillis: Long = System.currentTimeMillis()): String? {
        val network = networkDao.getNetwork() ?: return null
        val nodes = deviceNodeDao.getAllNodesOnce()
        val currentCoordinator = nodes.find { it.nodeId == network.coordinatorNodeId }

        val isCoordinatorHealthy = currentCoordinator != null &&
            currentCoordinator.status == NodeStatus.ONLINE.name &&
            (nowMillis - currentCoordinator.lastSeenAt) <= NetworkConstants.COORDINATOR_TIMEOUT_MS

        if (isCoordinatorHealthy) return null

        val candidate = nodes.find {
            it.nodeId == network.backupCoordinatorNodeId &&
                it.status == NodeStatus.ONLINE.name
        } ?: nodes
            .filter { it.nodeId != network.coordinatorNodeId && it.status == NodeStatus.ONLINE.name }
            .minByOrNull { it.joinedAt }
            ?: return null

        // Promote candidate
        deviceNodeDao.upsertNode(candidate.copy(role = NodeRole.COORDINATOR.name))
        if (currentCoordinator != null) {
            deviceNodeDao.upsertNode(
                currentCoordinator.copy(
                    role = NodeRole.BACKUP_COORDINATOR.name,
                    status = NodeStatus.OFFLINE.name
                )
            )
        }
        networkDao.upsertNetwork(
            network.copy(
                coordinatorNodeId = candidate.nodeId,
                backupCoordinatorNodeId = currentCoordinator?.nodeId
            )
        )

        securityDao.insertSecurityEvent(
            SecurityEventEntity(
                eventId = UUID.randomUUID().toString(),
                eventType = "COORDINATOR_FAILOVER",
                severity = SecurityEventSeverity.WARNING.name,
                description = "Coordinator ${network.coordinatorNodeId.take(8)} unreachable. Promoted ${candidate.displayName} (${candidate.nodeId.take(8)}).",
                nodeId = candidate.nodeId,
                timestamp = nowMillis
            )
        )
        return candidate.nodeId
    }
}

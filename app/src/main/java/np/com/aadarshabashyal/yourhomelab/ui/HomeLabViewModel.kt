package np.com.aadarshabashyal.yourhomelab.ui

import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import np.com.aadarshabashyal.yourhomelab.core.database.dao.*
import np.com.aadarshabashyal.yourhomelab.core.database.entity.*
import np.com.aadarshabashyal.yourhomelab.core.database.preferences.PreferencesRepository
import np.com.aadarshabashyal.yourhomelab.core.database.preferences.UserPreferences
import np.com.aadarshabashyal.yourhomelab.core.messaging.MessagingEngine
import np.com.aadarshabashyal.yourhomelab.core.model.*
import np.com.aadarshabashyal.yourhomelab.core.monitoring.DeviceTelemetryCollector
import np.com.aadarshabashyal.yourhomelab.core.network.CoordinatorFailoverManager
import np.com.aadarshabashyal.yourhomelab.core.network.NetworkConstants
import np.com.aadarshabashyal.yourhomelab.core.network.NsdDiscoveryManager
import np.com.aadarshabashyal.yourhomelab.core.security.CryptoManager
import np.com.aadarshabashyal.yourhomelab.core.security.PairingSecurityManager
import np.com.aadarshabashyal.yourhomelab.core.storage.DistributedStorageEngine
import np.com.aadarshabashyal.yourhomelab.core.storage.StorageCapacityCalculator
import java.util.Base64
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class HomeLabViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val networkDao: NetworkDao,
    private val deviceNodeDao: DeviceNodeDao,
    private val fileStorageDao: FileStorageDao,
    private val transferDao: TransferDao,
    private val messagingDao: MessagingDao,
    private val monitoringDao: MonitoringDao,
    private val notificationAndSecurityDao: NotificationAndSecurityDao,
    private val preferencesRepository: PreferencesRepository,
    private val storageEngine: DistributedStorageEngine,
    private val capacityCalculator: StorageCapacityCalculator,
    private val messagingEngine: MessagingEngine,
    private val telemetryCollector: DeviceTelemetryCollector,
    private val nsdDiscoveryManager: NsdDiscoveryManager,
    private val failoverManager: CoordinatorFailoverManager,
    private val cryptoManager: CryptoManager,
    private val pairingSecurityManager: PairingSecurityManager
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val network: StateFlow<NetworkIdentityEntity?> = networkDao.observeNetwork()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val nodes: StateFlow<List<DeviceNodeEntity>> = deviceNodeDao.observeAllNodes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFiles: StateFlow<List<FileMetadataEntity>> = fileStorageDao.observeAllFiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val familyFiles: StateFlow<List<FileMetadataEntity>> = fileStorageDao.observeFamilyLibraryFiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transfers: StateFlow<List<TransferJobEntity>> = transferDao.observeTransfers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val conversations: StateFlow<List<ConversationEntity>> = messagingDao.observeConversations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = notificationAndSecurityDao.observeNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val securityEvents: StateFlow<List<SecurityEventEntity>> = notificationAndSecurityDao.observeSecurityEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monitoringSnapshots: StateFlow<List<MonitoringSnapshotEntity>> = monitoringDao.observeRecentSnapshots()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val discoveredPeers = nsdDiscoveryManager.discoveredPeers

    val capacitySummary: StateFlow<StorageCapacitySummary> = combine(
        nodes,
        allFiles,
        network
    ) { nodeList, fileList, net ->
        val domainNodes = nodeList.map {
            DeviceNode(
                nodeId = it.nodeId,
                displayName = it.displayName,
                deviceModel = it.deviceModel,
                androidVersion = it.androidVersion,
                role = NodeRole.valueOf(it.role),
                status = NodeStatus.valueOf(it.status),
                ipAddress = it.ipAddress,
                port = it.port,
                publicKeyBase64 = it.publicKeyBase64,
                contributedStorageBytes = it.contributedStorageBytes,
                usedStorageBytes = it.usedStorageBytes,
                reservedSpaceBytes = it.reservedSpaceBytes,
                connectivityType = ConnectivityType.valueOf(it.connectivityType),
                lastSeenAt = it.lastSeenAt,
                joinedAt = it.joinedAt,
                isLocalDevice = it.isLocalDevice
            )
        }
        val usedLogical = fileList.sumOf { it.logicalSizeBytes }
        capacityCalculator.calculate(
            nodes = domainNodes,
            usedLogicalBytes = usedLogical,
            replicationFactor = net?.defaultReplicationFactor ?: 2
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        StorageCapacitySummary(0, 0, 0, 0, 0, 0, 0, 0, 0, 2)
    )

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(true)
        }
    }

    fun createPrivateNetwork(networkName: String, deviceName: String, storageContributionGb: Int) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val nodeId = UUID.randomUUID().toString()
            val networkId = UUID.randomUUID().toString()
            val keyPair = cryptoManager.generateEcdhKeyPair()
            val pubKeyBase64 = Base64.getEncoder().encodeToString(keyPair.public.encoded)

            preferencesRepository.setLocalNodeIdentity(nodeId, deviceName)
            preferencesRepository.setOnboardingCompleted(true)

            networkDao.upsertNetwork(
                NetworkIdentityEntity(
                    networkId = networkId,
                    networkName = networkName.ifBlank { "Family Home Lab" },
                    createdAt = now,
                    coordinatorNodeId = nodeId,
                    backupCoordinatorNodeId = null,
                    defaultReplicationFactor = 2,
                    isLocalOnly = true
                )
            )

            deviceNodeDao.upsertNode(
                DeviceNodeEntity(
                    nodeId = nodeId,
                    displayName = deviceName.ifBlank { "${Build.MANUFACTURER} ${Build.MODEL}" },
                    deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}",
                    androidVersion = "Android ${Build.VERSION.RELEASE}",
                    role = NodeRole.COORDINATOR.name,
                    status = NodeStatus.ONLINE.name,
                    ipAddress = "127.0.0.1",
                    port = NetworkConstants.DEFAULT_PORT,
                    publicKeyBase64 = pubKeyBase64,
                    contributedStorageBytes = storageContributionGb.toLong() * 1024L * 1024L * 1024L,
                    usedStorageBytes = 0L,
                    reservedSpaceBytes = 512L * 1024L * 1024L,
                    connectivityType = ConnectivityType.LOCAL_WIFI.name,
                    lastSeenAt = now,
                    joinedAt = now,
                    isLocalDevice = true
                )
            )

            notificationAndSecurityDao.insertSecurityEvent(
                SecurityEventEntity(
                    eventId = UUID.randomUUID().toString(),
                    eventType = "NETWORK_CREATED",
                    severity = SecurityEventSeverity.INFO.name,
                    description = "Private network '$networkName' initialized by $deviceName.",
                    nodeId = nodeId,
                    timestamp = now
                )
            )

            nsdDiscoveryManager.registerService(nodeId)
            nsdDiscoveryManager.startDiscovery()
            telemetryCollector.collectAndPersist(nodeId)
            _statusMessage.value = "Private network '$networkName' created."
        }
    }

    fun generatePairingPayloadJson(): String {
        val net = network.value ?: return ""
        val (token, expiresAt) = pairingSecurityManager.createExpiringPairingToken()
        val keyPair = cryptoManager.generateEcdhKeyPair()
        val payload = PairingPayload(
            networkId = net.networkId,
            networkName = net.networkName,
            coordinatorNodeId = net.coordinatorNodeId,
            coordinatorIp = "192.168.1.10",
            coordinatorPort = NetworkConstants.DEFAULT_PORT,
            pairingToken = token,
            ephemeralPublicKeyBase64 = Base64.getEncoder().encodeToString(keyPair.public.encoded),
            expiresAt = expiresAt
        )
        return Json.encodeToString(payload)
    }

    fun updateStorageContribution(nodeId: String, newGb: Int) {
        viewModelScope.launch {
            deviceNodeDao.updateStorageContribution(nodeId, newGb.toLong() * 1024L * 1024L * 1024L)
            _statusMessage.value = "Updated storage contribution to $newGb GB."
        }
    }

    fun uploadFileFromUri(uri: Uri, fileName: String, mimeType: String, shareWithFamily: Boolean) {
        viewModelScope.launch {
            val localNode = nodes.value.firstOrNull { it.isLocalDevice }
            if (localNode == null) {
                _statusMessage.value = "No local node configured."
                return@launch
            }
            val transferId = UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            transferDao.upsertTransfer(
                TransferJobEntity(
                    transferId = transferId,
                    fileId = transferId,
                    fileName = fileName,
                    transferType = TransferType.UPLOAD.name,
                    status = TransferStatus.IN_PROGRESS.name,
                    totalBytes = 0L,
                    transferredBytes = 0L,
                    targetNodeId = localNode.nodeId,
                    errorMessage = null,
                    createdAt = now,
                    updatedAt = now
                )
            )

            val inputStream = context.contentResolver.openInputStream(uri)
            if (inputStream == null) {
                transferDao.updateTransferProgress(transferId, TransferStatus.FAILED.name, 0L, System.currentTimeMillis(), "Cannot open file")
                _statusMessage.value = "Failed to open selected file."
                return@launch
            }

            val result = inputStream.use { stream ->
                storageEngine.ingestAndDistributeFile(
                    inputStream = stream,
                    fileName = fileName,
                    mimeType = mimeType,
                    folderId = null,
                    ownerNodeId = localNode.nodeId,
                    isSharedWithFamily = shareWithFamily,
                    replicationFactor = network.value?.defaultReplicationFactor ?: 2
                )
            }

            when (result) {
                is AppResult.Success -> {
                    transferDao.updateTransferProgress(
                        transferId,
                        TransferStatus.COMPLETED.name,
                        result.data.logicalSizeBytes,
                        System.currentTimeMillis()
                    )
                    _statusMessage.value = "Encrypted & distributed '${fileName}' (${result.data.chunkCount} chunks)."
                }
                is AppResult.Error -> {
                    transferDao.updateTransferProgress(
                        transferId,
                        TransferStatus.FAILED.name,
                        0L,
                        System.currentTimeMillis(),
                        result.message
                    )
                    _statusMessage.value = result.message
                }
            }
        }
    }

    fun deleteFile(fileId: String) {
        viewModelScope.launch {
            fileStorageDao.deleteFile(fileId)
            _statusMessage.value = "File removed from distributed index."
        }
    }

    fun observeMessages(conversationId: String): Flow<List<MessageEntity>> =
        messagingDao.observeMessages(conversationId)

    fun sendMessage(conversationId: String, recipientNodeId: String?, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val localNodeId = preferences.value.localNodeId ?: "local"
            messagingEngine.sendMessage(conversationId, localNodeId, recipientNodeId, text.trim())
        }
    }

    fun refreshTelemetry() {
        viewModelScope.launch {
            val localNodeId = preferences.value.localNodeId ?: return@launch
            telemetryCollector.collectAndPersist(localNodeId)
            _statusMessage.value = "Device telemetry refreshed."
        }
    }

    fun triggerFailoverCheck() {
        viewModelScope.launch {
            val promoted = failoverManager.evaluateAndPerformFailover()
            _statusMessage.value = if (promoted != null) {
                "Coordinator failover completed: promoted $promoted"
            } else {
                "Coordinator is healthy or no failover candidate available."
            }
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            notificationAndSecurityDao.markAllNotificationsRead()
        }
    }

    fun setDarkThemeMode(mode: String) {
        viewModelScope.launch {
            preferencesRepository.setDarkThemeMode(mode)
        }
    }

    fun updateTelemetryConsent(battery: Boolean, cpuRam: Boolean, network: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateTelemetryConsent(battery, cpuRam, network)
        }
    }

    fun updateNotificationPrefs(devices: Boolean, transfers: Boolean, messages: Boolean, storage: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateNotificationPreferences(devices, transfers, messages, storage)
        }
    }

    fun renameFile(fileId: String, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            fileStorageDao.renameFile(fileId, newName.trim(), System.currentTimeMillis())
            _statusMessage.value = "Renamed file to '${newName.trim()}'."
        }
    }

    fun downloadAndSaveFile(fileId: String, destinationUri: Uri) {
        viewModelScope.launch {
            when (val result = storageEngine.reconstructFile(fileId)) {
                is AppResult.Success -> {
                    runCatching {
                        context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                            out.write(result.data)
                        } ?: error("Cannot open destination")
                    }.onSuccess {
                        _statusMessage.value = "File decrypted, verified, and saved."
                    }.onFailure {
                        _statusMessage.value = "Failed to save file: ${it.message}"
                    }
                }
                is AppResult.Error -> _statusMessage.value = result.message
            }
        }
    }

    fun joinNetworkFromPayload(payloadJson: String, deviceName: String) {
        viewModelScope.launch {
            runCatching {
                val payload = Json.decodeFromString<PairingPayload>(payloadJson.trim())
                if (System.currentTimeMillis() > payload.expiresAt) {
                    _statusMessage.value = "Pairing token expired."
                    return@launch
                }
                val now = System.currentTimeMillis()
                val localNodeId = UUID.randomUUID().toString()
                val keyPair = cryptoManager.generateEcdhKeyPair()
                val pubKeyBase64 = Base64.getEncoder().encodeToString(keyPair.public.encoded)

                preferencesRepository.setLocalNodeIdentity(localNodeId, deviceName)
                preferencesRepository.setOnboardingCompleted(true)

                networkDao.upsertNetwork(
                    NetworkIdentityEntity(
                        networkId = payload.networkId,
                        networkName = payload.networkName,
                        createdAt = now,
                        coordinatorNodeId = payload.coordinatorNodeId,
                        backupCoordinatorNodeId = localNodeId,
                        defaultReplicationFactor = 2,
                        isLocalOnly = true
                    )
                )
                deviceNodeDao.upsertNode(
                    DeviceNodeEntity(
                        nodeId = localNodeId,
                        displayName = deviceName.ifBlank { "${Build.MANUFACTURER} ${Build.MODEL}" },
                        deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}",
                        androidVersion = "Android ${Build.VERSION.RELEASE}",
                        role = NodeRole.BACKUP_COORDINATOR.name,
                        status = NodeStatus.ONLINE.name,
                        ipAddress = "127.0.0.1",
                        port = NetworkConstants.DEFAULT_PORT,
                        publicKeyBase64 = pubKeyBase64,
                        contributedStorageBytes = 5L * 1024L * 1024L * 1024L,
                        usedStorageBytes = 0L,
                        reservedSpaceBytes = 512L * 1024L * 1024L,
                        connectivityType = ConnectivityType.LOCAL_WIFI.name,
                        lastSeenAt = now,
                        joinedAt = now,
                        isLocalDevice = true
                    )
                )
                nsdDiscoveryManager.registerService(localNodeId)
                nsdDiscoveryManager.startDiscovery()
                _statusMessage.value = "Joined '${payload.networkName}'."
            }.onFailure {
                _statusMessage.value = "Invalid pairing payload."
            }
        }
    }

    fun removeNodeSafely(nodeId: String) {
        viewModelScope.launch {
            if (!storageEngine.canSafelyRemoveNode(nodeId)) {
                _statusMessage.value = "Cannot remove node: it holds the only replica of some file chunks."
                return@launch
            }
            fileStorageDao.deletePlacementsOnNode(nodeId)
            deviceNodeDao.deleteNode(nodeId)
            _statusMessage.value = "Node safely removed."
        }
    }

    fun updateTransferStatus(transferId: String, status: TransferStatus) {
        viewModelScope.launch {
            transferDao.updateTransferProgress(transferId, status.name, 0L, System.currentTimeMillis())
        }
    }

    fun clearFinishedTransfers() {
        viewModelScope.launch {
            transferDao.clearFinishedTransfers()
            _statusMessage.value = "Cleared finished transfers."
        }
    }
}

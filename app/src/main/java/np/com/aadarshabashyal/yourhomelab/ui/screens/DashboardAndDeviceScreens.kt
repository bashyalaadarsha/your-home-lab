package np.com.aadarshabashyal.yourhomelab.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import np.com.aadarshabashyal.yourhomelab.core.model.NodeStatus
import np.com.aadarshabashyal.yourhomelab.core.ui.components.StateEmptyView
import np.com.aadarshabashyal.yourhomelab.core.ui.components.formatBytes
import np.com.aadarshabashyal.yourhomelab.navigation.NavRoute
import np.com.aadarshabashyal.yourhomelab.ui.HomeLabViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: HomeLabViewModel,
    onNavigate: (String) -> Unit
) {
    val network by viewModel.network.collectAsState()
    val nodes by viewModel.nodes.collectAsState()
    val capacity by viewModel.capacitySummary.collectAsState()
    val files by viewModel.allFiles.collectAsState()
    val transfers by viewModel.transfers.collectAsState()

    val onlineCount = nodes.count { it.status == NodeStatus.ONLINE.name || it.isLocalDevice }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(network?.networkName ?: "Your Home Lab") },
                actions = {
                    IconButton(onClick = { onNavigate(NavRoute.Notifications.route) }) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                    }
                    IconButton(onClick = { onNavigate(NavRoute.GeneralSettings.route) }) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Network Health", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            "$onlineCount of ${nodes.size} nodes online • Replication ${capacity.replicationFactor}x",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LinearProgressIndicator(
                            progress = { if (capacity.usableCapacityBytes > 0) (capacity.usedLogicalBytes.toFloat() / capacity.usableCapacityBytes).coerceIn(0f, 1f) else 0f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "Usable Storage: ${formatBytes(capacity.usedLogicalBytes)} / ${formatBytes(capacity.usableCapacityBytes)} (Theoretical: ${formatBytes(capacity.theoreticalTotalBytes)})",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            item {
                Text("Quick Actions", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Folder,
                        label = "Files (${files.size})",
                        onClick = { onNavigate(NavRoute.Files.route) }
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Chat,
                        label = "Messages",
                        onClick = { onNavigate(NavRoute.Messaging.route) }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Devices,
                        label = "Nodes (${nodes.size})",
                        onClick = { onNavigate(NavRoute.Devices.route) }
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.QrCode2,
                        label = "Pair Device",
                        onClick = { onNavigate(NavRoute.Pairing.route) }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.MonitorHeart,
                        label = "Monitoring",
                        onClick = { onNavigate(NavRoute.Monitoring.route) }
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Analytics,
                        label = "Analytics",
                        onClick = { onNavigate(NavRoute.Analytics.route) }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Transfers (${transfers.size})", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { onNavigate(NavRoute.Transfers.route) }) { Text("View All") }
                }
            }

            if (transfers.isEmpty()) {
                item {
                    Text(
                        "No transfers yet. Upload a file from the File Manager to distribute encrypted chunks.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(transfers.take(3)) { transfer ->
                    ListItem(
                        headlineContent = { Text(transfer.fileName) },
                        supportingContent = { Text("${transfer.transferType} • ${transfer.status}") },
                        leadingContent = { Icon(Icons.Outlined.SwapVert, contentDescription = null) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    ElevatedCard(modifier = modifier.clickable(onClick = onClick)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevicesScreen(
    viewModel: HomeLabViewModel,
    onDeviceClick: (String) -> Unit,
    onPairClick: () -> Unit,
    onBack: () -> Unit
) {
    val nodes by viewModel.nodes.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trusted Devices") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } },
                actions = {
                    IconButton(onClick = onPairClick) { Icon(Icons.Outlined.Add, contentDescription = "Pair Device") }
                }
            )
        }
    ) { padding ->
        if (nodes.isEmpty()) {
            Box(modifier = Modifier.padding(padding)) {
                StateEmptyView(
                    icon = Icons.Outlined.Devices,
                    title = "No devices registered",
                    description = "Pair a family device to start building your decentralized home lab.",
                    actionLabel = "Pair Device",
                    onAction = onPairClick
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(nodes) { node ->
                    ListItem(
                        modifier = Modifier.clickable { onDeviceClick(node.nodeId) },
                        headlineContent = { Text(node.displayName) },
                        supportingContent = { Text("${node.role} • ${node.status} • ${formatBytes(node.contributedStorageBytes)} contributed") },
                        leadingContent = { Icon(Icons.Outlined.PhoneAndroid, contentDescription = null) },
                        trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDetailsScreen(
    nodeId: String,
    viewModel: HomeLabViewModel,
    onBack: () -> Unit
) {
    val nodes by viewModel.nodes.collectAsState()
    val node = nodes.find { it.nodeId == nodeId }
    var contributionGb by remember(node) {
        mutableFloatStateOf(((node?.contributedStorageBytes ?: 0L) / (1024f * 1024f * 1024f)).coerceAtLeast(1f))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(node?.displayName ?: "Device Details") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        if (node == null) {
            Box(modifier = Modifier.padding(padding)) {
                StateEmptyView(title = "Device not found", description = "This node may have been removed.")
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Model: ${node.deviceModel}", style = MaterialTheme.typography.bodyLarge)
                Text("OS: ${node.androidVersion}", style = MaterialTheme.typography.bodyMedium)
                Text("Role: ${node.role}", style = MaterialTheme.typography.bodyMedium)
                Text("Status: ${node.status}", style = MaterialTheme.typography.bodyMedium)
                Text("Connectivity: ${node.connectivityType}", style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider()
                Text("Storage Contribution: ${contributionGb.toInt()} GB", style = MaterialTheme.typography.titleMedium)
                Slider(value = contributionGb, onValueChange = { contributionGb = it }, valueRange = 1f..64f)
                Button(onClick = { viewModel.updateStorageContribution(node.nodeId, contributionGb.toInt()) }) {
                    Text("Save Storage Contribution")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NodeManagementScreen(
    viewModel: HomeLabViewModel,
    onBack: () -> Unit
) {
    val nodes by viewModel.nodes.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Node & Server Management") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Coordinator & Failover", style = MaterialTheme.typography.titleMedium)
            Text(
                "If the primary coordinator becomes unreachable, the backup coordinator or longest-standing online member is promoted.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = { viewModel.triggerFailoverCheck() }) {
                Text("Run Coordinator Health & Failover Check")
            }
            HorizontalDivider()
            Text("Active Nodes: ${nodes.size}", style = MaterialTheme.typography.titleMedium)
            nodes.forEach { node ->
                ListItem(
                    headlineContent = { Text(node.displayName) },
                    supportingContent = { Text("${node.role} • ${node.status}") }
                )
            }
        }
    }
}

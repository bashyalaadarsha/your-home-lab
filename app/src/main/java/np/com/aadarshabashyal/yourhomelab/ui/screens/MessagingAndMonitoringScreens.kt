package np.com.aadarshabashyal.yourhomelab.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import np.com.aadarshabashyal.yourhomelab.core.ui.components.StateEmptyView
import np.com.aadarshabashyal.yourhomelab.core.ui.components.formatBytes
import np.com.aadarshabashyal.yourhomelab.ui.HomeLabViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagingListScreen(
    viewModel: HomeLabViewModel,
    onConversationClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val conversations by viewModel.conversations.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Private Messaging") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onConversationClick("family_group_default") }) {
                Icon(Icons.Outlined.GroupAdd, contentDescription = "Family Group Chat")
            }
        }
    ) { padding ->
        if (conversations.isEmpty()) {
            Box(modifier = Modifier.padding(padding)) {
                StateEmptyView(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    title = "No conversations yet",
                    description = "Start an end-to-end encrypted family group chat or 1:1 conversation.",
                    actionLabel = "Open Family Group",
                    onAction = { onConversationClick("family_group_default") }
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(conversations) { conv ->
                    ListItem(
                        modifier = Modifier.clickable { onConversationClick(conv.conversationId) },
                        headlineContent = { Text(conv.title) },
                        supportingContent = { Text(conv.lastMessagePreview ?: "No messages yet") },
                        leadingContent = {
                            Icon(if (conv.isGroup) Icons.Outlined.Groups else Icons.Outlined.Person, contentDescription = null)
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    conversationId: String,
    viewModel: HomeLabViewModel,
    onBack: () -> Unit
) {
    val messages by viewModel.observeMessages(conversationId).collectAsState(initial = emptyList())
    var inputText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (conversationId == "family_group_default") "Family Group (E2EE)" else "Private Chat") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(msg.plainPreviewForLocalUi, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Status: ${msg.deliveryStatus}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Encrypted message...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                IconButton(
                    onClick = {
                        viewModel.sendMessage(conversationId, null, inputText)
                        inputText = ""
                    }
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Send")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitoringScreen(
    viewModel: HomeLabViewModel,
    onBack: () -> Unit
) {
    val snapshots by viewModel.monitoringSnapshots.collectAsState()
    val latest = snapshots.firstOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Device Monitoring") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } },
                actions = {
                    IconButton(onClick = { viewModel.refreshTelemetry() }) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (latest == null) {
                StateEmptyView(
                    icon = Icons.Outlined.MonitorHeart,
                    title = "No telemetry collected yet",
                    description = "Tap refresh to sample real device RAM, storage, battery, and network metrics.",
                    actionLabel = "Sample Now",
                    onAction = { viewModel.refreshTelemetry() }
                )
            } else {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Local Node Telemetry", style = MaterialTheme.typography.titleMedium)
                        Text("RAM: ${formatBytes(latest.ramUsedBytes)} / ${formatBytes(latest.ramTotalBytes)}")
                        Text("Internal Storage Available: ${formatBytes(latest.internalStorageAvailableBytes)} / ${formatBytes(latest.internalStorageTotalBytes)}")
                        Text("Battery: ${if (latest.batteryLevelPercent >= 0) "${latest.batteryLevelPercent}%" else "Hidden by consent"} ${if (latest.isCharging) "(Charging)" else ""}")
                        latest.batteryTemperatureCelsius?.let { Text("Battery Temp: %.1f °C".format(it)) }
                        Text("Network Rx/Tx: ${formatBytes(latest.rxBytesPerSec)}/s ↓ • ${formatBytes(latest.txBytesPerSec)}/s ↑")
                        Text("Uptime: ${latest.uptimeMillis / 60000} min")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: HomeLabViewModel,
    onBack: () -> Unit
) {
    val nodes by viewModel.nodes.collectAsState()
    val files by viewModel.allFiles.collectAsState()
    val transfers by viewModel.transfers.collectAsState()
    val capacity by viewModel.capacitySummary.collectAsState()

    val completedTransfers = transfers.count { it.status == "COMPLETED" }
    val failedTransfers = transfers.count { it.status == "FAILED" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Network Analytics") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Real Network Statistics", style = MaterialTheme.typography.titleMedium)
                    Text("Registered Nodes: ${nodes.size}")
                    Text("Online Nodes: ${capacity.onlineNodeCount}")
                    Text("Distributed Files: ${files.size}")
                    Text("Usable Storage: ${formatBytes(capacity.usableCapacityBytes)}")
                    Text("Completed Transfers: $completedTransfers")
                    Text("Failed Transfers: $failedTransfers")
                }
            }
        }
    }
}

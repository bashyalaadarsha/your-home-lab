package np.com.aadarshabashyal.yourhomelab.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import np.com.aadarshabashyal.yourhomelab.core.ui.components.StateEmptyView
import np.com.aadarshabashyal.yourhomelab.navigation.NavRoute
import np.com.aadarshabashyal.yourhomelab.ui.HomeLabViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    viewModel: HomeLabViewModel,
    onBack: () -> Unit
) {
    val notifications by viewModel.notifications.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } },
                actions = {
                    TextButton(onClick = { viewModel.markAllNotificationsRead() }) { Text("Mark Read") }
                }
            )
        }
    ) { padding ->
        if (notifications.isEmpty()) {
            Box(modifier = Modifier.padding(padding)) {
                StateEmptyView(
                    icon = Icons.Outlined.NotificationsNone,
                    title = "No notifications",
                    description = "Node connections, transfer completions, and security alerts appear here."
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(notifications) { item ->
                    ListItem(
                        headlineContent = { Text(item.title) },
                        supportingContent = { Text(item.message) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecuritySettingsScreen(
    viewModel: HomeLabViewModel,
    onBack: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsState()
    val events by viewModel.securityEvents.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Security & Privacy") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Telemetry Disclosure Consent", style = MaterialTheme.typography.titleMedium) }
            item {
                SwitchListItem(
                    title = "Share Battery & Temperature",
                    checked = prefs.shareBatteryTelemetry,
                    onCheckedChange = { viewModel.updateTelemetryConsent(it, prefs.shareCpuRamTelemetry, prefs.shareNetworkTelemetry) }
                )
                SwitchListItem(
                    title = "Share RAM Usage",
                    checked = prefs.shareCpuRamTelemetry,
                    onCheckedChange = { viewModel.updateTelemetryConsent(prefs.shareBatteryTelemetry, it, prefs.shareNetworkTelemetry) }
                )
                SwitchListItem(
                    title = "Share Network Traffic",
                    checked = prefs.shareNetworkTelemetry,
                    onCheckedChange = { viewModel.updateTelemetryConsent(prefs.shareBatteryTelemetry, prefs.shareCpuRamTelemetry, it) }
                )
            }
            item {
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Text("Security Audit Log (${events.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(events) { event ->
                ListItem(
                    headlineContent = { Text("${event.eventType} (${event.severity})") },
                    supportingContent = { Text(event.description) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralSettingsScreen(
    viewModel: HomeLabViewModel,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            item {
                ListItem(
                    modifier = Modifier.clickable { onNavigate(NavRoute.SecuritySettings.route) },
                    headlineContent = { Text("Security & Privacy") },
                    supportingContent = { Text("Keystore encryption, telemetry consent, audit log") },
                    leadingContent = { Icon(Icons.Outlined.Security, contentDescription = null) }
                )
                ListItem(
                    modifier = Modifier.clickable { onNavigate(NavRoute.Storage.route) },
                    headlineContent = { Text("Distributed Storage") },
                    supportingContent = { Text("Capacity breakdown & per-device limits") },
                    leadingContent = { Icon(Icons.Outlined.Storage, contentDescription = null) }
                )
                ListItem(
                    modifier = Modifier.clickable { onNavigate(NavRoute.FamilyLibrary.route) },
                    headlineContent = { Text("Shared Family Library") },
                    supportingContent = { Text("Permission-based shared media & documents") },
                    leadingContent = { Icon(Icons.Outlined.PhotoLibrary, contentDescription = null) }
                )
                ListItem(
                    modifier = Modifier.clickable { onNavigate(NavRoute.NodeManagement.route) },
                    headlineContent = { Text("Node & Server Management") },
                    supportingContent = { Text("Coordinator failover & node health") },
                    leadingContent = { Icon(Icons.Outlined.Dns, contentDescription = null) }
                )
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("Theme: ${prefs.darkThemeMode}") },
                    supportingContent = { Text("Tap to cycle System / Light / Dark") },
                    leadingContent = { Icon(Icons.Outlined.Palette, contentDescription = null) },
                    modifier = Modifier.clickable {
                        val next = when (prefs.darkThemeMode) {
                            "SYSTEM" -> "LIGHT"
                            "LIGHT" -> "DARK"
                            else -> "SYSTEM"
                        }
                        viewModel.setDarkThemeMode(next)
                    }
                )
                HorizontalDivider()
                ListItem(
                    modifier = Modifier.clickable { onNavigate(NavRoute.About.route) },
                    headlineContent = { Text("About Your Home Lab") },
                    supportingContent = { Text("Developer info, license, and version") },
                    leadingContent = { Icon(Icons.Outlined.Info, contentDescription = null) }
                )
            }
        }
    }
}

@Composable
private fun SwitchListItem(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        trailingContent = { Switch(checked = checked, onCheckedChange = onCheckedChange) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Your Home Lab", style = MaterialTheme.typography.headlineMedium)
            Text("Version 1.0.0", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Developer Attribution", style = MaterialTheme.typography.titleMedium)
            Text("Developer: Aadarsha Bashyal")
            Text("Team: Bashyal Team")
            Text("Website: https://aadarshabashyal.com.np")
            Text("Developer Site: https://bt.aadarshabashyal.com.np")
            Text("GitHub: https://github.com/bashyalaadarsha")
            Text("Email: contact.bashyalteam@gmail.com")
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Licensed under the Apache License, Version 2.0.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

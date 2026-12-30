package np.com.aadarshabashyal.yourhomelab.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import np.com.aadarshabashyal.yourhomelab.core.ui.components.StateEmptyView
import np.com.aadarshabashyal.yourhomelab.core.ui.components.formatBytes
import np.com.aadarshabashyal.yourhomelab.ui.HomeLabViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageScreen(
    viewModel: HomeLabViewModel,
    onBack: () -> Unit
) {
    val capacity by viewModel.capacitySummary.collectAsState()
    val nodes by viewModel.nodes.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Distributed Storage") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Capacity Breakdown", style = MaterialTheme.typography.titleMedium)
                        Text("Theoretical Contributed: ${formatBytes(capacity.theoreticalTotalBytes)}")
                        Text("Reserved Safety Buffer (10%): -${formatBytes(capacity.reservedSafetyBufferBytes)}")
                        Text("Encryption & Metadata (~3%): -${formatBytes(capacity.encryptionAndMetadataOverheadBytes)}")
                        Text("Replication Overhead (${capacity.replicationFactor}x): -${formatBytes(capacity.replicationOverheadBytes)}")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text("Actual Usable Capacity: ${formatBytes(capacity.usableCapacityBytes)}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text("Used Logical Data: ${formatBytes(capacity.usedLogicalBytes)}")
                        Text("Available Usable: ${formatBytes(capacity.availableUsableBytes)}")
                    }
                }
            }
            item { Text("Per-Device Contributions", style = MaterialTheme.typography.titleMedium) }
            items(nodes) { node ->
                ListItem(
                    headlineContent = { Text(node.displayName) },
                    supportingContent = { Text("Contributed: ${formatBytes(node.contributedStorageBytes)} • Status: ${node.status}") },
                    leadingContent = { Icon(Icons.Outlined.Storage, contentDescription = null) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilesScreen(
    viewModel: HomeLabViewModel,
    familyOnly: Boolean = false,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val files by (if (familyOnly) viewModel.familyFiles else viewModel.allFiles).collectAsState()
    var shareWithFamily by remember { mutableStateOf(familyOnly) }

    val pickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val name = uri.lastPathSegment?.substringAfterLast('/') ?: "file_${System.currentTimeMillis()}"
            val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
            viewModel.uploadFileFromUri(uri, name, mime, shareWithFamily)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (familyOnly) "Shared Family Library" else "File Manager") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { pickerLauncher.launch(arrayOf("*/*")) }) {
                Icon(Icons.Outlined.UploadFile, contentDescription = "Upload File")
            }
        }
    ) { padding ->
        if (files.isEmpty()) {
            Box(modifier = Modifier.padding(padding)) {
                StateEmptyView(
                    icon = Icons.Outlined.FolderOpen,
                    title = if (familyOnly) "Family library is empty" else "No files distributed yet",
                    description = "Tap + to select a file via Android's Storage Access Framework. It will be chunked, encrypted, and replicated.",
                    actionLabel = "Select File",
                    onAction = { pickerLauncher.launch(arrayOf("*/*")) }
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(files) { file ->
                    ListItem(
                        headlineContent = { Text(file.fileName) },
                        supportingContent = { Text("${formatBytes(file.logicalSizeBytes)} • ${file.chunkCount} chunks • ${file.replicationFactor}x • ${file.category}") },
                        leadingContent = { Icon(Icons.Outlined.InsertDriveFile, contentDescription = null) },
                        trailingContent = {
                            IconButton(onClick = { viewModel.deleteFile(file.fileId) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete")
                            }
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
fun TransfersScreen(
    viewModel: HomeLabViewModel,
    onBack: () -> Unit
) {
    val transfers by viewModel.transfers.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transfers") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        if (transfers.isEmpty()) {
            Box(modifier = Modifier.padding(padding)) {
                StateEmptyView(
                    icon = Icons.Outlined.SwapVert,
                    title = "No active or recent transfers",
                    description = "File uploads, downloads, and chunk rebalancing jobs appear here."
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(transfers) { job ->
                    ListItem(
                        headlineContent = { Text(job.fileName) },
                        supportingContent = { Text("${job.transferType} • ${job.status} • ${formatBytes(job.transferredBytes)}") },
                        leadingContent = { Icon(Icons.Outlined.CloudSync, contentDescription = null) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

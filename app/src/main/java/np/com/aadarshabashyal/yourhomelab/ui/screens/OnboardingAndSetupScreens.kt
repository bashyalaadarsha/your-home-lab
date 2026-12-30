package np.com.aadarshabashyal.yourhomelab.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import np.com.aadarshabashyal.yourhomelab.ui.HomeLabViewModel

@Composable
fun SplashScreen(
    onboardingCompleted: Boolean,
    hasNetwork: Boolean,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToSetup: () -> Unit,
    onNavigateToDashboard: () -> Unit
) {
    LaunchedEffect(onboardingCompleted, hasNetwork) {
        delay(1200)
        when {
            !onboardingCompleted -> onNavigateToOnboarding()
            !hasNetwork -> onNavigateToSetup()
            else -> onNavigateToDashboard()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.primary
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(32.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f),
                    modifier = Modifier.size(96.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Hub,
                            contentDescription = "Your Home Lab",
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                Text(
                    "Your Home Lab",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    "Private, decentralized family network",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 2.5.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    onContinue: () -> Unit
) {
    val permissionsToRequest = remember {
        buildList {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                add(android.Manifest.permission.POST_NOTIFICATIONS)
                add(android.Manifest.permission.NEARBY_WIFI_DEVICES)
            }
        }.toTypedArray()
    }
    var permissionsRequested by remember { mutableStateOf(false) }
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permissionsRequested = true
        onContinue()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Spacer(modifier = Modifier.height(16.dp))
            Icon(Icons.Outlined.Security, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
            Text("Welcome to Your Home Lab", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Turn your family's Android devices into a private, encrypted local network—no mandatory cloud servers required.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OnboardingFeatureRow(
                icon = Icons.Outlined.Storage,
                title = "Distributed Storage",
                description = "Contribute spare storage from each phone. Files are chunked, AES-256-GCM encrypted, and replicated across trusted devices."
            )
            OnboardingFeatureRow(
                icon = Icons.AutoMirrored.Outlined.Chat,
                title = "Private Family Messaging",
                description = "End-to-end encrypted 1:1 and group messaging with offline queuing when devices are away from home Wi-Fi."
            )
            OnboardingFeatureRow(
                icon = Icons.Outlined.VerifiedUser,
                title = "Permissions: Notifications & Nearby Wi-Fi",
                description = "Notifications alert you about incoming files and messages. Nearby Wi-Fi discovers family devices on your local network."
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 24.dp)) {
            Button(
                onClick = {
                    if (permissionsToRequest.isNotEmpty() && !permissionsRequested) {
                        permissionLauncher.launch(permissionsToRequest)
                    } else {
                        onContinue()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (permissionsToRequest.isNotEmpty()) "Allow Permissions & Continue" else "Get Started")
            }
            if (permissionsToRequest.isNotEmpty()) {
                TextButton(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
                    Text("Skip for Now")
                }
            }
        }
    }
}

@Composable
private fun OnboardingFeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 2.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkSetupScreen(
    viewModel: HomeLabViewModel,
    onNetworkReady: () -> Unit,
    onJoinExisting: () -> Unit
) {
    var networkName by remember { mutableStateOf("Family Home Lab") }
    var deviceName by remember { mutableStateOf("${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}") }
    var storageGb by remember { mutableFloatStateOf(10f) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Network Setup") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Create a Private Network", style = MaterialTheme.typography.titleLarge)
            Text(
                "This device will act as the initial coordinator. Other family devices can join via QR code or pairing token.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = networkName,
                onValueChange = { networkName = it },
                label = { Text("Network Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = deviceName,
                onValueChange = { deviceName = it },
                label = { Text("This Device's Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Storage Contribution: ${storageGb.toInt()} GB", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = storageGb,
                onValueChange = { storageGb = it },
                valueRange = 1f..64f,
                steps = 62
            )

            Button(
                onClick = {
                    viewModel.createPrivateNetwork(networkName, deviceName, storageGb.toInt())
                    onNetworkReady()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create Private Network")
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            OutlinedButton(
                onClick = onJoinExisting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Join Existing Network")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PairingScreen(
    viewModel: HomeLabViewModel,
    onBack: () -> Unit
) {
    var pairingJson by remember { mutableStateOf(viewModel.generatePairingPayloadJson()) }
    var joinTokenInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Device Pairing") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Invite a Trusted Device", style = MaterialTheme.typography.titleLarge)
            Text(
                "Share this expiring one-time pairing payload with a family member's device on the same local Wi-Fi.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (pairingJson.isNotBlank()) {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("One-Time Pairing Payload (Expires in 5 min)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(pairingJson, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Button(
                onClick = { pairingJson = viewModel.generatePairingPayloadJson() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Generate Fresh Pairing Token")
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text("Or Paste Pairing Payload to Join", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = joinTokenInput,
                onValueChange = { joinTokenInput = it },
                label = { Text("Pairing JSON") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            OutlinedButton(
                onClick = { viewModel.joinNetworkFromPayload(joinTokenInput, "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}") },
                enabled = joinTokenInput.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Verify & Join Network")
            }
        }
    }
}

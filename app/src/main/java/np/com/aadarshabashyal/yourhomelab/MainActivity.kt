package np.com.aadarshabashyal.yourhomelab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import np.com.aadarshabashyal.yourhomelab.core.ui.theme.HomeLabTheme
import np.com.aadarshabashyal.yourhomelab.navigation.NavRoute
import np.com.aadarshabashyal.yourhomelab.ui.HomeLabViewModel
import np.com.aadarshabashyal.yourhomelab.ui.screens.*

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: HomeLabViewModel = hiltViewModel()
            val prefs by viewModel.preferences.collectAsState()
            val network by viewModel.network.collectAsState()
            val statusMessage by viewModel.statusMessage.collectAsState()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(statusMessage) {
                statusMessage?.let {
                    snackbarHostState.showSnackbar(it)
                    viewModel.clearStatusMessage()
                }
            }

            val darkTheme = when (prefs.darkThemeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }

            HomeLabTheme(darkTheme = darkTheme) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                val bottomBarRoutes = setOf(
                    NavRoute.Dashboard.route,
                    NavRoute.Files.route,
                    NavRoute.Messaging.route,
                    NavRoute.Devices.route,
                    NavRoute.GeneralSettings.route
                )

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (currentRoute in bottomBarRoutes) {
                            NavigationBar {
                                val items = listOf(
                                    Triple(NavRoute.Dashboard.route, "Home", Icons.Outlined.Home),
                                    Triple(NavRoute.Files.route, "Files", Icons.Outlined.Folder),
                                    Triple(NavRoute.Messaging.route, "Chat", Icons.AutoMirrored.Outlined.Chat),
                                    Triple(NavRoute.Devices.route, "Nodes", Icons.Outlined.Devices),
                                    Triple(NavRoute.GeneralSettings.route, "Settings", Icons.Outlined.Settings)
                                )
                                items.forEach { (route, label, icon) ->
                                    NavigationBarItem(
                                        selected = currentRoute == route,
                                        onClick = {
                                            if (currentRoute != route) {
                                                navController.navigate(route) {
                                                    popUpTo(NavRoute.Dashboard.route) { saveState = true }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        },
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = NavRoute.Splash.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(NavRoute.Splash.route) {
                            SplashScreen(
                                onboardingCompleted = prefs.onboardingCompleted,
                                hasNetwork = network != null,
                                onNavigateToOnboarding = {
                                    navController.navigate(NavRoute.Onboarding.route) {
                                        popUpTo(NavRoute.Splash.route) { inclusive = true }
                                    }
                                },
                                onNavigateToSetup = {
                                    navController.navigate(NavRoute.NetworkSetup.route) {
                                        popUpTo(NavRoute.Splash.route) { inclusive = true }
                                    }
                                },
                                onNavigateToDashboard = {
                                    navController.navigate(NavRoute.Dashboard.route) {
                                        popUpTo(NavRoute.Splash.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(NavRoute.Onboarding.route) {
                            OnboardingScreen(
                                onContinue = {
                                    viewModel.completeOnboarding()
                                    navController.navigate(NavRoute.NetworkSetup.route) {
                                        popUpTo(NavRoute.Onboarding.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(NavRoute.NetworkSetup.route) {
                            NetworkSetupScreen(
                                viewModel = viewModel,
                                onNetworkReady = {
                                    navController.navigate(NavRoute.Dashboard.route) {
                                        popUpTo(NavRoute.NetworkSetup.route) { inclusive = true }
                                    }
                                },
                                onJoinExisting = { navController.navigate(NavRoute.Pairing.route) }
                            )
                        }
                        composable(NavRoute.Pairing.route) {
                            PairingScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(NavRoute.Dashboard.route) {
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigate = { route -> navController.navigate(route) }
                            )
                        }
                        composable(NavRoute.Devices.route) {
                            DevicesScreen(
                                viewModel = viewModel,
                                onDeviceClick = { nodeId -> navController.navigate(NavRoute.DeviceDetails.create(nodeId)) },
                                onPairClick = { navController.navigate(NavRoute.Pairing.route) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = NavRoute.DeviceDetails.route,
                            arguments = listOf(navArgument("nodeId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val nodeId = backStackEntry.arguments?.getString("nodeId") ?: ""
                            DeviceDetailsScreen(nodeId = nodeId, viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(NavRoute.NodeManagement.route) {
                            NodeManagementScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(NavRoute.Storage.route) {
                            StorageScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(NavRoute.Files.route) {
                            FilesScreen(viewModel = viewModel, familyOnly = false, onBack = { navController.popBackStack() })
                        }
                        composable(NavRoute.FamilyLibrary.route) {
                            FilesScreen(viewModel = viewModel, familyOnly = true, onBack = { navController.popBackStack() })
                        }
                        composable(NavRoute.Transfers.route) {
                            TransfersScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(NavRoute.Messaging.route) {
                            MessagingListScreen(
                                viewModel = viewModel,
                                onConversationClick = { convId -> navController.navigate(NavRoute.Chat.create(convId)) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = NavRoute.Chat.route,
                            arguments = listOf(navArgument("conversationId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val convId = backStackEntry.arguments?.getString("conversationId") ?: "family_group_default"
                            ChatScreen(conversationId = convId, viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(NavRoute.Monitoring.route) {
                            MonitoringScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(NavRoute.Analytics.route) {
                            AnalyticsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(NavRoute.Notifications.route) {
                            NotificationsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(NavRoute.SecuritySettings.route) {
                            SecuritySettingsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable(NavRoute.GeneralSettings.route) {
                            GeneralSettingsScreen(
                                viewModel = viewModel,
                                onNavigate = { route -> navController.navigate(route) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(NavRoute.About.route) {
                            AboutScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}

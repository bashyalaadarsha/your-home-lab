package np.com.aadarshabashyal.yourhomelab.navigation

sealed class NavRoute(val route: String) {
    data object Splash : NavRoute("splash")
    data object Onboarding : NavRoute("onboarding")
    data object NetworkSetup : NavRoute("network_setup")
    data object Pairing : NavRoute("pairing")
    data object Dashboard : NavRoute("dashboard")
    data object Devices : NavRoute("devices")
    data object DeviceDetails : NavRoute("device_details/{nodeId}") {
        fun create(nodeId: String) = "device_details/$nodeId"
    }
    data object Storage : NavRoute("storage")
    data object Files : NavRoute("files")
    data object FamilyLibrary : NavRoute("family_library")
    data object Transfers : NavRoute("transfers")
    data object Messaging : NavRoute("messaging")
    data object Chat : NavRoute("chat/{conversationId}") {
        fun create(conversationId: String) = "chat/$conversationId"
    }
    data object Monitoring : NavRoute("monitoring")
    data object Analytics : NavRoute("analytics")
    data object NodeManagement : NavRoute("node_management")
    data object Notifications : NavRoute("notifications")
    data object SecuritySettings : NavRoute("security_settings")
    data object GeneralSettings : NavRoute("general_settings")
    data object About : NavRoute("about")
}

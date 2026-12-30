package np.com.aadarshabashyal.yourhomelab.core.database.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "home_lab_prefs")

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val localNodeId: String? = null,
    val localDisplayName: String = "My Android Node",
    val shareBatteryTelemetry: Boolean = true,
    val shareCpuRamTelemetry: Boolean = true,
    val shareNetworkTelemetry: Boolean = true,
    val notifyDeviceEvents: Boolean = true,
    val notifyTransfers: Boolean = true,
    val notifyMessages: Boolean = true,
    val notifyStorageWarnings: Boolean = true,
    val darkThemeMode: String = "SYSTEM" // SYSTEM, LIGHT, DARK
)

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LOCAL_NODE_ID = stringPreferencesKey("local_node_id")
        val LOCAL_DISPLAY_NAME = stringPreferencesKey("local_display_name")
        val SHARE_BATTERY = booleanPreferencesKey("share_battery_telemetry")
        val SHARE_CPU_RAM = booleanPreferencesKey("share_cpu_ram_telemetry")
        val SHARE_NETWORK = booleanPreferencesKey("share_network_telemetry")
        val NOTIFY_DEVICES = booleanPreferencesKey("notify_device_events")
        val NOTIFY_TRANSFERS = booleanPreferencesKey("notify_transfers")
        val NOTIFY_MESSAGES = booleanPreferencesKey("notify_messages")
        val NOTIFY_STORAGE = booleanPreferencesKey("notify_storage_warnings")
        val DARK_THEME_MODE = stringPreferencesKey("dark_theme_mode")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            localNodeId = prefs[Keys.LOCAL_NODE_ID],
            localDisplayName = prefs[Keys.LOCAL_DISPLAY_NAME] ?: "My Android Node",
            shareBatteryTelemetry = prefs[Keys.SHARE_BATTERY] ?: true,
            shareCpuRamTelemetry = prefs[Keys.SHARE_CPU_RAM] ?: true,
            shareNetworkTelemetry = prefs[Keys.SHARE_NETWORK] ?: true,
            notifyDeviceEvents = prefs[Keys.NOTIFY_DEVICES] ?: true,
            notifyTransfers = prefs[Keys.NOTIFY_TRANSFERS] ?: true,
            notifyMessages = prefs[Keys.NOTIFY_MESSAGES] ?: true,
            notifyStorageWarnings = prefs[Keys.NOTIFY_STORAGE] ?: true,
            darkThemeMode = prefs[Keys.DARK_THEME_MODE] ?: "SYSTEM"
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setLocalNodeIdentity(nodeId: String, displayName: String) {
        context.dataStore.edit {
            it[Keys.LOCAL_NODE_ID] = nodeId
            it[Keys.LOCAL_DISPLAY_NAME] = displayName
        }
    }

    suspend fun updateTelemetryConsent(battery: Boolean, cpuRam: Boolean, network: Boolean) {
        context.dataStore.edit {
            it[Keys.SHARE_BATTERY] = battery
            it[Keys.SHARE_CPU_RAM] = cpuRam
            it[Keys.SHARE_NETWORK] = network
        }
    }

    suspend fun updateNotificationPreferences(devices: Boolean, transfers: Boolean, messages: Boolean, storage: Boolean) {
        context.dataStore.edit {
            it[Keys.NOTIFY_DEVICES] = devices
            it[Keys.NOTIFY_TRANSFERS] = transfers
            it[Keys.NOTIFY_MESSAGES] = messages
            it[Keys.NOTIFY_STORAGE] = storage
        }
    }

    suspend fun setDarkThemeMode(mode: String) {
        context.dataStore.edit { it[Keys.DARK_THEME_MODE] = mode }
    }
}

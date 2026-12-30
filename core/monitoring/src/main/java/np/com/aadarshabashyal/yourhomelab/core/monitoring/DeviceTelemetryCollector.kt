package np.com.aadarshabashyal.yourhomelab.core.monitoring

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.TrafficStats
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import dagger.hilt.android.qualifiers.ApplicationContext
import np.com.aadarshabashyal.yourhomelab.core.database.dao.MonitoringDao
import np.com.aadarshabashyal.yourhomelab.core.database.entity.MonitoringSnapshotEntity
import np.com.aadarshabashyal.yourhomelab.core.database.preferences.PreferencesRepository
import np.com.aadarshabashyal.yourhomelab.core.model.DeviceTelemetry
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceTelemetryCollector @Inject constructor(
    @ApplicationContext private val context: Context,
    private val monitoringDao: MonitoringDao,
    private val preferencesRepository: PreferencesRepository
) {
    private var lastRxBytes: Long = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
    private var lastTxBytes: Long = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
    private var lastSampleTimeMs: Long = SystemClock.elapsedRealtime()

    suspend fun collectAndPersist(nodeId: String): DeviceTelemetry {
        val prefs = preferencesRepository.preferences.first()
        val now = System.currentTimeMillis()
        val elapsedMs = (SystemClock.elapsedRealtime() - lastSampleTimeMs).coerceAtLeast(1000L)

        // RAM
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)
        val ramTotal = if (prefs.shareCpuRamTelemetry) memInfo.totalMem else 0L
        val ramUsed = if (prefs.shareCpuRamTelemetry) (memInfo.totalMem - memInfo.availMem).coerceAtLeast(0L) else 0L

        // Storage
        val stat = StatFs(Environment.getDataDirectory().path)
        val totalStorage = stat.totalBytes
        val availStorage = stat.availableBytes

        // Battery
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (prefs.shareBatteryTelemetry && level >= 0 && scale > 0) (level * 100) / scale else -1
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val tempCelsius = if (prefs.shareBatteryTelemetry && tempTenths > 0) tempTenths / 10f else null

        // Network traffic
        val currentRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
        val currentTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
        val rxRate = if (prefs.shareNetworkTelemetry) ((currentRx - lastRxBytes).coerceAtLeast(0L) * 1000L) / elapsedMs else 0L
        val txRate = if (prefs.shareNetworkTelemetry) ((currentTx - lastTxBytes).coerceAtLeast(0L) * 1000L) / elapsedMs else 0L
        lastRxBytes = currentRx
        lastTxBytes = currentTx
        lastSampleTimeMs = SystemClock.elapsedRealtime()

        val telemetry = DeviceTelemetry(
            nodeId = nodeId,
            cpuUsagePercent = null, // Android 8+ restricts /proc/stat for non-system apps
            ramUsedBytes = ramUsed,
            ramTotalBytes = ramTotal,
            internalStorageTotalBytes = totalStorage,
            internalStorageAvailableBytes = availStorage,
            batteryLevelPercent = batteryPct,
            isCharging = isCharging,
            batteryTemperatureCelsius = tempCelsius,
            rxBytesPerSec = rxRate,
            txBytesPerSec = txRate,
            uptimeMillis = SystemClock.elapsedRealtime(),
            timestamp = now
        )

        monitoringDao.insertSnapshot(
            MonitoringSnapshotEntity(
                snapshotId = UUID.randomUUID().toString(),
                nodeId = nodeId,
                cpuUsagePercent = telemetry.cpuUsagePercent,
                ramUsedBytes = telemetry.ramUsedBytes,
                ramTotalBytes = telemetry.ramTotalBytes,
                internalStorageTotalBytes = telemetry.internalStorageTotalBytes,
                internalStorageAvailableBytes = telemetry.internalStorageAvailableBytes,
                batteryLevelPercent = telemetry.batteryLevelPercent,
                isCharging = telemetry.isCharging,
                batteryTemperatureCelsius = telemetry.batteryTemperatureCelsius,
                rxBytesPerSec = telemetry.rxBytesPerSec,
                txBytesPerSec = telemetry.txBytesPerSec,
                uptimeMillis = telemetry.uptimeMillis,
                timestamp = now
            )
        )
        return telemetry
    }
}

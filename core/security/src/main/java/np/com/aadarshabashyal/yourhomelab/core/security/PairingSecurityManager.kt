package np.com.aadarshabashyal.yourhomelab.core.security

import np.com.aadarshabashyal.yourhomelab.core.model.PairingPayload
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PairingSecurityManager @Inject constructor(
    private val cryptoManager: CryptoManager
) {
    private val usedTokens = ConcurrentHashMap<String, Long>()
    private val seenNonces = ConcurrentHashMap<String, Long>()

    fun createExpiringPairingToken(ttlMillis: Long = DEFAULT_PAIRING_TTL_MS): Pair<String, Long> {
        val token = cryptoManager.generateSecureToken(24)
        val expiresAt = System.currentTimeMillis() + ttlMillis
        return token to expiresAt
    }

    fun validateAndConsumePairingToken(
        payload: PairingPayload,
        expectedToken: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (nowMillis > payload.expiresAt) return false
        if (payload.pairingToken != expectedToken) return false
        val previous = usedTokens.putIfAbsent(payload.pairingToken, nowMillis)
        return previous == null
    }

    fun checkAndRecordNonce(nonce: String, timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (kotlin.math.abs(nowMillis - timestampMillis) > MAX_CLOCK_SKEW_MS) return false
        val previous = seenNonces.putIfAbsent(nonce, timestampMillis)
        if (seenNonces.size > 2000) {
            val cutoff = nowMillis - MAX_CLOCK_SKEW_MS
            seenNonces.entries.removeIf { it.value < cutoff }
        }
        return previous == null
    }

    companion object {
        const val DEFAULT_PAIRING_TTL_MS = 5 * 60 * 1000L // 5 minutes
        const val MAX_CLOCK_SKEW_MS = 2 * 60 * 1000L // 2 minutes
    }
}

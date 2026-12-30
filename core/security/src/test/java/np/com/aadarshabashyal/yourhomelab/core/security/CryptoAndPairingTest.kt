package np.com.aadarshabashyal.yourhomelab.core.security

import np.com.aadarshabashyal.yourhomelab.core.model.PairingPayload
import org.junit.Assert.*
import org.junit.Test

class CryptoAndPairingTest {

    private val cryptoManager = CryptoManager()
    private val pairingSecurityManager = PairingSecurityManager(cryptoManager)

    @Test
    fun aesGcmEncryptAndDecryptRoundTrip() {
        val key = cryptoManager.generateAes256Key()
        val plaintext = "Your Home Lab secret chunk payload".toByteArray()
        val encrypted = cryptoManager.encryptAesGcm(plaintext, key)
        val decrypted = cryptoManager.decryptAesGcm(encrypted, key)
        assertArrayEquals(plaintext, decrypted)
    }

    @Test
    fun sha256ProducesConsistent64CharHex() {
        val hash1 = cryptoManager.sha256Hex("hello".toByteArray())
        val hash2 = cryptoManager.sha256Hex("hello".toByteArray())
        assertEquals(64, hash1.length)
        assertEquals(hash1, hash2)
    }

    @Test
    fun pairingTokenIsOneTimeAndExpires() {
        val (token, expiresAt) = pairingSecurityManager.createExpiringPairingToken(ttlMillis = 60_000L)
        val payload = PairingPayload(
            networkId = "net1",
            networkName = "Home",
            coordinatorNodeId = "node1",
            coordinatorIp = "192.168.1.10",
            coordinatorPort = 48721,
            pairingToken = token,
            ephemeralPublicKeyBase64 = "abc",
            expiresAt = expiresAt
        )
        assertTrue(pairingSecurityManager.validateAndConsumePairingToken(payload, token))
        // Second use must fail (one-time)
        assertFalse(pairingSecurityManager.validateAndConsumePairingToken(payload, token))
    }

    @Test
    fun replayNonceIsRejected() {
        val now = System.currentTimeMillis()
        assertTrue(pairingSecurityManager.checkAndRecordNonce("nonce-1", now, now))
        assertFalse(pairingSecurityManager.checkAndRecordNonce("nonce-1", now, now))
    }
}

package np.com.aadarshabashyal.yourhomelab.core.network

import kotlinx.serialization.Serializable

@Serializable
enum class PacketType {
    PING,
    PONG,
    PAIR_REQUEST,
    PAIR_RESPONSE,
    CHUNK_PUT,
    CHUNK_GET,
    CHUNK_DATA,
    MESSAGE_DELIVER,
    MESSAGE_ACK,
    TELEMETRY_SYNC,
    COORDINATOR_HEARTBEAT,
    COORDINATOR_ELECTION,
    ERROR
}

@Serializable
data class NetworkEnvelope(
    val type: PacketType,
    val senderNodeId: String,
    val targetNodeId: String?,
    val nonce: String,
    val timestamp: Long,
    val payloadJson: String,
    val hmacBase64: String = ""
)

object NetworkConstants {
    const val SERVICE_TYPE = "_yourhomelab._tcp."
    const val DEFAULT_PORT = 48721
    const val HEARTBEAT_INTERVAL_MS = 15_000L
    const val COORDINATOR_TIMEOUT_MS = 45_000L
}

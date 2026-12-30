# Network Protocol

- **Discovery**: NSD/mDNS service type `_yourhomelab._tcp.` on default port `48721`.
- **Envelope**: `NetworkEnvelope` (`PacketType`, `senderNodeId`, `targetNodeId`, `nonce`, `timestamp`, `payloadJson`, `hmacBase64`).
- **Packet Types**: `PING`, `PONG`, `PAIR_REQUEST`, `PAIR_RESPONSE`, `CHUNK_PUT`, `CHUNK_GET`, `CHUNK_DATA`, `MESSAGE_DELIVER`, `MESSAGE_ACK`, `TELEMETRY_SYNC`, `COORDINATOR_HEARTBEAT`, `COORDINATOR_ELECTION`, `ERROR`.
- **Heartbeat & Timeout**: `15s` heartbeat interval, `45s` coordinator timeout before failover.

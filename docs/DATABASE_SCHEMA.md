# Database Schema

`HomeLabDatabase` (Room v1, `exportSchema = true`) stores all local and synchronized metadata:

1. `network_identity`: Network ID, name, coordinator & backup coordinator IDs, replication factor.
2. `device_nodes`: Registered devices, roles, online/offline status, contributed storage, public keys.
3. `pairing_sessions`: Expiring one-time pairing token hashes.
4. `folders` & `files`: Logical folder hierarchy, file metadata, SHA-256 hash, wrapped AES-256 file key.
5. `file_chunks` & `chunk_placements`: 512 KB chunk hashes, IVs, and node placement records.
6. `transfer_jobs`: Upload, download, and rebalance job progress.
7. `conversations`, `group_memberships`, `messages`: E2EE messaging and offline queue.
8. `monitoring_snapshots`: Timestamped device telemetry.
9. `notifications`, `security_events`, `analytics_events`: Alerts, audit log, and local analytics.

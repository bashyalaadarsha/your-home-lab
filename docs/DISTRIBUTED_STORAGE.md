# Distributed Storage

- **Chunking**: Files are split into `512 KB` chunks (`DistributedStorageEngine.CHUNK_SIZE_BYTES`).
- **Encryption**: Each file gets a random AES-256-GCM key, wrapped by the Android Keystore master key. Each chunk is encrypted with a unique 12-byte IV.
- **Integrity**: SHA-256 is computed for the full file and for every encrypted chunk.
- **Capacity Calculation**: `StorageCapacityCalculator` deducts a `10%` reserved safety buffer, `3%` encryption/metadata overhead, and divides by the replication factor across online nodes.
- **Safe Node Removal**: `canSafelyRemoveNode()` verifies that no chunk would lose its last remaining replica before allowing removal.

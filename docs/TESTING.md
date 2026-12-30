# Testing

Run all JVM unit tests with:
```bash
gradle testDebugUnitTest --no-daemon
```

Implemented test suites:
- `CryptoAndPairingTest` (`:core:security`): AES-256-GCM round-trip, SHA-256 hashing, one-time pairing tokens, replay nonce rejection.
- `StorageCapacityCalculatorTest` (`:core:storage`): Usable capacity calculation with replication, safety buffer, and metadata overhead.
- `CoordinatorFailoverManagerTest` (`:core:network`): Backup coordinator promotion on primary timeout.

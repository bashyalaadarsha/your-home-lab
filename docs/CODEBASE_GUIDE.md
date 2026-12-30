# Codebase Guide

- `app/`: Entrypoint (`HomeLabApplication`, `MainActivity`), `NavRoutes`, `HomeLabViewModel`, and Compose screens under `ui/screens/`.
- `core/model/`: Shared domain models (`NetworkIdentity`, `DeviceNode`, `StorageCapacitySummary`, `DeviceTelemetry`, `PairingPayload`) and `AppResult`.
- `core/security/`: `CryptoManager`, `KeystoreManager`, `PairingSecurityManager`.
- `core/database/`: Room `HomeLabDatabase`, 15 entities, 7 DAOs, `DatabaseModule`, and `PreferencesRepository` (DataStore).
- `core/network/`: `NetworkProtocol`, `NsdDiscoveryManager`, `CoordinatorFailoverManager`.
- `core/storage/`: `DistributedStorageEngine` and `StorageCapacityCalculator`.
- `core/messaging/`: `MessagingEngine` (E2EE + offline queue).
- `core/monitoring/`: `DeviceTelemetryCollector` (real Android APIs with consent).
- `core/ui/`: `HomeLabTheme` (Material 3 Blue & Light-Blue) and reusable state components.

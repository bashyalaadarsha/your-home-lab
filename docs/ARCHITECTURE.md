# Architecture

Your Home Lab follows **Clean Architecture + MVVM** across modular Gradle libraries:

- `:app`: Navigation Compose, `MainActivity`, `HomeLabViewModel`, and all 20+ Compose screens.
- `:core:model`: Pure Kotlin domain models, enums, and `AppResult`.
- `:core:security`: `CryptoManager` (AES-256-GCM, ECDH P-256, HKDF-SHA256, HMAC-SHA256), `KeystoreManager`, `PairingSecurityManager`.
- `:core:database`: Room database (`HomeLabDatabase`) with 15 entities, DAOs, and `PreferencesRepository` (DataStore).
- `:core:network`: `NsdDiscoveryManager` (`_yourhomelab._tcp.`), `NetworkProtocol`, `CoordinatorFailoverManager`.
- `:core:storage`: `DistributedStorageEngine` (512 KB chunking, encryption, replication) and `StorageCapacityCalculator`.
- `:core:messaging`: `MessagingEngine` (E2EE 1:1 & group messaging, offline queue).
- `:core:monitoring`: `DeviceTelemetryCollector` (real RAM, storage, battery, network Rx/Tx, uptime).
- `:core:ui`: Material 3 Blue & Light-Blue theme and reusable state components.

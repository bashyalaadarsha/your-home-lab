# Data Flow

1. **UI -> ViewModel**: Compose screens observe `StateFlow`s from `HomeLabViewModel` and dispatch user actions.
2. **ViewModel -> Domain/Core Engines**: `HomeLabViewModel` delegates to `DistributedStorageEngine`, `MessagingEngine`, `DeviceTelemetryCollector`, `NsdDiscoveryManager`, and `CoordinatorFailoverManager`.
3. **Core Engines -> Room / DataStore**: All state changes persist to `HomeLabDatabase` (Room) or `PreferencesRepository` (DataStore), which emit reactive `Flow` updates back to the UI.

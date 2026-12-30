# Your Home Lab

**Your Home Lab** is a private, decentralized, multi-device Android home-lab and family networking platform. It enables trusted family members to connect their Android devices over local Wi-Fi or mobile hotspot, contribute storage, share files, communicate privately, and monitor participating devices without depending on a mandatory centralized cloud server.

## Download APK

- **[Download YourHomeLab-debug.apk (Direct Download)](https://github.com/bashyalaadarsha/your-home-lab/raw/main/releases/YourHomeLab-debug.apk)** (18 MB, SHA-256: `3ac2961c5876753bf9d09e236796750768680ca4817073b98b5205d6620fb6aa`)
- Enable **Install unknown apps** on your Android device (Android 8.0+) to install.

## Table of Contents

1. [Overview & Purpose](#overview--purpose)
2. [Architecture](#architecture)
3. [Implemented Features](#implemented-features)
4. [Security & Encryption](#security--encryption)
5. [Android Permissions](#android-permissions)
6. [Building & Testing](#building--testing)
7. [Known Limitations](#known-limitations)
8. [Documentation](#documentation)
9. [Developer & License](#developer--license)

## Overview & Purpose

Modern families accumulate photos, documents, and private messages across multiple phones, often relying on third-party cloud subscriptions. **Your Home Lab** turns existing Android devices into a private, encrypted local network:

- **Decentralized Membership**: Initialized by a coordinator device, with automatic backup coordinator failover if the primary coordinator becomes unreachable.
- **Distributed Storage**: Each device contributes a user-defined storage quota. Files are split into 512 KB chunks, encrypted with AES-256-GCM, and replicated across trusted nodes.
- **Honest Capacity Reporting**: Theoretical contributed storage is adjusted for replication factor, encryption/metadata overhead (~3%), and a 10% reserved safety buffer.
- **Private Messaging**: End-to-end encrypted 1:1 and group messaging with offline queuing and honest delivery states (`QUEUED_OFFLINE`, `SENT`, `DELIVERED`, `ACKNOWLEDGED`).
- **Consent-Based Monitoring**: Real device telemetry (RAM, internal storage, battery, network Rx/Tx, uptime) shared only according to user consent toggles.

## Architecture

```mermaid
flowchart TD
    UI[Jetpack Compose UI - :app & :core:ui] --> VM[HomeLabViewModel]
    VM --> Storage[DistributedStorageEngine - :core:storage]
    VM --> Messaging[MessagingEngine - :core:messaging]
    VM --> Monitoring[DeviceTelemetryCollector - :core:monitoring]
    VM --> Network[NsdDiscoveryManager & Failover - :core:network]
    Storage --> Security[CryptoManager & KeystoreManager - :core:security]
    Messaging --> Security
    Storage --> DB[Room Database & DataStore - :core:database]
    Messaging --> DB
    Monitoring --> DB
    Network --> DB
```

## Implemented Features

- **Onboarding & Setup**: Splash, concept introduction, permission explanations, create/join private network, expiring one-time pairing payloads.
- **Dashboard & Navigation**: Material 3 Blue & Light-Blue theme (light/dark/system), network health summary, quick actions, and live transfer status.
- **Distributed Storage & File Manager**: SAF file picker ingestion, 512 KB chunking, SHA-256 integrity verification, AES-256-GCM encryption, replication planning, and shared family library.
- **Private Messaging**: E2EE 1:1 and family group conversations with offline message queue.
- **Device Monitoring & Analytics**: Real-time RAM, storage, battery, network traffic, and node health snapshots.
- **Security & Settings**: Android Keystore master key wrapping, telemetry disclosure consent, security audit log, and theme preferences.

## Security & Encryption

- **Data at Rest**: Per-file AES-256-GCM keys wrapped by the Android Keystore (`AES/GCM/NoPadding`) master key.
- **Chunk Integrity**: SHA-256 verification on every chunk before reconstruction.
- **Pairing**: Expiring (5-minute) one-time pairing tokens with nonce replay protection.

## Android Permissions

Permissions are requested contextually rather than all at once on first launch:
- `NEARBY_WIFI_DEVICES` (`neverForLocation`): Local NSD/mDNS peer discovery.
- `POST_NOTIFICATIONS`: Transfer, pairing, and message alerts.
- `ACCESS_NETWORK_STATE` / `ACCESS_WIFI_STATE`: Connectivity awareness.
- **Storage Access Framework (SAF)**: User-selected file access without broad storage permissions.

## Building & Testing

```bash
# Run unit tests
gradle testDebugUnitTest

# Build debug APK
gradle assembleDebug
```

- **Minimum SDK**: API 26 (Android 8.0)
- **Target SDK**: API 35 (Android 15)

## Known Limitations

- Android 8+ restricts `/proc/stat` CPU usage access for non-system apps; CPU percentage is reported as unavailable rather than fabricated.
- Android does not guarantee permanent background execution on all OEMs; foreground service / WorkManager constraints apply.
- Physical multi-device Wi-Fi/NSD transfers require testing on real Android hardware on the same local subnet.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Database Schema](docs/DATABASE_SCHEMA.md)
- [Distributed Storage](docs/DISTRIBUTED_STORAGE.md)
- [Encryption & Key Management](docs/ENCRYPTION_AND_KEY_MANAGEMENT.md)
- [Build Guide](docs/BUILD_GUIDE.md)
- [Security Policy](docs/SECURITY.md)

## Developer & License

- **Developer**: Aadarsha Bashyal ([Bashyal Team](https://bt.aadarshabashyal.com.np))
- **Website**: https://aadarshabashyal.com.np
- **GitHub**: https://github.com/bashyalaadarsha
- **Email**: contact.bashyalteam@gmail.com
- **License**: [Apache License 2.0](LICENSE)

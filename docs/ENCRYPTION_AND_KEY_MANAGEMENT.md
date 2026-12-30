# Encryption and Key Management

- **Android Keystore**: `KeystoreManager` creates and stores an AES-256-GCM master key (`your_home_lab_master_key_v1`) inside the hardware-backed Android Keystore where available.
- **File Keys**: Per-file AES-256 keys are wrapped with the Keystore master key before being stored in Room (`wrappedFileKeyBase64`).
- **Key Exchange**: `CryptoManager` uses ECDH (`secp256r1`) + HKDF-SHA256 for peer key derivation.
- **Pairing & Replay Protection**: `PairingSecurityManager` issues 5-minute expiring one-time tokens and maintains a nonce cache with a 2-minute clock-skew window.

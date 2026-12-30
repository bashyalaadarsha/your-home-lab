# Build Guide

## Prerequisites
- Android Studio Ladybug or newer (or CLI with JDK 17+ and Android SDK 35)
- `ANDROID_HOME` configured

## Commands
```bash
# Run all unit tests
gradle testDebugUnitTest

# Build debug APK
gradle assembleDebug

# Build release APK (unsigned unless keystore configured)
gradle assembleRelease
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

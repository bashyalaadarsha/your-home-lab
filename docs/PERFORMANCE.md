# Performance

- File chunking (`512 KB`) and AES-256-GCM encryption run on `Dispatchers.IO`.
- Room queries use indexed columns (`status`, `role`, `folderId`, `fileId`, `chunkId`, `conversationId`, `timestamp`).
- Gradle parallel builds and caching are enabled in `gradle.properties`.

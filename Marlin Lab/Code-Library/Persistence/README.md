# Persistence

A storage-agnostic persistence boundary with versioned, integrity-checked envelopes.

- DocumentCodec<T> owns the document schema and migrations.
- DocumentStorage is implemented by the Android host using app-private storage or a transactional database.
- DocumentPersistence validates keys, enforces payload limits, wraps payloads with magic/envelope/schema versions and a SHA-256 integrity digest.
- Writes are delegated to writeAtomically; the host must implement temp-write + flush/fsync + atomic rename or an equivalent database transaction.
- Load rejects unsupported envelope versions, oversized payloads, truncated data, trailing bytes and digest mismatches.
- Codec decode must explicitly migrate older schema versions or return a clear error.

The envelope is corruption detection, not encryption or authentication. Do not store secrets in artwork documents. For cloud sync, use a separate conflict/version protocol; a local atomic write does not solve multi-device conflicts.

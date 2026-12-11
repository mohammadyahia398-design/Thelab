package com.marlin.codelibrary.persistence
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.security.MessageDigest
import java.util.concurrent.CancellationException

interface DocumentCodec<T> {
    val schemaVersion: Int
    fun encode(value: T): ByteArray
    fun decode(payload: ByteArray, schemaVersion: Int): T
}
interface DocumentStorage {
    suspend fun read(key: String): ByteArray?
    /** Implement with temp-file + fsync + atomic rename (or an equivalent transaction). */
    suspend fun writeAtomically(key: String, bytes: ByteArray)
    suspend fun delete(key: String): Boolean
    suspend fun listKeys(): List<String>
}
sealed interface PersistenceResult<out T> {
    data class Success<T>(val value: T) : PersistenceResult<T>
    data class Missing(val key: String) : PersistenceResult<Nothing>
    data class Failure(val reason: String) : PersistenceResult<Nothing>
}
data class PersistenceLimits(val maxPayloadBytes: Int = 64 * 1024 * 1024, val maxKeyLength: Int = 180) {
    init { require(maxPayloadBytes > 0 && maxKeyLength in 1..512) }
}

class DocumentPersistence<T>(
    private val codec: DocumentCodec<T>, private val storage: DocumentStorage,
    private val limits: PersistenceLimits = PersistenceLimits(),
) {
    suspend fun save(key: String, document: T): PersistenceResult<Unit> {
        validateKey(key)?.let { return PersistenceResult.Failure(it) }
        if (codec.schemaVersion <= 0) return PersistenceResult.Failure("Schema version must be positive.")
        return try {
            val payload = codec.encode(document)
            if (payload.size > limits.maxPayloadBytes) return PersistenceResult.Failure("Document exceeds the configured storage limit.")
            storage.writeAtomically(key, wrap(payload, codec.schemaVersion))
            PersistenceResult.Success(Unit)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            PersistenceResult.Failure(failure.message ?: "Document save failed.")
        }
    }
    suspend fun load(key: String): PersistenceResult<T> {
        validateKey(key)?.let { return PersistenceResult.Failure(it) }
        return try {
            val bytes = storage.read(key) ?: return PersistenceResult.Missing(key)
            val envelope = unwrap(bytes)
            PersistenceResult.Success(codec.decode(envelope.payload, envelope.version))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            PersistenceResult.Failure(failure.message ?: "Document load failed.")
        }
    }
    suspend fun delete(key: String): PersistenceResult<Boolean> {
        validateKey(key)?.let { return PersistenceResult.Failure(it) }
        return try { PersistenceResult.Success(storage.delete(key)) }
        catch (failure: Exception) { PersistenceResult.Failure(failure.message ?: "Document delete failed.") }
    }
    suspend fun listKeys(): PersistenceResult<List<String>> =
        try { PersistenceResult.Success(storage.listKeys().filter { validateKey(it) == null }.sorted()) }
        catch (cancelled: CancellationException) { throw cancelled }
        catch (failure: Exception) { PersistenceResult.Failure(failure.message ?: "Could not list documents.") }

    private fun validateKey(key: String): String? = when {
        key.isBlank() -> "Storage key cannot be blank."
        key.length > limits.maxKeyLength -> "Storage key is too long."
        key == "." || key == ".." || key.any { it == '/' || it == '\\' || it.code < 32 } -> "Storage key contains a forbidden path character."
        else -> null
    }
    private data class Envelope(val version: Int, val payload: ByteArray)
    private fun wrap(payload: ByteArray, version: Int): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256").digest(payload)
        val output = ByteArrayOutputStream()
        DataOutputStream(output).use { data ->
            data.writeInt(MAGIC); data.writeInt(ENVELOPE_VERSION); data.writeInt(version)
            data.writeInt(payload.size); data.write(digest); data.write(payload)
        }
        return output.toByteArray()
    }
    private fun unwrap(bytes: ByteArray): Envelope {
        DataInputStream(ByteArrayInputStream(bytes)).use { data ->
            require(data.readInt() == MAGIC) { "Unrecognized document file." }
            require(data.readInt() == ENVELOPE_VERSION) { "Unsupported persistence envelope version." }
            val schema = data.readInt()
            require(schema > 0) { "Invalid document schema version." }
            val length = data.readInt()
            require(length in 0..limits.maxPayloadBytes) { "Invalid document payload length." }
            val expectedDigest = ByteArray(DIGEST_BYTES)
            data.readFully(expectedDigest)
            val payload = ByteArray(length)
            data.readFully(payload)
            require(data.available() == 0) { "Unexpected trailing bytes in document file." }
            val actualDigest = MessageDigest.getInstance("SHA-256").digest(payload)
            require(MessageDigest.isEqual(expectedDigest, actualDigest)) { "Document integrity check failed." }
            return Envelope(schema, payload)
        }
    }
    private companion object {
        const val MAGIC = 0x4D524C4E
        const val ENVELOPE_VERSION = 1
        const val DIGEST_BYTES = 32
    }
}

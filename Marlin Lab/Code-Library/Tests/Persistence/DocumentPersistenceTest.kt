package com.marlin.codelibrary.persistence

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DocumentPersistenceTest {
    private class MemoryStorage : DocumentStorage {
        val values = linkedMapOf<String, ByteArray>()
        var failWrites = false
        var cancelReads = false
        override suspend fun read(key: String): ByteArray? {
            if (cancelReads) throw CancellationException("cancel read")
            return values[key]?.copyOf()
        }
        override suspend fun writeAtomically(key: String, bytes: ByteArray) {
            if (failWrites) error("write failed")
            values[key] = bytes.copyOf()
        }
        override suspend fun delete(key: String): Boolean = values.remove(key) != null
        override suspend fun listKeys(): List<String> {
            if (cancelReads) throw CancellationException("cancel list")
            return values.keys.toList()
        }
    }

    private class StringCodec(override val schemaVersion: Int = 2) : DocumentCodec<String> {
        override fun encode(value: String): ByteArray = value.toByteArray(Charsets.UTF_8)
        override fun decode(payload: ByteArray, schemaVersion: Int): String {
            require(schemaVersion in 1..2) { "Unsupported schema" }
            return payload.toString(Charsets.UTF_8)
        }
    }

    @Test fun saveAndLoadRoundTripPreservesPayloadAndSchema() = runBlocking {
        val storage = MemoryStorage()
        val persistence = DocumentPersistence(StringCodec(), storage)
        assertIs<PersistenceResult.Success<Unit>>(persistence.save("project-1", "hello"))
        assertEquals("hello", assertIs<PersistenceResult.Success<String>>(persistence.load("project-1")).value)
    }

    @Test fun missingDocumentReturnsMissingResult() = runBlocking {
        val result = DocumentPersistence(StringCodec(), MemoryStorage()).load("missing")
        assertIs<PersistenceResult.Missing>(result)
    }

    @Test fun unsafeKeysAreRejectedBeforeStorageAccess() = runBlocking {
        val storage = MemoryStorage()
        val persistence = DocumentPersistence(StringCodec(), storage)
        assertIs<PersistenceResult.Failure>(persistence.save("../escape", "x"))
        assertIs<PersistenceResult.Failure>(persistence.load("folder/file"))
        assertIs<PersistenceResult.Failure>(persistence.delete(" "))
        assertTrue(storage.values.isEmpty())
    }

    @Test fun payloadLimitIsEnforcedBeforeWrite() = runBlocking {
        val storage = MemoryStorage()
        val persistence = DocumentPersistence(StringCodec(), storage, PersistenceLimits(maxPayloadBytes = 3))
        assertIs<PersistenceResult.Failure>(persistence.save("large", "four"))
        assertTrue(storage.values.isEmpty())
    }

    @Test fun digestMismatchIsReportedAsFailure() = runBlocking {
        val storage = MemoryStorage()
        val persistence = DocumentPersistence(StringCodec(), storage)
        persistence.save("doc", "integrity")
        val bytes = storage.values.getValue("doc")
        bytes[bytes.lastIndex] = (bytes.last().toInt() xor 1).toByte()
        storage.values["doc"] = bytes
        assertIs<PersistenceResult.Failure>(persistence.load("doc"))
    }

    @Test fun truncatedAndTrailingDataAreRejected() = runBlocking {
        val storage = MemoryStorage()
        val persistence = DocumentPersistence(StringCodec(), storage)
        persistence.save("doc", "body")
        val valid = storage.values.getValue("doc")
        storage.values["doc"] = valid.copyOf(valid.size - 2)
        assertIs<PersistenceResult.Failure>(persistence.load("doc"))
        storage.values["doc"] = valid + byteArrayOf(0)
        assertIs<PersistenceResult.Failure>(persistence.load("doc"))
    }

    @Test fun unsupportedEnvelopeAndSchemaVersionsFailSafely() = runBlocking {
        val storage = MemoryStorage()
        val persistence = DocumentPersistence(StringCodec(), storage)
        persistence.save("doc", "body")
        val valid = storage.values.getValue("doc")
        val badEnvelope = valid.copyOf().also { it[7] = 2 }
        storage.values["doc"] = badEnvelope
        assertIs<PersistenceResult.Failure>(persistence.load("doc"))
        val badSchema = valid.copyOf().also { it[11] = 99 }
        storage.values["doc"] = badSchema
        assertIs<PersistenceResult.Failure>(persistence.load("doc"))
    }

    @Test fun storageFailuresBecomeFailureResults() = runBlocking {
        val storage = MemoryStorage().apply { failWrites = true }
        val result = DocumentPersistence(StringCodec(), storage).save("doc", "body")
        assertIs<PersistenceResult.Failure>(result)
        assertNotNull(result.reason)
    }

    @Test fun cancellationPropagatesFromSaveLoadAndList() = runBlocking {
        val storage = MemoryStorage()
        val persistence = DocumentPersistence(StringCodec(), storage)
        storage.failWrites = false
        storage.cancelReads = true
        kotlin.test.assertFailsWith<CancellationException> { persistence.load("doc") }
        kotlin.test.assertFailsWith<CancellationException> { persistence.listKeys() }
    }

    @Test fun listingFiltersUnsafeKeysAndSortsResults() = runBlocking {
        val storage = MemoryStorage()
        storage.values["z"] = byteArrayOf(1)
        storage.values["a"] = byteArrayOf(1)
        storage.values["../bad"] = byteArrayOf(1)
        val keys = assertIs<PersistenceResult.Success<List<String>>>(
            DocumentPersistence(StringCodec(), storage).listKeys(),
        ).value
        assertEquals(listOf("a", "z"), keys)
    }

    @Test fun deleteReportsWhetherAnEntryExisted() = runBlocking {
        val storage = MemoryStorage()
        val persistence = DocumentPersistence(StringCodec(), storage)
        persistence.save("doc", "body")
        assertEquals(true, assertIs<PersistenceResult.Success<Boolean>>(persistence.delete("doc")).value)
        assertEquals(false, assertIs<PersistenceResult.Success<Boolean>>(persistence.delete("doc")).value)
        assertNull(storage.values["doc"])
    }
}

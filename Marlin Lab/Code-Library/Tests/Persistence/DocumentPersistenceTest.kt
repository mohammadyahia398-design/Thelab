package com.marlin.codelibrary.persistence
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlin.test.*
class DocumentPersistenceTest {
 private class Store: DocumentStorage {
  val values=linkedMapOf<String,ByteArray>(); var fail=false
  override suspend fun read(key:String)=values[key]?.copyOf()
  override suspend fun writeAtomically(key:String,bytes:ByteArray){ if(fail) error("write failed"); values[key]=bytes.copyOf() }
  override suspend fun delete(key:String)=values.remove(key)!=null
  override suspend fun listKeys()=values.keys.toList()
 }
 private class Codec(override val schemaVersion:Int=2):DocumentCodec<String>{
  override fun encode(value:String)=value.toByteArray()
  override fun decode(payload:ByteArray,schemaVersion:Int):String { require(schemaVersion==2); return payload.toString(Charsets.UTF_8) }
 }
 @Test fun roundTrip()=runBlocking { val s=Store(); val p=DocumentPersistence(Codec(),s); assertIs<PersistenceResult.Success<Unit>>(p.save("doc","Marlin")); assertEquals("Marlin",assertIs<PersistenceResult.Success<String>>(p.load("doc")).value) }
 @Test fun missingIsDistinctFromFailure()=runBlocking { assertEquals(PersistenceResult.Missing("none"),DocumentPersistence(Codec(),Store()).load("none")) }
 @Test fun rejectsUnsafeKeysBeforeStorage()=runBlocking { val s=Store(); val p=DocumentPersistence(Codec(),s); assertIs<PersistenceResult.Failure>(p.save("../x","v")); assertIs<PersistenceResult.Failure>(p.load("a/b")); assertTrue(s.values.isEmpty()) }
 @Test fun payloadLimitIsEnforced()=runBlocking { val s=Store(); val p=DocumentPersistence(Codec(),s,PersistenceLimits(maxPayloadBytes=2)); assertIs<PersistenceResult.Failure>(p.save("x","long")); assertTrue(s.values.isEmpty()) }
 @Test fun digestTamperingAndTruncationAreRejected()=runBlocking { val s=Store(); val p=DocumentPersistence(Codec(),s); p.save("ok","payload"); val bytes=s.values.getValue("ok"); s.values["tamper"]=bytes.copyOf().also{it[it.lastIndex]=(it.last().toInt() xor 1).toByte()}; s.values["short"]=bytes.copyOfRange(0,12); assertIs<PersistenceResult.Failure>(p.load("tamper")); assertIs<PersistenceResult.Failure>(p.load("short")) }
 @Test fun trailingBytesAndUnsupportedEnvelopeVersionAreRejected()=runBlocking { val s=Store(); val p=DocumentPersistence(Codec(),s); p.save("doc","x"); val b=s.values.getValue("doc"); s.values["trail"]=b+byteArrayOf(1); s.values["version"]=b.copyOf().also{it[7]=2}; assertIs<PersistenceResult.Failure>(p.load("trail")); assertIs<PersistenceResult.Failure>(p.load("version")) }
 @Test fun listKeysFiltersUnsafeAndSorts()=runBlocking { val s=Store(); s.values["z"]=byteArrayOf(); s.values["a"]=byteArrayOf(); s.values["../bad"]=byteArrayOf(); assertEquals(listOf("a","z"),assertIs<PersistenceResult.Success<List<String>>>(DocumentPersistence(Codec(),s).listKeys()).value) }
 @Test fun deleteReportsExistence()=runBlocking { val p=DocumentPersistence(Codec(),Store()); p.save("x","v"); assertEquals(PersistenceResult.Success(true),p.delete("x")); assertEquals(PersistenceResult.Success(false),p.delete("x")) }
 @Test fun cancellationPropagates()=runBlocking { val s=object:DocumentStorage by Store(){ override suspend fun writeAtomically(key:String,bytes:ByteArray){throw CancellationException("cancelled")} }; assertFailsWith<CancellationException>{DocumentPersistence(Codec(),s).save("x","v")} }
 @Test fun storageFailureIsNotSuccess()=runBlocking { val s=Store().apply{fail=true}; assertIs<PersistenceResult.Failure>(DocumentPersistence(Codec(),s).save("x","v")); assertFalse(s.values.containsKey("x")) }
}
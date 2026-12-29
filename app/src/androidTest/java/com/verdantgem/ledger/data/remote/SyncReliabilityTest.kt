package com.verdantgem.ledger.data.remote

import android.content.Context
import android.content.ContextWrapper
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.verdantgem.ledger.data.local.LedgerDatabase
import com.verdantgem.ledger.data.model.Record
import com.verdantgem.ledger.data.repository.LedgerRepository
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class SyncReliabilityTest {
    @Test
    fun failedLogWriteRollsBackInsertEditAndImport() = runBlocking {
        val server = FakeWebDav()
        Client(server).use { client ->
            val original = record("保存成功")
            val id = client.repository.insertRecord(original)
            client.database.openHelper.writableDatabase.execSQL(
                "CREATE TRIGGER reject_log BEFORE INSERT ON sync_change_log " +
                    "BEGIN SELECT RAISE(ABORT, 'forced test failure'); END"
            )

            assertTrue(runCatching { client.repository.insertRecord(record("新增")) }.isFailure)
            assertTrue(runCatching { client.repository.updateRecordNote(id, "编辑") }.isFailure)
            assertTrue(runCatching { client.repository.insertRecords(listOf(record("导入"))) }.isFailure)
            assertEquals(listOf(original.syncUuid), client.repository.getAllRecordsForSync().map { it.syncUuid })
            assertEquals(original.note, client.repository.getRecordById(id)?.note)
            assertEquals(1, client.database.syncChangeLogDao().getUnsyncedCount())
        }
    }

    @Test
    fun listingAndPutFailuresKeepTheEntireQueueAndExistingBatch() = runBlocking {
        val server = FakeWebDav()
        Client(server).use { sender ->
            sender.repository.insertRecord(record("原批次"))
            assertEquals(SyncResult.Success, sender.sync())
            val existing = server.files.keys.single()
            val contents = server.files.getValue(existing).toList()
            sender.repository.insertRecords(List(201) { record("后续") })

            server.fault = { method, path ->
                if (method == "PROPFIND" && path == existing.substringBeforeLast('/') + "/") 500 else null
            }
            assertTrue(sender.sync() is SyncResult.Error)
            assertEquals(201, sender.database.syncChangeLogDao().getUnsyncedCount())
            assertEquals(setOf(existing), server.files.keys)

            server.fault = { method, _ -> if (method == "PUT") 412 else null }
            assertTrue(sender.sync() is SyncResult.Error)
            assertEquals(201, sender.database.syncChangeLogDao().getUnsyncedCount())
            assertEquals(contents, server.files.getValue(existing).toList())

            server.fault = null
            assertEquals(SyncResult.Success, sender.sync())
            assertEquals(0, sender.database.syncChangeLogDao().getUnsyncedCount())
            assertEquals(2, server.files.size)
            assertTrue(server.putConditions.all { it == "*" })
        }
    }

    @Test
    fun receiverRetriesMissingBatchAndCanPushWhilePullFails() = runBlocking {
        val server = FakeWebDav()
        Client(server).use { sender ->
            Client(server).use { receiver ->
                val sent = List(3) { record("远端账单") }
                sent.forEach {
                    sender.repository.insertRecord(it)
                    assertEquals(SyncResult.Success, sender.sync())
                }
                val local = record("接收端新增")
                receiver.repository.insertRecord(local)
                server.fault = { method, path ->
                    if (method == "GET" && path.endsWith("/000002.json.gz")) 404 else null
                }

                val result = receiver.sync()
                assertTrue(result is SyncResult.Error && result.retryable)
                val received = receiver.repository.getAllRecordsForSync().map { it.syncUuid }.toSet()
                assertEquals(setOf(sent.first().syncUuid, local.syncUuid), received)
                assertEquals(0, receiver.database.syncChangeLogDao().getUnsyncedCount())

                server.fault = null
                assertEquals(SyncResult.Success, receiver.sync())
                assertEquals(4, receiver.repository.getAllRecordsForSync().size)
                assertEquals(SyncResult.Success, receiver.sync())
                assertEquals(4, receiver.repository.getAllRecordsForSync().size)
            }
        }
    }

    @Test
    fun listParserAcceptsNamespaceVariationsAndRejectsInvalidResponses() {
        for (prefix in listOf("D", "d", "")) {
            val response = FakeWebDav.multistatus(listOf("/root/", "/root/record.gz"), prefix)
            val parsed = parseMultiStatus(response.reader())
            assertEquals(listOf("/root/", "/root/record.gz"), parsed.map { it.href })
            assertTrue(parsed.first().isCollection)
            assertFalse(parsed.last().isCollection)
        }
        assertTrue(runCatching { parseMultiStatus("<html/>".reader()) }.isFailure)
    }

    private class Client(server: FakeWebDav) : AutoCloseable {
        private val target = InstrumentationRegistry.getInstrumentation().targetContext
        private val name = "sync_test_${UUID.randomUUID()}"
        private val context = object : ContextWrapper(target) {
            override fun getSharedPreferences(name: String, mode: Int) =
                target.getSharedPreferences(this@Client.name, mode)
        }
        val database = Room.inMemoryDatabaseBuilder(context, LedgerDatabase::class.java).build()
        private val logDao = database.syncChangeLogDao()
        val repository = LedgerRepository(
            database, database.recordDao(), database.categoryDao(), database.budgetDao(), database.brandMappingDao(),
            logDao, SyncUploadScheduler(context, logDao), context
        )
        private val manager = SyncManager(
            context, WebDavClient(OkHttpClient.Builder().addInterceptor(server).build()), CryptoManager(),
            repository, logDao
        )

        init {
            context.getSharedPreferences("ledger_settings", Context.MODE_PRIVATE).edit()
                .putString("webdav_url", "http://webdav.test/")
                .putString("webdav_user", "test").putString("webdav_pass", "test")
                .putString("sync_username", "shared").commit()
        }

        suspend fun sync() = manager.syncIfConfigured(ignoreAutoSync = true)

        override fun close() {
            database.close()
            target.deleteSharedPreferences(name)
        }
    }

    private class FakeWebDav : Interceptor {
        private val directories = mutableSetOf("/")
        val files = linkedMapOf<String, ByteArray>()
        val putConditions = mutableListOf<String?>()
        var fault: ((String, String) -> Int?)? = null

        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            val path = request.url.encodedPath
            var contents = ByteArray(0)
            val code = fault?.invoke(request.method, path) ?: when (request.method) {
                "MKCOL" -> if (directories.add(path)) 201 else 405
                "PROPFIND" -> if (path in directories) {
                    val children = (directories + files.keys).filter {
                        it != path && it.trimEnd('/').substringBeforeLast('/') + "/" == path
                    }
                    contents = multistatus(listOf(path) + children).toByteArray()
                    207
                } else 404
                "PUT" -> {
                    putConditions.add(request.header("If-None-Match"))
                    if (path in files && request.header("If-None-Match") == "*") 412 else {
                        val buffer = Buffer()
                        request.body?.writeTo(buffer)
                        files[path] = buffer.readByteArray()
                        201
                    }
                }
                "GET" -> files[path]?.let { contents = it; 200 } ?: 404
                else -> 501
            }
            return Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(code).message("test").body(contents.toResponseBody()).build()
        }

        companion object {
            fun multistatus(paths: List<String>, prefix: String = "d"): String {
                val tag = if (prefix.isEmpty()) "" else "$prefix:"
                val declaration = if (prefix.isEmpty()) "xmlns" else "xmlns:$prefix"
                return buildString {
                    append("""<${tag}multistatus $declaration="DAV:">""")
                    for (path in paths) {
                        append("<${tag}response><${tag}href>$path</${tag}href>")
                        append("<${tag}propstat><${tag}prop><${tag}getetag>v1</${tag}getetag></${tag}prop>")
                        append("<${tag}status>HTTP/1.1 200 OK</${tag}status></${tag}propstat></${tag}response>")
                    }
                    append("</${tag}multistatus>")
                }
            }
        }
    }

    private fun record(note: String) = Record(amount = 10.0, categoryId = 1, categoryName = "测试", note = note)
}

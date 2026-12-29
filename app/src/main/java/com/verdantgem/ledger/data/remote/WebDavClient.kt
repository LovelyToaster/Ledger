package com.verdantgem.ledger.data.remote

import android.net.Uri
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.IOException
import java.io.Reader
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

internal class WebDavHttpException(val code: Int, message: String) : IOException("$message ($code)")

internal data class WebDavResource(
    val href: String, val etag: String?, val lastModified: String?, val isCollection: Boolean
) {
    val version: String? get() = etag ?: lastModified
}

@Singleton
class WebDavClient internal constructor(private val client: OkHttpClient) {
    @Inject constructor() : this(OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build())

    suspend fun backup(
        url: String,
        user: String,
        pass: String,
        file: File,
        createOnly: Boolean = false
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val credential = Credentials.basic(user, pass)
            val request = Request.Builder()
                .url(url)
                .put(file.asRequestBody("application/octet-stream".toMediaTypeOrNull()))
                .header("Authorization", credential)
                .apply { if (createOnly) header("If-None-Match", "*") }
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw WebDavHttpException(response.code, "上传失败")
            }
        }
    }

    suspend fun mkdir(
        dirUrl: String,
        user: String,
        pass: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val credential = Credentials.basic(user, pass)
            val request = Request.Builder()
                .url(dirUrl)
                .method("MKCOL", null)
                .header("Authorization", credential)
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful && response.code != 405) {
                    throw WebDavHttpException(response.code, "创建目录失败")
                }
            }
        }
    }

    suspend fun testConnection(
        url: String,
        user: String,
        pass: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val credential = Credentials.basic(user, pass)
            val baseDirUrl = if (url.endsWith("/")) "$url${Uri.encode("简记账")}/" else "$url/${Uri.encode("简记账")}/"

            val mkcolRequest = Request.Builder()
                .url(baseDirUrl)
                .method("MKCOL", null)
                .header("Authorization", credential)
                .build()
            client.newCall(mkcolRequest).execute().close()

            val propfindRequest = Request.Builder()
                .url(baseDirUrl)
                .method("PROPFIND", null)
                .header("Authorization", credential)
                .build()
            client.newCall(propfindRequest).execute().use { response ->
                val success = response.isSuccessful || response.code == 207
                if (!success) throw Exception("HTTP ${response.code}")
            }
        }
    }

    suspend fun restore(
        url: String,
        user: String,
        pass: String,
        targetFile: File
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val credential = Credentials.basic(user, pass)
            val request = Request.Builder()
                .url(url)
                .get()
                .header("Authorization", credential)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw WebDavHttpException(response.code, "下载失败")
                response.body?.byteStream()?.use { input ->
                    targetFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: throw Exception("Empty response body")
            }
            Unit
        }
    }

    suspend fun listFiles(
        baseUrl: String,
        user: String,
        pass: String
    ): Result<List<String>> = listResources(baseUrl, user, pass).map { files ->
        files.map { it.href }
    }

    internal suspend fun listResources(
        baseUrl: String,
        user: String,
        pass: String
    ): Result<List<WebDavResource>> = withContext(Dispatchers.IO) {
        runCatching {
            val credential = Credentials.basic(user, pass)
            val request = Request.Builder()
                .url(baseUrl)
                .method("PROPFIND", PROPERTIES.toRequestBody("application/xml; charset=utf-8".toMediaTypeOrNull()))
                .header("Authorization", credential)
                .header("Depth", "1")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw WebDavHttpException(response.code, "列出目录失败")
                val body = response.body ?: throw IOException("目录响应为空")
                val directory = response.request.url.pathSegments.dropLastWhile { it.isEmpty() }
                parseMultiStatus(body.charStream()).mapNotNull { resource ->
                    val href = response.request.url.resolve(resource.href)
                        ?: throw IOException("目录响应包含无效路径")
                    val segments = href.pathSegments.dropLastWhile { it.isEmpty() }
                    resource.copy(href = href.encodedPath).takeIf {
                        segments.size == directory.size + 1 && segments.dropLast(1) == directory
                    }
                }
            }
        }
    }

    suspend fun deleteFile(
        url: String,
        user: String,
        pass: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val credential = Credentials.basic(user, pass)
            val request = Request.Builder()
                .url(url)
                .delete()
                .header("Authorization", credential)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw Exception("Delete failed: ${response.code}")
            }
        }
    }

    /**
     * 发送 HEAD 请求获取远程文件响应头，用于 ETag 比对判断文件是否变更
     */
    suspend fun head(
        url: String,
        user: String,
        pass: String
    ): Result<Map<String, String>> = withContext(Dispatchers.IO) {
        runCatching {
            val credential = Credentials.basic(user, pass)
            val request = Request.Builder()
                .url(url)
                .head()
                .header("Authorization", credential)
                .build()

            client.newCall(request).execute().use { response ->
                val headers = mutableMapOf<String, String>()
                response.headers.forEach { (name, value) ->
                    headers[name.lowercase()] = value
                }
                headers
            }
        }
    }

    /**
     * 带 ETag 乐观锁的上传。用于 manifest.json 的并发安全更新。
     * 若远程文件已变更（412 Precondition Failed），返回失败。
     */
    suspend fun backupWithEtag(
        url: String,
        user: String,
        pass: String,
        file: java.io.File,
        etag: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val credential = Credentials.basic(user, pass)
            val request = Request.Builder()
                .url(url)
                .put(file.asRequestBody("application/octet-stream".toMediaTypeOrNull()))
                .header("Authorization", credential)
                .header("If-Match", etag)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("Upload with If-Match failed: ${response.code}")
                }
            }
        }
    }

    private companion object {
        const val PROPERTIES =
            """<propfind xmlns="DAV:"><prop><getetag/><getlastmodified/><resourcetype/></prop></propfind>"""
    }
}

private const val DAV = "DAV:"

internal fun parseMultiStatus(reader: Reader): List<WebDavResource> {
    val parser = Xml.newPullParser()
    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
    parser.setInput(reader)
    parser.nextTag()
    parser.require(XmlPullParser.START_TAG, DAV, "multistatus")
    val resources = buildList {
        parser.readChildren { name ->
            if (name == "response") add(parser.readResource()) else parser.skipElement()
        }
    }
    while (parser.next() == XmlPullParser.TEXT && parser.isWhitespace) {
        // 允许服务器在根元素后追加空白。
    }
    if (resources.isEmpty() || parser.eventType != XmlPullParser.END_DOCUMENT) {
        throw IOException("目录响应缺少有效的 DAV 结果")
    }
    return resources
}

private fun XmlPullParser.readResource(): WebDavResource {
    var href: String? = null
    var status: Int? = null
    var etag: String? = null
    var modified: String? = null
    var collection = false
    readChildren { name ->
        when (name) {
            "href" -> href = nextText().trim().takeIf { it.isNotEmpty() }
            "status" -> status = readStatus()
            "propstat" -> {
                var propertyStatus: Int? = null
                var propertyTag: String? = null
                var propertyModified: String? = null
                var propertyCollection = false
                readChildren { propertyElement ->
                    when (propertyElement) {
                        "status" -> propertyStatus = readStatus()
                        "prop" -> readChildren { property ->
                            when (property) {
                                "getetag" -> propertyTag = nextText().trim().takeIf { it.isNotEmpty() }
                                "getlastmodified" -> propertyModified = nextText().trim().takeIf { it.isNotEmpty() }
                                "resourcetype" -> readChildren {
                                    if (it == "collection") propertyCollection = true
                                    skipElement()
                                }
                                else -> skipElement()
                            }
                        }
                        else -> skipElement()
                    }
                }
                if (propertyStatus?.let { it in 200..299 } == true) {
                    etag = propertyTag ?: etag
                    modified = propertyModified ?: modified
                    collection = collection || propertyCollection
                }
            }
            else -> skipElement()
        }
    }
    status?.let { if (it !in 200..299) throw WebDavHttpException(it, "目录中的资源不可读取") }
    val path = href ?: throw IOException("目录响应缺少资源路径")
    return WebDavResource(path, etag, modified, collection || path.endsWith('/'))
}

private fun XmlPullParser.readStatus(): Int =
    nextText().trim().split(' ', limit = 3).getOrNull(1)?.toIntOrNull()
        ?: throw IOException("目录响应包含无效状态")

private inline fun XmlPullParser.readChildren(read: (String?) -> Unit) {
    while (nextTag() == XmlPullParser.START_TAG) read(name.takeIf { namespace == DAV })
}

private fun XmlPullParser.skipElement() {
    val startDepth = depth
    do {
        if (next() == XmlPullParser.END_DOCUMENT) throw IOException("目录响应意外结束")
    } while (eventType != XmlPullParser.END_TAG || depth != startDepth)
}

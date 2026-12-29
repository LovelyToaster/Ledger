package com.verdantgem.ledger.data.remote

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.FileProvider
import com.verdantgem.ledger.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

internal class LedgerUpdateFileProvider : FileProvider()

internal class UpdateVerificationException(message: String) : IOException(message)

internal data class LedgerRelease(
    val tag: String,
    val versionCode: Long,
    val versionName: String,
    val sha256: String,
    val apkSize: Long,
)

@Singleton
internal class LedgerUpdateClient @Inject constructor(@ApplicationContext private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder()
        .followSslRedirects(false)
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun latest(): LedgerRelease? = withContext(Dispatchers.IO) {
        val request = Request.Builder().url("$API/releases/latest")
            .header("Accept", "application/vnd.github+json")
            .build()
        val release = client.newCall(request).execute().use { response ->
            if (response.code == 404) return@withContext null
            if (!response.isSuccessful) throw IOException("GitHub HTTP ${response.code}")
            val body = response.body ?: throw IOException("缺少发布信息")
            json.decodeFromString<GitHubRelease>(body.source().readBoundedText())
        }
        if (release.draft || release.prerelease) return@withContext null
        val manifestAsset = release.assets.firstOrNull { it.name == METADATA && it.state == "uploaded" }
            ?: return@withContext null
        if (!RELEASE_TAG.matches(release.tag) || manifestAsset.size !in 1..MAX_JSON_BYTES) {
            throw IOException("发布信息无效")
        }
        val manifest = getAsset(release.tag, METADATA).use { response ->
            json.decodeFromString<UpdateManifest>(response.source().readBoundedText())
        }
        if (manifest.versionCode <= BuildConfig.VERSION_CODE) return@withContext null
        val apk = release.assets.firstOrNull { it.name == APK && it.state == "uploaded" }
            ?: throw IOException("缺少更新安装包")
        if (release.tag != "v${manifest.versionName}" ||
            manifest.packageName != BuildConfig.APPLICATION_ID ||
            !SHA256.matches(manifest.sha256) || apk.size !in 1..MAX_APK_BYTES
        ) {
            throw IOException("更新元数据无效")
        }
        LedgerRelease(release.tag, manifest.versionCode, manifest.versionName, manifest.sha256.lowercase(), apk.size)
    }

    suspend fun download(release: LedgerRelease, onProgress: (Int) -> Unit): File = withContext(Dispatchers.IO) {
        val directory = File(context.cacheDir, "updates")
        if (!directory.isDirectory && !directory.mkdirs()) throw IOException("无法创建更新缓存")
        val apk = File(directory, "ledger-${release.versionCode}.apk")
        val partial = File.createTempFile("ledger-", ".part.apk", directory)
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            getAsset(release.tag, APK).use { body ->
                body.byteStream().use { input ->
                    partial.outputStream().buffered().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var downloaded = 0L
                        var progress = 0
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            downloaded += read
                            if (downloaded > release.apkSize) throw IOException("安装包大小不匹配")
                            output.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            val next = (downloaded * 100 / release.apkSize).toInt()
                            if (next != progress) {
                                progress = next
                                onProgress(progress)
                            }
                        }
                        if (downloaded != release.apkSize) throw IOException("安装包下载不完整")
                    }
                }
            }
            val checksum = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
            if (checksum != release.sha256) throw UpdateVerificationException("安装包校验失败，请重新下载")
            verifyApk(partial, release)
            if (!partial.renameTo(apk)) throw IOException("无法保存已验证的安装包")
            directory.listFiles()?.filter { it != apk && it.extension == "apk" }?.forEach { it.delete() }
            apk
        } finally {
            partial.delete()
        }
    }

    private fun verifyApk(file: File, release: LedgerRelease) {
        val pm = context.packageManager
        val flags = PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
        val downloaded = pm.getPackageArchiveInfo(file.absolutePath, flags)
            ?: throw UpdateVerificationException("无法读取安装包")
        val installed = pm.getPackageInfo(context.packageName, flags)
        val newSigners = downloaded.signingInfo?.apkContentsSigners?.toSet().orEmpty()
        val currentSigners = installed.signingInfo?.apkContentsSigners?.toSet().orEmpty()
        if (downloaded.packageName != context.packageName ||
            downloaded.longVersionCode != release.versionCode ||
            downloaded.versionName != release.versionName ||
            currentSigners.isEmpty() || newSigners != currentSigners
        ) {
            throw UpdateVerificationException("安装包身份或签名与当前应用不匹配")
        }
    }

    private fun getAsset(tag: String, name: String): okhttp3.ResponseBody {
        val request = Request.Builder().url("$DOWNLOAD/$tag/$name").build()
        val response = client.newCall(request).execute()
        val body = response.body
        if (!response.isSuccessful || body == null) {
            response.close()
            throw IOException("GitHub HTTP ${response.code}")
        }
        return body
    }

    private fun okio.BufferedSource.readBoundedText(): String {
        if (request(MAX_JSON_BYTES + 1)) throw IOException("发布信息过大")
        return readUtf8()
    }

    @Serializable
    private data class GitHubRelease(
        @SerialName("tag_name") val tag: String,
        val draft: Boolean,
        val prerelease: Boolean,
        val assets: List<Asset>,
    )

    @Serializable
    private data class Asset(val name: String, val size: Long, val state: String)

    @Serializable
    private data class UpdateManifest(
        val packageName: String,
        val versionCode: Long,
        val versionName: String,
        val sha256: String,
    )

    private companion object {
        const val API = "https://api.github.com/repos/LovelyToaster/Ledger"
        const val DOWNLOAD = "https://github.com/LovelyToaster/Ledger/releases/download"
        const val APK = "ledger.apk"
        const val METADATA = "update.json"
        const val MAX_JSON_BYTES = 1024L * 1024
        const val MAX_APK_BYTES = 256L * 1024 * 1024
        val RELEASE_TAG = Regex("""v[0-9]+\.[0-9]+\.[0-9]+""")
        val SHA256 = Regex("[0-9a-fA-F]{64}")
    }
}

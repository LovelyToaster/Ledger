package com.verdantgem.ledger.data.remote

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

internal data class LedgerUpdateState(
    val checking: Boolean = false,
    val checkMessage: String? = null,
    val release: LedgerRelease? = null,
    val showUpdate: Boolean = false,
    val progress: Int? = null,
    val apk: File? = null,
    val downloadError: String? = null,
)

/** Shared by the process lifecycle, the About page and the update dialog. */
@Singleton
internal class LedgerUpdateManager @Inject constructor(private val client: LedgerUpdateClient) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutableState = MutableStateFlow(LedgerUpdateState())
    val state = mutableState.asStateFlow()
    private var manualCheck = false
    private var promptedVersion: Long? = null

    fun check(manual: Boolean = false) {
        manualCheck = manualCheck || manual
        if (state.value.checking) return
        mutableState.update { it.copy(checking = true, checkMessage = null) }
        scope.launch {
            try {
                val release = client.latest()
                val shouldPrompt = release != null && (manualCheck || promptedVersion != release.versionCode)
                mutableState.update { current ->
                    when {
                        current.progress != null -> current.copy(showUpdate = current.showUpdate || manualCheck)
                        release == null -> current.copy(
                            release = null,
                            apk = null,
                            showUpdate = false,
                            downloadError = null,
                            checkMessage = if (manualCheck) "已是最新版本" else null,
                        )
                        else -> {
                            val sameRelease = current.release == release
                            val show = current.showUpdate || shouldPrompt
                            current.copy(
                                release = release,
                                showUpdate = show,
                                apk = current.apk.takeIf { sameRelease },
                                downloadError = current.downloadError.takeIf { sameRelease },
                            )
                        }
                    }
                }
                if (state.value.showUpdate) promptedVersion = state.value.release?.versionCode
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("LedgerUpdate", "检查更新失败", e)
                if (manualCheck) mutableState.update { it.copy(checkMessage = "检查失败，点击重试") }
            } finally {
                manualCheck = false
                mutableState.update { it.copy(checking = false) }
            }
        }
    }

    fun openOrCheck() {
        if (state.value.release != null) mutableState.update { it.copy(showUpdate = true) }
        else check(manual = true)
    }

    fun dismiss() {
        mutableState.update { it.copy(showUpdate = false) }
    }

    fun download() {
        val current = state.value
        val release = current.release ?: return
        if (current.progress != null) return
        mutableState.update { it.copy(progress = 0, apk = null, downloadError = null) }
        scope.launch {
            try {
                val apk = client.download(release) { progress ->
                    mutableState.update { it.copy(progress = progress) }
                }
                mutableState.update { it.copy(apk = apk) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("LedgerUpdate", "下载更新失败", e)
                val detail = (e as? UpdateVerificationException)?.message
                mutableState.update { it.copy(downloadError = detail ?: "下载失败，请重试") }
            } finally {
                mutableState.update { it.copy(progress = null) }
            }
        }
    }

    fun installationFailed(message: String, missingFile: Boolean = false) {
        mutableState.update {
            it.copy(apk = it.apk.takeUnless { missingFile }, downloadError = message)
        }
    }
}

package com.verdantgem.ledger.ui.screens.about

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.verdantgem.ledger.data.remote.LedgerUpdateManager
import com.verdantgem.ledger.data.remote.LedgerUpdateState
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixDialogActionRow
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.window.WindowDialog

@Composable
internal fun LedgerUpdateDialog(state: LedgerUpdateState, manager: LedgerUpdateManager) {
    val context = LocalContext.current

    fun launchInstaller() {
        val apk = state.apk
        if (apk?.isFile != true) {
            manager.installationFailed("安装包缓存已清理，请重新下载", missingFile = true)
            return
        }
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
            context.startActivity(
                Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
            )
            manager.dismiss()
        } catch (_: Exception) {
            manager.installationFailed("无法打开系统安装界面，请重试")
        }
    }

    val installPermission = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (context.packageManager.canRequestPackageInstalls()) launchInstaller()
        else manager.installationFailed("允许简记账安装应用后即可继续")
    }

    fun install() {
        if (context.packageManager.canRequestPackageInstalls()) {
            launchInstaller()
        } else {
            try {
                installPermission.launch(
                    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")),
                )
            } catch (_: Exception) {
                manager.installationFailed("无法打开安装权限设置，请在系统设置中授权")
            }
        }
    }

    val progress = state.progress
    WindowDialog(
        show = state.showUpdate && state.release != null,
        onDismissRequest = manager::dismiss,
        title = "发现新版本 ${state.release?.versionName.orEmpty()}",
        summary = state.downloadError ?: when {
            progress != null -> "正在下载并验证安装包 · $progress%"
            state.apk != null -> "安装包已验证，可以交给系统安装。"
            else -> "下载完成后，由你在系统安装界面确认更新。"
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (progress != null) {
                LedgerMiuixLinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            LedgerMiuixDialogActionRow(
                onConfirm = { if (state.apk != null) install() else manager.download() },
                confirmText = when {
                    progress != null -> "下载中"
                    state.apk != null -> "安装更新"
                    state.downloadError != null -> "重新下载"
                    else -> "下载更新"
                },
                onDismiss = manager::dismiss,
                dismissText = if (progress != null) "后台下载" else "稍后",
                confirmEnabled = progress == null,
            )
        }
    }
}

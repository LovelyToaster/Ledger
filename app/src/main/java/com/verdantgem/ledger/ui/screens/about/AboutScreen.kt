package com.verdantgem.ledger.ui.screens.about

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.verdantgem.ledger.BuildConfig
import com.verdantgem.ledger.data.remote.LedgerUpdateState
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import com.verdantgem.ledger.ui.theme.dimens
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun AboutScreen(
    contentBottomPadding: Dp = 0.dp,
    updateState: LedgerUpdateState,
    onCheckUpdate: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    val d = MaterialTheme.dimens
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val scrollState = rememberScrollState()
    val isContentScrolled by remember {
        derivedStateOf { scrollState.value > 0 }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                largeTitleText = "关于",
                scrollBehavior = topAppBarScrollBehavior,
                isContentScrolled = isContentScrolled,
                windowInsets = WindowInsets.statusBars,
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = d.spacingMd)
                .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(padding.calculateTopPadding()))
            Surface(
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(16.dp),
                color = LedgerUiTheme.colorScheme.primaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Info),
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = LedgerUiTheme.colorScheme.primary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(d.spacingMd))
            Text(
                text = "简记账",
                style = MiuixTheme.textStyles.title2,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Version ${BuildConfig.VERSION_NAME}",
                style = MiuixTheme.textStyles.body2,
                color = LedgerUiTheme.colorScheme.outline,
            )

            Spacer(modifier = Modifier.height(d.spacingXl))

            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
            ) {
                ArrowPreference(
                    title = "检查更新",
                    startAction = {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Refresh),
                            contentDescription = null,
                        )
                    },
                    summary = when {
                        updateState.progress != null -> "正在下载 · ${updateState.progress}%"
                        updateState.apk != null -> "安装包已就绪"
                        updateState.checking -> "正在检查"
                        updateState.checkMessage != null -> updateState.checkMessage
                        updateState.release != null -> "可更新至 ${updateState.release.versionName}"
                        else -> null
                    },
                    onClick = onCheckUpdate,
                )
                ArrowPreference(
                    title = "设置",
                    startAction = {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Settings),
                            contentDescription = null,
                        )
                    },
                    onClick = onNavigateToSettings,
                )
            }
            Spacer(modifier = Modifier.height(contentBottomPadding + padding.calculateBottomPadding() + d.spacingMd))
        }
    }
}

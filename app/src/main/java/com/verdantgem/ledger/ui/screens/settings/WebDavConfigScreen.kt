package com.verdantgem.ledger.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixAlertDialog as AlertDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixButton as Button
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCircularProgressIndicator as CircularProgressIndicator
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixHorizontalDivider as HorizontalDivider
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixLinearProgressIndicator as LinearProgressIndicator
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixOutlinedButton as OutlinedButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextButton as TextButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as OutlinedTextField
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.components.miuix.LedgerPasswordOutputTransformation
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import com.verdantgem.ledger.ui.theme.dimens
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Hide
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Show
import top.yukonga.miuix.kmp.icon.symbol.UploadCloud
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun WebDavConfigScreen(
    onBack: () -> Unit,
    settingsViewModel: SettingsViewModel,
) {
    val d = MaterialTheme.dimens
    val vm = settingsViewModel
    var showDialog by remember { mutableStateOf(false) }
    var showIdentityDialog by remember { mutableStateOf(false) }
    var showRebuildDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val isContentScrolled by remember {
        derivedStateOf { scrollState.value > 0 }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                settingsViewModel.loadConfig()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("数据同步设置") },
                titleText = "数据同步设置",
                isContentScrolled = isContentScrolled,
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                            contentDescription = "返回",
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = HyperOs4Tokens.Spacing.pageHorizontal),
        ) {
            Spacer(modifier = Modifier.height(padding.calculateTopPadding() + 16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = HyperOs4Tokens.Shape.card,
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                ArrowPreference(
                    title = "WebDAV参数配置",
                    summary = if (vm.webDavUrl.isNotEmpty()) "已配置" else "未配置",
                    startAction = {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.UploadCloud),
                            contentDescription = null,
                            tint = LedgerUiTheme.colorScheme.primary,
                        )
                    },
                    onClick = { showDialog = true },
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = d.spacingMd, vertical = d.spacingSm),
                    thickness = 0.5.dp,
                )

                ArrowPreference(
                    title = "同步身份",
                    summary = if (vm.syncUsernameSet) {
                        "${vm.syncUsername}${if (vm.encryptionPasswordSet) " · 已加密" else " · 未加密"}"
                    } else {
                        "未设置"
                    },
                    startAction = {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.UploadCloud),
                            contentDescription = null,
                            tint = LedgerUiTheme.colorScheme.primary,
                        )
                    },
                    onClick = { showIdentityDialog = true },
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = d.spacingMd, vertical = d.spacingSm),
                    thickness = 0.5.dp,
                )

                SwitchPreference(
                    checked = vm.autoSyncEnabled,
                    onCheckedChange = { vm.setAutoSync(it) },
                    title = "自动同步",
                    summary = when {
                        vm.webDavUrl.isEmpty() -> "请先配置 WebDAV 参数"
                        !vm.connectionTestSuccess -> "请先测试连接"
                        !vm.syncUsernameSet -> "请先设置同步身份"
                        vm.autoSyncEnabled -> "已开启"
                        else -> "已关闭"
                    },
                    enabled = vm.webDavUrl.isNotEmpty() && vm.connectionTestSuccess && vm.syncUsernameSet,
                )

                SwitchPreference(
                    checked = vm.autoBackupEnabled,
                    onCheckedChange = { vm.setAutoBackup(it) },
                    title = "自动备份（SQLite数据库）",
                    summary = if (vm.autoBackupEnabled) "已开启" else "已关闭",
                    enabled = vm.webDavUrl.isNotEmpty() && vm.connectionTestSuccess && vm.syncUsernameSet,
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = d.spacingMd, vertical = d.spacingSm),
                    thickness = 0.5.dp,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("同步状态", style = MiuixTheme.textStyles.main)
                        vm.lastSyncTime?.let {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "上次同步: $it",
                                style = MiuixTheme.textStyles.body2,
                                color = LedgerUiTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        vm.syncStatusMessage?.let {
                            Text(
                                it,
                                style = MiuixTheme.textStyles.body2,
                                color = when (vm.syncStatus) {
                                    SyncStatus.ERROR -> LedgerUiTheme.colorScheme.error
                                    SyncStatus.SUCCESS -> LedgerUiTheme.colorScheme.primary
                                    else -> LedgerUiTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        vm.backgroundSyncError?.let {
                            Text(
                                "上次后台发送失败 · $it",
                                style = MiuixTheme.textStyles.body2,
                                color = LedgerUiTheme.colorScheme.error,
                            )
                        }
                    }
                    if (vm.syncStatus == SyncStatus.SYNCING) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    } else {
                        Button(
                            onClick = { vm.triggerSync() },
                            enabled = vm.webDavUrl.isNotEmpty() && vm.connectionTestSuccess && vm.syncUsernameSet,
                        ) {
                            Icon(
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.Refresh),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("立即同步")
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    OutlinedButton(
                        onClick = { showRebuildDialog = true },
                        enabled = vm.syncStatus != SyncStatus.SYNCING &&
                            vm.webDavUrl.isNotEmpty() &&
                            vm.connectionTestSuccess &&
                            vm.syncUsernameSet,
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = LedgerUiTheme.colorScheme.error,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("重置同步")
                    }
                }
            }
            Spacer(modifier = Modifier.height(padding.calculateBottomPadding() + 16.dp))
        }

        // 弹层位于当前 Scaffold 内容作用域内，确保 Miuix host 可见，
        // 同时保留 show=false 时的退出动画。
        WebDavConfigDialog(
            show = showDialog,
            initialUrl = vm.webDavUrl,
            initialUser = vm.webDavUser,
            initialPass = vm.webDavPass,
            testResultMessage = vm.testResultMessage,
            isTesting = vm.isTestingConnection,
            onSave = { url, user, pass -> vm.saveConfig(url, user, pass) },
            onTest = { url, user, pass -> vm.testConnection(url, user, pass) },
            onDismiss = {
                showDialog = false
                vm.clearTestResult()
            },
        )

        SyncIdentityDialog(
            show = showIdentityDialog,
            currentUsername = vm.syncUsername,
            currentPassword = vm.encryptionPassword,
            onSave = { username, password -> vm.updateSyncIdentity(username, password) },
            onClear = { vm.clearSyncIdentity() },
            onDismiss = { showIdentityDialog = false },
        )

        AlertDialog(
            show = showRebuildDialog,
            onDismissRequest = { showRebuildDialog = false },
            title = { Text("重置同步") },
            text = {
                Text(
                    "将重新读取远程数据，并把本机数据重新加入发送队列。已有远程批次和待发送记录会保留。",
                )
            },
            confirmText = "确定重置",
            onConfirm = {
                showRebuildDialog = false
                vm.resetSync()
            },
            dismissText = "取消",
            onDismissClick = { showRebuildDialog = false },
        )
    }
}

@Composable
private fun SyncIdentityDialog(
    show: Boolean,
    currentUsername: String,
    currentPassword: String,
    onSave: (username: String, password: String) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    val usernameState = rememberTextFieldState(currentUsername)
    val passwordState = rememberTextFieldState(currentPassword)
    val confirmPasswordState = rememberTextFieldState("")
    var error by remember { mutableStateOf<String?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(show, currentUsername, currentPassword) {
        if (show) {
            usernameState.setTextAndPlaceCursorAtEnd(currentUsername)
            passwordState.setTextAndPlaceCursorAtEnd(currentPassword)
            confirmPasswordState.setTextAndPlaceCursorAtEnd("")
            error = null
        }
    }
    LaunchedEffect(usernameState.text, passwordState.text, confirmPasswordState.text) {
        if (error != null) error = null
    }

    LedgerMiuixDialog(
        show = show,
        title = "同步身份",
        backgroundColor = LedgerUiTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        renderInRootScaffold = false,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                state = usernameState,
                label = { Text("同步用户名") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("如: alice") },
            )
            Text(
                "在多台设备上使用相同的用户名，数据将隔离到同一目录",
                style = MiuixTheme.textStyles.body2,
                color = LedgerUiTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                state = passwordState,
                label = { Text("加密密码（可选）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                outputTransformation = if (passwordVisible) null else LedgerPasswordOutputTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            painter = rememberSymbolPainter(
                                if (passwordVisible) MiuixIcons.Symbol.Hide else MiuixIcons.Symbol.Show,
                            ),
                            contentDescription = if (passwordVisible) "隐藏密码" else "显示密码",
                        )
                    }
                },
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                state = confirmPasswordState,
                label = { Text("确认密码") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                outputTransformation = if (confirmPasswordVisible) null else LedgerPasswordOutputTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                        Icon(
                            painter = rememberSymbolPainter(
                                if (confirmPasswordVisible) MiuixIcons.Symbol.Hide else MiuixIcons.Symbol.Show,
                            ),
                            contentDescription = if (confirmPasswordVisible) "隐藏密码" else "显示密码",
                        )
                    }
                },
            )

            if (error != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    error!!,
                    style = MiuixTheme.textStyles.body2,
                    color = LedgerUiTheme.colorScheme.error,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LedgerMiuixDialogButton(
                    text = "清除",
                    onClick = {
                        onClear()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    enabled = currentUsername.isNotEmpty() || currentPassword.isNotEmpty(),
                    role = GlassDialogButtonRole.Normal,
                )
                LedgerMiuixDialogButton(
                    text = "取消",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    role = GlassDialogButtonRole.Normal,
                )
                LedgerMiuixDialogButton(
                    text = "保存",
                    onClick = {
                        val username = usernameState.text.toString()
                        val password = passwordState.text.toString()
                        val confirmPassword = confirmPasswordState.text.toString()
                        if (username.isBlank()) {
                            error = "请输入同步用户名"
                        } else if (password.isNotEmpty() && password.length < 4) {
                            error = "密码至少4位"
                        } else if (password != confirmPassword) {
                            error = "两次输入的密码不一致"
                        } else {
                            onSave(username.trim(), password)
                            onDismiss()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    role = GlassDialogButtonRole.Primary,
                )
            }
        }
    }
}

@Composable
private fun WebDavConfigDialog(
    show: Boolean,
    initialUrl: String,
    initialUser: String,
    initialPass: String,
    testResultMessage: String?,
    isTesting: Boolean,
    onSave: (url: String, user: String, pass: String) -> Unit,
    onTest: (url: String, user: String, pass: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val urlState = rememberTextFieldState(initialUrl)
    val userState = rememberTextFieldState(initialUser)
    val passState = rememberTextFieldState(initialPass)
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(show, initialUrl, initialUser, initialPass) {
        if (show) {
            urlState.setTextAndPlaceCursorAtEnd(initialUrl)
            userState.setTextAndPlaceCursorAtEnd(initialUser)
            passState.setTextAndPlaceCursorAtEnd(initialPass)
        }
    }

    LedgerMiuixDialog(
        show = show,
        title = "WebDAV参数配置",
        backgroundColor = LedgerUiTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        renderInRootScaffold = false,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                state = urlState,
                label = { Text("服务器地址") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("https://example.com/dav") },
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                state = userState,
                label = { Text("用户名") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                state = passState,
                label = { Text("密码") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                outputTransformation = if (passwordVisible) null else LedgerPasswordOutputTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            painter = rememberSymbolPainter(
                                if (passwordVisible) MiuixIcons.Symbol.Hide else MiuixIcons.Symbol.Show,
                            ),
                            contentDescription = if (passwordVisible) "隐藏密码" else "显示密码",
                        )
                    }
                },
            )

            if (testResultMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = testResultMessage,
                    style = MiuixTheme.textStyles.body1,
                    color = if (testResultMessage.contains("成功")) {
                        LedgerUiTheme.colorScheme.primary
                    } else {
                        LedgerUiTheme.colorScheme.error
                    },
                )
            }

            if (isTesting) {
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LedgerMiuixDialogButton(
                    text = "关闭",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    role = GlassDialogButtonRole.Normal,
                )
                LedgerMiuixDialogButton(
                    text = "保存",
                    onClick = {
                        onSave(
                            urlState.text.toString(),
                            userState.text.toString(),
                            passState.text.toString(),
                        )
                    },
                    modifier = Modifier.weight(1f),
                    role = GlassDialogButtonRole.Normal,
                )
                LedgerMiuixDialogButton(
                    text = "测试",
                    onClick = {
                        onTest(
                            urlState.text.toString(),
                            userState.text.toString(),
                            passState.text.toString(),
                        )
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !isTesting,
                    role = GlassDialogButtonRole.Primary,
                )
            }
        }
    }
}

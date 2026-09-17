package com.verdantgem.ledger.ui.screens.about
import com.verdantgem.ledger.ui.theme.LedgerUiTheme

import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixButton as Button
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixListItem as ListItem
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as OutlinedTextField
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.verdantgem.ledger.BuildConfig
import com.verdantgem.ledger.ui.theme.dimens
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
@Composable
fun AboutScreen(
    contentBottomPadding: androidx.compose.ui.unit.Dp = 0.dp,
    onNavigateToSettings: () -> Unit
) {
    val d = MaterialTheme.dimens
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                largeTitleText = "关于",
                scrollBehavior = topAppBarScrollBehavior,
                windowInsets = WindowInsets.statusBars
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = d.spacingMd)
                .padding(bottom = contentBottomPadding)
                .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            Surface(
                modifier = Modifier.size(80.dp),
                shape = MaterialTheme.shapes.large,
                color = LedgerUiTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Info, 
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = LedgerUiTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(d.spacingMd))
            Text(text = "简记账", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(text = "Version ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodyMedium, color = LedgerUiTheme.colorScheme.outline)
            
            Spacer(modifier = Modifier.height(d.spacingXl))

            // 设置入口
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
            ) {
                ListItem(
                    headlineContent = { Text("设置", fontWeight = FontWeight.Bold) },
                    leadingContent = { Icon(Icons.Default.Settings, contentDescription = null) },
                    trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                    onClick = onNavigateToSettings
                )
            }

        }
    }
}

@Composable
fun WebDavSettingsSection() {
    // 简化后的配置项
    var webDavUrl by remember { mutableStateOf("") }
    
    OutlinedTextField(
        value = webDavUrl,
        onValueChange = { webDavUrl = it },
        label = { Text("服务器地址", fontSize = 12.sp) },
        modifier = Modifier.fillMaxWidth(),
        textStyle = MaterialTheme.typography.bodySmall
    )
    
    Spacer(modifier = Modifier.height(12.dp))
    
    Button(
        onClick = { /* 保存逻辑 */ },
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Text("验证并保存同步配置")
    }
}

// 辅助字体大小
// 注意：上面代码中 Text("服务器地址", fontSize = 12.sp) 是笔误，应该是 12.sp 的单位。
// 在实际实现中，我直接用 MaterialTheme.typography。

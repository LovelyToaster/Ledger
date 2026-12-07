package com.verdantgem.ledger.ui.screens.record

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as OutlinedTextField
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 统一标签项数据模型
 * @param id 唯一标识（用于 Compose key）
 * @param label 显示文字
 * @param subtitle 副标签（品牌模式下显示"预置"/"用户"等来源信息）
 */
data class TagItem(
    val id: String,
    val label: String,
    val subtitle: String? = null,
)

/**
 * 统一的标签管理界面
 * 用于提示词管理和关联品牌管理两个场景
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagListScreen(
    title: String,
    subtitle: String,
    placeholder: String,
    items: List<TagItem>,
    onAdd: (String) -> Unit,
    onDelete: (TagItem) -> Unit,
    onBack: () -> Unit,
) {
    val inputState = rememberTextFieldState("")
    val inputText = inputState.text.toString()
    val isDuplicate = title == "关联品牌" && inputText.isNotBlank() &&
        items.any { it.label.equals(inputText.trim(), ignoreCase = true) }

    Scaffold(
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.statusBars,
                title = { Text(title) },
                titleText = title,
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
                .padding(padding)
                .fillMaxSize(),
        ) {
            // 顶部输入区
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        state = inputState,
                        placeholder = { Text(placeholder) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        isError = isDuplicate,
                    )
                    IconButton(
                        onClick = {
                            val text = inputState.text.toString().trim()
                            if (text.isNotEmpty() && !isDuplicate) {
                                onAdd(text)
                                inputState.clearText()
                            }
                        },
                        modifier = Modifier.size(56.dp),
                        enabled = inputText.isNotBlank() && !isDuplicate,
                    ) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                            contentDescription = "添加",
                        )
                    }
                }
                if (isDuplicate) {
                    Text(
                        "该品牌已存在",
                        color = LedgerUiTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp),
                    )
                }
            }

            // 标签列表
            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "暂无数据",
                        style = MiuixTheme.textStyles.main,
                        color = LedgerUiTheme.colorScheme.outline,
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items.forEach { item ->
                            Surface(
                                modifier = Modifier.wrapContentWidth(),
                                color = LedgerUiTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(20.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (item.subtitle != null) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (item.subtitle == "预置") {
                                                        LedgerUiTheme.ledgerColors.newItem
                                                    } else {
                                                        LedgerUiTheme.ledgerColors.income
                                                    },
                                                ),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(item.label, fontWeight = FontWeight.Medium)
                                    IconButton(
                                        onClick = { onDelete(item) },
                                        modifier = Modifier.size(24.dp),
                                    ) {
                                        Icon(
                                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Close1),
                                            contentDescription = "删除 ${item.label}",
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // 底部说明
            Surface(
                color = LedgerUiTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            ) {
                Text(
                    text = subtitle,
                    style = MiuixTheme.textStyles.body2,
                    color = LedgerUiTheme.colorScheme.outline,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
}

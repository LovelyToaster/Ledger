package com.verdantgem.ledger.ui.screens.record

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixButton as Button
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as OutlinedTextField
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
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
    val canSubmit = inputText.isNotBlank() && !isDuplicate

    fun submit() {
        val text = inputState.text.toString().trim()
        if (text.isNotEmpty() && !isDuplicate) {
            onAdd(text)
            inputState.clearText()
        }
    }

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
        containerColor = LedgerUiTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .navigationBarsPadding(),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // 顶部输入区
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                cornerRadius = HyperOs4Tokens.Shape.card,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            state = inputState,
                            placeholder = {
                                Text(
                                    text = placeholder,
                                    style = MiuixTheme.textStyles.body2,
                                )
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            isError = isDuplicate,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            onKeyboardAction = { submit() },
                        )
                        Button(
                            onClick = { submit() },
                            enabled = canSubmit,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        ) {
                            Text("添加", style = MiuixTheme.textStyles.button)
                        }
                    }
                    if (isDuplicate) {
                        Text(
                            text = "该品牌已存在",
                            color = LedgerUiTheme.colorScheme.error,
                            style = MiuixTheme.textStyles.footnote1,
                            modifier = Modifier.padding(start = 6.dp, top = 6.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            SmallTitle(text = "已添加 (${items.size})")

            // 标签列表
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                if (items.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        cornerRadius = HyperOs4Tokens.Shape.card,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp, horizontal = 24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "暂无数据，请在上方输入后添加",
                                style = MiuixTheme.textStyles.body2,
                                color = LedgerUiTheme.colorScheme.outline,
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 12.dp),
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            cornerRadius = HyperOs4Tokens.Shape.card,
                        ) {
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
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
                                            modifier = Modifier.padding(
                                                start = 12.dp,
                                                end = 4.dp,
                                                top = 2.dp,
                                                bottom = 2.dp,
                                            ),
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
                                            Text(
                                                text = item.label,
                                                style = MiuixTheme.textStyles.body2,
                                                fontWeight = FontWeight.Medium,
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            IconButton(
                                                onClick = { onDelete(item) },
                                                backgroundColor = Color.Transparent,
                                                cornerRadius = 18.dp,
                                                minWidth = 36.dp,
                                                minHeight = 36.dp,
                                            ) {
                                                Icon(
                                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Close1),
                                                    contentDescription = "删除 ${item.label}",
                                                    modifier = Modifier.size(16.dp),
                                                    tint = LedgerUiTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 底部说明
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                cornerRadius = HyperOs4Tokens.Shape.card,
            ) {
                Text(
                    text = subtitle,
                    style = MiuixTheme.textStyles.footnote1,
                    color = LedgerUiTheme.colorScheme.outline,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
}

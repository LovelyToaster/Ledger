package com.verdantgem.ledger.ui.screens.record

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.verdantgem.ledger.ui.components.CategoryIcon
import com.verdantgem.ledger.ui.components.IconPickerDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixAlertDialog as AlertDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixButton as Button
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextButton as TextButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as OutlinedTextField
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Bookmark
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun CategoryEditDetailScreen(
    categoryId: Long,
    viewModel: CategoryViewModel,
    onBack: () -> Unit,
    onNavigateToPrompts: (Long) -> Unit = {},
    onNavigateToBrands: (Long) -> Unit = {},
) {
    val allCategories by viewModel.allCategories.collectAsState()
    val allBrandMappings by viewModel.allBrandMappings.collectAsState()
    val category = allCategories.find { it.id == categoryId }
    val categoryBrands = allBrandMappings.filter { it.categoryId == categoryId }

    if (category == null) {
        onBack()
        return
    }

    val nameState = rememberTextFieldState(category.name)
    LaunchedEffect(category.id, category.name) {
        nameState.setTextAndPlaceCursorAtEnd(category.name)
    }
    var icon by remember(category) { mutableStateOf(category.icon) }
    var showIconPicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val promptCount = remember(category) {
        category.prompts.split(",").map { it.trim() }.count { it.isNotEmpty() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.statusBars,
                title = { Text("编辑分类") },
                titleText = "编辑分类",
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                            contentDescription = "返回",
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Delete),
                            contentDescription = "删除",
                            tint = LedgerUiTheme.colorScheme.error,
                        )
                    }
                },
            )
        },
        bottomBar = {
            Surface(
                shadowElevation = HyperOs4Tokens.Elevation.floatingBar,
                color = LedgerUiTheme.colorScheme.surface,
            ) {
                Button(
                    onClick = {
                        viewModel.updateCategory(
                            category.copy(name = nameState.text.toString().trim(), icon = icon),
                        )
                        onBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(HyperOs4Tokens.Shape.surface),
                    enabled = nameState.text.isNotBlank(),
                ) {
                    Text("保存", style = MiuixTheme.textStyles.title4)
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // 分类名称
            Text(
                text = "分类名称",
                style = MiuixTheme.textStyles.body2,
                color = LedgerUiTheme.colorScheme.outline,
            )
            OutlinedTextField(
                state = nameState,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 图标选择
            Text(
                text = "图标",
                style = MiuixTheme.textStyles.body2,
                color = LedgerUiTheme.colorScheme.outline,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                onClick = { showIconPicker = true },
                shape = RoundedCornerShape(HyperOs4Tokens.Shape.surface),
                color = LedgerUiTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryIcon(
                        icon = icon,
                        name = nameState.text.toString().ifBlank { category.name },
                        size = 40.dp,
                        tint = LedgerUiTheme.colorScheme.primary,
                        containerColor = LedgerUiTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "选择图标",
                        style = MiuixTheme.textStyles.main,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronForward),
                        contentDescription = null,
                        tint = LedgerUiTheme.colorScheme.outline,
                    )
                }
            }

            IconPickerDialog(
                show = showIconPicker,
                currentIcon = icon,
                categoryName = nameState.text.toString().ifBlank { category.name },
                onIconSelected = { icon = it; showIconPicker = false },
                onDismiss = { showIconPicker = false },
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 提示词管理入口
            Surface(
                onClick = { onNavigateToPrompts(category.id) },
                shape = RoundedCornerShape(HyperOs4Tokens.Shape.surface),
                color = LedgerUiTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = LedgerUiTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "提示词管理",
                            style = MiuixTheme.textStyles.main,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = if (promptCount > 0) "已设置 $promptCount 个提示词" else "暂未设置",
                            style = MiuixTheme.textStyles.body2,
                            color = LedgerUiTheme.colorScheme.outline,
                        )
                    }
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronForward),
                        contentDescription = null,
                        tint = LedgerUiTheme.colorScheme.outline,
                    )
                }
            }

            // 关联品牌入口
            Surface(
                onClick = { onNavigateToBrands(category.id) },
                shape = RoundedCornerShape(HyperOs4Tokens.Shape.surface),
                color = LedgerUiTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Bookmark),
                        contentDescription = null,
                        tint = LedgerUiTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "关联品牌",
                            style = MiuixTheme.textStyles.main,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = if (categoryBrands.isNotEmpty()) "已关联 ${categoryBrands.size} 个品牌" else "暂未关联",
                            style = MiuixTheme.textStyles.body2,
                            color = LedgerUiTheme.colorScheme.outline,
                        )
                    }
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronForward),
                        contentDescription = null,
                        tint = LedgerUiTheme.colorScheme.outline,
                    )
                }
            }
        }
    }

    AlertDialog(
        show = showDeleteConfirm,
        onDismissRequest = { showDeleteConfirm = false },
        title = { Text("删除分类") },
        text = { Text("确定要删除「${category.name}」吗？") },
        confirmButton = {
            TextButton(onClick = {
                showDeleteConfirm = false
                viewModel.deleteCategory(category)
                onBack()
            }) {
                Text("删除", color = LedgerUiTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = { showDeleteConfirm = false }) {
                Text("取消")
            }
        },
    )
}

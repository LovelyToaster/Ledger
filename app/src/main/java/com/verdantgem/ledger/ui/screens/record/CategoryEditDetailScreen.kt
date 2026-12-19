package com.verdantgem.ledger.ui.screens.record

import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.verdantgem.ledger.ui.components.CategoryIcon
import com.verdantgem.ledger.ui.components.IconPickerDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixAlertDialog as AlertDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixButton as Button
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixHorizontalDivider as HorizontalDivider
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
import top.yukonga.miuix.kmp.icon.symbol.Bookmark
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.preference.ArrowPreference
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
    val scrollState = rememberScrollState()
    val isContentScrolled by remember {
        derivedStateOf { scrollState.value > 0 }
    }

    val promptCount = remember(category) {
        category.prompts.split(",").map { it.trim() }.count { it.isNotEmpty() }
    }
    val previewName = nameState.text.toString().ifBlank { category.name }
    val hierarchyDesc = if (category.parentName == null) {
        "${if (category.isIncome) "收入" else "支出"} · 一级分类"
    } else {
        "${if (category.isIncome) "收入" else "支出"} · 归属「${category.parentName}」"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.statusBars,
                title = { Text("编辑分类") },
                titleText = "编辑分类",
                isContentScrolled = isContentScrolled,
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
                shape = RoundedCornerShape(0.dp),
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
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(HyperOs4Tokens.Shape.surface),
                    enabled = nameState.text.isNotBlank(),
                ) {
                    Text("保存", style = MiuixTheme.textStyles.button)
                }
            }
        },
        containerColor = LedgerUiTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
                .verticalScroll(scrollState)
                .padding(bottom = 24.dp),
        ) {
            Spacer(modifier = Modifier.height(padding.calculateTopPadding() + 8.dp))
            // 实时预览卡
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                cornerRadius = HyperOs4Tokens.Shape.card,
                onClick = { showIconPicker = true },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CategoryIcon(
                        icon = icon,
                        name = previewName,
                        size = 56.dp,
                        tint = LedgerUiTheme.colorScheme.primary,
                        containerColor = LedgerUiTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = previewName,
                        style = MiuixTheme.textStyles.title4,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = hierarchyDesc,
                        style = MiuixTheme.textStyles.footnote1,
                        color = LedgerUiTheme.colorScheme.outline,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            SmallTitle(text = "基本信息")
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                cornerRadius = HyperOs4Tokens.Shape.card,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        OutlinedTextField(
                            state = nameState,
                            label = {
                                Text(
                                    text = "分类名称",
                                    style = MiuixTheme.textStyles.footnote1,
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.5.dp,
                    )
                    ArrowPreference(
                        title = "分类图标",
                        summary = if (icon == "default_icon") "默认文字图标" else "已选择自定义图标",
                        startAction = {
                            CategoryIcon(
                                icon = icon,
                                name = previewName,
                                size = 28.dp,
                                tint = LedgerUiTheme.colorScheme.primary,
                                containerColor = LedgerUiTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            )
                        },
                        onClick = { showIconPicker = true },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            SmallTitle(text = "智能识别")
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                cornerRadius = HyperOs4Tokens.Shape.card,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ArrowPreference(
                        title = "提示词管理",
                        summary = if (promptCount > 0) "已设置 $promptCount 个提示词" else "暂未设置",
                        startAction = {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = LedgerUiTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        },
                        onClick = { onNavigateToPrompts(category.id) },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.5.dp,
                    )
                    ArrowPreference(
                        title = "关联品牌",
                        summary = if (categoryBrands.isNotEmpty()) "已关联 ${categoryBrands.size} 个品牌" else "暂未关联",
                        startAction = {
                            Icon(
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.Bookmark),
                                contentDescription = null,
                                tint = LedgerUiTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        },
                        onClick = { onNavigateToBrands(category.id) },
                    )
                }
            }

            IconPickerDialog(
                show = showIconPicker,
                currentIcon = icon,
                categoryName = previewName,
                onIconSelected = { icon = it; showIconPicker = false },
                onDismiss = { showIconPicker = false },
            )
        }
    }

    AlertDialog(
        show = showDeleteConfirm,
        onDismissRequest = { showDeleteConfirm = false },
        title = { Text("删除分类") },
        text = { Text("确定要删除「${category.name}」吗？") },
        confirmText = "删除",
        onConfirm = {
            showDeleteConfirm = false
            viewModel.deleteCategory(category)
            onBack()
        },
        dismissText = "取消",
        onDismissClick = { showDeleteConfirm = false },
        confirmDestructive = true,
    )
}

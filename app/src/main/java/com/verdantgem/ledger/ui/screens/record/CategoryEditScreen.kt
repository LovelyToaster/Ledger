package com.verdantgem.ledger.ui.screens.record

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.ui.components.CategoryIcon
import com.verdantgem.ledger.ui.components.IconPickerDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixAlertDialog as AlertDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTabRowWithContour
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextButton as TextButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as TextField
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.ArrowDown
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

@Composable
fun CategoryEditScreen(
    onBack: () -> Unit,
    categories: List<Category>,
    viewModel: CategoryViewModel,
    onAdd: (String, String?, Boolean, String) -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onDelete: (Category) -> Unit,
    onReset: () -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val newNameState = rememberTextFieldState("")
    var newIcon by remember { mutableStateOf("default_icon") }
    var showIconPicker by remember { mutableStateOf(false) }
    var currentTabIsIncome by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    // 当前版本只校准手机布局；暂不引入窗口宽度分支。
    val gridColumns = 4

    val filteredCategories = remember(categories, currentTabIsIncome) {
        categories.filter { it.isIncome == currentTabIsIncome }
    }

    val parentCategories = remember(filteredCategories) {
        filteredCategories.filter { it.parentName == null }
    }

    // 展开状态托管在 ViewModel 中，Navigation 跳转回来不丢失
    val expandedParentIds by viewModel.expandedParentIds.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                centerComposableTitle = true,
                title = {
                    LedgerMiuixTabRowWithContour(
                        tabs = listOf("支出", "收入"),
                        selectedTabIndex = if (currentTabIsIncome) 1 else 0,
                        onTabSelected = { currentTabIsIncome = it == 1 },
                        modifier = Modifier.width(136.dp),
                        height = 32.dp,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                            contentDescription = "返回",
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showResetConfirm = true }) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Refresh),
                            contentDescription = "重置",
                            tint = LedgerUiTheme.colorScheme.error,
                        )
                    }
                },
            )
        },
        containerColor = LedgerUiTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    onClick = {
                        newNameState.clearText()
                        showAddDialog = true
                    },
                    color = LedgerUiTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                            contentDescription = null,
                            tint = LedgerUiTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("添加分类", color = LedgerUiTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(parentCategories, key = { "parent_${it.id}" }) { parent ->
                val subs = filteredCategories.filter { it.parentName == parent.name }
                CategoryGroup(
                    parent = parent,
                    subs = subs,
                    gridColumns = gridColumns,
                    expanded = parent.id in expandedParentIds,
                    onToggle = { viewModel.toggleExpand(parent.id) },
                    onAddSub = { subName -> onAdd(subName, parent.name, currentTabIsIncome, "default_icon") },
                    onNavigateToDetail = onNavigateToDetail,
                    onDelete = onDelete,
                )
            }
        }
        AlertDialog(
            show = showAddDialog,
            onDismissRequest = {
                newIcon = "default_icon"
                showAddDialog = false
            },
            title = { Text("添加分类") },
            text = {
                Column {
                    TextField(
                        state = newNameState,
                        label = { Text("分类名称") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        onClick = { showIconPicker = true },
                        shape = RoundedCornerShape(HyperOs4Tokens.Shape.surface),
                        color = Color.Transparent,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(4.dp),
                        ) {
                            CategoryIcon(
                                icon = newIcon,
                                name = newNameState.text.toString().ifBlank { "新分类" },
                                size = 32.dp,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("选择图标", color = LedgerUiTheme.colorScheme.primary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val newName = newNameState.text.toString()
                    if (newName.isNotBlank()) {
                        onAdd(newName, null, currentTabIsIncome, newIcon)
                        newNameState.clearText()
                        newIcon = "default_icon"
                        showAddDialog = false
                    }
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = {
                    newIcon = "default_icon"
                    showAddDialog = false
                }) { Text("取消") }
            },
        )

        IconPickerDialog(
            show = showIconPicker,
            currentIcon = newIcon,
            categoryName = newNameState.text.toString().ifBlank { "新分类" },
            onIconSelected = { newIcon = it; showIconPicker = false },
            onDismiss = { showIconPicker = false },
        )

        AlertDialog(
            show = showResetConfirm,
            onDismissRequest = { showResetConfirm = false },
            title = { Text("重置分类") },
            text = { Text("将重置所有分类到默认设置，确定要重置吗？") },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onReset()
                }) {
                    Text("重置", color = LedgerUiTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("取消") }
            },
        )
    }
}

@Composable
fun CategoryGroup(
    parent: Category,
    subs: List<Category>,
    gridColumns: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    onAddSub: (String) -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onDelete: (Category) -> Unit = {},
) {
    var showAddSubDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val subNameState = rememberTextFieldState("")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Surface(
            onClick = onToggle,
            shape = RoundedCornerShape(16.dp),
            color = LedgerUiTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onToggle) {
                    Icon(
                        painter = rememberSymbolPainter(
                            if (expanded) MiuixIcons.Symbol.ArrowDown else MiuixIcons.Symbol.ChevronForward,
                        ),
                        contentDescription = null,
                    )
                }
                CategoryIcon(
                    icon = parent.icon,
                    name = parent.name,
                    size = 24.dp,
                    tint = LedgerUiTheme.colorScheme.primary,
                    containerColor = Color.Transparent,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = parent.name,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { onNavigateToDetail(parent.id) }) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Edit),
                        contentDescription = "编辑",
                        tint = LedgerUiTheme.colorScheme.primary.copy(alpha = 0.6f),
                    )
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Delete),
                        contentDescription = "删除",
                        tint = LedgerUiTheme.colorScheme.error.copy(alpha = 0.7f),
                    )
                }
            }
        }

        if (expanded) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val items = subs + null
                val chunked = items.chunked(gridColumns)
                chunked.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { sub ->
                            if (sub != null) {
                                Box(modifier = Modifier.weight(1f)) {
                                    CategoryItem(
                                        label = sub.name,
                                        icon = sub.icon,
                                        isSelected = false,
                                        onClick = { onNavigateToDetail(sub.id) },
                                    )
                                }
                            } else {
                                Box(modifier = Modifier.weight(1f)) {
                                    AddCategoryItem(onClick = { showAddSubDialog = true })
                                }
                            }
                        }
                        repeat(gridColumns - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    AlertDialog(
        show = showAddSubDialog,
        onDismissRequest = { showAddSubDialog = false },
        title = { Text("添加子分类到 ${parent.name}") },
        text = {
            TextField(
                state = subNameState,
                placeholder = { Text("如：公交、电费...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val subName = subNameState.text.toString()
                if (subName.isNotBlank()) {
                    onAddSub(subName)
                    subNameState.clearText()
                    showAddSubDialog = false
                }
            }) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = { showAddSubDialog = false }) { Text("取消") }
        },
    )

    AlertDialog(
        show = showDeleteConfirm,
        onDismissRequest = { showDeleteConfirm = false },
        title = { Text("删除分类") },
        text = { Text("确定要删除「${parent.name}」及其所有子分类吗？") },
        confirmButton = {
            TextButton(onClick = {
                showDeleteConfirm = false
                onDelete(parent)
            }) {
                Text("删除", color = LedgerUiTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = { showDeleteConfirm = false }) { Text("取消") }
        },
    )
}

@Composable
fun AddCategoryItem(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(LedgerUiTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                    contentDescription = "添加",
                    tint = LedgerUiTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("添加", fontSize = 11.sp, color = LedgerUiTheme.colorScheme.primary)
        }
    }
}

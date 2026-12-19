package com.verdantgem.ledger.ui.screens.record

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.ui.components.CategoryGridTile
import com.verdantgem.ledger.ui.components.CategoryIcon
import com.verdantgem.ledger.ui.components.IconPickerDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixAlertDialog as AlertDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixButton as Button
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixGlassCard
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixHorizontalDivider as HorizontalDivider
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTabRowWithContour
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as TextField
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.ExpandMore1
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
    val gridColumns = 4

    val filteredCategories = remember(categories, currentTabIsIncome) {
        categories.filter { it.isIncome == currentTabIsIncome }
    }

    val parentCategories = remember(filteredCategories) {
        filteredCategories.filter { it.parentName == null }
    }

    // 展开状态托管在 ViewModel 中，Navigation 跳转回来不丢失
    val expandedParentIds by viewModel.expandedParentIds.collectAsState()
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var showMoreMenu by remember { mutableStateOf(false) }
    val moreAnchor = rememberGlassPopupAnchor()
    val listState = rememberLazyListState()
    val isListScrolled by remember {
        derivedStateOf { listState.canScrollBackward }
    }
    val menuBackdrop = if (isRuntimeShaderSupported()) {
        rememberLayerBackdrop(backgroundColor = LedgerUiTheme.colorScheme.background)
    } else {
        null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (menuBackdrop != null) Modifier.layerBackdrop(menuBackdrop) else Modifier),
        ) {
            Scaffold(
        topBar = {
            TopAppBar(
                centerComposableTitle = true,
                isContentScrolled = isListScrolled,
                title = {
                    LedgerMiuixTabRowWithContour(
                        tabs = listOf("支出", "收入"),
                        selectedTabIndex = if (currentTabIsIncome) 1 else 0,
                        onTabSelected = { currentTabIsIncome = it == 1 },
                        modifier = Modifier.width(136.dp),
                        height = 34.dp,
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
                    IconButton(
                        onClick = {
                            newNameState.clearText()
                            newIcon = "default_icon"
                            showAddDialog = true
                        },
                    ) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                            contentDescription = "添加分类",
                        )
                    }
                    IconButton(
                        onClick = { showMoreMenu = true },
                        modifier = Modifier.glassPopupAnchor(
                            anchor = moreAnchor,
                            cornerRadius = 20.dp,
                            floating = false,
                        ),
                    ) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.More),
                            contentDescription = "更多操作",
                            modifier = Modifier.glassPopupAnchorContent(moreAnchor),
                        )
                    }
                },
            )
        },
        containerColor = LedgerUiTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 8.dp,
                bottom = maxOf(navBottomPadding, padding.calculateBottomPadding()) + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (parentCategories.isEmpty()) {
                item(key = "empty_categories") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        cornerRadius = HyperOs4Tokens.Shape.card,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = if (currentTabIsIncome) "暂无收入分类" else "暂无支出分类",
                                style = MiuixTheme.textStyles.title4,
                                fontWeight = FontWeight.Medium,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "点击下方或右上角添加一级分类",
                                style = MiuixTheme.textStyles.body2,
                                color = LedgerUiTheme.colorScheme.outline,
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    newNameState.clearText()
                                    newIcon = "default_icon"
                                    showAddDialog = true
                                },
                            ) {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                                    contentDescription = null,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("添加分类", style = MiuixTheme.textStyles.button)
                            }
                        }
                    }
                }
            } else {
                items(parentCategories, key = { "parent_${it.id}" }) { parent ->
                    val subs = remember(filteredCategories, parent.name) {
                        filteredCategories.filter { it.parentName == parent.name }
                    }
                    CategoryGroup(
                        parent = parent,
                        subs = subs,
                        gridColumns = gridColumns,
                        expanded = parent.id in expandedParentIds,
                        onToggle = { viewModel.toggleExpand(parent.id) },
                        onAddSub = { subName, subIcon ->
                            onAdd(subName, parent.name, currentTabIsIncome, subIcon)
                        },
                        onNavigateToDetail = onNavigateToDetail,
                        onDelete = onDelete,
                    )
                }
            }
        }

        AlertDialog(
            show = showAddDialog,
            onDismissRequest = {
                newIcon = "default_icon"
                showAddDialog = false
            },
            title = { Text(if (currentTabIsIncome) "添加收入分类" else "添加支出分类") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextField(
                        state = newNameState,
                        label = { Text("分类名称", style = MiuixTheme.textStyles.footnote1) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    LedgerMiuixGlassCard(
                        onClick = { showIconPicker = true },
                        cornerRadius = HyperOs4Tokens.Shape.surface,
                        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CategoryIcon(
                                icon = newIcon,
                                name = newNameState.text.toString().ifBlank { "新分类" },
                                size = 32.dp,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "选择图标",
                                style = MiuixTheme.textStyles.body1,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronForward),
                                contentDescription = null,
                                tint = LedgerUiTheme.colorScheme.outline,
                            )
                        }
                    }
                }
            },
            confirmText = "确定",
            onConfirm = {
                val newName = newNameState.text.toString().trim()
                if (newName.isNotEmpty()) {
                    onAdd(newName, null, currentTabIsIncome, newIcon)
                    newNameState.clearText()
                    newIcon = "default_icon"
                    showAddDialog = false
                }
            },
            dismissText = "取消",
            onDismissClick = {
                newIcon = "default_icon"
                showAddDialog = false
            },
            confirmEnabled = newNameState.text.isNotBlank(),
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
            text = { Text("将重置所有分类到默认设置，自定义分类将被清除。确定要重置吗？") },
            confirmText = "重置",
            onConfirm = {
                showResetConfirm = false
                onReset()
            },
            dismissText = "取消",
            onDismissClick = { showResetConfirm = false },
            confirmDestructive = true,
        )
    }
        }

        GlassIconDropdownMenu(
            show = showMoreMenu,
            onDismissRequest = { showMoreMenu = false },
            anchor = moreAnchor,
            anchorContent = {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.More),
                    contentDescription = "更多操作",
                )
            },
            entries = listOf(
                DropdownEntry(
                    items = listOf(
                        DropdownItem(
                            text = "重置为默认分类",
                            onClick = { showResetConfirm = true },
                        ),
                    ),
                ),
            ),
            backdrop = menuBackdrop,
            collapseOnSelection = true,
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
    onAddSub: (String, String) -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onDelete: (Category) -> Unit = {},
) {
    var showAddSubDialog by remember { mutableStateOf(false) }
    var showSubIconPicker by remember { mutableStateOf(false) }
    var subIcon by remember { mutableStateOf("default_icon") }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val subNameState = rememberTextFieldState("")
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(200),
        label = "catChevron",
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        cornerRadius = HyperOs4Tokens.Shape.card,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = onToggle,
                shape = RoundedCornerShape(0.dp),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryIcon(
                        icon = parent.icon,
                        name = parent.name,
                        size = 38.dp,
                        tint = LedgerUiTheme.colorScheme.primary,
                        containerColor = LedgerUiTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = parent.name,
                            style = MiuixTheme.textStyles.headline2,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (subs.isEmpty()) "无子分类" else "${subs.size} 个子分类",
                            style = MiuixTheme.textStyles.footnote1,
                            color = LedgerUiTheme.colorScheme.outline,
                        )
                    }
                    IconButton(onClick = { onNavigateToDetail(parent.id) }) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Edit),
                            contentDescription = "编辑 ${parent.name}",
                            tint = LedgerUiTheme.colorScheme.primary,
                        )
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Delete),
                            contentDescription = "删除 ${parent.name}",
                            tint = LedgerUiTheme.colorScheme.error,
                        )
                    }
                    Box(
                        modifier = Modifier.size(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.ExpandMore1),
                            contentDescription = if (expanded) "收起" else "展开",
                            tint = LedgerUiTheme.colorScheme.outline,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer { rotationZ = chevronRotation },
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(240, easing = FastOutSlowInEasing)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180, easing = FastOutSlowInEasing)) + fadeOut(tween(120)),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.5.dp,
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 12.dp),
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
                                            CategoryGridTile(
                                                label = sub.name,
                                                icon = sub.icon,
                                                isSelected = false,
                                                onClick = { onNavigateToDetail(sub.id) },
                                            )
                                        }
                                    } else {
                                        Box(modifier = Modifier.weight(1f)) {
                                            AddCategoryItem(
                                                onClick = {
                                                    subNameState.clearText()
                                                    subIcon = "default_icon"
                                                    showAddSubDialog = true
                                                },
                                            )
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
        }
    }

    AlertDialog(
        show = showAddSubDialog,
        onDismissRequest = { showAddSubDialog = false },
        title = { Text("添加子分类到 ${parent.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TextField(
                    state = subNameState,
                    placeholder = { Text("如：公交、电费…", style = MiuixTheme.textStyles.body2) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                LedgerMiuixGlassCard(
                    onClick = { showSubIconPicker = true },
                    cornerRadius = HyperOs4Tokens.Shape.surface,
                    insideMargin = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CategoryIcon(
                            icon = subIcon,
                            name = subNameState.text.toString().ifBlank { parent.name },
                            size = 32.dp,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "选择图标",
                            style = MiuixTheme.textStyles.body1,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronForward),
                            contentDescription = null,
                            tint = LedgerUiTheme.colorScheme.outline,
                        )
                    }
                }
            }
        },
        confirmText = "确定",
        onConfirm = {
            val subName = subNameState.text.toString().trim()
            if (subName.isNotEmpty()) {
                onAddSub(subName, subIcon)
                subNameState.clearText()
                subIcon = "default_icon"
                showAddSubDialog = false
            }
        },
        dismissText = "取消",
        onDismissClick = { showAddSubDialog = false },
        confirmEnabled = subNameState.text.isNotBlank(),
    )

    IconPickerDialog(
        show = showSubIconPicker,
        currentIcon = subIcon,
        categoryName = subNameState.text.toString().ifBlank { parent.name },
        onIconSelected = { subIcon = it; showSubIconPicker = false },
        onDismiss = { showSubIconPicker = false },
    )

    AlertDialog(
        show = showDeleteConfirm,
        onDismissRequest = { showDeleteConfirm = false },
        title = { Text("删除分类") },
        text = { Text("确定要删除「${parent.name}」及其所有子分类吗？") },
        confirmText = "删除",
        onConfirm = {
            showDeleteConfirm = false
            onDelete(parent)
        },
        dismissText = "取消",
        onDismissClick = { showDeleteConfirm = false },
        confirmDestructive = true,
    )
}

@Composable
fun AddCategoryItem(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, LedgerUiTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(LedgerUiTheme.colorScheme.primaryContainer.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                    contentDescription = "添加子分类",
                    tint = LedgerUiTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "添加",
                style = MiuixTheme.textStyles.footnote2,
                color = LedgerUiTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

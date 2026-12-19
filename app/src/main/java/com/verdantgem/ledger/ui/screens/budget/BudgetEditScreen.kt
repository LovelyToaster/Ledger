package com.verdantgem.ledger.ui.screens.budget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.verdantgem.ledger.data.model.Budget
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.ui.components.CategoryIcon
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixAlertDialog as AlertDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixButton as Button
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as MiuixCard
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixGlassCard
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixLinearProgressIndicator as LinearProgressIndicator
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixListItem as ListItem
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixOutlinedButton as OutlinedButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextButton as TextButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as OutlinedTextField
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import com.verdantgem.ledger.ui.theme.dimens
import com.verdantgem.ledger.ui.theme.tabularNumbers
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.util.Locale

private data class BudgetEditorTarget(
    val category: Category?,
    val budget: Budget?,
)

private fun formatMoney(value: Double): String =
    String.format(Locale.getDefault(), "%.2f", value)

@Composable
fun BudgetEditScreen(
    onBack: () -> Unit,
    viewModel: BudgetEditViewModel = hiltViewModel(),
) {
    val budgets by viewModel.budgets.collectAsState()
    val categories by viewModel.expenseParentCategories.collectAsState()
    val usages by viewModel.budgetUsages.collectAsState()
    val monthlyExpense by viewModel.monthlyExpense.collectAsState()
    val scope = rememberCoroutineScope()
    val d = MaterialTheme.dimens

    val overallBudget = remember(budgets) {
        budgets.firstOrNull { it.categorySyncUuid == Budget.ALL_EXPENSES_CATEGORY_KEY }
    }
    val categoryBudgets = remember(budgets) {
        budgets.filter { it.categorySyncUuid != Budget.ALL_EXPENSES_CATEGORY_KEY }
    }
    val categoryByUuid = remember(categories) { categories.associateBy { it.syncUuid } }
    val configuredCategoryUuids = remember(categoryBudgets) {
        categoryBudgets.map { it.categorySyncUuid }.toSet()
    }
    val availableCategories = remember(categories, configuredCategoryUuids) {
        categories.filter { it.syncUuid !in configuredCategoryUuids }
    }

    var pickerOpen by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf<BudgetEditorTarget?>(null) }
    var deleteTarget by remember { mutableStateOf<Budget?>(null) }
    val listState = rememberLazyListState()
    val isListScrolled by remember {
        derivedStateOf { listState.canScrollBackward }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("预算管理", fontWeight = FontWeight.Bold) },
                titleText = "预算管理",
                isContentScrolled = isListScrolled,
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
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = d.spacingMd,
                    end = d.spacingMd,
                    top = padding.calculateTopPadding() + d.spacingMd,
                    bottom = padding.calculateBottomPadding() + d.spacingMd,
                ),
                verticalArrangement = Arrangement.spacedBy(d.spacingMd),
            ) {
                item(key = "overall_header") {
                    Text(
                        text = "总预算",
                        style = MiuixTheme.textStyles.title4,
                        fontWeight = FontWeight.Bold,
                    )
                }
                item(key = "overall_card") {
                    OverallBudgetCard(
                        budget = overallBudget,
                        spent = monthlyExpense,
                        onEdit = { editorTarget = BudgetEditorTarget(null, overallBudget) },
                    )
                }
                item(key = "category_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "分类预算",
                            style = MiuixTheme.textStyles.title4,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "按一级支出分类",
                            style = MiuixTheme.textStyles.body2,
                            color = LedgerUiTheme.colorScheme.outline,
                        )
                    }
                }
                if (categoryBudgets.isEmpty()) {
                    item(key = "category_empty") {
                        EmptyCategoryBudgetCard(onAdd = { pickerOpen = true })
                    }
                } else {
                    items(categoryBudgets, key = { it.syncUuid }) { budget ->
                        val category = categoryByUuid[budget.categorySyncUuid]
                        CategoryBudgetManagementCard(
                            budget = budget,
                            category = category,
                            spent = usages[budget.categorySyncUuid] ?: 0.0,
                            onEdit = {
                                editorTarget = BudgetEditorTarget(category, budget)
                            },
                            onDelete = { deleteTarget = budget },
                        )
                    }
                    item(key = "category_add") {
                        OutlinedButton(
                            onClick = { pickerOpen = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(d.radiusMd),
                        ) {
                            Icon(
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.width(d.spacingSm))
                            Text("添加分类预算")
                        }
                    }
                }
            }

            // OverlayDialog must remain inside this Scaffold content scope so
            // Miuix can attach it to the page's popup host and route input.
            CategoryBudgetPickerDialog(
                show = pickerOpen,
                categories = availableCategories,
                onDismiss = { pickerOpen = false },
                onSelect = { category ->
                    pickerOpen = false
                    editorTarget = BudgetEditorTarget(category, null)
                },
            )

            BudgetAmountDialog(
                show = editorTarget != null,
                target = editorTarget ?: BudgetEditorTarget(null, null),
                onDismiss = { editorTarget = null },
                onSave = { amount ->
                    scope.launch {
                        val target = editorTarget ?: return@launch
                        if (target.category == null) {
                            viewModel.saveOverallBudget(amount).join()
                        } else {
                            viewModel.saveCategoryBudget(target.category, amount).join()
                        }
                        editorTarget = null
                    }
                },
            )

            AlertDialog(
                show = deleteTarget != null,
                onDismissRequest = { deleteTarget = null },
                title = { Text("删除分类预算？") },
                text = { Text("删除后不会删除账单记录，只会停止统计该分类预算。") },
                confirmText = "删除",
                onConfirm = {
                    scope.launch {
                        deleteTarget?.let { budget -> viewModel.clearBudget(budget).join() }
                        deleteTarget = null
                    }
                },
                dismissText = "取消",
                onDismissClick = { deleteTarget = null },
                confirmDestructive = true,
            )
        }
    }
}

@Composable
private fun OverallBudgetCard(
    budget: Budget?,
    spent: Double,
    onEdit: () -> Unit,
) {
    val d = MaterialTheme.dimens
    val amount = budget?.monthlyAmount ?: 0.0
    val progress = if (amount > 0) (spent / amount).toFloat().coerceIn(0f, 1f) else 0f
    MiuixCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = d.radiusLg,
    ) {
        Column(modifier = Modifier.padding(d.spacingMd)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = LedgerUiTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(d.spacingSm))
                    Text("全部支出", fontWeight = FontWeight.SemiBold)
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Edit),
                        contentDescription = if (budget == null) "设置总预算" else "编辑总预算",
                    )
                }
            }
            if (budget == null) {
                Text("尚未设置总预算", color = LedgerUiTheme.colorScheme.outline)
            } else {
                Text(
                    "¥${formatMoney(budget.monthlyAmount)} / 月",
                    style = MiuixTheme.textStyles.title3.tabularNumbers(),
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(d.spacingSm))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (spent > amount) LedgerUiTheme.colorScheme.error else LedgerUiTheme.colorScheme.primary,
                    trackColor = LedgerUiTheme.colorScheme.surfaceVariant,
                )
                Spacer(modifier = Modifier.height(d.spacingSm))
                Text(
                    text = if (spent <= amount) {
                        "本月已支出 ¥${formatMoney(spent)} · 剩余 ¥${formatMoney(amount - spent)}"
                    } else {
                        "本月已支出 ¥${formatMoney(spent)} · 超支 ¥${formatMoney(spent - amount)}"
                    },
                    style = MiuixTheme.textStyles.body2.tabularNumbers(),
                    color = if (spent > amount) LedgerUiTheme.colorScheme.error else LedgerUiTheme.colorScheme.outline,
                )
            }
        }
    }
}

@Composable
private fun EmptyCategoryBudgetCard(onAdd: () -> Unit) {
    val d = MaterialTheme.dimens
    MiuixCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = d.radiusLg,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(d.spacingLg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Filled.Category, contentDescription = null, tint = LedgerUiTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(d.spacingSm))
            Text("还没有分类预算", color = LedgerUiTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(d.spacingSm))
            Button(onClick = onAdd, shape = RoundedCornerShape(d.radiusMd)) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.width(d.spacingSm))
                Text("添加分类预算")
            }
        }
    }
}

@Composable
private fun CategoryBudgetManagementCard(
    budget: Budget,
    category: Category?,
    spent: Double,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val d = MaterialTheme.dimens
    val amount = budget.monthlyAmount
    val progress = (spent / amount).toFloat().coerceIn(0f, 1f)
    val categoryName = category?.name ?: budget.categoryName
    MiuixCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = d.radiusLg,
    ) {
        Column(modifier = Modifier.padding(d.spacingMd)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryIcon(
                    icon = category?.icon ?: "default_icon",
                    name = categoryName,
                    size = 40.dp,
                )
                Spacer(modifier = Modifier.width(d.spacingSm))
                Column(modifier = Modifier.weight(1f)) {
                    Text(categoryName, style = MiuixTheme.textStyles.body1, fontWeight = FontWeight.SemiBold)
                    Text(
                        "¥${formatMoney(amount)} / 月",
                        style = MiuixTheme.textStyles.body2.tabularNumbers(),
                        color = LedgerUiTheme.colorScheme.outline,
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Edit),
                        contentDescription = "编辑 $categoryName",
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Delete),
                        contentDescription = "删除 $categoryName",
                        tint = LedgerUiTheme.colorScheme.error,
                    )
                }
            }
            Spacer(modifier = Modifier.height(d.spacingSm))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (spent > amount) LedgerUiTheme.colorScheme.error else LedgerUiTheme.colorScheme.primary,
                trackColor = LedgerUiTheme.colorScheme.surfaceVariant,
            )
            Spacer(modifier = Modifier.height(d.spacingXs))
            Text(
                text = if (spent <= amount) {
                    "已用 ${formatMoney(spent)} · 剩余 ${formatMoney(amount - spent)}"
                } else {
                    "已用 ${formatMoney(spent)} · 超支 ${formatMoney(spent - amount)}"
                },
                style = MiuixTheme.textStyles.body2.tabularNumbers(),
                color = if (spent > amount) LedgerUiTheme.colorScheme.error else LedgerUiTheme.colorScheme.outline,
            )
        }
    }
}

@Composable
private fun CategoryBudgetPickerDialog(
    show: Boolean,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSelect: (Category) -> Unit,
) {
    val d = MaterialTheme.dimens

    AlertDialog(
        show = show,
        onDismissRequest = onDismiss,
        title = { Text("选择支出分类") },
        text = {
            if (categories.isEmpty()) {
                Text("所有一级支出分类都已设置预算。", color = LedgerUiTheme.colorScheme.outline)
            } else {
                LedgerMiuixGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    cornerRadius = d.radiusMd,
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = d.spacingXs),
                    ) {
                        categories.forEach { category ->
                            ListItem(
                                headlineContent = { Text(category.name) },
                                leadingContent = {
                                    CategoryIcon(icon = category.icon, name = category.name, size = 36.dp)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                insideMargin = PaddingValues(
                                    horizontal = d.spacingMd,
                                    vertical = d.spacingSm,
                                ),
                                containerColor = Color.Transparent,
                                onClick = { onSelect(category) },
                            )
                        }
                    }
                }
            }
        },
        confirmText = "取消",
        onConfirm = onDismiss,
        dismissText = null,
    )
}

@Composable
private fun BudgetAmountDialog(
    show: Boolean,
    target: BudgetEditorTarget,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit,
) {
    val initialText = target.budget?.monthlyAmount?.let(::formatMoney) ?: ""
    val amountState = rememberTextFieldState(initialText)
    LaunchedEffect(target) {
        amountState.setTextAndPlaceCursorAtEnd(initialText)
    }
    var error by remember(target) { mutableStateOf<String?>(null) }
    LaunchedEffect(amountState.text) {
        if (error != null) error = null
    }
    val title = target.category?.name ?: "总预算"
    val d = MaterialTheme.dimens

    AlertDialog(
        show = show,
        onDismissRequest = onDismiss,
        title = { Text(if (target.budget == null) "设置$title" else "编辑$title") },
        text = {
            OutlinedTextField(
                state = amountState,
                modifier = Modifier.padding(horizontal = d.spacingXs),
                label = { Text("月预算金额") },
                leadingIcon = {
                    Text(
                        "¥",
                        modifier = Modifier.padding(
                            start = d.spacingXs,
                            end = d.spacingXs,
                        ),
                    )
                },
                inputTransformation = InputTransformation {
                    val candidate = asCharSequence().toString()
                    if (candidate.isNotEmpty() && !candidate.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        revertAllChanges()
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                isError = error != null,
                supportingText = error?.let { message -> { Text(message) } },
            )
        },
        confirmText = "保存",
        onConfirm = {
            val amount = amountState.text.toString().toDoubleOrNull()
            if (amount == null || amount <= 0) {
                error = "请输入大于 0 的预算金额"
            } else {
                onSave(amount)
            }
        },
        dismissText = "取消",
        onDismissClick = onDismiss,
    )
}

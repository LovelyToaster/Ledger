package com.verdantgem.ledger.ui.screens.dashboard
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.tabularNumbers

import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextButton as TextButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCheckbox as Checkbox
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCircularProgressIndicator as CircularProgressIndicator
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixLinearProgressIndicator as LinearProgressIndicator
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixButton as Button
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixOutlinedButton as OutlinedButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as TextField
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as OutlinedTextField
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixFloatingSheetHeader
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixGlassCard
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixDialogActionRow
import com.verdantgem.ledger.ui.components.miuix.LocalLedgerGlassControlsEnabled
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InputField as MiuixSearchInputField
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.ExpandMore1
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Send
import top.yukonga.miuix.kmp.icon.symbol.Tune
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.verdantgem.ledger.data.model.BrandMapping
import com.verdantgem.ledger.data.model.Budget
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.data.model.Record
import com.verdantgem.ledger.domain.matcher.BrandMatcher
import com.verdantgem.ledger.domain.parser.SmartParser
import com.verdantgem.ledger.ui.components.CategoryIcon
import com.verdantgem.ledger.ui.components.DateTimePickerDialog
import com.verdantgem.ledger.ui.components.ExpandableCategoryGrid
import com.verdantgem.ledger.ui.components.NoteSuggestionPanel
import com.verdantgem.ledger.ui.components.QuickCategoryPicker
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixDatePickerDialog
import com.verdantgem.ledger.ui.theme.dimens
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onNavigateToAddRecord: () -> Unit,
    onNavigateToRecordDetail: (Long) -> Unit,
    onNavigateToBudget: () -> Unit,
    innerPadding: PaddingValues,
    onQuickRecordSheetChange: (Boolean) -> Unit = {},
    pendingQuickRecordOpen: Boolean = false,
    onQuickRecordOpenConsumed: () -> Unit = {},
) {
    val pagingItems = viewModel.pagedItems.collectAsLazyPagingItems()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSelectionMode by viewModel.isSelectionMode.collectAsState()
    val selectedIds by viewModel.selectedIds.collectAsState()
    val allCategories by viewModel.allCategories.collectAsState()
    val allBrandMappings by viewModel.allBrandMappings.collectAsState()
    val noteSuggestions by viewModel.noteSuggestions.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val dailyAggregates by viewModel.dailyAggregates.collectAsState()
    val monthlyExpense by viewModel.monthlyExpense.collectAsState()
    val monthlyIncome by viewModel.monthlyIncome.collectAsState()
    val monthlySurplus by viewModel.monthlySurplus.collectAsState()
    val overallBudget by viewModel.overallBudget.collectAsState()
    val categoryBudgets by viewModel.categoryBudgets.collectAsState()
    val budgetUsages by viewModel.budgetUsages.collectAsState()
    val d = MaterialTheme.dimens

    var isSearchExpanded by remember { mutableStateOf(false) }
    val inputState = rememberTextFieldState("")
    var isSheetOpen by remember { mutableStateOf(false) }
    var isQuickRecordSaving by remember { mutableStateOf(false) }
    val quickRecordScope = rememberCoroutineScope()
    var quickCategoryName by remember { mutableStateOf("") }
    var quickBillDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val searchStartTime by viewModel.searchStartTime.collectAsState()
    val searchEndTime by viewModel.searchEndTime.collectAsState()
    val selectedSearchCategory by viewModel.selectedSearchCategory.collectAsState()
    var showAdvancedSearch by remember { mutableStateOf(false) }
    var dashboardEntryKey by remember { mutableStateOf(0) }
    val topAppBarScrollBehavior = MiuixScrollBehavior(
        canScroll = { !isSearchExpanded && !isSelectionMode }
    )
    val listState = rememberLazyListState()
    val isListScrolled by remember {
        derivedStateOf { listState.canScrollBackward }
    }

    LaunchedEffect(pendingQuickRecordOpen) {
        if (pendingQuickRecordOpen) {
            isSheetOpen = true
            onQuickRecordOpenConsumed()
        }
    }

    // 快速记账弹窗打开时重置账单时间为当前时间
    LaunchedEffect(isSheetOpen, showAdvancedSearch) {
        if (isSheetOpen) {
            quickBillDate = System.currentTimeMillis()
        }
        onQuickRecordSheetChange(isSheetOpen || showAdvancedSearch)
    }
    DisposableEffect(Unit) {
        onDispose { onQuickRecordSheetChange(false) }
    }
    LaunchedEffect(inputState.text, isSheetOpen) {
        val rawText = inputState.text.toString()
        val parsed = SmartParser.parse(rawText)
        val query = when {
            parsed == null -> rawText.trim()
            parsed.note != "未命名支出" -> parsed.note.trim()
            else -> ""
        }
        viewModel.setNoteSuggestionQuery(if (isSheetOpen) query else "")
    }
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.getOrDefault(android.Manifest.permission.ACCESS_FINE_LOCATION, false)) {
            viewModel.startLocation()
        }
    }

    BackHandler(enabled = isSearchExpanded) {
        isSearchExpanded = false
        viewModel.setSearchQuery("")
        viewModel.clearAdvancedSearch()
    }
    BackHandler(enabled = isSelectionMode) {
        viewModel.exitSelectionMode()
    }
    BackHandler(enabled = showAdvancedSearch) {
        showAdvancedSearch = false
    }
    BackHandler(enabled = isSheetOpen && !showDatePicker) {
        if (!isQuickRecordSaving) isSheetOpen = false
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                dashboardEntryKey++
                viewModel.onResume()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (isSelectionMode) {
                    TopAppBar(
                        title = { Text("已选中 ${selectedIds.size} 项") },
                        titleText = "已选中 ${selectedIds.size} 项",
                        isContentScrolled = isListScrolled,
                        navigationIcon = {
                            IconButton(onClick = { viewModel.exitSelectionMode() }) {
                                Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.Close1), contentDescription = "取消")
                            }
                        },
                        actions = {
                            IconButton(onClick = {
                                viewModel.deleteSelected {
                                    Toast.makeText(context, "删除失败，请重试", Toast.LENGTH_SHORT).show()
                                }
                            }) {
                                Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.Delete), contentDescription = "删除", tint = LedgerUiTheme.colorScheme.error)
                            }
                        }
                    )
                } else if (isSearchExpanded) {
                    TopAppBar(
                        title = {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                IconButton(onClick = {
                                    isSearchExpanded = false
                                    viewModel.setSearchQuery("")
                                    viewModel.clearAdvancedSearch()
                                }) {
                                    Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.Back), contentDescription = "返回")
                                }
                                MiuixSearchInputField(
                                    query = searchQuery,
                                    onQueryChange = { viewModel.setSearchQuery(it) },
                                    onSearch = { viewModel.setSearchQuery(it) },
                                    expanded = isSearchExpanded,
                                    onExpandedChange = { expanded ->
                                        if (!expanded) {
                                            isSearchExpanded = false
                                            viewModel.setSearchQuery("")
                                            viewModel.clearAdvancedSearch()
                                        } else {
                                            isSearchExpanded = true
                                        }
                                    },
                                    label = "搜索备注或类别",
                                    modifier = Modifier.weight(1f),
                                    color = LedgerUiTheme.colorScheme.surfaceVariant,
                                )
                                IconButton(onClick = { showAdvancedSearch = true }) {
                                    Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.Tune), contentDescription = "高级搜索")
                                }
                            }
                        },
                        centerComposableTitle = true,
                        isContentScrolled = isListScrolled,
                    )
                } else {
                    TopAppBar(
                        title = { },
                        largeTitleText = "我的账本",
                        scrollBehavior = topAppBarScrollBehavior,
                        isContentScrolled = isListScrolled,
                        actions = {
                            IconButton(onClick = {
                                viewModel.triggerSync { message ->
                                    Toast.makeText(context, "同步失败 · $message", Toast.LENGTH_SHORT).show()
                                }
                            }) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        size = 20.dp,
                                        strokeWidth = 2.dp,
                                        color = LedgerUiTheme.colorScheme.onSurface
                                    )
                                } else {
                                    Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.Refresh), contentDescription = "同步")
                                }
                            }
                            IconButton(onClick = { isSearchExpanded = true }) {
                                Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.Search), contentDescription = "搜索")
                            }
                        },
                        windowInsets = WindowInsets.statusBars
                    )
                }
            },
            ) { padding ->
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
                    verticalArrangement = Arrangement.spacedBy(d.spacingSm),
                    contentPadding = PaddingValues(
                        start = HyperOs4Tokens.Spacing.pageHorizontal,
                        end = HyperOs4Tokens.Spacing.pageHorizontal,
                        top = padding.calculateTopPadding(),
                        bottom = innerPadding.calculateBottomPadding() + d.spacingMd,
                    ),
                ) {
                    item(key = "budget_pager") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            BudgetCardPager(
                                expense = monthlyExpense,
                                income = monthlyIncome,
                                surplus = monthlySurplus,
                                budget = overallBudget,
                                categoryBudgets = categoryBudgets,
                                allCategories = allCategories,
                                usages = budgetUsages,
                                resetKey = dashboardEntryKey,
                                onClick = onNavigateToBudget,
                            )
                            Spacer(modifier = Modifier.height((d.spacingLg - d.spacingSm).coerceAtLeast(0.dp)))
                        }
                    }
                    items(
                        count = pagingItems.itemCount,
                        key = pagingItems.itemKey { item ->
                            when (item) {
                                is DashboardItem.Header -> "header_${item.label}"
                                is DashboardItem.Record -> "record_${item.record.id}"
                            }
                        }
                    ) { index ->
                        val item = pagingItems[index]
                        if (item != null) {
                            when (item) {
                                is DashboardItem.Header -> {
                                    val agg = dailyAggregates[item.label]
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem()
                                            .padding(vertical = d.spacingSm, horizontal = d.spacingXs),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.label,
                                            style = MiuixTheme.textStyles.body2,
                                            fontWeight = FontWeight.Bold,
                                            color = LedgerUiTheme.colorScheme.outline
                                        )
                                        if (agg != null) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "收入 ${String.format("%.2f", agg.totalIncome)}",
                                                    style = MiuixTheme.textStyles.footnote1.tabularNumbers(),
                                                    color = LedgerUiTheme.ledgerColors.income
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "支出 ${String.format("%.2f", agg.totalExpense)}",
                                                    style = MiuixTheme.textStyles.footnote1.tabularNumbers(),
                                                    color = LedgerUiTheme.ledgerColors.expense
                                                )
                                            }
                                        }
                                    }
                                }
                                is DashboardItem.Record -> {
                                    RecordItem(
                                        record = item.record,
                                        categories = allCategories,
                                        modifier = Modifier.animateItem(),
                                        isSelected = selectedIds.contains(item.record.id),
                                        isSelectionMode = isSelectionMode,
                                        onClick = {
                                            if (isSelectionMode) {
                                                viewModel.toggleSelection(item.record.id)
                                            } else {
                                                onNavigateToRecordDetail(item.record.id)
                                            }
                                        },
                                        onLongClick = {
                                            if (!isSelectionMode) {
                                                viewModel.enterSelectionMode(item.record.id)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (pagingItems.loadState.append is LoadState.Loading) {
                        item {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            )
                        }
                    }

                    if (pagingItems.loadState.refresh is LoadState.Loading && pagingItems.itemCount == 0) {
                        items(3) {
                            RecordItemSkeleton()
                        }
                    }

                    if (pagingItems.loadState.refresh is LoadState.NotLoading && pagingItems.itemCount == 0 &&
                        pagingItems.loadState.append.endOfPaginationReached
                    ) {
                        item {
                            EmptyRecordsPlaceholder()
                        }
                    }
                }

            // 悬浮弹层需要注册到当前 Miuix Scaffold 的弹层宿主，因此放在
            // Scaffold 内容作用域内，同时保持 show=false 时仍在组合树中。
            QuickRecordOverlay(
                show = isSheetOpen,
                inputState = inputState,
                isSending = isQuickRecordSaving,
                onSend = { categoryName, isIncome, billDate ->
                    if (!isQuickRecordSaving) {
                        val submittedText = inputState.text.toString()
                        val parsed = SmartParser.parse(submittedText)
                        if (parsed == null || !parsed.amount.isFinite() || parsed.amount <= 0.0) {
                            Toast.makeText(context, "请输入有效金额，如：早餐 15", Toast.LENGTH_SHORT).show()
                        } else {
                            // 同步锁住按钮和回车入口；写入完成后再关闭，并始终释放锁。
                            isQuickRecordSaving = true
                            val manualCategory = quickCategoryName
                            quickRecordScope.launch {
                                try {
                                    val success = viewModel.quickRecord(submittedText, categoryName, isIncome, billDate)
                                    if (success) {
                                        if (parsed.note != "未命名支出" && parsed.note.length >= 2 && manualCategory.isNotBlank()) {
                                            viewModel.recordBrandUserChoice(parsed.note, manualCategory)
                                        }
                                        inputState.clearText()
                                        isSheetOpen = false
                                    } else {
                                        Toast.makeText(context, "保存失败，请检查是否有可用分类", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    Log.e("DashboardScreen", "快速记账保存失败", e)
                                    Toast.makeText(context, "保存失败，请重试", Toast.LENGTH_SHORT).show()
                                } finally {
                                    isQuickRecordSaving = false
                                }
                            }
                        }
                    }
                },
                onExpand = {
                    if (!isQuickRecordSaving) {
                        isSheetOpen = false
                        onNavigateToAddRecord()
                    }
                },
                onDismiss = { if (!isQuickRecordSaving) isSheetOpen = false },
                focusRequester = focusRequester,
                categories = allCategories,
                brandMappings = allBrandMappings,
                noteSuggestions = noteSuggestions,
                selectedCategory = quickCategoryName,
                onCategoryChange = { quickCategoryName = it },
                billDate = quickBillDate,
                onDateClick = { showDatePicker = true },
            )

            AdvancedSearchDialog(
                show = showAdvancedSearch,
                allCategories = allCategories,
                currentQuery = searchQuery,
                currentStartTime = searchStartTime,
                currentEndTime = searchEndTime,
                currentCategoryName = selectedSearchCategory,
                onApply = { query, start, end, categoryName ->
                    viewModel.applyAdvancedSearch(query, start, end, categoryName)
                    showAdvancedSearch = false
                },
                onClear = {
                    viewModel.setSearchQuery("")
                    viewModel.clearAdvancedSearch()
                    showAdvancedSearch = false
                },
                onDismiss = { showAdvancedSearch = false }
            )

            // DateTimePicker must be a descendant of this Miuix Scaffold so its
            // OverlayDialog can resolve the local overlay host. Keeping it next
            // to QuickRecordOverlay also preserves the quick-record z-order.
            DateTimePickerDialog(
                show = showDatePicker,
                initialDate = quickBillDate,
                onConfirm = { quickBillDate = it; showDatePicker = false },
                onDismiss = { showDatePicker = false },
            )
        }

    if (isSheetOpen) {
        LaunchedEffect(Unit) {
            if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                viewModel.startLocation()
            } else {
                permissionLauncher.launch(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION))
            }
        }
        DisposableEffect(Unit) {
            onDispose { viewModel.stopLocation() }
        }
    }
}

@Composable
private fun AdvancedSearchDialog(
    show: Boolean,
    allCategories: List<Category>,
    currentQuery: String,
    currentStartTime: Long?,
    currentEndTime: Long?,
    currentCategoryName: String?,
    onApply: (query: String, startTime: Long?, endTime: Long?, categoryName: String?) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    val queryState = rememberTextFieldState(currentQuery)
    LaunchedEffect(show, currentQuery) {
        if (show) {
            queryState.setTextAndPlaceCursorAtEnd(currentQuery)
        }
    }
    var startTime by remember { mutableStateOf(currentStartTime) }
    var endTime by remember { mutableStateOf(currentEndTime) }
    var categoryName by remember { mutableStateOf(currentCategoryName) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    val dateFormatter = remember { SimpleDateFormat("MM-dd", Locale.getDefault()) }
    LedgerMiuixDialog(
        show = show,
        title = "高级搜索",
        backgroundColor = LedgerUiTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        renderInRootScaffold = true,
    ) {
            val glassControlsEnabled = LocalLedgerGlassControlsEnabled.current
            Column {
            Spacer(modifier = Modifier.height(4.dp))

            // 类别
            Text("类别", style = MiuixTheme.textStyles.footnote1, color = LedgerUiTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(4.dp))
            val categoryRowContent: @Composable () -> Unit = {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        if (categoryName != null) {
                            val cat = allCategories.firstOrNull { it.name == categoryName }
                            if (cat != null) {
                                CategoryIcon(icon = cat.icon, name = cat.name, size = 24.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                        }
                        Text(
                            text = if (categoryName != null) {
                                val cat = allCategories.firstOrNull { it.name == categoryName }
                                if (cat?.parentName != null) "${cat.parentName}-${cat.name}" else categoryName!!
                            } else "全部",
                            style = MiuixTheme.textStyles.body1
                        )
                    }
                    Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.ExpandMore1), contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
            if (categoryName != null) {
                Surface(
                    onClick = { showCategoryPicker = !showCategoryPicker },
                    shape = RoundedCornerShape(16.dp),
                    color = LedgerUiTheme.colorScheme.primaryContainer.copy(
                        alpha = if (glassControlsEnabled) 0.64f else 1f,
                    ),
                ) {
                    categoryRowContent()
                }
            } else {
                LedgerMiuixGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    onClick = { showCategoryPicker = !showCategoryPicker },
                ) {
                    categoryRowContent()
                }
            }

            if (showCategoryPicker) {
                Spacer(modifier = Modifier.height(8.dp))
                GridCategoryPicker(
                    categories = allCategories,
                    selectedCategoryName = categoryName,
                    onCategoryClick = { name ->
                        categoryName = name
                        showCategoryPicker = false
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 时间范围
            Text("时间范围", style = MiuixTheme.textStyles.footnote1, color = LedgerUiTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (startTime != null) {
                    Surface(
                        onClick = { showStartPicker = true },
                        shape = RoundedCornerShape(20.dp),
                        color = LedgerUiTheme.colorScheme.primaryContainer.copy(
                            alpha = if (glassControlsEnabled) 0.64f else 1f,
                        ),
                    ) {
                        Text(
                            text = dateFormatter.format(Date(startTime!!)),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MiuixTheme.textStyles.footnote2,
                        )
                    }
                } else {
                    LedgerMiuixGlassCard(
                        cornerRadius = 20.dp,
                        insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        onClick = { showStartPicker = true },
                    ) {
                        Text(
                            text = "开始日期",
                            style = MiuixTheme.textStyles.footnote2,
                        )
                    }
                }
                Text("-", color = LedgerUiTheme.colorScheme.outline)
                if (endTime != null) {
                    Surface(
                        onClick = { showEndPicker = true },
                        shape = RoundedCornerShape(20.dp),
                        color = LedgerUiTheme.colorScheme.primaryContainer.copy(
                            alpha = if (glassControlsEnabled) 0.64f else 1f,
                        ),
                    ) {
                        Text(
                            text = dateFormatter.format(Date(endTime!!)),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MiuixTheme.textStyles.footnote2,
                        )
                    }
                } else {
                    LedgerMiuixGlassCard(
                        cornerRadius = 20.dp,
                        insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        onClick = { showEndPicker = true },
                    ) {
                        Text(
                            text = "结束日期",
                            style = MiuixTheme.textStyles.footnote2,
                        )
                    }
                }
                if (startTime != null || endTime != null) {
                    IconButton(onClick = { startTime = null; endTime = null }, modifier = Modifier.size(24.dp)) {
                        Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.Close1), contentDescription = "清除", modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 备注搜索
            Text("备注", style = MiuixTheme.textStyles.footnote1, color = LedgerUiTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                state = queryState,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("搜索备注或类别...") },
                singleLine = true,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 按钮
            LedgerMiuixDialogActionRow(
                onDismiss = onClear,
                dismissText = "清除筛选",
                onConfirm = {
                    onApply(queryState.text.toString(), startTime, endTime, categoryName)
                },
                confirmText = "确定",
            )
        }
    }

    // Miuix date picker dialogs
    LedgerMiuixDatePickerDialog(
        show = showStartPicker,
        initialDate = startTime ?: System.currentTimeMillis(),
        onConfirm = {
            startTime = it
            showStartPicker = false
        },
        onDismiss = { showStartPicker = false },
    )

    LedgerMiuixDatePickerDialog(
        show = showEndPicker,
        initialDate = endTime ?: System.currentTimeMillis(),
        onConfirm = {
            val endOfDay = Calendar.getInstance().apply {
                timeInMillis = it
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            endTime = endOfDay.timeInMillis
            showEndPicker = false
        },
        onDismiss = { showEndPicker = false },
    )
}

@Composable
private fun GridCategoryPicker(
    categories: List<Category>,
    selectedCategoryName: String?,
    onCategoryClick: (String) -> Unit
) {
    var pickerIsIncome by remember { mutableStateOf(false) }

    ExpandableCategoryGrid(
        categories = categories,
        selectedCategoryName = selectedCategoryName ?: "",
        onCategoryClick = onCategoryClick,
        isIncome = pickerIsIncome,
        onIsIncomeChange = { pickerIsIncome = it },
        showIncomeToggle = true,
        gridColumns = 4,
        maxHeight = 250.dp,
    )
}

@Composable
private fun QuickRecordOverlay(
    show: Boolean,
    isSending: Boolean,
    inputState: TextFieldState,
    onSend: (categoryName: String?, isIncome: Boolean, billDate: Long) -> Unit,
    onExpand: () -> Unit,
    onDismiss: () -> Unit,
    focusRequester: FocusRequester,
    categories: List<Category>,
    brandMappings: List<BrandMapping>,
    noteSuggestions: List<String>,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    billDate: Long,
    onDateClick: () -> Unit,
) {
    val d = MaterialTheme.dimens
    val glassControlsEnabled = LocalLedgerGlassControlsEnabled.current
    var showCategoryPicker by remember { mutableStateOf(false) }
    val currentText = inputState.text.toString()
    val parseResult = remember(currentText) { SmartParser.parse(currentText) }
    val parsedNote = parseResult?.note?.takeIf { it != "未命名支出" }
    val parsedAmount = parseResult?.amount

    val matchedCategory = remember(parsedNote, categories, brandMappings) {
        parsedNote?.let { note ->
            BrandMatcher.matchBest(note, categories, brandMappings)
        }
    }
    val selectedMatched = remember(selectedCategory, categories) {
        categories.firstOrNull { it.name == selectedCategory }
    }
    val effectiveCategory = selectedMatched ?: matchedCategory
    val isIncomeCat = effectiveCategory?.isIncome == true
    val displayCatName = effectiveCategory?.name ?: ""

    LedgerMiuixDialog(
        show = show,
        onDismissRequest = onDismiss,
        backgroundColor = LedgerUiTheme.colorScheme.surface,
        enableWindowDim = true,
        outsideMargin = DpSize(
            HyperOs4Tokens.Spacing.modalHorizontal,
            HyperOs4Tokens.Spacing.modalHorizontal,
        ),
        insideMargin = DpSize(0.dp, 0.dp),
        maxWidth = 640.dp,
        largeScreen = false,
        cornerRadius = HyperOs4Tokens.Shape.bottomSheet,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            if (showCategoryPicker) {
                LedgerMiuixFloatingSheetHeader(
                    title = "选择分类",
                    endAction = {
                        TextButton(onClick = { showCategoryPicker = false }) {
                            Text("完成")
                        }
                    },
                )
                QuickCategoryPicker(
                    categories = categories,
                    selectedCategory = selectedCategory,
                    effectiveCategory = effectiveCategory,
                    onCategoryChange = { name ->
                        onCategoryChange(name)
                        showCategoryPicker = false
                    },
                )
            } else {
                NoteSuggestionPanel(
                        suggestions = noteSuggestions,
                        onSuggestionClick = { suggestion ->
                            val completedText = completeQuickInput(inputState.text.toString(), suggestion)
                            inputState.setTextAndPlaceCursorAtEnd(completedText)
                        },
                        modifier = Modifier.padding(bottom = d.spacingSm)
                    )

                QuickInputBar(
                        inputState = inputState,
                        onSend = {
                            if (isSending || inputState.text.isBlank()) return@QuickInputBar
                            val finalCategory = selectedCategory.ifBlank { matchedCategory?.name }
                            onSend(finalCategory, isIncomeCat, billDate)
                        },
                        onExpand = onExpand,
                        focusRequester = focusRequester,
                        isSending = isSending,
                    )

                Spacer(modifier = Modifier.height(d.spacingSm))

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { showCategoryPicker = true },
                            shape = RoundedCornerShape(32.dp),
                            color = if (glassControlsEnabled) {
                                LedgerUiTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f)
                            } else {
                                LedgerUiTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (effectiveCategory != null) {
                                    CategoryIcon(
                                        icon = effectiveCategory.icon,
                                        name = effectiveCategory.name,
                                        size = 28.dp
                                    )
                                } else {
                                    CategoryIcon(icon = "default_icon", name = "类", size = 28.dp)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (effectiveCategory != null) displayCatName else "类别",
                                    style = MiuixTheme.textStyles.body1,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Surface(
                            onClick = onDateClick,
                            shape = RoundedCornerShape(32.dp),
                            color = if (glassControlsEnabled) {
                                LedgerUiTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f)
                            } else {
                                LedgerUiTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = LedgerUiTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (parsedAmount != null) {
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "${if (isIncomeCat) "+ " else "- "}\uFFE5${String.format("%.2f", parsedAmount)}",
                                style = MiuixTheme.textStyles.title4.tabularNumbers(),
                                fontWeight = FontWeight.Bold,
                                color = if (isIncomeCat) LedgerUiTheme.colorScheme.primary else LedgerUiTheme.colorScheme.error
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }

    LaunchedEffect(show) {
        if (show) {
            delay(100)
            focusRequester.requestFocus()
        }
    }
}

private fun completeQuickInput(text: String, suggestion: String): String {
    val amount = Regex("""\d+(?:\.\d+)?""")
        .findAll(text)
        .lastOrNull()
        ?.value
    return if (amount != null) "$suggestion $amount" else suggestion
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BudgetCardPager(
    expense: Double,
    income: Double,
    surplus: Double,
    budget: Budget?,
    categoryBudgets: List<Budget>,
    allCategories: List<Category>,
    usages: Map<String, Double>,
    resetKey: Int,
    onClick: () -> Unit
) {
    val pageCount = if (categoryBudgets.isEmpty()) 1 else 2
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    val pagerScope = rememberCoroutineScope()
    // 两页共用一个紧凑视口，避免第一页因第二页的内容被额外撑高。
    val pagerHeight = 264.dp
    var lastResetKey by rememberSaveable { mutableIntStateOf(resetKey) }

    LaunchedEffect(pageCount) {
        if (pagerState.currentPage >= pageCount) {
            pagerState.scrollToPage(0)
        }
    }
    LaunchedEffect(resetKey) {
        if (resetKey != lastResetKey) {
            lastResetKey = resetKey
            if (pagerState.currentPage != 0) {
                pagerState.scrollToPage(0)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(pagerHeight)
                .clip(RectangleShape),
            contentPadding = PaddingValues(0.dp),
            pageSpacing = 12.dp,
            userScrollEnabled = pageCount > 1,
            key = { it }
        ) { page ->
            if (page == 0) {
                DashboardCard(
                    modifier = Modifier.padding(4.dp),
                    expense = expense,
                    income = income,
                    surplus = surplus,
                    budget = budget,
                    onClick = onClick
                )
            } else {
                CategoryBudgetCard(
                    modifier = Modifier.padding(4.dp),
                    categoryBudgets = categoryBudgets,
                    allCategories = allCategories,
                    usages = usages,
                    onClick = onClick
                )
            }
        }

        if (pageCount > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pageCount) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable {
                                pagerScope.launch { pagerState.animateScrollToPage(index) }
                            }
                            .padding(8.dp)
                            .background(
                                color = if (selected) {
                                    LedgerUiTheme.colorScheme.primary
                                } else {
                                    LedgerUiTheme.colorScheme.onSurface.copy(alpha = 0.22f)
                                },
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryBudgetCard(
    modifier: Modifier = Modifier,
    categoryBudgets: List<Budget>,
    allCategories: List<Category>,
    usages: Map<String, Double>,
    onClick: () -> Unit
) {
    val d = MaterialTheme.dimens
    val categoryByUuid = remember(allCategories) { allCategories.associateBy { it.syncUuid } }
    val visibleBudgets = remember(categoryBudgets) { categoryBudgets.take(3) }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxSize(),
        cornerRadius = 24.dp,
    ) {
        Column(modifier = Modifier.padding(d.spacingMd)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("分类预算", style = MiuixTheme.textStyles.title4, fontWeight = FontWeight.Bold)
                    Text("本月", style = MiuixTheme.textStyles.footnote1, color = LedgerUiTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.height(d.spacingSm))

                visibleBudgets.forEach { budget ->
                    val category = categoryByUuid[budget.categorySyncUuid]
                    val name = category?.name ?: budget.categoryName
                    val spent = usages[budget.categorySyncUuid] ?: 0.0
                    val progress = if (budget.monthlyAmount > 0) {
                        (spent / budget.monthlyAmount).toFloat()
                    } else 0f
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryIcon(
                            icon = category?.icon ?: "default_icon",
                            name = name,
                            size = 30.dp
                        )
                        Spacer(modifier = Modifier.width(d.spacingSm))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(name, style = MiuixTheme.textStyles.body2, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "${String.format(Locale.US, "%.2f", spent)} / ${String.format(Locale.US, "%.2f", budget.monthlyAmount)}",
                                    style = MiuixTheme.textStyles.footnote2.tabularNumbers(),
                                    color = if (spent > budget.monthlyAmount) LedgerUiTheme.colorScheme.error else LedgerUiTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            BudgetProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                if (categoryBudgets.size > visibleBudgets.size) {
                    Spacer(modifier = Modifier.height(d.spacingXs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "还有 ${categoryBudgets.size - visibleBudgets.size} 项预算未展示",
                            style = MiuixTheme.textStyles.footnote1,
                            color = LedgerUiTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 4.dp)) {
                            Text("查看全部 ${categoryBudgets.size} 项")
                        }
                    }
                }
        }
    }
}

@Composable
fun DashboardCard(
    modifier: Modifier = Modifier,
    expense: Double,
    income: Double,
    surplus: Double,
    budget: Budget?,
    onClick: () -> Unit
) {
    val onSurface = LedgerUiTheme.colorScheme.onSurface
    val onSurfaceVariant = LedgerUiTheme.colorScheme.onSurfaceVariant
    val primary = LedgerUiTheme.colorScheme.primary
    val error = LedgerUiTheme.colorScheme.error

    // 金额变化时数字平滑过渡
    val animatedIncome by animateFloatAsState(income.toFloat(), tween(500), label = "cardIncome")
    val animatedExpense by animateFloatAsState(expense.toFloat(), tween(500), label = "cardExpense")
    val animatedSurplus by animateFloatAsState(surplus.toFloat(), tween(500), label = "cardSurplus")

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxSize(),
        cornerRadius = 24.dp,
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.dimens.spacingLg)
        ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("本月收入", color = onSurfaceVariant, style = MiuixTheme.textStyles.footnote1)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = String.format("%.2f", animatedIncome),
                            color = onSurface,
                            style = MiuixTheme.textStyles.title2.tabularNumbers(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("本月结余", color = onSurfaceVariant, style = MiuixTheme.textStyles.footnote1)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = String.format("%.2f", animatedSurplus),
                            color = if (surplus >= 0) primary else error,
                            style = MiuixTheme.textStyles.title2.tabularNumbers(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (budget != null) {
                    val percentage = if (budget.monthlyAmount > 0) (animatedExpense / budget.monthlyAmount.toFloat()) else 0f
                    val now = LocalDate.now()
                    val yearMonth = YearMonth.from(now)
                    val daysInMonth = yearMonth.lengthOfMonth()
                    val dayOfMonth = now.dayOfMonth
                    val dailyExpense = if (dayOfMonth > 0) expense / dayOfMonth else 0.0
                    val remaining = budget.monthlyAmount - expense
                    val remainingDays = daysInMonth - dayOfMonth + 1
                    val dailyRemaining = if (remaining > 0 && remainingDays > 0) remaining / remainingDays else 0.0

                    Spacer(Modifier.height(MaterialTheme.dimens.spacingLg))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("支出", color = onSurfaceVariant, style = MiuixTheme.textStyles.footnote1)
                            Spacer(Modifier.width(MaterialTheme.dimens.spacingSm))
                            Text(
                                text = String.format("%.2f", animatedExpense),
                                color = onSurface,
                                style = MiuixTheme.textStyles.title4.tabularNumbers(),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("预算", color = onSurfaceVariant, style = MiuixTheme.textStyles.footnote1)
                            Spacer(Modifier.width(MaterialTheme.dimens.spacingSm))
                            Text(
                                text = String.format("%.2f", budget.monthlyAmount),
                                color = onSurface,
                                style = MiuixTheme.textStyles.title4.tabularNumbers(),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(MaterialTheme.dimens.spacingSm))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BudgetProgressIndicator(
                            progress = percentage,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(MaterialTheme.dimens.spacingSm))
                        Text(
                            text = "${(percentage * 100).toInt()}%",
                            color = onSurfaceVariant,
                            style = MiuixTheme.textStyles.subtitle.tabularNumbers(),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(MaterialTheme.dimens.spacingMd))

                    Text(
                        text = if (remaining >= 0) "剩余 ${String.format("%.2f", remaining)}" else "超支 ${String.format("%.2f", -remaining)}",
                        color = if (remaining >= 0) onSurfaceVariant else error,
                        style = MiuixTheme.textStyles.body2.tabularNumbers()
                    )

                    Spacer(Modifier.height(MaterialTheme.dimens.spacingXs))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "日均支出 ${String.format("%.2f", dailyExpense)}",
                            color = onSurfaceVariant,
                            style = MiuixTheme.textStyles.body2.tabularNumbers()
                        )
                        Text(
                            text = "日均预算 ${String.format("%.2f", dailyRemaining)}",
                            color = onSurfaceVariant,
                            style = MiuixTheme.textStyles.body2.tabularNumbers()
                        )
                    }
                } else {
                    Spacer(Modifier.height(MaterialTheme.dimens.spacingXl))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+ 设置月度预算",
                            color = primary,
                            style = MiuixTheme.textStyles.body2,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
        }
    }
}

@Composable
private fun BudgetProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val progressFraction = progress.coerceIn(0f, 1f)
    val progressColor = if (progress > 1f) {
        LedgerUiTheme.ledgerColors.expense
    } else {
        LedgerUiTheme.colorScheme.primary
    }
    val shape = RoundedCornerShape(4.dp)

    Box(
        modifier = modifier
            .height(8.dp)
            .clip(shape)
            .background(LedgerUiTheme.colorScheme.onSurface.copy(alpha = 0.12f))
    ) {
        if (progressFraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progressFraction)
                    .clip(shape)
                    .background(progressColor)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RecordItem(
    record: Record,
    categories: List<Category>,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    // 避免每次重组都遍历查找类别
    val cat = remember(categories, record.categoryName) {
        categories.find { it.name == record.categoryName }
    }
    val isIncome = cat?.isIncome == true
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) LedgerUiTheme.colorScheme.primaryContainer
                else LedgerUiTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        border = if (isSelected) BorderStroke(2.dp, LedgerUiTheme.colorScheme.primary) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                if (isSelectionMode) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onClick() },
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
                val displayName = if (cat?.parentName != null) "${cat.parentName}-${cat.name}" else record.categoryName
                CategoryIcon(
                    icon = cat?.icon ?: "default_icon",
                    name = cat?.name ?: record.categoryName,
                    size = 36.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = record.note,
                        style = MiuixTheme.textStyles.body1,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = displayName,
                        style = MiuixTheme.textStyles.footnote2,
                        color = LedgerUiTheme.colorScheme.outline
                    )
                }
            }
            Text(
                text = "${if (isIncome) "+ " else "- "}\uFFE5${String.format("%.2f", record.amount)}",
                style = MiuixTheme.textStyles.body1.tabularNumbers(),
                fontWeight = FontWeight.Bold,
                color = if (isIncome) LedgerUiTheme.ledgerColors.income else LedgerUiTheme.ledgerColors.expense
            )
        }
    }
}

/** 首屏加载骨架占位，替代转圈 */
@Composable
private fun RecordItemSkeleton() {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "skeletonAlpha"
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(pulseAlpha),
        shape = RoundedCornerShape(16.dp),
        color = LedgerUiTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(LedgerUiTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Box(
                    modifier = Modifier
                        .size(width = 120.dp, height = 14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(LedgerUiTheme.colorScheme.surfaceVariant)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .size(width = 72.dp, height = 10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(LedgerUiTheme.colorScheme.surfaceVariant)
                )
            }
        }
    }
}

/** 无记录时的空状态引导 */
@Composable
private fun EmptyRecordsPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.AutoMirrored.Filled.ReceiptLong,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = LedgerUiTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "还没有账单",
            style = MiuixTheme.textStyles.title4,
            color = LedgerUiTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "点击右下角 + 记第一笔账",
            style = MiuixTheme.textStyles.body1,
            color = LedgerUiTheme.colorScheme.outline
        )
    }
}

@Composable
fun QuickInputBar(
    inputState: TextFieldState,
    onSend: () -> Unit,
    onExpand: () -> Unit,
    focusRequester: FocusRequester,
    isSending: Boolean = false,
) {
    var isInputFocused by remember { mutableStateOf(false) }
    val inputShape = RoundedCornerShape(28.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = inputShape,
        color = LedgerUiTheme.colorScheme.surfaceVariant,
        contentColor = MiuixTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = 2.dp,
            color = if (isInputFocused) {
                MiuixTheme.colorScheme.primary
            } else {
                Color.Transparent
            },
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onExpand,
                enabled = !isSending,
                backgroundColor = Color.Transparent,
                cornerRadius = 28.dp,
                minWidth = 40.dp,
                minHeight = 40.dp,
            ) {
                Icon(
                    imageVector = Icons.Default.OpenInFull,
                    contentDescription = "展开",
                    tint = LedgerUiTheme.colorScheme.primary
                )
            }
            BasicTextField(
                state = inputState,
                enabled = !isSending,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .onFocusChanged { isInputFocused = it.isFocused }
                    .focusRequester(focusRequester),
                textStyle = MiuixTheme.textStyles.body1.copy(
                    color = MiuixTheme.colorScheme.onSurface,
                ),
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                onKeyboardAction = { onSend() },
                cursorBrush = SolidColor(MiuixTheme.colorScheme.primary),
                decorator = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (inputState.text.isEmpty()) {
                            Text(
                                "记一笔，如：早餐 15",
                                style = MiuixTheme.textStyles.body1,
                                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            IconButton(
                onClick = onSend,
                enabled = inputState.text.isNotBlank() && !isSending
            ) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Send),
                    contentDescription = "发送",
                    tint = if (inputState.text.isNotBlank()) {
                        LedgerUiTheme.colorScheme.primary
                    } else {
                        LedgerUiTheme.colorScheme.outline
                    }
                )
            }
        }
    }
}

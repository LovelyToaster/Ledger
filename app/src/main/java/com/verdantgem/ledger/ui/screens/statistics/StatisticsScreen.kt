package com.verdantgem.ledger.ui.screens.statistics
import com.verdantgem.ledger.ui.theme.LedgerUiTheme

import androidx.activity.compose.BackHandler
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextButton as TextButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixLinearProgressIndicator as LinearProgressIndicator
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCompactTabRow as CompactTabRow
import com.verdantgem.ledger.ui.components.miuix.LocalLedgerGlassBackdrop
import com.verdantgem.ledger.ui.components.miuix.LocalLedgerGlassControlsEnabled
import com.verdantgem.ledger.ui.components.miuix.ledgerGlassOverlayModifier
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.nativeCanvas
import android.graphics.Paint
import androidx.compose.ui.graphics.toArgb
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.unit.DpSize
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.ui.components.CategoryIcon
import com.verdantgem.ledger.ui.components.SegmentedToggle
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.dimens
import kotlinx.coroutines.flow.first
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MonthPickerDialog(
    show: Boolean = true,
    currentYear: Int,
    currentMonth: Int,
    onConfirm: (year: Int, month: Int) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = show, onBack = onDismiss)

    var selectedYear by remember { mutableStateOf(currentYear) }
    var selectedMonth by remember { mutableStateOf(currentMonth) }
    val months = listOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月")
    val glassBackdrop = LocalLedgerGlassBackdrop.current
    val dialogShape = RoundedCornerShape(HyperOs4Tokens.Shape.dialog)

    OverlayDialog(
        show = show,
        modifier = ledgerGlassOverlayModifier(glassBackdrop, dialogShape),
        backgroundColor = if (glassBackdrop != null) Color.Transparent else LedgerUiTheme.colorScheme.surface,
        enableWindowDim = true,
        onDismissRequest = onDismiss,
        outsideMargin = DpSize(HyperOs4Tokens.Spacing.modalHorizontal, HyperOs4Tokens.Spacing.modalHorizontal),
        insideMargin = DpSize(20.dp, 20.dp),
        defaultWindowInsetsPadding = true,
        renderInRootScaffold = true,
        cornerRadius = HyperOs4Tokens.Shape.dialog,
    ) {
        CompositionLocalProvider(LocalLedgerGlassControlsEnabled provides true) {
            val glassControlsEnabled = LocalLedgerGlassControlsEnabled.current
            Column(
                modifier = Modifier.padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("选择月份", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { selectedYear-- }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "上一年")
                    }
                    Text(
                        text = "${selectedYear}年",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(80.dp),
                        textAlign = TextAlign.Center
                    )
                    IconButton(onClick = { selectedYear++ }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "下一年")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                val monthRows = months.chunked(3)
                monthRows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { month ->
                            val index = months.indexOf(month)
                            Surface(
                                onClick = { selectedMonth = index },
                                shape = RoundedCornerShape(8.dp),
                                color = if (index == selectedMonth) {
                                    LedgerUiTheme.colorScheme.primary.copy(
                                        alpha = if (glassControlsEnabled) 0.72f else 1f,
                                    )
                                } else {
                                    LedgerUiTheme.colorScheme.surfaceVariant.copy(
                                        alpha = if (glassControlsEnabled) 0.42f else 1f,
                                    )
                                },
                                modifier = Modifier.size(width = 72.dp, height = 40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = month,
                                        fontWeight = if (index == selectedMonth) FontWeight.Bold else FontWeight.Normal,
                                        color = if (index == selectedMonth) LedgerUiTheme.colorScheme.onPrimary else LedgerUiTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = { onConfirm(selectedYear, selectedMonth) }) { Text("确定") }
                }
            }
        }
    }
}

@Composable
fun YearPickerDialog(
    show: Boolean = true,
    currentYear: Int,
    onConfirm: (year: Int) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = show, onBack = onDismiss)

    var selectedYear by remember { mutableStateOf(currentYear) }
    val glassBackdrop = LocalLedgerGlassBackdrop.current
    val dialogShape = RoundedCornerShape(HyperOs4Tokens.Shape.dialog)

    OverlayDialog(
        show = show,
        modifier = ledgerGlassOverlayModifier(glassBackdrop, dialogShape),
        backgroundColor = if (glassBackdrop != null) Color.Transparent else LedgerUiTheme.colorScheme.surface,
        enableWindowDim = true,
        onDismissRequest = onDismiss,
        outsideMargin = DpSize(HyperOs4Tokens.Spacing.modalHorizontal, HyperOs4Tokens.Spacing.modalHorizontal),
        insideMargin = DpSize(20.dp, 20.dp),
        defaultWindowInsetsPadding = true,
        renderInRootScaffold = true,
        cornerRadius = HyperOs4Tokens.Shape.dialog,
    ) {
        CompositionLocalProvider(LocalLedgerGlassControlsEnabled provides true) {
            Column(
                modifier = Modifier.padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("选择年份", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedYear-- }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "上一年")
                    }
                    Text(
                        text = "${selectedYear}年",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(120.dp),
                        textAlign = TextAlign.Center
                    )
                    IconButton(onClick = { selectedYear++ }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "下一年")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = { onConfirm(selectedYear) }) { Text("确定") }
                }
            }
        }
    }
}

private fun computeStatsTimeRange(mode: StatsMode, date: Calendar): Pair<Long, Long> {
    return when (mode) {
        StatsMode.RECENT -> {
            val cal = Calendar.getInstance().apply {
                firstDayOfWeek = Calendar.MONDAY
                set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            Pair(cal.timeInMillis, System.currentTimeMillis())
        }
        StatsMode.MONTH -> {
            val calStart = Calendar.getInstance().apply {
                timeInMillis = date.timeInMillis
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val calEnd = Calendar.getInstance().apply {
                timeInMillis = date.timeInMillis
                set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            Pair(calStart.timeInMillis, calEnd.timeInMillis)
        }
        StatsMode.YEAR -> {
            val calStart = Calendar.getInstance().apply {
                timeInMillis = date.timeInMillis
                set(Calendar.MONTH, 0)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val calEnd = Calendar.getInstance().apply {
                timeInMillis = date.timeInMillis
                set(Calendar.MONTH, 11)
                set(Calendar.DAY_OF_MONTH, 31)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            Pair(calStart.timeInMillis, calEnd.timeInMillis)
        }
    }
}

/** A compact toggle without the Surface click indication or color transition. */
@Composable
private fun DetailToggle(selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(width = 46.dp, height = 28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MiuixTheme.colorScheme.surfaceContainer)
            .toggleable(
                value = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Checkbox,
                onValueChange = { onClick() },
            )
            .padding(2.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(
                if (selected) MiuixTheme.colorScheme.surfaceVariant else Color.Transparent,
                RoundedCornerShape(12.dp),
            ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "详细",
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) MiuixTheme.colorScheme.onSurface
                    else MiuixTheme.colorScheme.onSurfaceSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel = hiltViewModel(),
    contentBottomPadding: Dp = 0.dp,
    onDatePickerVisibilityChanged: (Boolean) -> Unit = {},
    onNavigateToCategoryRecords: (String, Boolean, Long, Long, Boolean) -> Unit = { _, _, _, _, _ -> }
) {
    val d = MaterialTheme.dimens
    val mode by viewModel.mode.collectAsState()
    val data by viewModel.chartData.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val isCategoryIncome by viewModel.isCategoryIncome.collectAsState()
    val labels by viewModel.chartLabels.collectAsState()
    val ranking by viewModel.activeRanking.collectAsState()
    val showDetail by viewModel.showDetail.collectAsState()
    val comparisonMap by viewModel.activeComparisonMap.collectAsState()
    val totalIncome by viewModel.totalIncome.collectAsState()
    val totalExpense by viewModel.totalExpense.collectAsState()
    val totalSurplus by viewModel.totalSurplus.collectAsState()
    val allCategories by viewModel.allCategories.collectAsState()
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(showDatePicker, mode) {
        onDatePickerVisibilityChanged(showDatePicker && mode != StatsMode.RECENT)
    }

    DisposableEffect(Unit) {
        onDispose {
            onDatePickerVisibilityChanged(false)
            viewModel.saveScrollOnExit()
            viewModel.resetToDefaultIfNeeded()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                largeTitleText = "收支统计",
                scrollBehavior = topAppBarScrollBehavior,
                windowInsets = WindowInsets.statusBars
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        // ScrollState 的初始值会在内容测量前应用；此时 maxValue 还是 0，
        // 返回分类明细页时保存的偏移量会被归零。先创建正常状态，等内容测量完成后再恢复。
        val restoredScrollPosition = remember { viewModel.consumeScrollPosition() }
        // 不使用 rememberScrollState()：它带有 rememberSaveable，会让普通返回也恢复旧位置。
        // 只有分类明细跳转由 ViewModel 显式恢复，其他界面返回保持从顶部开始。
        val scrollState = remember { ScrollState(0) }
        LaunchedEffect(restoredScrollPosition) {
            val target = restoredScrollPosition ?: return@LaunchedEffect
            if (target <= 0) return@LaunchedEffect
            snapshotFlow { scrollState.maxValue }.first { it > 0 }
            scrollState.scrollTo(target.coerceIn(0, scrollState.maxValue))
        }
        LaunchedEffect(scrollState.value) {
            viewModel.saveCurrentScroll(scrollState.value)
        }
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CompactTabRow(
                tabs = listOf("日常", "月", "年"),
                selectedTabIndex = mode.ordinal,
                onTabSelected = { index ->
                    viewModel.setMode(StatsMode.entries[index])
                },
            )

            Spacer(modifier = Modifier.height(d.spacingMd))

            // 汇总卡片：收入 | 支出 | 结余
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = HyperOs4Tokens.Spacing.pageHorizontal),
                shape = RoundedCornerShape(HyperOs4Tokens.Shape.surface),
                color = LedgerUiTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("收入", style = MaterialTheme.typography.bodyMedium, color = LedgerUiTheme.colorScheme.outline)
                        Text(
                            text = "¥${String.format("%.2f", totalIncome)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = LedgerUiTheme.ledgerColors.income
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("支出", style = MaterialTheme.typography.bodyMedium, color = LedgerUiTheme.colorScheme.outline)
                        Text(
                            text = "¥${String.format("%.2f", totalExpense)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = LedgerUiTheme.ledgerColors.expense
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("结余", style = MaterialTheme.typography.bodyMedium, color = LedgerUiTheme.colorScheme.outline)
                        Text(
                            text = "¥${String.format("%.2f", totalSurplus)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (totalSurplus >= 0) LedgerUiTheme.ledgerColors.income else LedgerUiTheme.ledgerColors.expense
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(d.spacingMd))

            // 日期选择（左）+ 收支切换（右）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .padding(horizontal = HyperOs4Tokens.Spacing.pageHorizontal),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (mode != StatsMode.RECENT) {
                    val dateFormat = if (mode == StatsMode.MONTH)
                        SimpleDateFormat("yyyy年MM月", Locale.US)
                    else
                        SimpleDateFormat("yyyy年", Locale.US)

                    Surface(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(HyperOs4Tokens.Shape.surface),
                        color = Color.Transparent,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dateFormat.format(selectedDate.time),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(d.spacingSm))
                }

                // 收支切换固定贴近行末；日常模式没有日期选择器时也保持同一位置。
                Spacer(modifier = Modifier.weight(1f))

                SegmentedToggle(
                    leftLabel = "支出",
                    rightLabel = "收入",
                    isRightSelected = isCategoryIncome,
                    onSelect = { income -> if (income != isCategoryIncome) viewModel.toggleCategoryType() },
                    height = 28.dp,
                    segmentMinWidth = 42.dp,
                    fontSize = 12.sp,
                )
            }

            MonthPickerDialog(
                show = showDatePicker && mode == StatsMode.MONTH,
                currentYear = selectedDate.get(Calendar.YEAR),
                currentMonth = selectedDate.get(Calendar.MONTH),
                onConfirm = { year, month ->
                    viewModel.setDateFromMillis(
                        Calendar.getInstance().apply {
                            set(year, month, 1, 0, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }.timeInMillis
                    )
                    showDatePicker = false
                },
                onDismiss = { showDatePicker = false }
            )
            YearPickerDialog(
                show = showDatePicker && mode == StatsMode.YEAR,
                currentYear = selectedDate.get(Calendar.YEAR),
                onConfirm = { year ->
                    viewModel.setDateFromMillis(
                        Calendar.getInstance().apply {
                            set(year, 0, 1, 0, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }.timeInMillis
                    )
                    showDatePicker = false
                },
                onDismiss = { showDatePicker = false }
            )

@Composable
fun CategoryRankingList(
    ranking: List<CategoryRank>,
    comparisonMap: Map<String, CategoryComparisonInfo>,
    isIncome: Boolean,
    categories: List<Category> = emptyList(),
    onCategoryClick: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val expenseColor = LedgerUiTheme.ledgerColors.expense
    val incomeColor = LedgerUiTheme.ledgerColors.income
    val newColor = LedgerUiTheme.ledgerColors.newItem
    val amountColor = if (isIncome) incomeColor else expenseColor
    val amountPrefix = if (isIncome) "+" else "-"

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("类别", style = MaterialTheme.typography.labelMedium, color = LedgerUiTheme.colorScheme.outline)
            Text("金额", style = MaterialTheme.typography.labelMedium, color = LedgerUiTheme.colorScheme.outline)
        }

        ranking.forEach { item ->
            val comparison = comparisonMap[item.name]
            val rowModifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
                .let { base ->
                    val callback = onCategoryClick
                    if (callback == null) {
                        base
                    } else {
                        base.clickable(
                            interactionSource = remember(item.name) { MutableInteractionSource() },
                            indication = null,
                            onClick = { callback(item.name) },
                        )
                    }
                }
            Surface(
                modifier = rowModifier,
                cornerRadius = 0.dp,
                color = Color.Transparent,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val cat = categories.firstOrNull { it.name == item.name }
                        val displayIcon = item.icon.ifBlank { cat?.icon ?: "" }
                        val hasIcon = displayIcon.isNotBlank() && displayIcon != "default_icon"
                        if (hasIcon || cat != null) {
                            CategoryIcon(icon = displayIcon, name = item.name, size = 28.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = String.format("%.2f%%", item.percentage * 100),
                            style = MaterialTheme.typography.bodySmall,
                            color = LedgerUiTheme.colorScheme.outline,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$amountPrefix${String.format("%.2f", item.amount)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = amountColor,
                            maxLines = 1,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { item.percentage },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = LedgerUiTheme.colorScheme.primary,
                        trackColor = LedgerUiTheme.colorScheme.surfaceVariant
                    )
                    if (comparison != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            val increaseColor = if (isIncome) incomeColor else expenseColor
                            val decreaseColor = if (isIncome) expenseColor else incomeColor

                            @Composable
                            fun Label() {
                                // 新增（上期无此分类）
                                if (comparison.previousAmount <= 0f && comparison.changeAmount > 0f) {
                                    Text(text = "新增", style = MaterialTheme.typography.bodySmall, color = newColor)
                                    return@Label
                                }
                                // 持平（无变化）
                                if (comparison.changeAmount == 0f) {
                                    Text(text = "持平", style = MaterialTheme.typography.bodySmall, color = LedgerUiTheme.colorScheme.outline)
                                    return@Label
                                }
                                val arrow = if (comparison.changeAmount > 0f) "↑" else "↓"
                                val color = if (comparison.changeAmount > 0f) increaseColor else decreaseColor
                                val absPercent = kotlin.math.abs(comparison.changePercent * 100)
                                val percentStr = if (comparison.changePercent.isNaN()) "--" else String.format("%.1f%%", absPercent)
                                val amountStr = String.format("%+.2f", comparison.changeAmount)
                                 Text(
                                     text = "$arrow $percentStr  $amountStr",
                                     style = MaterialTheme.typography.bodySmall,
                                     color = color,
                                     maxLines = 1,
                                     overflow = TextOverflow.Ellipsis,
                                 )
                            }
                            Label()
                        }
                    }
                }
            }
        }
    }
}

            Spacer(modifier = Modifier.height(d.spacingMd))

            val chartDataNonNull = if (data.isNotEmpty() && data.any { it > 0f }) data else data.ifEmpty { listOf(0f) }
            val chartLabelsNonNull = if (data.isNotEmpty() && data.any { it > 0f }) labels else labels.ifEmpty { listOf("") }
            SimpleBarChart(
                data = chartDataNonNull,
                labels = chartLabelsNonNull,
                isIncome = isCategoryIncome,
                mode = mode
            )

            Spacer(modifier = Modifier.height(d.spacingMd))



            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = HyperOs4Tokens.Spacing.pageHorizontal),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isCategoryIncome) "收入明细" else "支出明细",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    DetailToggle(
                        selected = showDetail,
                        onClick = { viewModel.toggleDetail() },
                    )
                    SegmentedToggle(
                        leftLabel = "支出",
                        rightLabel = "收入",
                        isRightSelected = isCategoryIncome,
                        onSelect = { income -> if (income != isCategoryIncome) viewModel.toggleCategoryType() },
                        height = 28.dp,
                        segmentMinWidth = 42.dp,
                        fontSize = 12.sp,
                    )
                }
            }
            Spacer(modifier = Modifier.height(d.spacingMd))

            CategoryRankingList(
                ranking = ranking,
                comparisonMap = comparisonMap,
                isIncome = isCategoryIncome,
                categories = allCategories,
                onCategoryClick = { displayName ->
                    // 点击发生在滚动回调异步保存之前，直接同步记录当前位置，避免返回时回到顶部。
                    viewModel.skipNextReset(scrollState.value)
                    val (startTime, endTime) = computeStatsTimeRange(mode, selectedDate)
                    if (showDetail) {
                        val category = allCategories.firstOrNull {
                            it.parentName != null && "${it.parentName}-${it.name}" == displayName
                        }
                        if (category != null) {
                            onNavigateToCategoryRecords(category.name, false, startTime, endTime, isCategoryIncome)
                        }
                    } else {
                        onNavigateToCategoryRecords(displayName, true, startTime, endTime, isCategoryIncome)
                    }
                },
                modifier = Modifier.padding(horizontal = HyperOs4Tokens.Spacing.pageHorizontal)
            )

            // 与总览 LazyColumn 的 contentPadding 保持同一层级：底部安全区
            // 必须属于可滚动内容，滚动到末尾时明细才能停在悬浮底栏上方。
            Spacer(
                modifier = Modifier.height(
                    contentBottomPadding + d.spacingMd + d.spacingXl
                )
            )
        }
    }
}

@Composable
fun SimpleBarChart(data: List<Float>, labels: List<String>, isIncome: Boolean, mode: StatsMode = StatsMode.RECENT) {
    val d = MaterialTheme.dimens
    val maxData = data.maxOrNull()?.coerceAtLeast(1f) ?: 1f
    val animateProgress = remember { Animatable(0f) }
    var selectedBarIndex by remember { mutableStateOf(-1) }

    LaunchedEffect(data) {
        animateProgress.snapTo(0f)
        animateProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    val primaryColor = LedgerUiTheme.colorScheme.primary
    val outlineColor = LedgerUiTheme.colorScheme.outline.copy(alpha = 0.5f)
    val textColor = LedgerUiTheme.colorScheme.outline.toArgb()

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val chartHeight = (maxWidth * 0.7f).coerceIn(200.dp, 400.dp)

        val yAxisWidthDp = (maxWidth * 0.08f).coerceIn(32.dp, 48.dp)
        val chartLeftDp = 8.dp + yAxisWidthDp
        val chartWidthDp = maxWidth - chartLeftDp - 16.dp
        val barCount = data.size
        val barWidthDp = if (barCount > 0) (chartWidthDp / barCount) * 0.6f else 0.dp
        val spaceDp = if (barCount > 0) (chartWidthDp - (barWidthDp * barCount)) / (barCount + 1) else 0.dp
        val localMaxWidth = maxWidth
        val barCenterXDps = remember(data, chartLeftDp, spaceDp, barWidthDp) {
            data.indices.map { i -> chartLeftDp + spaceDp + (barWidthDp + spaceDp) * i + barWidthDp / 2 }
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartHeight)
                    .padding(vertical = d.spacingLg)
                    .pointerInput(data) {
                        detectTapGestures { offset ->
                            val yAxisWidth = (size.width * 0.08f).coerceIn(32.dp.toPx(), 48.dp.toPx())
                            val lMargin = 8.dp.toPx() + yAxisWidth
                            val rMargin = 16.dp.toPx()
                            val chartLeft = lMargin
                            val chartWidth = size.width - lMargin - rMargin
                            val barCount = data.size
                            var hit = false
                            if (barCount > 0 && offset.x >= chartLeft && offset.x <= chartLeft + chartWidth) {
                                val barWidth = (chartWidth / barCount) * 0.6f
                                val space = (chartWidth - (barWidth * barCount)) / (barCount + 1)
                                for (i in 0 until barCount) {
                                    val xCenter = chartLeft + space + i * (barWidth + space) + barWidth / 2
                                    if (kotlin.math.abs(offset.x - xCenter) <= barWidth / 2) {
                                        selectedBarIndex = if (selectedBarIndex == i) -1 else i
                                        hit = true
                                        break
                                    }
                                }
                            }
                            if (!hit) selectedBarIndex = -1
                        }
                    }
            ) {
                val yAxisWidth = (size.width * 0.08f).coerceIn(32.dp.toPx(), 48.dp.toPx())
                val lMargin = 8.dp.toPx() + yAxisWidth
                val rMargin = 16.dp.toPx()
                val chartLeft = lMargin
                val chartWidth = size.width - lMargin - rMargin
                val xAxisHeight = 30.dp.toPx()
                val chartHeight = size.height - xAxisHeight
                val axisFontSize = (8f * (size.width / 360f)).coerceIn(7f, 12f).sp.toPx()

                val paint = Paint().apply {
                    color = textColor
                    textSize = axisFontSize
                    textAlign = Paint.Align.RIGHT
                }

                val steps = 4
                for (i in 0..steps) {
                    val value = (maxData / steps) * i
                    val y = chartHeight - (i.toFloat() / steps) * chartHeight
                    drawContext.canvas.nativeCanvas.drawText(
                        String.format("%.0f", value),
                        chartLeft - 4.dp.toPx(),
                        y + 4.dp.toPx(),
                        paint
                    )
                    drawLine(
                        color = outlineColor,
                        start = Offset(chartLeft, y),
                        end = Offset(chartLeft + chartWidth, y),
                        strokeWidth = 0.5.dp.toPx()
                    )
                }

                val barCount = data.size
                val barWidth = (chartWidth / barCount) * 0.6f
                val space = (chartWidth - (barWidth * barCount)) / (barCount + 1)

                data.forEachIndexed { index, value ->
                    val barHeight = (value / maxData) * chartHeight * animateProgress.value
                    val xCenter = chartLeft + space + index * (barWidth + space) + barWidth / 2
                    val x = xCenter - barWidth / 2
                    val y = chartHeight - barHeight

                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )

                    val label = labels.getOrNull(index) ?: ""
                    if (label.isNotEmpty()) {
                        val labelPaint = Paint().apply {
                            color = textColor
                            textSize = axisFontSize
                            textAlign = Paint.Align.CENTER
                        }
                        drawContext.canvas.nativeCanvas.drawText(
                            label,
                            xCenter,
                            size.height - 4.dp.toPx(),
                            labelPaint
                        )
                    }
                }
            }

            if (selectedBarIndex in data.indices) {
                val value = data[selectedBarIndex]
                if (value > 0f) {
                    val rawLabel = labels.getOrElse(selectedBarIndex) { "" }
                    val dateLabel = if (mode == StatsMode.MONTH) "${selectedBarIndex + 1}日" else rawLabel
                    val xDp = barCenterXDps.getOrElse(selectedBarIndex) { chartWidthDp / 2 }
                    val density = LocalDensity.current
                    val bodyFontPx = with(density) { MaterialTheme.typography.bodyMedium.fontSize.toPx() }
                    val measurePaint = remember { Paint() }.apply { textSize = bodyFontPx }
                    val amountStr = "${if (isIncome) "收入" else "支出"} ${String.format("%.2f", value)}"
                    val labelStr = dateLabel
                    val textWidthPx = maxOf(measurePaint.measureText(amountStr), measurePaint.measureText(labelStr))
                    val tooltipWidthDp = with(density) { (textWidthPx + 32.dp.toPx()).toDp() }
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(
                                x = (xDp - tooltipWidthDp / 2).coerceIn(0.dp, localMaxWidth - tooltipWidthDp)
                            )
                            .padding(top = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        shadowElevation = 4.dp,
                        color = LedgerUiTheme.colorScheme.inverseSurface,
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = LedgerUiTheme.colorScheme.inverseOnSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${if (isIncome) "收入" else "支出"} ${String.format("%.2f", value)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = LedgerUiTheme.colorScheme.inverseOnSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

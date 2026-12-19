package com.verdantgem.ledger.ui.components.miuix

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.verdantgem.ledger.ui.theme.tabularNumbers
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.NumberPicker
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.util.Calendar

/**
 * Miuix calendar dialog. Miuix does not expose a calendar date picker, so the
 * calendar grid is kept in Ledger while container, wheel, tabs and actions use Miuix.
 */
@Composable
fun LedgerMiuixDatePickerDialog(
    show: Boolean = true,
    initialDate: Long,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
    title: String = "选择日期",
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val initial = remember(initialDate) {
        Calendar.getInstance().apply { timeInMillis = initialDate }
    }
    var displayedYear by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.YEAR)) }
    var displayedMonth by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.MONTH)) }
    var selectedDay by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.DAY_OF_MONTH)) }

    LaunchedEffect(show, initialDate) {
        if (show) {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
            val current = Calendar.getInstance().apply { timeInMillis = initialDate }
            displayedYear = current.get(Calendar.YEAR)
            displayedMonth = current.get(Calendar.MONTH)
            selectedDay = current.get(Calendar.DAY_OF_MONTH)
        }
    }

    LedgerMiuixDialog(
        show = show,
        title = title,
        backgroundColor = MiuixTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        // AddRecordScreen 的内容仍由手动布局控制；使用当前最小 Miuix
        // Scaffold host 承载弹层，避免投递到外层 root host。
        renderInRootScaffold = false,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            ) {
                LedgerMiuixGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    insideMargin = PaddingValues(12.dp),
                ) {
                    LedgerMiuixCalendar(
                        year = displayedYear,
                        month = displayedMonth,
                        selectedDay = selectedDay,
                        onMonthChange = { delta ->
                            val next = Calendar.getInstance().apply {
                                set(Calendar.YEAR, displayedYear)
                                set(Calendar.MONTH, displayedMonth)
                                set(Calendar.DAY_OF_MONTH, 1)
                                add(Calendar.MONTH, delta)
                            }
                            displayedYear = next.get(Calendar.YEAR)
                            displayedMonth = next.get(Calendar.MONTH)
                            selectedDay = selectedDay.coerceAtMost(daysInMonth(displayedYear, displayedMonth))
                        },
                        onDaySelected = { selectedDay = it },
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LedgerMiuixDialogActionRow(
                onDismiss = onDismiss,
                dismissText = "取消",
                onConfirm = {
                    onConfirm(localDateMillis(displayedYear, displayedMonth, selectedDay))
                },
                confirmText = "确定",
            )
        }
    }
}

@Composable
private fun LedgerMiuixCalendar(
    year: Int,
    month: Int,
    selectedDay: Int,
    onMonthChange: (Int) -> Unit,
    onDaySelected: (Int) -> Unit,
) {
    val firstDayOffset = remember(year, month) {
        Calendar.getInstance().apply {
            set(year, month, 1)
        }.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    }
    val days = remember(year, month) { daysInMonth(year, month) }
    val glassControlsEnabled = LocalLedgerGlassControlsEnabled.current
    val weekdayLabels = listOf("日", "一", "二", "三", "四", "五", "六")

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            LedgerMiuixIconButton(onClick = { onMonthChange(-1) }) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronBackward),
                    contentDescription = "上个月",
                )
            }
            Text(
                text = "%04d年%02d月".format(year, month + 1),
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface,
            )
            LedgerMiuixIconButton(onClick = { onMonthChange(1) }) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronForward),
                    contentDescription = "下个月",
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
        ) {
            weekdayLabels.forEach { label ->
                BoxedDayCell(
                    modifier = Modifier.weight(1f),
                    text = label,
                    textColor = MiuixTheme.colorScheme.onSurfaceSecondary,
                )
            }
        }

        val totalCells = ((firstDayOffset + days + 6) / 7) * 7
        repeat(totalCells / 7) { rowIndex ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(7) { columnIndex ->
                    val index = rowIndex * 7 + columnIndex
                    val day = index - firstDayOffset + 1
                    if (day in 1..days) {
                        val selected = day == selectedDay
                        LedgerMiuixSurface(
                            onClick = { onDaySelected(day) },
                            modifier = Modifier
                                .weight(1f)
                                .padding(2.dp)
                                .height(38.dp),
                            color = if (selected) {
                                MiuixTheme.colorScheme.primaryContainer.copy(
                                    alpha = if (glassControlsEnabled) 0.72f else 1f,
                                )
                            } else {
                                Color.Transparent
                            },
                            cornerRadius = 12.dp,
                        ) {
                            BoxedDayCell(
                                modifier = Modifier.fillMaxSize(),
                                text = day.toString(),
                                textColor = if (selected) {
                                    MiuixTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MiuixTheme.colorScheme.onSurface
                                },
                            )
                        }
                    } else {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .padding(2.dp)
                                .height(38.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxedDayCell(
    modifier: Modifier,
    text: String,
    textColor: Color,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = textColor)
    }
}

@Composable
fun LedgerMiuixDateTimePickerDialog(
    show: Boolean = true,
    initialDate: Long,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    var showTime by remember(initialDate) { mutableIntStateOf(0) }
    val initial = remember(initialDate) {
        Calendar.getInstance().apply { timeInMillis = initialDate }
    }
    var selectedDate by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.DAY_OF_MONTH)) }
    var selectedYear by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.YEAR)) }
    var selectedMonth by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.MONTH)) }
    var selectedHour by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.MINUTE)) }

    LaunchedEffect(show, initialDate) {
        if (show) {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
            val current = Calendar.getInstance().apply { timeInMillis = initialDate }
            selectedDate = current.get(Calendar.DAY_OF_MONTH)
            selectedYear = current.get(Calendar.YEAR)
            selectedMonth = current.get(Calendar.MONTH)
            selectedHour = current.get(Calendar.HOUR_OF_DAY)
            selectedMinute = current.get(Calendar.MINUTE)
        } else {
            showTime = 0
        }
    }

    LedgerMiuixDialog(
        show = show,
        title = if (showTime == 0) "选择日期" else "选择时间",
        backgroundColor = MiuixTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        // AddRecordScreen 的内容仍由手动布局控制；使用当前最小 Miuix
        // Scaffold host 承载弹层，避免投递到外层 root host。
        renderInRootScaffold = false,
    ) {
        Column {
            LedgerMiuixTabRowWithContour(
                tabs = listOf(
                    "日期 %02d-%02d".format(selectedMonth + 1, selectedDate),
                    "时间 %02d:%02d".format(selectedHour, selectedMinute),
                ),
                selectedTabIndex = showTime,
                onTabSelected = { showTime = it },
                modifier = Modifier.fillMaxWidth(),
                height = 36.dp,
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (showTime == 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                ) {
                    LedgerMiuixGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        insideMargin = PaddingValues(12.dp),
                    ) {
                        LedgerMiuixCalendar(
                            year = selectedYear,
                            month = selectedMonth,
                            selectedDay = selectedDate,
                            onMonthChange = { delta ->
                                val next = Calendar.getInstance().apply {
                                    set(selectedYear, selectedMonth, 1)
                                    add(Calendar.MONTH, delta)
                                }
                                selectedYear = next.get(Calendar.YEAR)
                                selectedMonth = next.get(Calendar.MONTH)
                                selectedDate = selectedDate.coerceAtMost(daysInMonth(selectedYear, selectedMonth))
                            },
                            onDaySelected = { selectedDate = it },
                        )
                    }
                }
            } else {
                LedgerMiuixGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    cornerRadius = 20.dp,
                    insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        TimeWheelSelector(
                            hour = selectedHour,
                            minute = selectedMinute,
                            onHourChange = { selectedHour = it },
                            onMinuteChange = { selectedMinute = it },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            LedgerMiuixDialogActionRow(
                onDismiss = onDismiss,
                dismissText = "取消",
                onConfirm = {
                    onConfirm(
                        localDateTimeMillis(
                            selectedYear,
                            selectedMonth,
                            selectedDate,
                            selectedHour,
                            selectedMinute,
                        ),
                    )
                },
                confirmText = "确认",
            )
        }
    }
}

/**
 * 统计页与通用月选择弹窗：使用 [LedgerMiuixDialog] + Miuix 原生 [NumberPicker]
 * 双列年月滚轮，保持常驻组合树并通过 `show` 同步外部值与重置草稿。
 */
@Composable
fun LedgerMiuixMonthPickerDialog(
    show: Boolean = true,
    currentYear: Int,
    currentMonth: Int,
    onConfirm: (year: Int, month: Int) -> Unit,
    onDismiss: () -> Unit,
    renderInRootScaffold: Boolean = true,
) {
    val today = remember(show) { Calendar.getInstance() }
    val todayYear = today.get(Calendar.YEAR)
    val todayMonth = today.get(Calendar.MONTH)
    var selectedYear by remember { mutableIntStateOf(currentYear) }
    var selectedMonth by remember { mutableIntStateOf(currentMonth.coerceIn(0, 11)) }

    LaunchedEffect(show, currentYear, currentMonth) {
        if (show) {
            selectedYear = currentYear
            selectedMonth = currentMonth.coerceIn(0, 11)
        }
    }

    val yearRange = remember(todayYear, currentYear) {
        minOf(todayYear - 30, currentYear - 5)..maxOf(todayYear + 10, currentYear + 5)
    }
    val isCurrentMonth = selectedYear == todayYear && selectedMonth == todayMonth

    LedgerMiuixDialog(
        show = show,
        title = "选择月份",
        backgroundColor = MiuixTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        renderInRootScaffold = renderInRootScaffold,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NumberPicker(
                    value = selectedYear.coerceIn(yearRange),
                    onValueChange = { selectedYear = it },
                    range = yearRange,
                    label = { "${it}年" },
                    visibleItemCount = 5,
                    wrapAround = false,
                    textStyle = MiuixTheme.textStyles.title4.tabularNumbers(),
                    modifier = Modifier.weight(1.2f),
                )
                NumberPicker(
                    value = (selectedMonth + 1).coerceIn(1, 12),
                    onValueChange = { selectedMonth = it - 1 },
                    range = 1..12,
                    label = { "${it}月" },
                    visibleItemCount = 5,
                    wrapAround = true,
                    textStyle = MiuixTheme.textStyles.title4.tabularNumbers(),
                    modifier = Modifier.weight(1f),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                LedgerMiuixTextButton(
                    text = if (isCurrentMonth) "已是本月" else "回到本月",
                    onClick = {
                        selectedYear = todayYear
                        selectedMonth = todayMonth
                    },
                    enabled = !isCurrentMonth,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LedgerMiuixDialogActionRow(
                onDismiss = onDismiss,
                dismissText = "取消",
                onConfirm = { onConfirm(selectedYear, selectedMonth) },
                confirmText = "确定",
            )
        }
    }
}

/**
 * 统计页与通用年选择弹窗：使用 [LedgerMiuixDialog] + Miuix 原生 [NumberPicker]
 * 单列年份滚轮，保持常驻组合树并通过 `show` 同步外部值与重置草稿。
 */
@Composable
fun LedgerMiuixYearPickerDialog(
    show: Boolean = true,
    currentYear: Int,
    onConfirm: (year: Int) -> Unit,
    onDismiss: () -> Unit,
    renderInRootScaffold: Boolean = true,
) {
    val todayYear = remember(show) { Calendar.getInstance().get(Calendar.YEAR) }
    var selectedYear by remember { mutableIntStateOf(currentYear) }

    LaunchedEffect(show, currentYear) {
        if (show) {
            selectedYear = currentYear
        }
    }

    val yearRange = remember(todayYear, currentYear) {
        minOf(todayYear - 30, currentYear - 5)..maxOf(todayYear + 10, currentYear + 5)
    }
    val isCurrentYear = selectedYear == todayYear

    LedgerMiuixDialog(
        show = show,
        title = "选择年份",
        backgroundColor = MiuixTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        renderInRootScaffold = renderInRootScaffold,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                NumberPicker(
                    value = selectedYear.coerceIn(yearRange),
                    onValueChange = { selectedYear = it },
                    range = yearRange,
                    label = { "${it}年" },
                    visibleItemCount = 5,
                    wrapAround = false,
                    textStyle = MiuixTheme.textStyles.title4.tabularNumbers(),
                    modifier = Modifier.width(160.dp),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                LedgerMiuixTextButton(
                    text = if (isCurrentYear) "已是今年" else "回到今年",
                    onClick = { selectedYear = todayYear },
                    enabled = !isCurrentYear,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LedgerMiuixDialogActionRow(
                onDismiss = onDismiss,
                dismissText = "取消",
                onConfirm = { onConfirm(selectedYear) },
                confirmText = "确定",
            )
        }
    }
}

@Composable
private fun TimeWheelSelector(
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NumberPicker(
            value = hour.coerceIn(0, 23),
            onValueChange = onHourChange,
            range = 0..23,
            label = { "%02d".format(it) },
            visibleItemCount = 5,
            wrapAround = true,
            modifier = Modifier.width(88.dp),
        )
        Text(
            text = ":",
            style = MiuixTheme.textStyles.title2.tabularNumbers(),
            fontWeight = FontWeight.Bold,
            color = MiuixTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        NumberPicker(
            value = minute.coerceIn(0, 59),
            onValueChange = onMinuteChange,
            range = 0..59,
            label = { "%02d".format(it) },
            visibleItemCount = 5,
            wrapAround = true,
            modifier = Modifier.width(88.dp),
        )
    }
}

private fun daysInMonth(year: Int, month: Int): Int =
    Calendar.getInstance().apply {
        set(year, month, 1)
        set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
    }.get(Calendar.DAY_OF_MONTH)

private fun localDateMillis(year: Int, month: Int, day: Int): Long =
    Calendar.getInstance().apply {
        clear()
        set(year, month, day, 0, 0, 0)
    }.timeInMillis

private fun localDateTimeMillis(
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    minute: Int,
): Long = Calendar.getInstance().apply {
    clear()
    set(year, month, day, hour, minute, 0)
}.timeInMillis

package com.verdantgem.ledger.ui.components.miuix

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.DpSize
import java.util.Calendar
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Remove

/**
 * Miuix calendar dialog. Miuix 0.9.4-rc01 does not expose a date picker, so the
 * calendar grid is kept in Ledger and its container/actions use Miuix.
 */
@Composable
fun LedgerMiuixDatePickerDialog(
    show: Boolean = true,
    initialDate: Long,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
    title: String = "选择日期",
) {
    BackHandler(enabled = show, onBack = onDismiss)

    val initial = remember(initialDate) {
        Calendar.getInstance().apply { timeInMillis = initialDate }
    }
    var displayedYear by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.YEAR)) }
    var displayedMonth by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.MONTH)) }
    var selectedDay by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.DAY_OF_MONTH)) }
    val glassBackdrop = LocalLedgerGlassBackdrop.current
    val dialogShape = RoundedCornerShape(HyperOs4Tokens.Shape.dialog)

    OverlayDialog(
        show = show,
        modifier = ledgerGlassOverlayModifier(glassBackdrop, dialogShape),
        title = title,
        backgroundColor = if (glassBackdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface,
        enableWindowDim = true,
        onDismissRequest = onDismiss,
        outsideMargin = DpSize(HyperOs4Tokens.Spacing.modalHorizontal, HyperOs4Tokens.Spacing.modalHorizontal),
        insideMargin = DpSize(20.dp, 20.dp),
        defaultWindowInsetsPadding = true,
        cornerRadius = HyperOs4Tokens.Shape.dialog,
        // AddRecordScreen 的内容仍由手动布局控制；使用当前最小 Miuix
        // Scaffold host 承载弹层，避免投递到外层 root host。
        renderInRootScaffold = false,
    ) {
        CompositionLocalProvider(LocalLedgerGlassControlsEnabled provides true) {
            Column {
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
            Spacer(modifier = Modifier.size(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                LedgerMiuixTextButton(onClick = onDismiss) { Text("取消") }
                LedgerMiuixTextButton(onClick = {
                    onConfirm(localDateMillis(displayedYear, displayedMonth, selectedDay))
                }) { Text("确定") }
            }
            }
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

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            LedgerMiuixIconButton(onClick = { onMonthChange(-1) }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "上个月")
            }
            Text(
                text = "%04d年%02d月".format(year, month + 1),
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface,
            )
            LedgerMiuixIconButton(onClick = { onMonthChange(1) }) {
                Icon(Icons.Default.ChevronRight, contentDescription = "下个月")
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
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
                                .aspectRatio(1f),
                            color = if (selected) {
                                MiuixTheme.colorScheme.primaryContainer.copy(
                                    alpha = if (glassControlsEnabled) 0.72f else 1f,
                                )
                            } else {
                                Color.Transparent
                            },
                            cornerRadius = 14.dp,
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
                                .aspectRatio(1f),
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
    androidx.compose.foundation.layout.Box(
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
    BackHandler(enabled = show, onBack = onDismiss)

    var showTime by remember(initialDate) { mutableIntStateOf(0) }
    val initial = remember(initialDate) {
        Calendar.getInstance().apply { timeInMillis = initialDate }
    }
    var selectedDate by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.DAY_OF_MONTH)) }
    var selectedYear by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.YEAR)) }
    var selectedMonth by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.MONTH)) }
    var selectedHour by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.MINUTE)) }
    val glassBackdrop = LocalLedgerGlassBackdrop.current
    val dialogShape = RoundedCornerShape(HyperOs4Tokens.Shape.dialog)

    LaunchedEffect(show, initialDate) {
        val current = Calendar.getInstance().apply { timeInMillis = initialDate }
        if (show) {
            selectedDate = current.get(Calendar.DAY_OF_MONTH)
            selectedYear = current.get(Calendar.YEAR)
            selectedMonth = current.get(Calendar.MONTH)
            selectedHour = current.get(Calendar.HOUR_OF_DAY)
            selectedMinute = current.get(Calendar.MINUTE)
        } else {
            showTime = 0
        }
    }

    OverlayDialog(
        show = show,
        modifier = ledgerGlassOverlayModifier(glassBackdrop, dialogShape),
        title = if (showTime == 0) "选择日期" else "选择时间",
        backgroundColor = if (glassBackdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface,
        enableWindowDim = true,
        onDismissRequest = onDismiss,
        outsideMargin = DpSize(HyperOs4Tokens.Spacing.modalHorizontal, HyperOs4Tokens.Spacing.modalHorizontal),
        insideMargin = DpSize(20.dp, 20.dp),
        defaultWindowInsetsPadding = true,
        cornerRadius = HyperOs4Tokens.Shape.dialog,
        // AddRecordScreen 的内容仍由手动布局控制；使用当前最小 Miuix
        // Scaffold host 承载弹层，避免投递到外层 root host。
        renderInRootScaffold = false,
    ) {
        CompositionLocalProvider(LocalLedgerGlassControlsEnabled provides true) {
            Column {
            if (showTime == 0) {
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
            } else {
                TimeSelector(
                    hour = selectedHour,
                    minute = selectedMinute,
                    onHourChange = { selectedHour = it },
                    onMinuteChange = { selectedMinute = it },
                )
            }
            Spacer(modifier = Modifier.size(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                if (showTime == 0) {
                    LedgerMiuixTextButton(onClick = onDismiss) { Text("取消") }
                    LedgerMiuixTextButton(onClick = { showTime = 1 }) { Text("下一步") }
                } else {
                    LedgerMiuixTextButton(onClick = { showTime = 0 }) { Text("上一步") }
                    LedgerMiuixTextButton(onClick = {
                        onConfirm(localDateTimeMillis(selectedYear, selectedMonth, selectedDate, selectedHour, selectedMinute))
                    }) { Text("确认") }
                }
            }
            }
        }
    }
}

@Composable
private fun TimeSelector(
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TimePart(
            value = hour,
            range = 0..23,
            onValueChange = onHourChange,
        )
        Text(":", fontWeight = FontWeight.Bold)
        TimePart(
            value = minute,
            range = 0..59,
            onValueChange = onMinuteChange,
        )
    }
}

@Composable
private fun TimePart(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        LedgerMiuixIconButton(onClick = {
            onValueChange(if (value == range.last) range.first else value + 1)
        }) {
            Icon(Icons.Default.Add, contentDescription = "增加")
        }
        Text(
            text = "%02d".format(value),
            fontWeight = FontWeight.Bold,
            color = MiuixTheme.colorScheme.onSurface,
        )
        LedgerMiuixIconButton(onClick = {
            onValueChange(if (value == range.first) range.last else value - 1)
        }) {
            Icon(Icons.Default.Remove, contentDescription = "减少")
        }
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

package com.verdantgem.ledger.ui.components.miuix

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.verdantgem.ledger.ui.components.SegmentedToggle
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.util.Calendar
import kotlin.math.abs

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

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val initial = remember(initialDate) {
        Calendar.getInstance().apply { timeInMillis = initialDate }
    }
    var displayedYear by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.YEAR)) }
    var displayedMonth by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.MONTH)) }
    var selectedDay by remember(initialDate) { mutableIntStateOf(initial.get(Calendar.DAY_OF_MONTH)) }
    val glassBackdrop = LocalLedgerGlassBackdrop.current
    val dialogShape = RoundedCornerShape(HyperOs4Tokens.Shape.dialog)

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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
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
                Spacer(modifier = Modifier.height(12.dp))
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

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
    BackHandler(enabled = show, onBack = onDismiss)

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
    val glassBackdrop = LocalLedgerGlassBackdrop.current
    val dialogShape = RoundedCornerShape(HyperOs4Tokens.Shape.dialog)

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
                SegmentedToggle(
                    leftLabel = "日期 %02d-%02d".format(selectedMonth + 1, selectedDate),
                    rightLabel = "时间 %02d:%02d".format(selectedHour, selectedMinute),
                    isRightSelected = showTime == 1,
                    onSelect = { isTime -> showTime = if (isTime) 1 else 0 },
                    modifier = Modifier.fillMaxWidth(),
                    height = 36.dp,
                    fontSize = 13.sp,
                    fillWidth = true,
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (showTime == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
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
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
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

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    LedgerMiuixTextButton(onClick = onDismiss) { Text("取消") }
                    LedgerMiuixTextButton(onClick = {
                        onConfirm(
                            localDateTimeMillis(
                                selectedYear,
                                selectedMonth,
                                selectedDate,
                                selectedHour,
                                selectedMinute,
                            ),
                        )
                    }) { Text("确认") }
                }
            }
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
    val itemHeight = 44.dp
    val visibleCount = 5
    val wheelHeight = itemHeight * visibleCount
    val glassControlsEnabled = LocalLedgerGlassControlsEnabled.current
    val highlightColor = MiuixTheme.colorScheme.primaryContainer.copy(
        alpha = if (glassControlsEnabled) 0.38f else 0.55f,
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(wheelHeight),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .clip(RoundedCornerShape(14.dp))
                .background(highlightColor),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularWheelColumn(
                count = 24,
                value = hour,
                onValueChange = onHourChange,
                itemHeight = itemHeight,
                visibleCount = visibleCount,
                modifier = Modifier.width(88.dp),
            )
            Text(
                text = ":",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            CircularWheelColumn(
                count = 60,
                value = minute,
                onValueChange = onMinuteChange,
                itemHeight = itemHeight,
                visibleCount = visibleCount,
                modifier = Modifier.width(88.dp),
            )
        }
    }
}

@Composable
private fun CircularWheelColumn(
    count: Int,
    value: Int,
    onValueChange: (Int) -> Unit,
    itemHeight: androidx.compose.ui.unit.Dp,
    visibleCount: Int,
    modifier: Modifier = Modifier,
) {
    val cycles = 400
    val middleCycle = cycles / 2
    val totalItems = count * cycles
    val initialIndex = remember(count) { middleCycle * count + value.coerceIn(0, count - 1) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val flingBehavior = rememberSnapFlingBehavior(
        lazyListState = listState,
        snapPosition = SnapPosition.Center,
    )
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    val centeredIndex by remember(listState, initialIndex) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) {
                initialIndex
            } else {
                val viewportCenter =
                    (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                visibleItems.minByOrNull { item ->
                    abs((item.offset + item.size / 2) - viewportCenter)
                }?.index ?: initialIndex
            }
        }
    }

    LaunchedEffect(centeredIndex) {
        val newValue = centeredIndex % count
        if (newValue != currentValue) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            currentOnValueChange(newValue)
        }
    }

    LaunchedEffect(value) {
        val normalized = value.coerceIn(0, count - 1)
        if (!listState.isScrollInProgress && (centeredIndex % count) != normalized) {
            listState.scrollToItem(middleCycle * count + normalized)
        }
    }

    val verticalPadding = itemHeight * (visibleCount / 2)

    LazyColumn(
        state = listState,
        flingBehavior = flingBehavior,
        contentPadding = PaddingValues(vertical = verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.height(itemHeight * visibleCount),
    ) {
        items(count = totalItems) { index ->
            val displayValue = index % count
            val distance = abs(index - centeredIndex)
            val fontSize = when (distance) {
                0 -> 22.sp
                1 -> 17.sp
                else -> 14.sp
            }
            val fontWeight = if (distance == 0) FontWeight.SemiBold else FontWeight.Normal
            val textColor = if (distance == 0) {
                MiuixTheme.colorScheme.onSurface
            } else {
                MiuixTheme.colorScheme.onSurfaceSecondary
            }
            val alpha = when (distance) {
                0 -> 1f
                1 -> 0.65f
                else -> 0.35f
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(itemHeight)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        if (index != centeredIndex) {
                            coroutineScope.launch {
                                listState.animateScrollToItem(index)
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "%02d".format(displayValue),
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    color = textColor,
                    modifier = Modifier.alpha(alpha),
                )
            }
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

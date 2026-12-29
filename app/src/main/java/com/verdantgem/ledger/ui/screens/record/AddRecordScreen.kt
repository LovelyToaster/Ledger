package com.verdantgem.ledger.ui.screens.record

import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.verdantgem.ledger.domain.matcher.BrandMatcher
import com.verdantgem.ledger.ui.components.CategoryIcon
import com.verdantgem.ledger.ui.components.DateTimePickerDialog
import com.verdantgem.ledger.ui.components.ExpandableCategoryGrid
import com.verdantgem.ledger.ui.components.NoteSuggestionPanel
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixHorizontalDivider as HorizontalDivider
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTabRowWithContour
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextButton as TextButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as TextField
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import com.verdantgem.ledger.ui.theme.tabularNumbers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun formatCompactBillDateTime(millis: Long): String {
    val target = Calendar.getInstance().apply { timeInMillis = millis }
    val now = Calendar.getInstance()
    val timePart = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))
    val sameYear = target.get(Calendar.YEAR) == now.get(Calendar.YEAR)
    val sameDay = sameYear && target.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
    if (sameDay) return "今天 $timePart"
    val yesterday = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    val isYesterday = target.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
        target.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)
    if (isYesterday) return "昨天 $timePart"
    return if (sameYear) {
        SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(millis))
    } else {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(millis))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddRecordScreen(
    onBack: () -> Unit,
    onNavigateToCategoryEdit: () -> Unit,
    viewModel: CategoryViewModel = hiltViewModel(),
) {
    val allCategories by viewModel.allCategories.collectAsState()
    val allBrandMappings by viewModel.allBrandMappings.collectAsState()
    val noteSuggestions by viewModel.noteSuggestions.collectAsState()
    val gridColumns = 4
    var isIncome by remember { mutableStateOf(false) }
    var amount by remember { mutableStateOf("0.00") }
    val noteState = rememberTextFieldState("")
    val note = noteState.text.toString()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { granted ->
        if (granted.getOrDefault(android.Manifest.permission.ACCESS_FINE_LOCATION, false)) {
            viewModel.startLocation()
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopLocation()
            viewModel.setNoteSuggestionQuery("")
        }
    }
    LaunchedEffect(note) {
        viewModel.setNoteSuggestionQuery(note)
    }
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        ) {
            viewModel.startLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    val currentCategories = remember(allCategories, isIncome) {
        allCategories.filter { it.isIncome == isIncome }
    }

    var selectedSub by remember { mutableStateOf("") }
    var expandedParent by remember { mutableStateOf("") }
    var billDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var userTouchedCategory by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    val noteMatchedCategory = remember(note, allCategories, allBrandMappings) {
        val parsedNote = note.trim().takeIf { it.isNotEmpty() } ?: return@remember null
        BrandMatcher.matchBest(parsedNote, allCategories, allBrandMappings)
    }
    LaunchedEffect(noteMatchedCategory) {
        if (!userTouchedCategory && noteMatchedCategory != null) {
            selectedSub = noteMatchedCategory.name
            isIncome = noteMatchedCategory.isIncome
            if (noteMatchedCategory.parentName != null) {
                expandedParent = noteMatchedCategory.parentName
            }
        }
    }

    val selectedCategory = remember(currentCategories, selectedSub) {
        currentCategories.firstOrNull { it.name == selectedSub }
    }
    val selectedCategoryLabel = remember(selectedCategory, selectedSub) {
        when {
            selectedCategory == null -> "请选择分类"
            selectedCategory.parentName != null -> "${selectedCategory.parentName}-${selectedCategory.name}"
            else -> selectedCategory.name
        }
    }
    val formattedBillTime = remember(billDate) {
        formatCompactBillDateTime(billDate)
    }

    fun save() {
        if (isSaving) return
        if (selectedSub.isEmpty()) {
            Toast.makeText(context, "请选择分类", Toast.LENGTH_SHORT).show()
            return
        }
        val amt = amount.toDoubleOrNull() ?: 0.0
        if (amt <= 0.0) {
            Toast.makeText(context, "请输入有效金额", Toast.LENGTH_SHORT).show()
            return
        }
        // 定位和数据库写入都是异步操作，点击确认后先锁住入口，避免一次操作插入多条记录。
        isSaving = true
        scope.launch {
            try {
                val success = try {
                    viewModel.saveRecord(amt, note, selectedSub, isIncome, billDate)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    false
                }
                if (success) {
                    val trimmedNote = note.trim()
                    if (trimmedNote.length >= 2 && selectedSub.isNotEmpty()) {
                        viewModel.recordUserChoice(trimmedNote, selectedSub)
                    }
                    onBack()
                } else {
                    Toast.makeText(context, "保存失败，请重试", Toast.LENGTH_SHORT).show()
                }
            } finally {
                isSaving = false
            }
        }
    }

    val density = LocalDensity.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val imeBottomDp = with(density) { imeBottomPx.toDp() }
    val navBarPx = maxOf(
        WindowInsets.navigationBars.getBottom(density),
        WindowInsets.navigationBarsIgnoringVisibility.getBottom(density),
    )
    val navBarDp = with(density) { navBarPx.toDp() }
    val customKeyboardHeight = 260.dp + navBarDp + 16.dp
    val actualKeyboardDp = maxOf(0.dp, customKeyboardHeight - imeBottomDp)
    val keyboardAlpha = (actualKeyboardDp / customKeyboardHeight).coerceIn(0f, 1f)

    // 仅提供 Miuix 弹层所需的 Scaffold host；内容仍由手动布局控制，
    // 不恢复会改变 IME 行为的 Scaffold padding。
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = LedgerUiTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LedgerUiTheme.colorScheme.background)
                .padding(bottom = imeBottomDp),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                TopAppBar(
                    windowInsets = WindowInsets.statusBars,
                    centerComposableTitle = true,
                    title = {
                        LedgerMiuixTabRowWithContour(
                            tabs = listOf("支出", "收入"),
                            selectedTabIndex = if (isIncome) 1 else 0,
                            onTabSelected = { index ->
                                val nextIncome = index == 1
                                if (nextIncome != isIncome) {
                                    userTouchedCategory = true
                                    isIncome = nextIncome
                                    expandedParent = ""
                                    selectedSub = ""
                                }
                            },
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
                        TextButton(
                            text = "编辑",
                            onClick = onNavigateToCategoryEdit,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        )
                    },
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = HyperOs4Tokens.Shape.card,
                    ) {
                        ExpandableCategoryGrid(
                            categories = allCategories,
                            selectedCategoryName = selectedSub,
                            onCategoryClick = { subName ->
                                userTouchedCategory = true
                                selectedSub = subName
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                            isIncome = isIncome,
                            showIncomeToggle = false,
                            gridColumns = gridColumns,
                            useVerticalScroll = false,
                            expandedParent = expandedParent,
                            onExpandedParentChange = { expandedParent = it },
                            onParentDirectSelect = { parent ->
                                userTouchedCategory = true
                                expandedParent = ""
                                selectedSub = parent.name
                            },
                            onParentExpandToggle = { parent, isExpanding ->
                                userTouchedCategory = true
                                if (isExpanding && currentCategories.none { it.parentName == parent.name && it.name == selectedSub }) {
                                    selectedSub = ""
                                }
                            },
                            emptyContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "暂无类别，点击右上角编辑",
                                        style = MiuixTheme.textStyles.body2,
                                        color = LedgerUiTheme.colorScheme.outline,
                                    )
                                }
                            },
                        )
                    }
                }

                NoteSuggestionPanel(
                    suggestions = noteSuggestions,
                    onSuggestionClick = { suggestion ->
                        noteState.setTextAndPlaceCursorAtEnd(suggestion)
                    },
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 6.dp),
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    color = LedgerUiTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.7f)),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // 状态与金额汇总栏：清晰展示已选分类、具体账单日期时间与大号等宽金额
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selectedCategory != null) {
                                        LedgerUiTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    } else {
                                        LedgerUiTheme.colorScheme.surfaceVariant
                                    },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        CategoryIcon(
                                            icon = selectedCategory?.icon ?: "default_icon",
                                            name = selectedCategory?.name ?: "类",
                                            size = 18.dp,
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = selectedCategoryLabel,
                                            style = MiuixTheme.textStyles.footnote1,
                                            fontWeight = FontWeight.Medium,
                                            color = if (selectedCategory != null) {
                                                LedgerUiTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                LedgerUiTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }

                                Surface(
                                    onClick = { showDatePicker = true },
                                    shape = RoundedCornerShape(16.dp),
                                    color = LedgerUiTheme.colorScheme.surfaceVariant,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CalendarToday,
                                            contentDescription = "选择账单日期时间",
                                            modifier = Modifier.size(14.dp),
                                            tint = LedgerUiTheme.colorScheme.primary,
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = formattedBillTime,
                                            style = MiuixTheme.textStyles.footnote1.tabularNumbers(),
                                            color = LedgerUiTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "¥$amount",
                                style = MiuixTheme.textStyles.title2.tabularNumbers(),
                                fontWeight = FontWeight.Bold,
                                color = if (isIncome) {
                                    LedgerUiTheme.ledgerColors.income
                                } else {
                                    LedgerUiTheme.colorScheme.primary
                                },
                                modifier = Modifier.widthIn(min = 84.dp),
                                textAlign = TextAlign.End,
                                maxLines = 1,
                            )
                        }

                        // 独立备注输入框
                        TextField(
                            state = noteState,
                            placeholder = {
                                Text(
                                    text = "添加备注",
                                    style = MiuixTheme.textStyles.body2,
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 8.dp),
                            singleLine = true,
                            textStyle = MiuixTheme.textStyles.body1,
                        )

                        HorizontalDivider(thickness = 0.5.dp)

                        // 自定义数字键盘：严格保留 IME 绝对值相减零跳动模型与底部留空位
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(actualKeyboardDp)
                                .alpha(keyboardAlpha)
                                .clipToBounds(),
                        ) {
                            Surface(
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp,
                                shape = RoundedCornerShape(0.dp),
                                color = LedgerUiTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(customKeyboardHeight)
                                    .align(Alignment.TopCenter),
                            ) {
                                Column {
                                    CompactNumberKeyboard(
                                        onNumberClick = { num ->
                                            when {
                                                amount == "0.00" && num == "." -> amount = "0."
                                                amount == "0.00" && num == "0" -> return@CompactNumberKeyboard
                                                amount == "0.00" -> amount = num
                                                amount.contains(".") && amount.substringAfter(".").length >= 2 -> return@CompactNumberKeyboard
                                                num == "." && amount.contains(".") -> return@CompactNumberKeyboard
                                                else -> amount += num
                                            }
                                        },
                                        onDeleteClick = {
                                            if (amount.length > 1) amount = amount.dropLast(1)
                                            else amount = "0.00"
                                        },
                                        onDoneClick = { save() },
                                    )
                                    if (navBarPx > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(navBarDp)
                                                .background(LedgerUiTheme.colorScheme.surface),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            DateTimePickerDialog(
                show = showDatePicker,
                initialDate = billDate,
                onConfirm = { billDate = it; showDatePicker = false },
                onDismiss = { showDatePicker = false },
            )
        }
    }
}

@Composable
fun CompactNumberKeyboard(
    onNumberClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onDoneClick: () -> Unit,
) {
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .padding(start = 8.dp, end = 8.dp, bottom = 12.dp, top = 6.dp),
    ) {
        Column(modifier = Modifier.weight(3f)) {
            keys.forEach { row ->
                Row(modifier = Modifier.weight(1f)) {
                    row.forEach { key ->
                        KeyButton(key, Modifier.weight(1f)) { onNumberClick(key) }
                    }
                }
            }
            Row(modifier = Modifier.weight(1f)) {
                KeyButton(".", Modifier.weight(1f)) { onNumberClick(".") }
                KeyButton("0", Modifier.weight(1f)) { onNumberClick("0") }
                Spacer(modifier = Modifier.weight(1f))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            KeyButton(
                text = null,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                icon = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "删除",
                onClick = onDeleteClick,
            )
            val haptic = LocalHapticFeedback.current
            Surface(
                modifier = Modifier
                    .weight(3f)
                    .fillMaxWidth()
                    .padding(4.dp),
                shape = RoundedCornerShape(16.dp),
                color = LedgerUiTheme.colorScheme.primary,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDoneClick()
                },
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok),
                        contentDescription = "确定",
                        tint = LedgerUiTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun KeyButton(
    text: String?,
    modifier: Modifier,
    icon: ImageVector? = null,
    contentDescription: String? = text,
    onClick: () -> Unit,
) {
    KeyButton(
        text = text,
        modifier = modifier,
        painter = icon?.let { rememberVectorPainter(it) },
        contentDescription = contentDescription,
        onClick = onClick,
    )
}

@Composable
private fun KeyButton(
    text: String?,
    modifier: Modifier,
    painter: Painter?,
    contentDescription: String? = text,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = modifier.padding(4.dp),
        shape = RoundedCornerShape(12.dp),
        color = LedgerUiTheme.colorScheme.surfaceVariant,
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        tonalElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (painter != null) {
                Icon(
                    painter = painter,
                    contentDescription = contentDescription,
                    modifier = Modifier.size(22.dp),
                    tint = LedgerUiTheme.colorScheme.onSurface,
                )
            } else if (text != null) {
                Text(
                    text = text,
                    style = MiuixTheme.textStyles.title3.tabularNumbers(),
                    fontWeight = FontWeight.Medium,
                    color = LedgerUiTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

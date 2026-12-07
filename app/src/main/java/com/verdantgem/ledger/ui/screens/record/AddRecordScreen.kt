package com.verdantgem.ledger.ui.screens.record

import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.verdantgem.ledger.domain.matcher.BrandMatcher
import com.verdantgem.ledger.ui.components.CategoryIcon
import com.verdantgem.ledger.ui.components.DateTimePickerDialog
import com.verdantgem.ledger.ui.components.NoteSuggestionPanel
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTabRowWithContour
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as TextField
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixVerticalDivider as VerticalDivider
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
    // 当前版本只校准手机布局；暂不引入窗口宽度分支。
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

    val parentCategories = remember(currentCategories) {
        currentCategories.filter { it.parentName == null }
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
                val success = viewModel.saveRecord(
                    amount = amt,
                    note = note,
                    categoryName = selectedSub,
                    isIncome = isIncome,
                    billDate = billDate,
                )
                if (success) {
                    val trimmedNote = note.trim()
                    if (trimmedNote.length >= 2 && selectedSub.isNotEmpty()) {
                        viewModel.recordUserChoice(trimmedNote, selectedSub)
                    }
                    onBack()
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
        containerColor = LedgerUiTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LedgerUiTheme.colorScheme.surface)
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
                            onTabSelected = { isIncome = it == 1 },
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
                        Surface(
                            onClick = onNavigateToCategoryEdit,
                            color = Color.Transparent,
                            cornerRadius = 12.dp,
                            modifier = Modifier
                                .width(72.dp)
                                .height(40.dp),
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "编辑",
                                    color = LedgerUiTheme.colorScheme.primary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    },
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 8.dp),
                ) {
                    if (parentCategories.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("暂无类别，点击右上角编辑", color = LedgerUiTheme.colorScheme.outline, fontSize = 14.sp)
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val parentChunked = parentCategories.chunked(gridColumns)
                            parentChunked.forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    row.forEach { parent ->
                                        val subs = currentCategories.filter { it.parentName == parent.name }
                                        val hasSelectedSub = subs.any { it.name == selectedSub }
                                        Box(modifier = Modifier.weight(1f)) {
                                            CategoryItem(
                                                label = parent.name,
                                                isSelected = expandedParent == parent.name || hasSelectedSub,
                                                onClick = {
                                                    userTouchedCategory = true
                                                    if (subs.isNotEmpty()) {
                                                        if (expandedParent != parent.name) selectedSub = ""
                                                        expandedParent = if (expandedParent == parent.name) "" else parent.name
                                                    } else {
                                                        selectedSub = parent.name
                                                    }
                                                },
                                                icon = parent.icon,
                                            )
                                        }
                                    }
                                    repeat(gridColumns - row.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                                val expandedInRow = row.firstOrNull { it.name == expandedParent }
                                val subs = remember(expandedInRow, currentCategories) {
                                    if (expandedInRow != null) currentCategories.filter { it.parentName == expandedInRow.name }
                                    else emptyList()
                                }
                                // 记住最后一次非空子类别，收起动画期间内容不消失
                                var displaySubs by remember { mutableStateOf(subs) }
                                if (subs.isNotEmpty()) displaySubs = subs
                                AnimatedVisibility(
                                    visible = subs.isNotEmpty(),
                                    enter = expandVertically(tween(250, easing = FastOutSlowInEasing)) + fadeIn(tween(200)),
                                    exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing)) + fadeOut(tween(120)),
                                ) {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp),
                                        shape = RoundedCornerShape(HyperOs4Tokens.Shape.surface),
                                        color = LedgerUiTheme.colorScheme.primaryContainer.copy(alpha = 0.08f),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            val subChunked = displaySubs.chunked(gridColumns)
                                            subChunked.forEach { subRow ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    subRow.forEach { sub ->
                                                        Box(modifier = Modifier.weight(1f)) {
                                                            CategoryItem(
                                                                label = sub.name,
                                                                isSelected = selectedSub == sub.name,
                                                                onClick = { userTouchedCategory = true; selectedSub = sub.name },
                                                                icon = sub.icon,
                                                            )
                                                        }
                                                    }
                                                    repeat(gridColumns - subRow.size) {
                                                        Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                NoteSuggestionPanel(
                    suggestions = noteSuggestions,
                    onSuggestionClick = { suggestion ->
                        noteState.setTextAndPlaceCursorAtEnd(suggestion)
                    },
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 4.dp),
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    // 备注栏与数字键盘属于同一个底部输入面板；不再让上圆角
                    // 把页面底色从左右两侧露出来。
                    shape = RoundedCornerShape(0.dp),
                    color = LedgerUiTheme.colorScheme.surface,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(
                                Icons.Default.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = LedgerUiTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextField(
                            state = noteState,
                            placeholder = { Text("备注", fontSize = 14.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                        )
                        VerticalDivider(
                            modifier = Modifier
                                .height(20.dp)
                                .padding(horizontal = 6.dp),
                        )
                        Text(
                            text = amount,
                            style = MiuixTheme.textStyles.title2,
                            fontWeight = FontWeight.Bold,
                            color = LedgerUiTheme.colorScheme.primary,
                            modifier = Modifier.widthIn(min = 80.dp),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                        )
                    }
                }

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
                        // 键盘区域与按键统一使用 surface，避免数字区、底部白条
                        // 和左右圆角外露出多层灰色背景。
                        shape = RoundedCornerShape(0.dp),
                        color = LedgerUiTheme.colorScheme.surface,
                        // 占满 customKeyboardHeight，避免键盘内容结束后把
                        // 页面 surface 露在系统导航栏下方。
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
fun CategoryItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    icon: String = "default_icon",
) {
    val itemBackground by animateColorAsState(
        targetValue = if (isSelected) LedgerUiTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent,
        animationSpec = tween(150),
        label = "catItemBg",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) LedgerUiTheme.colorScheme.onPrimary else LedgerUiTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(150),
        label = "catIconTint",
    )
    val iconContainer by animateColorAsState(
        targetValue = if (isSelected) LedgerUiTheme.colorScheme.primary else LedgerUiTheme.colorScheme.surfaceVariant,
        animationSpec = tween(150),
        label = "catIconContainer",
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = itemBackground,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(8.dp),
        ) {
            CategoryIcon(
                icon = icon,
                name = label,
                size = 44.dp,
                tint = iconTint,
                containerColor = iconContainer,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                label,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) LedgerUiTheme.colorScheme.primary else LedgerUiTheme.colorScheme.onSurface,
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
            .padding(start = 8.dp, end = 8.dp, bottom = 12.dp, top = 4.dp),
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
            Surface(
                modifier = Modifier
                    .weight(3f)
                    .fillMaxWidth()
                    .padding(6.dp),
                shape = RoundedCornerShape(16.dp),
                color = LedgerUiTheme.colorScheme.primary,
                onClick = onDoneClick,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok),
                        contentDescription = "确定",
                        tint = LedgerUiTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(32.dp),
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
    Surface(
        modifier = modifier.padding(6.dp),
        shape = RoundedCornerShape(12.dp),
        color = LedgerUiTheme.colorScheme.surface,
        onClick = onClick,
        tonalElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (painter != null) {
                Icon(painter = painter, contentDescription = contentDescription, modifier = Modifier.size(22.dp))
            } else if (text != null) {
                Text(text, fontSize = 20.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

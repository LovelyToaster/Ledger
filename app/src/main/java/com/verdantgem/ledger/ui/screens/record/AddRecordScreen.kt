package com.verdantgem.ledger.ui.screens.record

import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.domain.matcher.BrandMatcher
import com.verdantgem.ledger.ui.components.DateTimePickerDialog
import com.verdantgem.ledger.ui.components.CategoryGridTile
import com.verdantgem.ledger.ui.components.NoteSuggestionMaxHeight
import com.verdantgem.ledger.ui.components.NoteSuggestionMinHeight
import com.verdantgem.ledger.ui.components.NoteSuggestionPanel
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixGlassCard
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTabRowWithContour
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextButton as TextButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as TextField
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.components.miuix.LocalLedgerGlassBackdrop
import com.verdantgem.ledger.ui.components.miuix.LocalLedgerGlassControlsEnabled
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import com.verdantgem.ledger.ui.theme.tabularNumbers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDialogDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.glassPanel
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

    val allCategories by viewModel.allCategories.collectAsStateWithLifecycle()
    val allBrandMappings by viewModel.allBrandMappings.collectAsStateWithLifecycle()
    val noteSuggestions by viewModel.noteSuggestions.collectAsStateWithLifecycle()
    val categoriesById = remember(allCategories) { allCategories.associateBy { it.id } }
    var chosenType by remember { mutableStateOf<Boolean?>(null) }
    var chosenCategoryId by remember { mutableStateOf<Long?>(null) }
    var browsingParentId by remember { mutableStateOf<Long?>(null) }
    var amount by remember { mutableStateOf(RecordAmountInput()) }
    val noteState = rememberTextFieldState("")
    val note = noteState.text.toString()
    val noteQuery = note.trim()
    var noteFocused by remember { mutableStateOf(false) }
    var dismissedNote by remember { mutableStateOf<String?>(null) }
    var billDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var showCategoryError by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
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
            viewModel.setNoteSuggestionQuery(NoteSuggestionQuery())
        }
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

    val manuallySelected = categoriesById[chosenCategoryId]
    val matchingCategories = remember(allCategories, chosenType) {
        val type = chosenType
        if (type == null) allCategories else allCategories.filter { it.isIncome == type }
    }
    val ruleMatch = remember(noteQuery, matchingCategories, allBrandMappings, manuallySelected) {
        if (manuallySelected == null) BrandMatcher.matchBest(noteQuery, matchingCategories, allBrandMappings) else null
    }
    val needsHistoryMatch = noteQuery.isNotEmpty() && manuallySelected == null && ruleMatch == null
    var historyMatchId by remember(noteQuery, chosenType, needsHistoryMatch) { mutableStateOf<Long?>(null) }
    var historyMatchReady by remember(noteQuery, chosenType, needsHistoryMatch) { mutableStateOf(!needsHistoryMatch) }
    LaunchedEffect(noteQuery, chosenType, needsHistoryMatch) {
        if (needsHistoryMatch) {
            historyMatchId = viewModel.findHistoricalNoteCategory(noteQuery, chosenType)
            historyMatchReady = true
        }
    }
    val automaticMatch = ruleMatch ?: categoriesById[historyMatchId]

    val density = LocalDensity.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val imeBottomDp = with(density) { imeBottomPx.toDp() }
    val navBarPx = maxOf(
        WindowInsets.navigationBars.getBottom(density),
        WindowInsets.navigationBarsIgnoringVisibility.getBottom(density),
    )
    val navBarDp = with(density) { navBarPx.toDp() }
    val workbenchBottomGap = HyperOs4Tokens.Spacing.recordKeyboardGap
    val customKeyboardHeight = RecordKeypadHeight + navBarDp
    val actualKeyboardDp = maxOf(0.dp, customKeyboardHeight - imeBottomDp)
    val visibleKeypadDp = minOf(RecordKeypadHeight, actualKeyboardDp)
    val keyboardAlpha = (actualKeyboardDp / customKeyboardHeight).coerceIn(0f, 1f)
    val imeVisible = imeBottomPx > 0

    val suggestionQuery = if (noteFocused && note != dismissedNote && !showDatePicker && !isSaving) {
        NoteSuggestionQuery(noteQuery, chosenType)
    } else {
        NoteSuggestionQuery()
    }
    LaunchedEffect(note) {
        if (note != dismissedNote) dismissedNote = null
    }
    LaunchedEffect(suggestionQuery) { viewModel.setNoteSuggestionQuery(suggestionQuery) }
    var displayedSuggestions by remember { mutableStateOf(emptyList<String>()) }
    val suggestions = remember(suggestionQuery, noteSuggestions, displayedSuggestions) {
        when {
            suggestionQuery.note.isEmpty() -> emptyList()
            noteSuggestions.query == suggestionQuery -> noteSuggestions.items
            else -> displayedSuggestions.filter {
                it != suggestionQuery.note && it.contains(suggestionQuery.note, ignoreCase = true)
            }
        }
    }
    LaunchedEffect(suggestionQuery, noteSuggestions) {
        when {
            suggestionQuery.note.isEmpty() -> displayedSuggestions = emptyList()
            noteSuggestions.query == suggestionQuery -> displayedSuggestions = noteSuggestions.items
        }
    }

    val selectedCategory = manuallySelected ?: automaticMatch
    val isIncome = chosenType ?: selectedCategory?.isIncome ?: false
    val browsingParent = categoriesById[browsingParentId]?.takeIf { it.isIncome == isIncome }
    val readyToSave = historyMatchReady

    fun dismissSuggestions() {
        dismissedNote = noteState.text.toString()
    }

    fun stopEditingNote() {
        dismissSuggestions()
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    LaunchedEffect(imeVisible) {
        if (!imeVisible && noteFocused) {
            dismissSuggestions()
            focusManager.clearFocus()
        }
    }
    fun goBack() {
        when {
            noteFocused -> stopEditingNote()
            browsingParent != null -> { browsingParentId = null }
            else -> onBack()
        }
    }
    BackHandler(enabled = browsingParent != null && !noteFocused && !showDatePicker) {
        browsingParentId = null
    }

    fun selectCategory(category: Category) {
        dismissSuggestions()
        chosenType = category.isIncome
        chosenCategoryId = category.id
        browsingParentId = null
        showCategoryError = false
    }

    val formattedBillTime = remember(billDate) { formatCompactBillDateTime(billDate) }
    fun save() {
        if (isSaving || !readyToSave) return
        val category = selectedCategory
        if (category == null) {
            showCategoryError = true
            return
        }
        val amt = amount.savableAmount?.toDouble() ?: return
        if (!amt.isFinite() || amt <= 0.0) return
        isSaving = true
        saveError = null
        scope.launch {
            try {
                if (viewModel.saveRecord(amt, note, category.name, category.isIncome, billDate)) {
                    if (noteQuery.length >= 2) viewModel.recordUserChoice(noteQuery, category.name)
                    onBack()
                } else {
                    saveError = "保存失败，请重试"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                saveError = "保存失败，请重试"
            } finally {
                isSaving = false
            }
        }
    }

    // Scaffold 提供原生弹窗宿主。区域高度仍由页面根据 IME 占位测量。
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = LedgerUiTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { _ ->
        val controlBackdrop = if (LocalLedgerGlassBackdrop.current != null) {
            rememberLayerBackdrop(backgroundColor = LedgerUiTheme.colorScheme.background)
        } else {
            null
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LedgerUiTheme.colorScheme.background)
                .padding(bottom = imeBottomDp),
        ) {
            CompositionLocalProvider(LocalLedgerGlassControlsEnabled provides (controlBackdrop != null)) {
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
                                    dismissSuggestions()
                                    if (nextIncome != isIncome) {
                                        chosenCategoryId = null
                                        browsingParentId = null
                                        showCategoryError = false
                                    }
                                    chosenType = nextIncome
                                },
                                modifier = Modifier.width(136.dp),
                                height = 34.dp,
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = ::goBack) {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                                    contentDescription = "返回",
                                )
                            }
                        },
                        actions = {
                            TextButton(
                                text = "编辑",
                                onClick = {
                                    stopEditingNote()
                                    onNavigateToCategoryEdit()
                                },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            )
                        },
                    )

                    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                        // Give the category header, summary and note room before expanding history.
                        val historyMaxHeight = (maxHeight - actualKeyboardDp - workbenchBottomGap - 200.dp)
                            .coerceIn(0.dp, NoteSuggestionMaxHeight)
                        val showHistory = suggestions.isNotEmpty() && historyMaxHeight >= NoteSuggestionMinHeight
                        Column(Modifier.fillMaxSize()) {
                            RecordGlassCard(
                                modifier = (if (showHistory) Modifier else Modifier.weight(1f))
                                    .fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                backdrop = controlBackdrop,
                            ) {
                                RecordCategoryBrowser(
                                    categories = allCategories,
                                    isIncome = isIncome,
                                    selectedCategory = selectedCategory,
                                    browsingParent = browsingParent,
                                    showGrid = !showHistory,
                                    showError = showCategoryError && selectedCategory == null,
                                    onBrowse = { parent ->
                                        dismissSuggestions()
                                        browsingParentId = parent?.id
                                    },
                                    onSelect = ::selectCategory,
                                )
                            }

                            if (showHistory) Spacer(Modifier.weight(1f))

                            RecordGlassCard(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                                backdrop = controlBackdrop,
                            ) {
                                NoteSuggestionPanel(
                                    suggestions = suggestions,
                                    modifier = Modifier.padding(horizontal = 14.dp).padding(top = 10.dp),
                                    maxHeight = historyMaxHeight,
                                    onSuggestionClick = { suggestion ->
                                        if (suggestion in suggestions) {
                                            dismissedNote = suggestion
                                            noteState.setTextAndPlaceCursorAtEnd(suggestion)
                                        }
                                    },
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                        onClick = {
                                            stopEditingNote()
                                            showDatePicker = true
                                        },
                                        color = Color.Transparent,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarToday,
                                                contentDescription = "选择账单日期时间",
                                                modifier = Modifier.size(15.dp),
                                                tint = LedgerUiTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = formattedBillTime,
                                                style = MiuixTheme.textStyles.main.tabularNumbers(),
                                                color = LedgerUiTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    val amountText = amount.display
                                    Text(
                                        text = if (amountText.startsWith('-')) "−¥" + amountText.drop(1) else "¥$amountText",
                                        style = MiuixTheme.textStyles.title1.tabularNumbers()
                                            .copy(fontSize = 26.sp, lineHeight = 34.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = if (isIncome) {
                                            LedgerUiTheme.ledgerColors.income
                                        } else {
                                            LedgerUiTheme.colorScheme.primary
                                        },
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.End,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                TextField(
                                    state = noteState,
                                    placeholder = { Text("添加备注", style = MiuixTheme.textStyles.body2) },
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).padding(bottom = 10.dp),
                                    singleLine = true,
                                    textStyle = MiuixTheme.textStyles.body2,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    onKeyboardAction = { stopEditingNote() },
                                    onFieldFocusChanged = { focused ->
                                        if (focused != noteFocused) {
                                            dismissSuggestions()
                                            noteFocused = focused
                                        }
                                    },
                                )
                                saveError?.let { message ->
                                    Text(
                                        text = message,
                                        modifier = Modifier.padding(horizontal = 14.dp).padding(bottom = 8.dp)
                                            .semantics { liveRegion = LiveRegionMode.Polite },
                                        color = MiuixTheme.colorScheme.error,
                                        style = MiuixTheme.textStyles.footnote1,
                                    )
                                }

                                Box(
                                    modifier = Modifier.fillMaxWidth().height(visibleKeypadDp)
                                        .alpha(keyboardAlpha).clipToBounds(),
                                ) {
                                    RecordNumberKeyboard(
                                        modifier = Modifier.fillMaxWidth()
                                            .wrapContentHeight(Alignment.Top, unbounded = true)
                                            .height(RecordKeypadHeight),
                                        selectedOperator = amount.operator,
                                        saveEnabled = amount.savableAmount != null && readyToSave && !isSaving,
                                        onNumberClick = { amount = amount.enter(it); saveError = null },
                                        onOperatorClick = { amount = amount.operate(it) },
                                        onDeleteClick = { amount = amount.backspace() },
                                        onDoneClick = ::save,
                                    )
                                }
                            }
                            Spacer(Modifier.height(workbenchBottomGap + actualKeyboardDp - visibleKeypadDp))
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

private fun Category.recordCategoryPath(): String = parentName?.let { "$it · $name" } ?: name

@Composable
private fun ColumnScope.RecordCategoryBrowser(
    categories: List<Category>,
    isIncome: Boolean,
    selectedCategory: Category?,
    browsingParent: Category?,
    showGrid: Boolean,
    showError: Boolean,
    onBrowse: (Category?) -> Unit,
    onSelect: (Category) -> Unit,
) {
    val categoriesForType = remember(categories, isIncome) { categories.filter { it.isIncome == isIncome } }
    val parents = remember(categoriesForType) { categoriesForType.filter { it.parentName == null } }
    val childrenByParent = remember(categoriesForType) { categoriesForType.groupBy { it.parentName } }
    val selectedParent = remember(parents, selectedCategory) {
        parents.firstOrNull { it.name == selectedCategory?.parentName || it.id == selectedCategory?.id }
    }
    val headerParent = browsingParent?.takeIf { showGrid }
    val browseTarget = selectedParent?.takeIf { headerParent == null && !childrenByParent[it.name].isNullOrEmpty() }
    val shownSelection = selectedCategory?.takeIf { headerParent == null || selectedParent?.id == headerParent.id }
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (headerParent == null) {
            Text("分类", style = MiuixTheme.textStyles.body2, fontWeight = FontWeight.SemiBold)
        } else {
            TextButton(
                onClick = { onBrowse(null) },
                modifier = Modifier.heightIn(min = 48.dp),
                contentPadding = PaddingValues(end = 4.dp),
            ) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MiuixTheme.colorScheme.primary,
                )
                Text("全部分类", style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.primary)
            }
        }
        Surface(
            modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
            onClick = browseTarget?.let { target -> { onBrowse(target) } },
            color = Color.Transparent,
        ) {
            Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.CenterEnd) {
                Text(
                    text = shownSelection?.recordCategoryPath() ?: headerParent?.name ?: "请选择分类",
                    textAlign = TextAlign.End,
                    style = MiuixTheme.textStyles.body2,
                    color = when {
                        showError -> MiuixTheme.colorScheme.error
                        shownSelection != null -> MiuixTheme.colorScheme.primary
                        else -> MiuixTheme.colorScheme.onSurfaceSecondary
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    // Keep the scroll positions while the history panel temporarily hides the grid.
    val parentGridState = key(isIncome) { rememberLazyGridState() }
    val childGridState = key(browsingParent?.id) { rememberLazyGridState() }
    if (!showGrid) return

    if (parents.isEmpty()) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text("暂无分类，点击右上角编辑", style = MiuixTheme.textStyles.body2)
        }
        return
    }
    val visibleCategories = if (browsingParent == null) parents else childrenByParent[browsingParent.name].orEmpty()
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        state = if (browsingParent == null) parentGridState else childGridState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(visibleCategories, key = { it.id }) { category ->
            val hasChildren = browsingParent == null && !childrenByParent[category.name].isNullOrEmpty()
            CategoryGridTile(
                label = category.name,
                isSelected = category.id == selectedCategory?.id || category.id == selectedParent?.id,
                icon = category.icon,
                onClick = { if (hasChildren) onBrowse(category) else onSelect(category) },
                iconSize = 38.dp,
            )
        }
        if (browsingParent != null) {
            item(key = browsingParent.id) {
                CategoryGridTile(
                    label = "选用大类",
                    isSelected = selectedCategory?.id == browsingParent.id,
                    icon = browsingParent.icon,
                    onClick = { onSelect(browsingParent) },
                    iconSize = 38.dp,
                )
            }
        }
    }
}


private val RecordKeypadHeight = 272.dp
private val NumberRows = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
    listOf(".", "0"),
)

@Composable
private fun RecordGlassCard(
    modifier: Modifier,
    backdrop: LayerBackdrop?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cornerRadius = HyperOs4Tokens.Shape.card
    if (backdrop == null) {
        Card(modifier = modifier, cornerRadius = cornerRadius, content = content)
    } else {
        val shape = GlassPopupDefaults.shape(cornerRadius)
        val stroke = GlassDialogDefaults.stroke()
        LedgerMiuixGlassCard(
            modifier = modifier.glassPanel(
                backdrop = backdrop,
                shape = shape,
                material = GlassDialogDefaults.material(),
                stroke = { stroke },
            ),
            cornerRadius = cornerRadius,
            content = content,
        )
    }
}

@Composable
private fun RecordNumberKeyboard(
    modifier: Modifier,
    selectedOperator: AmountOperator?,
    saveEnabled: Boolean,
    onNumberClick: (String) -> Unit,
    onOperatorClick: (AmountOperator) -> Unit,
    onDeleteClick: () -> Unit,
    onDoneClick: () -> Unit,
) {
    val colors = LedgerUiTheme.colorScheme
    Column(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        NumberRows.forEachIndexed { index, numbers ->
            Row(
                modifier = Modifier.fillMaxWidth().height(56.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                numbers.forEach { number ->
                    RecordKeyCell(Modifier.weight(1f)) {
                        RecordKey(
                            label = if (number == ".") "小数点" else number,
                            containerColor = colors.surfaceVariant,
                            onClick = { onNumberClick(number) },
                        ) {
                            if (number == ".") {
                                Box(Modifier.size(4.dp).background(colors.onSurface, CircleShape))
                            } else {
                                Text(number, style = MiuixTheme.textStyles.title2.tabularNumbers())
                            }
                        }
                    }
                }
                if (numbers.size == 2) Spacer(Modifier.weight(1f))
                RecordKeyCell(Modifier.weight(1f)) {
                    when (index) {
                        0, 1 -> {
                            val operator = if (index == 0) AmountOperator.ADD else AmountOperator.SUBTRACT
                            val selected = selectedOperator == operator
                            RecordKey(
                                label = if (index == 0) "加" else "减",
                                containerColor = if (selected) colors.primaryContainer else colors.surfaceVariant,
                                selected = selected,
                                onClick = { onOperatorClick(operator) },
                            ) {
                                Canvas(Modifier.size(24.dp)) {
                                    val tint = if (selected) colors.onPrimaryContainer else colors.primary
                                    drawLine(
                                        color = tint,
                                        start = Offset(size.width / 4, center.y),
                                        end = Offset(size.width * 3 / 4, center.y),
                                        strokeWidth = 2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )
                                    if (index == 0) drawLine(
                                        color = tint,
                                        start = Offset(center.x, size.height / 4),
                                        end = Offset(center.x, size.height * 3 / 4),
                                        strokeWidth = 2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )
                                }
                            }
                        }
                        2 -> RecordKey("退格", colors.secondaryContainer, onClick = onDeleteClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = null,
                                tint = colors.onSecondaryContainer,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        3 -> RecordKey(
                            label = "保存账单",
                            containerColor = if (saveEnabled) colors.primary else colors.surfaceVariant,
                            enabled = saveEnabled,
                            onClick = onDoneClick,
                        ) {
                            Icon(
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok),
                                contentDescription = null,
                                tint = if (saveEnabled) colors.onPrimary else colors.onSurfaceVariant,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordKeyCell(modifier: Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxHeight(), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun RecordKey(
    label: String,
    containerColor: Color,
    enabled: Boolean = true,
    selected: Boolean? = null,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val colors = LedgerUiTheme.colorScheme
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        modifier = Modifier.size(56.dp).semantics {
            contentDescription = label
            if (selected != null) this.selected = selected
        },
        shape = CircleShape,
        color = containerColor,
        contentColor = colors.onSurface,
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
    }
}

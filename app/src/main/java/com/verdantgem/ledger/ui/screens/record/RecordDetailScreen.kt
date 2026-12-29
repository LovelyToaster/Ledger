package com.verdantgem.ledger.ui.screens.record

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.data.model.Record
import com.verdantgem.ledger.data.repository.LedgerRepository
import com.verdantgem.ledger.ui.components.CategoryIcon
import com.verdantgem.ledger.ui.components.DateTimePickerDialog
import com.verdantgem.ledger.ui.components.QuickCategoryPicker
import com.verdantgem.ledger.ui.components.formatDateTime
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixAlertDialog as AlertDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixFloatingSheet
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixHorizontalDivider as HorizontalDivider
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextButton as TextButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextField as OutlinedTextField
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import com.verdantgem.ledger.ui.theme.tabularNumbers
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.Location
import top.yukonga.miuix.kmp.icon.symbol.Notes
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import javax.inject.Inject

@HiltViewModel
class RecordDetailViewModel @Inject constructor(
    private val repository: LedgerRepository,
) : ViewModel() {
    private val _record = MutableStateFlow<Record?>(null)
    val record: StateFlow<Record?> = _record

    private var currentRecordId: Long = 0

    private val _showDatePicker = MutableStateFlow(false)
    val showDatePicker: StateFlow<Boolean> = _showDatePicker

    private val _showNoteEditDialog = MutableStateFlow(false)
    val showNoteEditDialog: StateFlow<Boolean> = _showNoteEditDialog

    private val _showCategoryPicker = MutableStateFlow(false)
    val showCategoryPicker: StateFlow<Boolean> = _showCategoryPicker

    private val _showAmountEditDialog = MutableStateFlow(false)
    val showAmountEditDialog: StateFlow<Boolean> = _showAmountEditDialog

    val allCategories: StateFlow<List<Category>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun loadRecord(id: Long) {
        currentRecordId = id
        viewModelScope.launch {
            _record.value = repository.getRecordById(id)
        }
    }

    fun showDatePickerDialog() { _showDatePicker.value = true }
    fun dismissDatePicker() { _showDatePicker.value = false }

    fun showNoteEditDialog() { _showNoteEditDialog.value = true }
    fun dismissNoteEditDialog() { _showNoteEditDialog.value = false }

    fun showCategoryPickerDialog() { _showCategoryPicker.value = true }
    fun dismissCategoryPickerDialog() { _showCategoryPicker.value = false }

    fun showAmountEditDialog() { _showAmountEditDialog.value = true }
    fun dismissAmountEditDialog() { _showAmountEditDialog.value = false }

    private val editFailures = Channel<Unit>(Channel.CONFLATED)
    val editFailure = editFailures.receiveAsFlow()

    fun updateBillDate(newDate: Long) = saveEdit(_showDatePicker) { id ->
        repository.updateRecordBillDate(id, newDate)
    }

    fun updateNote(newNote: String) = saveEdit(_showNoteEditDialog) { id ->
        repository.updateRecordNote(id, newNote)
    }

    fun updateCategory(categoryName: String) {
        val category = allCategories.value.find { it.name == categoryName } ?: return
        saveEdit(_showCategoryPicker) { id ->
            repository.updateRecordCategory(id, category.id, category.name)
        }
    }

    fun updateAmount(newAmount: Double) = saveEdit(_showAmountEditDialog) { id ->
        repository.updateRecordAmount(id, newAmount)
    }

    private fun saveEdit(dialog: MutableStateFlow<Boolean>, update: suspend (Long) -> Unit) {
        val id = currentRecordId
        viewModelScope.launch {
            try {
                update(id)
                _record.value = repository.getRecordById(id)
                dialog.value = false
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                editFailures.trySend(Unit)
            }
        }
    }
}

@Composable
fun RecordDetailScreen(
    recordId: Long,
    onBack: () -> Unit,
    viewModel: RecordDetailViewModel = hiltViewModel(),
) {
    val record by viewModel.record.collectAsState()
    val allCategories by viewModel.allCategories.collectAsState()
    val showDatePicker by viewModel.showDatePicker.collectAsState()
    val showNoteEditDialog by viewModel.showNoteEditDialog.collectAsState()
    val showCategoryPicker by viewModel.showCategoryPicker.collectAsState()
    val showAmountEditDialog by viewModel.showAmountEditDialog.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(viewModel, context) {
        viewModel.editFailure.collect {
            Toast.makeText(context, "保存失败，请重试", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(recordId) {
        viewModel.loadRecord(recordId)
    }

    val currentRecord = record

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("账单详情") },
                titleText = "账单详情",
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
        if (currentRecord != null) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp),
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        // 类别
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            val cat = allCategories.find { it.name == currentRecord.categoryName }
                            val displayName = if (cat?.parentName != null) {
                                "${cat.parentName}-${cat.name}"
                            } else {
                                currentRecord.categoryName
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                CategoryIcon(
                                    icon = cat?.icon ?: "default_icon",
                                    name = cat?.name ?: currentRecord.categoryName,
                                    size = 40.dp,
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "类别",
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = LedgerUiTheme.colorScheme.outline,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = displayName,
                                        style = MiuixTheme.textStyles.body1,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                            DetailEditAction(
                                onClick = { viewModel.showCategoryPickerDialog() },
                                contentDescription = "修改类别",
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 0.5.dp)

                        // 金额
                        val isIncome = allCategories.find { it.name == currentRecord.categoryName }?.isIncome == true
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            DetailItem(
                                icon = Icons.Default.ShoppingCart,
                                label = "金额",
                                value = "${if (isIncome) "+ " else "- "}\uFFE5${String.format("%.2f", currentRecord.amount)}",
                                valueColor = if (isIncome) LedgerUiTheme.colorScheme.primary else LedgerUiTheme.colorScheme.error,
                                modifier = Modifier.weight(1f),
                            )
                            DetailEditAction(
                                onClick = { viewModel.showAmountEditDialog() },
                                contentDescription = "修改金额",
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 0.5.dp)

                        // 账单时间
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            DetailItem(
                                icon = Icons.Default.CalendarToday,
                                label = "账单时间",
                                value = formatDateTime(currentRecord.date),
                                modifier = Modifier.weight(1f),
                            )
                            DetailEditAction(
                                onClick = { viewModel.showDatePickerDialog() },
                                contentDescription = "修改账单时间",
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 0.5.dp)
                        DetailItem(
                            icon = Icons.Default.CalendarToday,
                            label = "记录时间",
                            value = formatDateTime(currentRecord.createdAt),
                            iconTint = LedgerUiTheme.colorScheme.outline,
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 0.5.dp)
                        DetailItem(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Location),
                            label = "记录地点",
                            value = currentRecord.address.ifEmpty { "暂无位置数据" },
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 0.5.dp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            DetailItem(
                                painter = rememberSymbolPainter(MiuixIcons.Symbol.Notes),
                                label = "备注",
                                value = currentRecord.note.ifEmpty { "无备注" },
                                modifier = Modifier.weight(1f),
                            )
                            DetailEditAction(
                                onClick = { viewModel.showNoteEditDialog() },
                                contentDescription = "修改备注",
                            )
                        }
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("未找到该账单记录")
            }
        }
        if (currentRecord != null) {
            DateTimePickerDialog(
                show = showDatePicker,
                initialDate = currentRecord.date,
                onConfirm = { viewModel.updateBillDate(it) },
                onDismiss = { viewModel.dismissDatePicker() },
            )
        }

        val noteState = rememberTextFieldState(currentRecord?.note.orEmpty())
        LaunchedEffect(showNoteEditDialog, currentRecord?.id, currentRecord?.note) {
            if (showNoteEditDialog) {
                noteState.setTextAndPlaceCursorAtEnd(currentRecord?.note.orEmpty())
            }
        }
        AlertDialog(
            show = showNoteEditDialog && currentRecord != null,
            onDismissRequest = { viewModel.dismissNoteEditDialog() },
            title = { Text("编辑备注") },
            text = {
                OutlinedTextField(
                    state = noteState,
                    label = { Text("备注") },
                    modifier = Modifier.fillMaxWidth(),
                    lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = 4),
                )
            },
            confirmText = "保存",
            onConfirm = { viewModel.updateNote(noteState.text.toString()) },
            dismissText = "取消",
            onDismissClick = { viewModel.dismissNoteEditDialog() },
        )

        if (currentRecord != null) {
            val currentCat = allCategories.find { it.name == currentRecord.categoryName }
            LedgerMiuixFloatingSheet(
                show = showCategoryPicker,
                title = "选择分类",
                endAction = {
                    TextButton(onClick = { viewModel.dismissCategoryPickerDialog() }) {
                        Text("完成")
                    }
                },
                backgroundColor = LedgerUiTheme.colorScheme.surface,
                onDismissRequest = { viewModel.dismissCategoryPickerDialog() },
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    QuickCategoryPicker(
                        categories = allCategories,
                        selectedCategory = currentRecord.categoryName,
                        effectiveCategory = currentCat,
                        onCategoryChange = { name ->
                            viewModel.updateCategory(name)
                        },
                    )
                }
            }
        }

        val amountState = rememberTextFieldState(currentRecord?.amount?.toString().orEmpty())
        LaunchedEffect(showAmountEditDialog, currentRecord?.id, currentRecord?.amount) {
            if (showAmountEditDialog) {
                amountState.setTextAndPlaceCursorAtEnd(currentRecord?.amount?.toString().orEmpty())
            }
        }
        val parsedAmount = amountState.text.toString().toDoubleOrNull()
        val amountError = amountState.text.isNotEmpty() && (parsedAmount == null || parsedAmount <= 0)
        AlertDialog(
            show = showAmountEditDialog && currentRecord != null,
            onDismissRequest = { viewModel.dismissAmountEditDialog() },
            title = { Text("编辑金额") },
            text = {
                OutlinedTextField(
                    state = amountState,
                    label = { Text("金额") },
                    supportingText = { if (amountError) Text("请输入有效的正数金额") },
                    isError = amountError,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            },
            confirmText = "保存",
            onConfirm = {
                if (parsedAmount != null && parsedAmount > 0) {
                    viewModel.updateAmount(parsedAmount)
                }
            },
            dismissText = "取消",
            onDismissClick = { viewModel.dismissAmountEditDialog() },
            confirmEnabled = parsedAmount != null && parsedAmount > 0,
        )
    }
}

@Composable
private fun DetailEditAction(
    onClick: () -> Unit,
    contentDescription: String,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier,
        backgroundColor = Color.Transparent,
        cornerRadius = 12.dp,
        minWidth = 40.dp,
        minHeight = 40.dp,
    ) {
        Icon(
            painter = rememberSymbolPainter(MiuixIcons.Symbol.Edit),
            contentDescription = contentDescription,
            modifier = Modifier.size(18.dp),
            tint = LedgerUiTheme.colorScheme.primary,
        )
    }
}

@Composable
fun DetailItem(
    icon: ImageVector,
    label: String,
    value: String,
    iconTint: Color = LedgerUiTheme.colorScheme.primary,
    valueColor: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
) {
    DetailItem(
        painter = rememberVectorPainter(icon),
        label = label,
        value = value,
        iconTint = iconTint,
        valueColor = valueColor,
        modifier = modifier,
    )
}

@Composable
fun DetailItem(
    painter: Painter,
    label: String,
    value: String,
    iconTint: Color = LedgerUiTheme.colorScheme.primary,
    valueColor: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = painter,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = iconTint,
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = label,
                style = MiuixTheme.textStyles.footnote1,
                color = LedgerUiTheme.colorScheme.outline,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MiuixTheme.textStyles.body1.tabularNumbers(),
                fontWeight = FontWeight.Medium,
                color = if (valueColor != Color.Unspecified) valueColor else Color.Unspecified,
            )
        }
    }
}

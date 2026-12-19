package com.verdantgem.ledger.ui.screens.statistics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.data.model.Record
import com.verdantgem.ledger.ui.components.CategoryIcon
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCircularProgressIndicator as CircularProgressIndicator
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixLinearProgressIndicator as LinearProgressIndicator
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CategoryRecordsScreen(
    viewModel: CategoryRecordsViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onNavigateToRecordDetail: (Long) -> Unit,
) {
    val pagingItems = viewModel.pagedItems.collectAsLazyPagingItems()
    val allCategories by viewModel.allCategories.collectAsState()
    val dateFormat = SimpleDateFormat("MM-dd HH:mm", Locale.US)
    val listState = rememberLazyListState()
    val isListScrolled by remember {
        derivedStateOf { listState.canScrollBackward }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = viewModel.categoryName,
                        fontWeight = FontWeight.Bold,
                    )
                },
                titleText = viewModel.categoryName,
                isContentScrolled = isListScrolled,
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                            contentDescription = "返回",
                        )
                    }
                },
                windowInsets = WindowInsets.statusBars,
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        if (pagingItems.loadState.refresh is LoadState.Loading && pagingItems.itemCount == 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else if (pagingItems.itemCount == 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text("暂无记录", color = LedgerUiTheme.colorScheme.outline)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = padding.calculateBottomPadding() + 8.dp,
                ),
            ) {
                items(pagingItems.itemCount) { index ->
                    val record = pagingItems[index]
                    if (record != null) {
                        CategoryRecordItem(
                            record = record,
                            categories = allCategories,
                            dateFormat = dateFormat,
                            onClick = { onNavigateToRecordDetail(record.id) },
                        )
                    }
                }

                if (pagingItems.loadState.append is LoadState.Loading) {
                    item {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryRecordItem(
    record: Record,
    categories: List<Category>,
    dateFormat: SimpleDateFormat,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = LedgerUiTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val cat = categories.firstOrNull { it.name == record.categoryName }
            if (cat != null) {
                CategoryIcon(icon = cat.icon, name = cat.name, size = 28.dp)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.note.ifBlank { "无备注" },
                    fontWeight = FontWeight.Medium,
                    style = MiuixTheme.textStyles.body1,
                )
                Text(
                    text = dateFormat.format(Date(record.date)),
                    style = MiuixTheme.textStyles.footnote2,
                    color = LedgerUiTheme.colorScheme.outline,
                )
            }
            val isIncome = categories.find { it.name == record.categoryName }?.isIncome == true
            Text(
                text = "${if (isIncome) "+ " else "- "}\uFFE5${String.format("%.2f", record.amount)}",
                fontWeight = FontWeight.Bold,
                color = if (isIncome) LedgerUiTheme.colorScheme.primary else LedgerUiTheme.colorScheme.error,
            )
        }
    }
}

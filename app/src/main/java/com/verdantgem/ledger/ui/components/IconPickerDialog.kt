package com.verdantgem.ledger.ui.components
import com.verdantgem.ledger.ui.theme.LedgerUiTheme

import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixFloatingSheet
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixFloatingSheetHeader
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextButton as TextButton
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun IconPickerDialog(
    show: Boolean = true,
    currentIcon: String,
    categoryName: String,
    onIconSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val allKeys = remember {
        listOf("") + ICON_MAP.keys.sorted()
    }

    LedgerMiuixFloatingSheet(
        show = show,
        backgroundColor = LedgerUiTheme.colorScheme.surface,
        enableWindowDim = true,
        onDismissRequest = onDismiss,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                LedgerMiuixFloatingSheetHeader(
                    title = "选择图标",
                    endAction = {
                        TextButton(onClick = onDismiss) {
                            Text("取消")
                        }
                    },
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                ) {
                    items(allKeys) { key ->
                        val isNoIcon = key.isEmpty()
                        val isSelected = if (isNoIcon) {
                            currentIcon == "default_icon" || currentIcon !in ICON_MAP
                        } else {
                            currentIcon == key
                        }

                        Surface(
                            onClick = {
                                if (isNoIcon) {
                                    onIconSelected("default_icon")
                                } else {
                                    onIconSelected(key)
                                }
                                onDismiss()
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) {
                                LedgerUiTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            } else {
                                Color.Transparent
                            },
                            modifier = Modifier.padding(2.dp),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(6.dp),
                            ) {
                                if (isNoIcon) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(LedgerUiTheme.colorScheme.surfaceVariant, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = categoryName.take(1),
                                            color = LedgerUiTheme.colorScheme.onSurfaceVariant,
                                            style = MiuixTheme.textStyles.title3,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "无图标",
                                        style = MiuixTheme.textStyles.footnote2,
                                        color = if (isSelected) {
                                            LedgerUiTheme.colorScheme.primary
                                        } else {
                                            LedgerUiTheme.colorScheme.onSurfaceVariant
                                        },
                                        textAlign = TextAlign.Center,
                                    )
                                } else {
                                    CategoryIcon(
                                        icon = key,
                                        name = key,
                                        size = 48.dp
                                    )
                                }
                            }
                        }
                    }
                }

            }
        }
}

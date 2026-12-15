package com.verdantgem.ledger.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import top.yukonga.miuix.kmp.basic.Icon
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.verdantgem.ledger.ui.components.miuix.LocalLedgerGlassControlsEnabled
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically

/**
 * 记账输入框上方的历史备注补全面板。
 * 只负责展示和回调选择结果，数据查询由对应 ViewModel 完成。
 */
@Composable
fun NoteSuggestionPanel(
    suggestions: List<String>,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var displayedSuggestions by remember { mutableStateOf(suggestions) }
    val glassControlsEnabled = LocalLedgerGlassControlsEnabled.current
    val panelShape = RoundedCornerShape(20.dp)
    LaunchedEffect(suggestions) {
        if (suggestions.isNotEmpty()) {
            displayedSuggestions = suggestions
        }
    }

    AnimatedVisibility(
        visible = suggestions.isNotEmpty(),
        enter = fadeIn(tween(180)) + expandVertically(
            animationSpec = tween(220),
            expandFrom = Alignment.Bottom
        ),
        exit = fadeOut(tween(140)) + shrinkVertically(
            animationSpec = tween(180),
            shrinkTowards = Alignment.Bottom
        )
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .animateContentSize(tween(180))
                .clip(panelShape),
            shape = panelShape,
            color = MiuixTheme.colorScheme.surfaceContainer.copy(
                alpha = if (glassControlsEnabled) 0.92f else 1f,
            ),
            border = BorderStroke(0.75.dp, MiuixTheme.colorScheme.dividerLine),
            shadowElevation = if (glassControlsEnabled) 0.dp else 2.dp,
        ) {
            Column {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MiuixTheme.colorScheme.onSurfaceSecondary
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "历史备注",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceSecondary
                    )
                }

                LazyColumn(
                    modifier = Modifier.heightIn(max = 220.dp),
                    contentPadding = PaddingValues(bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(displayedSuggestions, key = { it }) { suggestion ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0f),
                            onClick = { onSuggestionClick(suggestion) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = suggestion,
                                    modifier = Modifier.fillMaxWidth(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MiuixTheme.textStyles.body2,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

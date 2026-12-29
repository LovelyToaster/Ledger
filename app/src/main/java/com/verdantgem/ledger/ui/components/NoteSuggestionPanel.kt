package com.verdantgem.ledger.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal val NoteSuggestionMinHeight = 54.dp
internal val NoteSuggestionMaxHeight = 258.dp

/**
 * 记账输入框上方的历史备注补全面板。
 * 只负责展示和回调选择结果，数据查询由对应 ViewModel 完成。
 */
@Composable
fun NoteSuggestionPanel(
    suggestions: List<String>,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    maxHeight: Dp = NoteSuggestionMaxHeight,
) {
    var displayedSuggestions by remember { mutableStateOf(suggestions) }
    LaunchedEffect(suggestions) {
        if (suggestions.isNotEmpty()) {
            displayedSuggestions = suggestions
        }
    }

    AnimatedVisibility(
        visible = suggestions.isNotEmpty() && maxHeight >= NoteSuggestionMinHeight,
        enter = fadeIn(tween(180)) + expandVertically(
            animationSpec = tween(220),
            expandFrom = Alignment.Bottom,
        ),
        exit = fadeOut(tween(140)) + shrinkVertically(
            animationSpec = tween(180),
            shrinkTowards = Alignment.Bottom,
        ),
    ) {
        NoteSuggestionCard(
            suggestions = displayedSuggestions,
            onSuggestionClick = onSuggestionClick,
            modifier = modifier.fillMaxWidth().heightIn(max = maxHeight).animateContentSize(tween(180)),
            showHeader = maxHeight >= 92.dp,
        )
    }
}

@Composable
private fun NoteSuggestionCard(
    suggestions: List<String>,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier,
    showHeader: Boolean = true,
) {
    val colors = LedgerUiTheme.colorScheme
    Surface(
        modifier = modifier,
        cornerRadius = HyperOs4Tokens.Shape.dialog,
        color = colors.surfaceVariant,
        contentColor = colors.onSurface,
    ) {
        Column {
            if (showHeader) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = colors.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "历史备注",
                        style = MiuixTheme.textStyles.footnote1,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 220.dp),
                contentPadding = PaddingValues(bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                items(suggestions, key = { it }) { suggestion ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                        contentColor = colors.onSurface,
                        onClick = { onSuggestionClick(suggestion) },
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = suggestion,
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

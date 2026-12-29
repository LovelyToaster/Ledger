package com.verdantgem.ledger.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTabRowWithContour
import com.verdantgem.ledger.ui.components.miuix.LocalLedgerGlassControlsEnabled
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 供快速记账和账单分类选择弹窗使用的可展开类别网格。
 *
 * 所有父类别统一显示为等大网格项（默认 4 列）：
 * - 有子类别的父类别：点击展开/收起子类别区域
 * - 无子类别的父类别（仅大类）：点击直接选中
 */
@Composable
fun ExpandableCategoryGrid(
    categories: List<Category>,
    selectedCategoryName: String,
    onCategoryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    isIncome: Boolean = false,
    onIsIncomeChange: ((Boolean) -> Unit)? = null,
    showIncomeToggle: Boolean = true,
    gridColumns: Int = 4,
    maxHeight: Dp? = null,
    useVerticalScroll: Boolean = true,
    expandedParent: String? = null,
    onExpandedParentChange: ((String) -> Unit)? = null,
    onParentDirectSelect: ((Category) -> Unit)? = null,
    onParentExpandToggle: ((Category, Boolean) -> Unit)? = null,
    emptyContent: (@Composable () -> Unit)? = null,
    revealSelectedCategory: Boolean = false,
) {
    val glassControlsEnabled = LocalLedgerGlassControlsEnabled.current
    val currentCategories = remember(categories, isIncome) {
        categories.filter { it.isIncome == isIncome }
    }
    val parentCategories = remember(currentCategories) {
        currentCategories.filter { it.parentName == null }
    }
    var internalExpandedParent by remember { mutableStateOf("") }
    val activeExpandedParent = expandedParent ?: internalExpandedParent
    val setExpandedParent: (String) -> Unit = { next ->
        if (onExpandedParentChange != null) {
            onExpandedParentChange(next)
        } else {
            internalExpandedParent = next
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (showIncomeToggle && onIsIncomeChange != null) {
            LedgerMiuixTabRowWithContour(
                tabs = listOf("支出", "收入"),
                selectedTabIndex = if (isIncome) 1 else 0,
                onTabSelected = { onIsIncomeChange(it == 1) },
                modifier = Modifier
                    .width(136.dp)
                    .align(Alignment.CenterHorizontally),
                height = 32.dp,
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (parentCategories.isEmpty()) {
            if (emptyContent != null) {
                emptyContent()
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "暂无分类",
                        style = MiuixTheme.textStyles.body2,
                        color = LedgerUiTheme.colorScheme.outline,
                    )
                }
            }
            return@Column
        }

        val containerModifier = Modifier
            .fillMaxWidth()
            .let { base -> if (maxHeight != null) base.heightIn(max = maxHeight) else base }
            .let { base -> if (useVerticalScroll) base.verticalScroll(rememberScrollState()) else base }

        Column(
            modifier = containerModifier,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val parentChunked = parentCategories.chunked(gridColumns)
            parentChunked.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { parent ->
                        val subs = remember(currentCategories, parent.name) {
                            currentCategories.filter { it.parentName == parent.name }
                        }
                        val hasSelectedSub = subs.any { it.name == selectedCategoryName }
                        Box(modifier = Modifier.weight(1f)) {
                            CategoryGridTile(
                                label = parent.name,
                                isSelected = activeExpandedParent == parent.name ||
                                    hasSelectedSub ||
                                    selectedCategoryName == parent.name,
                                modifier = Modifier.revealSelection(revealSelectedCategory && selectedCategoryName == parent.name),
                                onClick = {
                                    if (subs.isNotEmpty()) {
                                        val isExpanding = activeExpandedParent != parent.name
                                        val nextParent = if (isExpanding) parent.name else ""
                                        setExpandedParent(nextParent)
                                        onParentExpandToggle?.invoke(parent, isExpanding)
                                    } else {
                                        if (onParentDirectSelect != null) {
                                            onParentDirectSelect(parent)
                                        } else {
                                            onCategoryClick(parent.name)
                                        }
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

                val expandedInRow = row.firstOrNull { it.name == activeExpandedParent }
                val subs = remember(expandedInRow, currentCategories) {
                    if (expandedInRow != null) {
                        currentCategories.filter { it.parentName == expandedInRow.name }
                    } else {
                        emptyList()
                    }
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
                            .padding(top = 2.dp),
                        shape = RoundedCornerShape(HyperOs4Tokens.Shape.surface),
                        color = if (glassControlsEnabled) {
                            MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.56f)
                        } else {
                            MiuixTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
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
                                            CategoryGridTile(
                                                label = sub.name,
                                                isSelected = selectedCategoryName == sub.name,
                                                modifier = Modifier.revealSelection(
                                                    revealSelectedCategory && selectedCategoryName == sub.name &&
                                                        !transition.isRunning,
                                                ),
                                                onClick = { onCategoryClick(sub.name) },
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

@Composable
private fun Modifier.revealSelection(reveal: Boolean): Modifier {
    if (!reveal) return this
    val requester = remember { BringIntoViewRequester() }
    var placed by remember { mutableStateOf(false) }
    LaunchedEffect(placed) {
        if (placed) requester.bringIntoView()
    }
    return bringIntoViewRequester(requester).onPlaced { placed = true }
}

/** 统一分类宫格单项瓦片：清晰选中态边框与主色图标容器，遵循校准后的 footnote2 排版。 */
@Composable
fun CategoryGridTile(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: String = "default_icon",
    iconSize: Dp = 42.dp,
) {
    val glassControlsEnabled = LocalLedgerGlassControlsEnabled.current
    val itemBackground by animateColorAsState(
        targetValue = if (isSelected) {
            LedgerUiTheme.colorScheme.primaryContainer.copy(
                alpha = if (glassControlsEnabled) 0.52f else 0.45f,
            )
        } else {
            Color.Transparent
        },
        animationSpec = tween(150),
        label = "catTileBg",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) {
            LedgerUiTheme.colorScheme.onPrimary
        } else {
            LedgerUiTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(150),
        label = "catTileIconTint",
    )
    val iconContainer by animateColorAsState(
        targetValue = if (isSelected) {
            LedgerUiTheme.colorScheme.primary
        } else {
            LedgerUiTheme.colorScheme.surfaceVariant.copy(
                alpha = if (glassControlsEnabled) 0.48f else 1f,
            )
        },
        animationSpec = tween(150),
        label = "catTileIconContainer",
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = itemBackground,
        border = if (isSelected) {
            BorderStroke(1.dp, LedgerUiTheme.colorScheme.primary.copy(alpha = 0.45f))
        } else {
            null
        },
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
        ) {
            CategoryIcon(
                icon = icon,
                name = label,
                size = iconSize,
                tint = iconTint,
                containerColor = iconContainer,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MiuixTheme.textStyles.footnote2,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) {
                    LedgerUiTheme.colorScheme.primary
                } else {
                    LedgerUiTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

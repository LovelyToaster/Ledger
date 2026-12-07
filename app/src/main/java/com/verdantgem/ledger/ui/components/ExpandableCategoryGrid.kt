package com.verdantgem.ledger.ui.components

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
import androidx.compose.foundation.verticalScroll
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTabRowWithContour
import com.verdantgem.ledger.ui.components.miuix.LocalLedgerGlassControlsEnabled
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface as Surface
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 可展开的类别网格选择器——与 AddRecordScreen 使用相同的交互模型。
 *
 * 所有父类别统一显示为等大网格项（默认 4 列）：
 * - 有子类别的父类别：点击展开/收起子类别区域
 * - 无子类别的父类别（仅大类）：点击直接选中
 *
 * 调用方负责管理 isIncome 状态（外部传入）。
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
) {
    val glassControlsEnabled = LocalLedgerGlassControlsEnabled.current
    val currentCategories = remember(categories, isIncome) {
        categories.filter { it.isIncome == isIncome }
    }
    val parentCategories = remember(currentCategories) {
        currentCategories.filter { it.parentName == null }
    }
    var expandedParent by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxWidth()) {
        if (showIncomeToggle && onIsIncomeChange != null) {
            LedgerMiuixTabRowWithContour(
                tabs = listOf("支出", "收入"),
                selectedTabIndex = if (isIncome) 1 else 0,
                onTabSelected = { onIsIncomeChange(it == 1) },
                modifier = Modifier
                    .width(120.dp)
                    .align(Alignment.CenterHorizontally),
                height = 32.dp,
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        val scrollModifier = if (maxHeight != null) {
            Modifier.heightIn(max = maxHeight)
        } else {
            Modifier
        }

        Column(
            modifier = scrollModifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val parentChunked = parentCategories.chunked(gridColumns)
            parentChunked.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { parent ->
                        val subs = currentCategories.filter { it.parentName == parent.name }
                        val hasSelectedSub = subs.any { it.name == selectedCategoryName }
                        Box(modifier = Modifier.weight(1f)) {
                            CategoryItem(
                                label = parent.name,
                                isSelected = expandedParent == parent.name ||
                                    hasSelectedSub ||
                                    (subs.isEmpty() && selectedCategoryName == parent.name),
                                onClick = {
                                    if (subs.isNotEmpty()) {
                                        expandedParent = if (expandedParent == parent.name) "" else parent.name
                                    } else {
                                        onCategoryClick(parent.name)
                                    }
                                },
                                icon = parent.icon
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
                    exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing)) + fadeOut(tween(120))
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        shape = RoundedCornerShape(HyperOs4Tokens.Shape.surface),
                        color = MiuixTheme.colorScheme.surfaceContainer.copy(
                            alpha = if (glassControlsEnabled) 0.58f else 0.72f,
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val subChunked = displaySubs.chunked(gridColumns)
                            subChunked.forEach { subRow ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    subRow.forEach { sub ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            CategoryItem(
                                                label = sub.name,
                                                isSelected = selectedCategoryName == sub.name,
                                                onClick = { onCategoryClick(sub.name) },
                                                icon = sub.icon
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
private fun CategoryItem(label: String, isSelected: Boolean, onClick: () -> Unit, icon: String = "default_icon") {
    val glassControlsEnabled = LocalLedgerGlassControlsEnabled.current
    val itemBackground by animateColorAsState(
        targetValue = if (isSelected) {
            MiuixTheme.colorScheme.surfaceVariant.copy(
                alpha = if (glassControlsEnabled) 0.64f else HyperOs4Tokens.Surface.selectedItemAlpha,
            )
        } else {
            Color.Transparent
        },
        animationSpec = tween(150),
        label = "catItemBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) MiuixTheme.colorScheme.onSurfaceContainer else MiuixTheme.colorScheme.onSurfaceSecondary,
        animationSpec = tween(150),
        label = "catIconTint"
    )
    val iconContainer by animateColorAsState(
        targetValue = if (isSelected) {
            MiuixTheme.colorScheme.surfaceContainer.copy(
                alpha = if (glassControlsEnabled) 0.72f else 1f,
            )
        } else {
            MiuixTheme.colorScheme.surfaceVariant.copy(
                alpha = if (glassControlsEnabled) 0.38f else 1f,
            )
        },
        animationSpec = tween(150),
        label = "catIconContainer"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(HyperOs4Tokens.Shape.surface),
        color = itemBackground,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(8.dp)
        ) {
            CategoryIcon(
                icon = icon,
                name = label,
                size = 44.dp,
                tint = iconTint,
                containerColor = iconContainer
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                label,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MiuixTheme.colorScheme.onSurfaceContainer else MiuixTheme.colorScheme.onSurface
            )
        }
    }
}

package com.verdantgem.ledger.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixSurface
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 统一的两段式切换胶囊（支出/收入等），带选中色过渡动画。
 * 替代 StatisticsScreen 的 CompactToggle 和 AddRecordScreen 顶栏的手写切换。
 */
@Composable
fun SegmentedToggle(
    leftLabel: String,
    rightLabel: String,
    isRightSelected: Boolean,
    onSelect: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 28.dp,
    segmentMinWidth: Dp = 48.dp,
    fontSize: TextUnit = 11.sp,
    fillWidth: Boolean = false,
) {
    val widthModifier = if (fillWidth) {
        Modifier.fillMaxWidth()
    } else {
        Modifier.wrapContentWidth()
    }
    LedgerMiuixSurface(
        modifier = modifier
            .height(height)
            .then(widthModifier),
        cornerRadius = height / 2,
        // HyperOS4 的紧凑切换只绘制选中胶囊，未选中区域保持页面底色，
        // 避免整个标题栏/明细行被一层灰色外壳撑满。
        color = Color.Transparent,
        contentColor = MiuixTheme.colorScheme.onSurfaceSecondary,
    ) {
        Row(
            modifier = if (fillWidth) Modifier.fillMaxSize() else Modifier.wrapContentWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToggleSegment(
                modifier = if (fillWidth) Modifier.weight(1f) else Modifier,
                label = leftLabel,
                selected = !isRightSelected,
                onClick = { onSelect(false) },
                height = height,
                minWidth = segmentMinWidth,
                fontSize = fontSize
            )
            ToggleSegment(
                modifier = if (fillWidth) Modifier.weight(1f) else Modifier,
                label = rightLabel,
                selected = isRightSelected,
                onClick = { onSelect(true) },
                height = height,
                minWidth = segmentMinWidth,
                fontSize = fontSize
            )
        }
    }
}

@Composable
private fun ToggleSegment(
    modifier: Modifier = Modifier,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    height: Dp,
    minWidth: Dp,
    fontSize: TextUnit,
) {
    val background by animateColorAsState(
        targetValue = if (selected) MiuixTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(150),
        label = "segmentBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MiuixTheme.colorScheme.onPrimary
                      else MiuixTheme.colorScheme.onSurfaceSecondary,
        animationSpec = tween(150),
        label = "segmentFg"
    )
    LedgerMiuixSurface(
        onClick = { if (!selected) onClick() },
        modifier = modifier
            .padding(2.dp)
            .defaultMinSize(minWidth = minWidth)
            .fillMaxHeight(),
        cornerRadius = (height - 4.dp) / 2,
        color = background,
        contentColor = contentColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = fontSize,
                color = contentColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

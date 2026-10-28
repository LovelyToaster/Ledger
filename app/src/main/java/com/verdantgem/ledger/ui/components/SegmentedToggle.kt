package com.verdantgem.ledger.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Original compact dimensions with one sliding indicator and no click indication. */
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
    val labels = remember(leftLabel, rightLabel) { listOf(leftLabel, rightLabel) }
    val labelStyle = MiuixTheme.textStyles.main.copy(fontSize = fontSize)
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    // Match the original minimum width and allow large-font labels to grow.
    val textWidth = remember(labels, labelStyle, textMeasurer, density) {
        val boldStyle = labelStyle.copy(fontWeight = FontWeight.Bold)
        val widthPx = labels.maxOf { textMeasurer.measure(it, boldStyle, maxLines = 1).size.width }
        with(density) { widthPx.toDp() }
    }
    val naturalSegmentWidth = maxOf(segmentMinWidth, textWidth + 16.dp)
    val widthModifier = if (fillWidth) Modifier.fillMaxWidth()
        else Modifier.width((naturalSegmentWidth + 4.dp) * 2)

    BoxWithConstraints(
        modifier = modifier
            .then(widthModifier)
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(MiuixTheme.colorScheme.surfaceContainer)
            .padding(2.dp),
    ) {
        val gap = 4.dp
        val segmentWidth = ((maxWidth - gap) / 2).coerceAtLeast(0.dp)
        val indicatorOffset by animateDpAsState(
            targetValue = if (isRightSelected) segmentWidth + gap else 0.dp,
            animationSpec = tween(200),
            label = "incomeSelectionOffset",
        )
        // A single opaque indicator slides beneath the labels. No overlapping fades.
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .background(
                    MiuixTheme.colorScheme.surfaceVariant,
                    RoundedCornerShape((height - 4.dp) / 2),
                ),
        )
        Row(
            modifier = Modifier.fillMaxSize().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            labels.forEachIndexed { index, label ->
                val selected = isRightSelected == (index == 1)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(
                            selected = selected,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { if (!selected) onSelect(index == 1) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = labelStyle,
                        color = if (selected) MiuixTheme.colorScheme.onSurface
                            else MiuixTheme.colorScheme.onSurfaceSecondary,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

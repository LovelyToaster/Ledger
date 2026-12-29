package com.verdantgem.ledger.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * HyperOS 4 visual calibration tokens used by the Miuix adapter layer.
 *
 * These values describe geometry and motion only. Ledger's income/expense
 * colors remain in [LedgerColors] so business meaning is not mixed with the
 * visual surface system.
 */
object HyperOs4Tokens {
    object Shape {
        val surface: Dp = 20.dp
        val card: Dp = 24.dp
        val dialog: Dp = 28.dp
        val bottomSheet: Dp = 32.dp
        val capsule: Dp = 999.dp
    }

    object Spacing {
        val pageHorizontal: Dp = 16.dp
        // Keep the detached HyperOS-style bar slightly shorter than the page width.
        val floatingBarHorizontal: Dp = 32.dp
        val floatingBarVertical: Dp = 2.dp
        val modalHorizontal: Dp = 16.dp
        val recordKeyboardGap: Dp = 16.dp
    }

    object Elevation {
        val floatingBar: Dp = 4.dp
    }

    object Surface {
        const val floatingBarAlpha: Float = 0.90f
        const val floatingBarBorderAlpha: Float = 0.10f
        const val selectedItemAlpha: Float = 0.92f
    }

    object Motion {
        const val selectionDurationMillis: Int = 220
    }
}

package com.verdantgem.ledger.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * 记账语义色 —— 收入/支出等财务语义色不跟随动态取色，
 * 保证"绿=收入、红=支出"的语义在任何壁纸主题下都一致。
 * 亮/暗两套色值分别针对浅色/深色背景校准对比度。
 */
@Immutable
data class LedgerColors(
    val income: Color,
    val expense: Color,
    val newItem: Color,
)

val LightLedgerColors = LedgerColors(
    income = Color(0xFF2E7D32),
    expense = Color(0xFFC62828),
    newItem = Color(0xFF1565C0),
)

val DarkLedgerColors = LedgerColors(
    income = Color(0xFF81C784),
    expense = Color(0xFFEF9A9A),
    newItem = Color(0xFF90CAF9),
)

val LocalLedgerColors = staticCompositionLocalOf { LightLedgerColors }

val MaterialTheme.ledgerColors: LedgerColors
    @Composable get() = LocalLedgerColors.current

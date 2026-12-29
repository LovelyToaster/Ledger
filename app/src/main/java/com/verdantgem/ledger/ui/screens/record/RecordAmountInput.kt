package com.verdantgem.ledger.ui.screens.record

import java.math.BigDecimal

internal enum class AmountOperator(val label: String) {
    ADD("+"),
    SUBTRACT("−"),
}

/** The active operation uses exact decimal arithmetic until the repository save boundary. */
internal data class RecordAmountInput(
    private val digits: String = "",
    private val left: BigDecimal = ZERO,
    val operator: AmountOperator? = null,
) {
    private val result: BigDecimal
        get() {
            val right = digits.toBigDecimalOrNull() ?: ZERO
            return when (operator) {
                AmountOperator.ADD -> left + right
                AmountOperator.SUBTRACT -> left - right
                null -> right
            }
        }

    val display: String
        get() = if (operator == null) digits.ifEmpty { "0.00" } else result.setScale(2).toPlainString()

    val savableAmount: BigDecimal?
        get() = result.takeIf { it.signum() > 0 && (operator == null || digits.isNotEmpty()) }?.setScale(2)

    fun enter(key: String): RecordAmountInput = when {
        key == "." && "." !in digits -> copy(digits = digits.ifEmpty { "0" } + ".")
        key == "." || ("." in digits && digits.substringAfter('.').length == 2) -> this
        digits == "0" -> copy(digits = key)
        else -> copy(digits = digits + key)
    }

    fun operate(next: AmountOperator): RecordAmountInput =
        if (digits.isEmpty() && operator == null) this
        else RecordAmountInput(left = result, operator = next)

    fun backspace(): RecordAmountInput =
        if (digits.isEmpty() && operator != null) RecordAmountInput(digits = left.setScale(2).toPlainString())
        else copy(digits = digits.dropLast(1).removeSuffixIfSign())

    private fun String.removeSuffixIfSign(): String = if (this == "-") "" else this

    private companion object {
        val ZERO = BigDecimal("0.00")
    }
}

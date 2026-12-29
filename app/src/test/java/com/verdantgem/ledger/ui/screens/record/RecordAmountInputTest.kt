package com.verdantgem.ledger.ui.screens.record

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class RecordAmountInputTest {
    @Test
    fun chainedOperationsUseExactCents() {
        val result = RecordAmountInput().type("0.10").operate(AmountOperator.ADD)
            .type("0.20").operate(AmountOperator.SUBTRACT).type("0.03")

        assertEquals("0.27", result.display)
        assertEquals(BigDecimal("0.27"), result.savableAmount)
    }

    @Test
    fun incompleteAndNonpositiveResultsCannotBeSaved() {
        val pending = RecordAmountInput().type("5").operate(AmountOperator.SUBTRACT)

        assertNull(pending.savableAmount)
        assertNull(pending.type("5").savableAmount)
        assertEquals("-1.00", pending.type("6").display)
        assertNull(pending.type("6").savableAmount)
        assertEquals(BigDecimal("5.00"), pending.type("0").savableAmount)
    }

    @Test
    fun backspaceFirstEditsTheOperandThenCancelsTheOperation() {
        val pending = RecordAmountInput().type("28.50").operate(AmountOperator.ADD)
        val edited = pending.type("6").backspace()

        assertEquals(AmountOperator.ADD, edited.operator)
        assertNull(edited.savableAmount)
        assertEquals("28.50", edited.backspace().display)
        assertNull(edited.backspace().operator)
    }

    @Test
    fun operatorCanBeReplacedAndDecimalsAreLimitedToTwoDigits() {
        val result = RecordAmountInput().type("2.00").operate(AmountOperator.ADD)
            .operate(AmountOperator.SUBTRACT).type("0.123")

        assertEquals("1.88", result.display)
    }

    private fun RecordAmountInput.type(value: String): RecordAmountInput =
        value.fold(this) { amount, key -> amount.enter(key.toString()) }
}

package com.verdantgem.ledger.ui.components

import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixDateTimePickerDialog
import androidx.compose.runtime.Composable
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DateTimePickerDialog(
    show: Boolean = true,
    initialDate: Long,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    LedgerMiuixDateTimePickerDialog(
        show = show,
        initialDate = initialDate,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

fun formatDateTime(millis: Long, pattern: String = "yyyy-MM-dd HH:mm"): String {
    val sdf = SimpleDateFormat(pattern, Locale.getDefault())
    return sdf.format(Date(millis))
}

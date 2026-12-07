package ie.atu.mystuff.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatMoney(value: Double): String = String.format(Locale.UK, "%.2f EUR", value)

fun formatDate(millis: Long): String = SimpleDateFormat("d MMM yyyy", Locale.UK).format(Date(millis))

fun formatDateTime(millis: Long): String =
    SimpleDateFormat("d MMM yyyy HH:mm", Locale.UK).format(Date(millis))

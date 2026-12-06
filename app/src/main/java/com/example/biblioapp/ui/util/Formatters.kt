package com.example.biblioapp.ui.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val shortDateFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es-ES"))

private val longDateFormatter =
    DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-ES"))

fun LocalDate.formatShort(): String = format(shortDateFormatter)

fun LocalDate.formatLong(): String = format(longDateFormatter)

fun initialsOf(name: String): String {
    val words = name.trim().split(' ').filter { it.isNotBlank() }
    if (words.isEmpty()) return "?"
    return words.take(2).joinToString("") { it.first().uppercase() }
}

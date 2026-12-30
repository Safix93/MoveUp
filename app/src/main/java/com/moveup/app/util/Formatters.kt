package com.moveup.app.util

import com.moveup.app.i18n.I18n
import com.moveup.app.i18n.Lang
import com.moveup.app.i18n.tr
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/** Locale de formatage (français ou anglais selon la langue de l'app). */
private val LOC: Locale get() = I18n.locale

/** Nombre sans zéros inutiles : 50 → "50", 52.5 → "52,5" (FR) ou "52.5" (EN). */
fun formatNumber(value: Double, maxDecimals: Int = 2): String {
    val bd = BigDecimal.valueOf(value).setScale(maxDecimals, RoundingMode.HALF_UP).stripTrailingZeros()
    val plain = if (bd.scale() < 0) bd.setScale(0).toPlainString() else bd.toPlainString()
    return if (I18n.lang == Lang.FR) plain.replace('.', ',') else plain
}

/** Charge : "50 kg", "52,5 kg". */
fun formatWeight(kg: Double): String = formatNumber(kg) + " kg"

/** Écart de charge signé : "+5 kg", "−2,5 kg". */
fun formatWeightDelta(kg: Double): String = when {
    kg > 0 -> "+" + formatWeight(kg)
    kg < 0 -> "−" + formatWeight(-kg)
    else -> "0 kg"
}

/** Volume (séries × répétitions × charge) : "8 450 kg" ou "12,4 t". */
fun formatVolume(kg: Double): String =
    if (kg >= 10_000) formatNumber(kg / 1000, 1) + " t"
    else String.format(LOC, "%,d kg", kg.toLong())

/** Analyse "50", "52,5" ou "52.5" → kg. Renvoie null si invalide (max 2 décimales, 0 à 1000 kg). */
fun parseWeight(input: String): Double? {
    val cleaned = input.trim().replace(" ", "").replace(',', '.')
    if (cleaned.isEmpty() || cleaned.count { it == '.' } > 1) return null
    val value = cleaned.toBigDecimalOrNull() ?: return null
    if (value.scale() > 2 || value.signum() < 0 || value > BigDecimal(1000)) return null
    return value.toDouble()
}

/** Charge → texte d'un champ de saisie. */
fun weightToInput(kg: Double): String = formatNumber(kg)

fun LocalDate.formatDay(): String {
    val today = LocalDate.now()
    return when (this) {
        today -> tr("Aujourd'hui", "Today")
        today.minusDays(1) -> tr("Hier", "Yesterday")
        else -> format(DateTimeFormatter.ofPattern("d MMM yyyy", LOC))
    }
}

/** "lundi 29 décembre" → "Lundi 29 décembre". */
fun LocalDate.formatWeekday(): String {
    val pattern = if (I18n.lang == Lang.EN) "EEEE d MMMM" else "EEEE d MMMM"
    val text = format(DateTimeFormatter.ofPattern(if (year == LocalDate.now().year) pattern else "$pattern yyyy", LOC))
    return text.replaceFirstChar { it.titlecase(LOC) }
}

fun LocalDate.formatLong(): String = format(DateTimeFormatter.ofPattern("d MMMM yyyy", LOC))

fun LocalDate.formatShort(): String = format(DateTimeFormatter.ofPattern("d MMM", LOC)).removeSuffix(".")

fun YearMonth.labelLong(): String =
    month.getDisplayName(TextStyle.FULL, LOC).replaceFirstChar { it.titlecase(LOC) } + " " + year

/** Pluriel simple : plural(3, "séance", "séances"). */
fun plural(n: Int, one: String, many: String): String = if (n > 1) many else one

package com.verdia.app.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object DateUtils {
    private val zone: ZoneId get() = ZoneId.systemDefault()
    private val es = Locale("es", "ES")
    private val dateTime = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", es)
    private val date = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", es)

    fun toLocalDate(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    fun formatDateTime(millis: Long): String = Instant.ofEpochMilli(millis).atZone(zone).format(dateTime)

    fun formatDate(millis: Long): String = Instant.ofEpochMilli(millis).atZone(zone).format(date)

    /** "hoy", "ayer", "hace 3 días", "mañana", "en 4 días"... */
    fun relative(millis: Long): String {
        val days = ChronoUnit.DAYS.between(LocalDate.now(zone), toLocalDate(millis))
        return when {
            days == 0L -> "hoy"
            days == -1L -> "ayer"
            days == 1L -> "mañana"
            days < 0 -> "hace ${-days} días"
            else -> "en $days días"
        }
    }

    /** Etiqueta corta del día de la semana: L, M, X, J, V, S, D. */
    fun weekdayLetter(date: LocalDate): String =
        listOf("L", "M", "X", "J", "V", "S", "D")[date.dayOfWeek.value - 1]
}

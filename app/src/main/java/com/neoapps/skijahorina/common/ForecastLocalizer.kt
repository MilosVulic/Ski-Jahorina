package com.neoapps.skijahorina.common

import dev.b3nedikt.app_locale.AppLocale
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

object ForecastLocalizer {

    private val dayAliases: Map<String, DayOfWeek> = buildMap {
        fun alias(name: String, day: DayOfWeek) {
            put(name.lowercase(Locale.ROOT), day)
        }

        alias("monday", DayOfWeek.MONDAY)
        alias("mon", DayOfWeek.MONDAY)
        alias("montag", DayOfWeek.MONDAY)
        alias("mo", DayOfWeek.MONDAY)
        alias("ponedeljak", DayOfWeek.MONDAY)
        alias("ponedjeljak", DayOfWeek.MONDAY)
        alias("pon", DayOfWeek.MONDAY)
        alias("понедельник", DayOfWeek.MONDAY)
        alias("пн", DayOfWeek.MONDAY)

        alias("tuesday", DayOfWeek.TUESDAY)
        alias("tue", DayOfWeek.TUESDAY)
        alias("tues", DayOfWeek.TUESDAY)
        alias("dienstag", DayOfWeek.TUESDAY)
        alias("di", DayOfWeek.TUESDAY)
        alias("utorak", DayOfWeek.TUESDAY)
        alias("uto", DayOfWeek.TUESDAY)
        alias("вторник", DayOfWeek.TUESDAY)
        alias("вт", DayOfWeek.TUESDAY)

        alias("wednesday", DayOfWeek.WEDNESDAY)
        alias("wed", DayOfWeek.WEDNESDAY)
        alias("mittwoch", DayOfWeek.WEDNESDAY)
        alias("mi", DayOfWeek.WEDNESDAY)
        alias("sreda", DayOfWeek.WEDNESDAY)
        alias("srijeda", DayOfWeek.WEDNESDAY)
        alias("sri", DayOfWeek.WEDNESDAY)
        alias("среда", DayOfWeek.WEDNESDAY)
        alias("ср", DayOfWeek.WEDNESDAY)

        alias("thursday", DayOfWeek.THURSDAY)
        alias("thu", DayOfWeek.THURSDAY)
        alias("thur", DayOfWeek.THURSDAY)
        alias("thurs", DayOfWeek.THURSDAY)
        alias("donnerstag", DayOfWeek.THURSDAY)
        alias("do", DayOfWeek.THURSDAY)
        alias("cetvrtak", DayOfWeek.THURSDAY)
        alias("četvrtak", DayOfWeek.THURSDAY)
        alias("čet", DayOfWeek.THURSDAY)
        alias("cet", DayOfWeek.THURSDAY)
        alias("четвртак", DayOfWeek.THURSDAY)
        alias("чт", DayOfWeek.THURSDAY)

        alias("friday", DayOfWeek.FRIDAY)
        alias("fri", DayOfWeek.FRIDAY)
        alias("freitag", DayOfWeek.FRIDAY)
        alias("fr", DayOfWeek.FRIDAY)
        alias("petak", DayOfWeek.FRIDAY)
        alias("pet", DayOfWeek.FRIDAY)
        alias("пятница", DayOfWeek.FRIDAY)
        alias("пт", DayOfWeek.FRIDAY)

        alias("saturday", DayOfWeek.SATURDAY)
        alias("sat", DayOfWeek.SATURDAY)
        alias("samstag", DayOfWeek.SATURDAY)
        alias("sa", DayOfWeek.SATURDAY)
        alias("subota", DayOfWeek.SATURDAY)
        alias("sub", DayOfWeek.SATURDAY)
        alias("суббота", DayOfWeek.SATURDAY)
        alias("сб", DayOfWeek.SATURDAY)

        alias("sunday", DayOfWeek.SUNDAY)
        alias("sun", DayOfWeek.SUNDAY)
        alias("sonntag", DayOfWeek.SUNDAY)
        alias("so", DayOfWeek.SUNDAY)
        alias("nedelja", DayOfWeek.SUNDAY)
        alias("ned", DayOfWeek.SUNDAY)
        alias("воскресенье", DayOfWeek.SUNDAY)
        alias("вс", DayOfWeek.SUNDAY)
    }

    fun localizeDay(rawDay: String): String {
        val trimmed = rawDay.trim()
        if (trimmed.isEmpty()) return trimmed

        val normalized = trimmed.lowercase(AppLocale.desiredLocale)
        val dayOfWeek = dayAliases[normalized]
            ?: dayAliases[normalized.take(3)]
            ?: dayAliases[normalized.replace(".", "")]
        if (dayOfWeek != null) {
            return dayOfWeek.getDisplayName(TextStyle.FULL, AppLocale.desiredLocale)
        }
        return trimmed
    }
}

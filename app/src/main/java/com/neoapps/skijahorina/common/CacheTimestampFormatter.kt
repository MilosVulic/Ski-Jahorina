package com.neoapps.skijahorina.common

import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

object CacheTimestampFormatter {

    private val displayFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    private val displayWithDateFormatter =
        DateTimeFormatter.ofPattern("d MMM · HH:mm", Locale.getDefault())

    fun formatForDisplay(raw: String?): String? {
        val dateTime = parse(raw) ?: return null
        val zone = ZoneId.systemDefault()
        val local = dateTime.atZone(zone).toLocalDateTime()
        val today = LocalDateTime.now(zone).toLocalDate()
        return if (local.toLocalDate() == today) {
            local.format(displayFormatter)
        } else {
            local.format(displayWithDateFormatter)
        }
    }

    fun parse(raw: String?): Instant? {
        if (raw.isNullOrBlank()) return null
        return try {
            Instant.parse(raw)
        } catch (_: DateTimeParseException) {
            try {
                OffsetDateTime.parse(raw).toInstant()
            } catch (_: DateTimeParseException) {
                try {
                    LocalDateTime.parse(raw).atZone(ZoneId.systemDefault()).toInstant()
                } catch (_: DateTimeParseException) {
                    null
                }
            }
        }
    }

    /** Prefer the freshest timestamp so a just-finished refresh doesn't show a stale API scrape time. */
    fun bestTimestamp(apiUpdatedAt: String?, localFetchTime: String?): String? {
        val apiInstant = parse(apiUpdatedAt)
        val localInstant = parse(localFetchTime)
        val chosen = when {
            apiInstant != null && localInstant != null ->
                if (localInstant.isAfter(apiInstant)) localInstant else apiInstant
            localInstant != null -> localInstant
            apiInstant != null -> apiInstant
            else -> return null
        }
        val zone = ZoneId.systemDefault()
        val local = chosen.atZone(zone).toLocalDateTime()
        val today = LocalDateTime.now(zone).toLocalDate()
        return if (local.toLocalDate() == today) {
            local.format(displayFormatter)
        } else {
            local.format(displayWithDateFormatter)
        }
    }
}

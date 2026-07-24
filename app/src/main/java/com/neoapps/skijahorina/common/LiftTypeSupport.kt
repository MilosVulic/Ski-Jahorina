package com.neoapps.skijahorina.common

import com.neoapps.skijahorina.R

enum class LiftCategory {
    GONDOLA,
    CHAIR_6,
    CHAIR_4,
    CHAIR_2,
    TBAR,
}

object LiftTypeSupport {

    fun categoryOf(type: String, name: String = ""): LiftCategory {
        val combined = normalize("$type $name")
        return when {
            combined.contains("gondola") || combined.contains("cabin") -> LiftCategory.GONDOLA
            isSixSeat(combined) -> LiftCategory.CHAIR_6
            isTwoSeat(combined) -> LiftCategory.CHAIR_2
            isFourSeat(combined) -> LiftCategory.CHAIR_4
            combined.contains("chair") || combined.contains("seat") || combined.contains("sed") ->
                LiftCategory.CHAIR_4
            else -> LiftCategory.TBAR
        }
    }

    fun iconRes(type: String, name: String = ""): Int = when (categoryOf(type, name)) {
        LiftCategory.GONDOLA -> R.drawable.ic_gondola
        LiftCategory.CHAIR_6 -> R.drawable.ic_sestosed
        LiftCategory.CHAIR_4 -> R.drawable.ic_cetvorosed
        LiftCategory.CHAIR_2 -> R.drawable.ic_dvosed
        LiftCategory.TBAR -> R.drawable.ic_tbar
    }

    fun backgroundRes(type: String, name: String = ""): Int = when (categoryOf(type, name)) {
        LiftCategory.GONDOLA -> R.drawable.bg_lift_icon_gondola
        LiftCategory.CHAIR_6, LiftCategory.CHAIR_4, LiftCategory.CHAIR_2 ->
            R.drawable.bg_lift_icon_chair
        LiftCategory.TBAR -> R.drawable.bg_lift_icon_tbar
    }

    fun tintRes(type: String, name: String = ""): Int = when (categoryOf(type, name)) {
        LiftCategory.GONDOLA -> R.color.liftIconGondolaTint
        LiftCategory.CHAIR_6, LiftCategory.CHAIR_4, LiftCategory.CHAIR_2 ->
            R.color.liftIconChairTint
        LiftCategory.TBAR -> R.color.liftIconTbarTint
    }

    fun displayNameRes(type: String, name: String = ""): Int = when (categoryOf(type, name)) {
        LiftCategory.GONDOLA -> R.string.ski_lift_gondola
        LiftCategory.CHAIR_6 -> R.string.ski_lift_6_seat
        LiftCategory.CHAIR_4 -> R.string.ski_lift_4_seat
        LiftCategory.CHAIR_2 -> R.string.ski_lift_2_seat
        LiftCategory.TBAR -> R.string.ski_lift_t_bar
    }

    fun formatOpeningHours(hours: String): String {
        val trimmed = hours.trim()
        if (trimmed.isBlank()) return ""
        val normalized = trimmed.replace(Regex("\\s*-\\s*"), " - ")
        if (normalized.contains(" - ")) return normalized
        if (trimmed.length >= 11) {
            val from = trimmed.substring(0, 5)
            val to = trimmed.substring(trimmed.length - 5)
            return "$from - $to"
        }
        return trimmed
    }

    private fun normalize(type: String): String =
        type.lowercase()
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()

    private fun isSixSeat(t: String): Boolean =
        t.contains("6 seat") || t.contains("6 chair") ||
            t.contains("sestosjed") || t.contains("šestosjed") ||
            t.contains("sestosed") || t.contains("šestosed") ||
            Regex("\\b6\\b").containsMatchIn(t)

    private fun isTwoSeat(t: String): Boolean =
        t.contains("2 seat") || t.contains("2 chair") || t.contains("dvosjed") ||
            Regex("\\b2\\b").containsMatchIn(t)

    private fun isFourSeat(t: String): Boolean =
        t.contains("4 seat") || t.contains("4 chair") || t.contains("cetvorosjed") ||
            t.contains("četvorosjed") || t.contains("cetvorosed") || t.contains("četvorosed") ||
            t.contains("quad") || Regex("\\b4\\b").containsMatchIn(t)
}

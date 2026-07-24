package com.neoapps.skijahorina.features.skicenter.lifts

import com.neoapps.skijahorina.common.LiftTypeSupport

object LiftDataNormalizer {

    private const val DEFAULT_WINTER_HOURS = "09:00 - 16:00"

    fun normalize(lifts: List<LiftInfo>): List<LiftInfo> {
        if (lifts.isEmpty()) return lifts

        val fallbackHours = lifts
            .map { LiftTypeSupport.formatOpeningHours(it.openingHours) }
            .firstOrNull { it.isNotBlank() }
            ?: DEFAULT_WINTER_HOURS

        return lifts.map { lift ->
            val formatted = LiftTypeSupport.formatOpeningHours(lift.openingHours)
            if (formatted.isNotBlank()) {
                lift.copy(openingHours = formatted)
            } else {
                lift.copy(openingHours = fallbackHours)
            }
        }
    }

    fun displayHours(lift: LiftInfo): String =
        LiftTypeSupport.formatOpeningHours(lift.openingHours)
}

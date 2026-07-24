package com.neoapps.skijahorina.features.skicenter.data.legacy

import com.neoapps.skijahorina.features.skicenter.lifts.LiftInfo
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

object PeakVisorLiftParser {

    fun parse(html: String): List<LiftInfo> {
        val document = Jsoup.parse(html)
        val defaultHours = parseResortWinterHours(document.html())
        return document.select("div.lift").mapNotNull { lift ->
            val liftName = lift.select("div.lift-name span").text().trim()
            if (liftName.isEmpty()) return@mapNotNull null

            val liftType = hrefFragment(lift.select("div.lift-type use").first())
            val status = parseStatus(lift)
            val liftWorkingHours = lift.select("div.lift-opening-hours span").text().trim()
                .ifBlank { defaultHours }

            LiftInfo(liftName, liftType, status, liftWorkingHours)
        }
    }

    private fun parseResortWinterHours(html: String): String {
        val match = Regex(""""winterHours"\s*:\s*"([^"]+)"""").find(html) ?: return ""
        return match.groupValues[1].trim().replace("-", " - ")
    }

    private fun parseStatus(lift: Element): String {
        val statusImg = lift.select("div.lift-icn-status img").first()
        if (statusImg != null) {
            val src = statusImg.attr("src").trim()
            if (src.isNotEmpty()) return mapStatusToken(src)
            val alt = statusImg.attr("alt").trim()
            if (alt.isNotEmpty()) return mapStatusToken(alt)
        }

        val statusUse = lift.select(
            "div.lift-details-info:has(div.lift-details-info__header:contains(Status)) use"
        ).first()
        if (statusUse != null) {
            return mapStatusToken(hrefFragment(statusUse))
        }

        val statusText = lift.select(
            "div.lift-details-info:has(div.lift-details-info__header:contains(Status)) div.lift-details-info__content"
        ).text().trim()
        if (statusText.isNotEmpty()) {
            return mapStatusToken(statusText)
        }

        return "unknown"
    }

    private fun mapStatusToken(raw: String): String {
        val normalized = raw.trim().lowercase()
        return when {
            normalized.contains("open") -> "/img/resorts/lift-status-open.svg"
            normalized.contains("close") -> "/img/resorts/lift-status-close.svg"
            normalized.contains("waiting") || normalized.contains("hold") || normalized == "unknown" -> "unknown"
            else -> raw
        }
    }

    private fun hrefFragment(use: Element?): String {
        if (use == null) return ""
        val href = use.attr("href").ifBlank { use.attr("xlink:href") }
        if (href.isBlank()) return ""
        val hash = href.lastIndexOf('#')
        return if (hash >= 0) href.substring(hash + 1) else href
    }
}

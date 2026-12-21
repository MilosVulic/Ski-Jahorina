package com.neoapps.skijahorina.common

object LiftDisplayName {

    private val markPrefix = Regex("^\\(\\d+\\)\\s*")

    fun forHubSnapshot(rawName: String): String = rawName.replace(markPrefix, "").trim()
}

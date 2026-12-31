package com.pasa.musicplayer.domain

object HomeTab {
    const val ROUTE = "home"
    const val IDLE_MS = 3 * 60 * 1000L

    fun shouldOpenHome(lastLeftAtMs: Long, nowMs: Long, idleMs: Long = IDLE_MS): Boolean {
        if (lastLeftAtMs <= 0L) return true
        return nowMs - lastLeftAtMs >= idleMs
    }

    fun openHomeWhenReturning(stoppedAtMs: Long, nowMs: Long): Boolean = false

    fun startRoute(
        lastTab: String,
        lastLeftAtMs: Long,
        nowMs: Long,
        knownRoutes: Set<String>,
        fallback: String,
        startTabMode: String = StartTabMode.LAST,
        idleMs: Long = IDLE_MS,
    ): String {
        if (StartTabMode.normalize(startTabMode) == StartTabMode.HOME) return ROUTE
        if (shouldOpenHome(lastLeftAtMs, nowMs, idleMs)) return ROUTE
        return lastTab.takeIf { it in knownRoutes } ?: fallback
    }
}

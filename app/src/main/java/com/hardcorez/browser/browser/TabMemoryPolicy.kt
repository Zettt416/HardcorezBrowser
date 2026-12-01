package com.hardcorez.browser.browser

data class TabMemoryCandidate(
    val id: String,
    val lastAccessedAt: Long,
    val isOpen: Boolean,
    val isHibernated: Boolean,
)

/**
 * Menentukan tab latar belakang terlama yang ditidurkan untuk menjaga pemakaian RAM tetap ringan.
 */
object TabMemoryPolicy {
    const val DEFAULT_MAX_LIVE_TABS = 4

    fun selectTabIdsToHibernate(
        candidates: List<TabMemoryCandidate>,
        activeTabId: String,
        maxLiveTabs: Int = DEFAULT_MAX_LIVE_TABS,
    ): List<String> {
        val cap = maxLiveTabs.coerceAtLeast(1)
        val liveTabs = candidates.filter { it.isOpen && !it.isHibernated }
        val excess = liveTabs.size - cap
        if (excess <= 0) return emptyList()

        return liveTabs
            .asSequence()
            .filter { it.id != activeTabId }
            .sortedBy { it.lastAccessedAt }
            .take(excess)
            .map { it.id }
            .toList()
    }
}

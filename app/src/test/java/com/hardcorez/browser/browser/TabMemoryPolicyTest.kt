package com.hardcorez.browser.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TabMemoryPolicyTest {
    @Test
    fun selectTabIdsToHibernate_returnsEmptyWithinBudget() {
        val candidates = listOf(
            TabMemoryCandidate("t1", 1L, isOpen = true, isHibernated = false),
            TabMemoryCandidate("t2", 2L, isOpen = true, isHibernated = false),
            TabMemoryCandidate("t3", 3L, isOpen = true, isHibernated = false),
            TabMemoryCandidate("t4", 4L, isOpen = true, isHibernated = false),
        )
        val result = TabMemoryPolicy.selectTabIdsToHibernate(
            candidates = candidates,
            activeTabId = "t4",
            maxLiveTabs = 4,
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun selectTabIdsToHibernate_evictsOldestAndProtectsActiveTab() {
        val candidates = listOf(
            TabMemoryCandidate("t_active", 1L, isOpen = true, isHibernated = false),
            TabMemoryCandidate("t_old", 2L, isOpen = true, isHibernated = false),
            TabMemoryCandidate("t_mid", 5L, isOpen = true, isHibernated = false),
            TabMemoryCandidate("t_new1", 8L, isOpen = true, isHibernated = false),
            TabMemoryCandidate("t_new2", 9L, isOpen = true, isHibernated = false),
            TabMemoryCandidate("t_already_sleeping", 0L, isOpen = false, isHibernated = true),
        )
        val result = TabMemoryPolicy.selectTabIdsToHibernate(
            candidates = candidates,
            activeTabId = "t_active",
            maxLiveTabs = 4,
        )
        assertEquals(listOf("t_old"), result)
    }

    @Test
    fun selectTabIdsToHibernate_evictsAllBackgroundWhenCapIsOne() {
        val candidates = listOf(
            TabMemoryCandidate("t1", 10L, isOpen = true, isHibernated = false),
            TabMemoryCandidate("t2", 20L, isOpen = true, isHibernated = false),
            TabMemoryCandidate("t3", 30L, isOpen = true, isHibernated = false),
        )
        val result = TabMemoryPolicy.selectTabIdsToHibernate(
            candidates = candidates,
            activeTabId = "t3",
            maxLiveTabs = 1,
        )
        assertEquals(listOf("t1", "t2"), result)
    }
}

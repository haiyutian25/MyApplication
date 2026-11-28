package com.example.myapplication.domain.rule

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * The version rule on its own: it is a pure function, so nothing here needs Android, a repository,
 * or a dispatcher.
 */
class VersionRuleTest {

    @Test
    fun `a higher minor version is newer`() {
        assertTrue(isVersionNewer(latest = "1.1.0", current = "1.0.0"))
    }

    @Test
    fun `a higher patch version is newer`() {
        assertTrue(isVersionNewer(latest = "1.0.1", current = "1.0.0"))
    }

    @Test
    fun `the same version is not newer`() {
        assertFalse(isVersionNewer(latest = "1.0.0", current = "1.0.0"))
    }

    @Test
    fun `a lower version is not newer`() {
        assertFalse(isVersionNewer(latest = "0.9.9", current = "1.0.0"))
    }

    @Test
    fun `a longer version compares by the parts it has`() {
        assertTrue(isVersionNewer(latest = "0.2", current = "0.1.9"))
    }

    @Test
    fun `a pre-release of the same version is not newer than its release`() {
        assertFalse(isVersionNewer(latest = "1.0.0", current = "1.0.0-beta.2"))
    }

    @Test
    fun `a blank version is never newer`() {
        assertFalse(isVersionNewer(latest = "", current = "1.0.0"))
        assertFalse(isVersionNewer(latest = "1.0.0", current = ""))
    }

    @Test
    fun `a leading v is ignored`() {
        assertTrue(isVersionNewer(latest = "v1.2.0", current = "v1.1.0"))
    }
}

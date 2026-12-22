package com.amora.rpb

import com.amora.rpb.data.PerformanceProfile
import org.junit.Assert.assertEquals
import org.junit.Test

class PerformanceProfileTest {
    @Test fun allProfilesHaveUserFacingDescriptions() {
        assertEquals(4, PerformanceProfile.entries.size)
        PerformanceProfile.entries.forEach { assert(it.title.isNotBlank() && it.description.isNotBlank()) }
    }
}

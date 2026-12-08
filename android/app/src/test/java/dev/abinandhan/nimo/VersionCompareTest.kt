package dev.abinandhan.nimo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionCompareTest {
    @Test
    fun equalVersionsCompareToZero() {
        assertEquals(0, AssistantRepo.compareVersions("1.2.0", "1.2.0"))
        assertEquals(0, AssistantRepo.compareVersions("1.0", "1.0.0"))
    }

    @Test
    fun newerVersionsComparePositive() {
        assertTrue(AssistantRepo.compareVersions("1.10.0", "1.9.9") > 0)
        assertTrue(AssistantRepo.compareVersions("2.0.0", "1.99.99") > 0)
        assertTrue(AssistantRepo.compareVersions("1.2.1", "1.2.0") > 0)
    }

    @Test
    fun olderVersionsCompareNegative() {
        assertTrue(AssistantRepo.compareVersions("1.1.0", "1.2.0") < 0)
        assertTrue(AssistantRepo.compareVersions("0.9", "1.0") < 0)
    }

    @Test
    fun malformedSegmentsAreTreatedAsZero() {
        assertEquals(0, AssistantRepo.compareVersions("1.x.0", "1.0.0"))
        assertTrue(AssistantRepo.compareVersions("1.0.1", "1.0") > 0)
    }
}

package dev.abinandhan.nimo

import org.junit.Assert.assertEquals
import org.junit.Test

class SuggestionsStatusTest {
    @Test
    fun knownStatusesMapToLabels() {
        assertEquals("Under review", SuggestionsRepo.statusLabel("under_review"))
        assertEquals("Planned", SuggestionsRepo.statusLabel("planned"))
        assertEquals("In progress", SuggestionsRepo.statusLabel("in_progress"))
        assertEquals("Released", SuggestionsRepo.statusLabel("released"))
        assertEquals("Not planned", SuggestionsRepo.statusLabel("not_planned"))
    }

    @Test
    fun unknownStatusFallsBackToUnderReview() {
        assertEquals("Under review", SuggestionsRepo.statusLabel(""))
        assertEquals("Under review", SuggestionsRepo.statusLabel("garbage"))
    }
}

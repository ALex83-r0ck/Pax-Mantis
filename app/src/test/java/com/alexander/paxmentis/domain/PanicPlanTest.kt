package com.alexander.paxmentis.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PanicPlanTest {

    // --- Trennung von Krisenplan und Panik-Plan in derselben Tabelle

    @Test
    fun panicAndCrisisSectionsNeverOverlap() {
        PanicPlanSection.entries.forEach { section ->
            assertNull(
                "${section.storedName} darf nicht als Krisenplan-Abschnitt gelesen werden",
                CrisisPlanSection.fromStored(section.storedName)
            )
        }
        CrisisPlanSection.entries.forEach { section ->
            assertNull(
                "${section.name} darf nicht als Panik-Plan-Abschnitt gelesen werden",
                PanicPlanSection.fromStored(section.name)
            )
        }
    }

    @Test
    fun storedNamesRoundTrip() {
        PanicPlanSection.entries.forEach { assertEquals(it, PanicPlanSection.fromStored(it.storedName)) }
    }

    // --- Teilen

    @Test
    fun emptyPlanHasNoShareText() {
        assertNull(panicPlanShareText(emptyMap(), "Mäusel"))
        assertNull(panicPlanShareText(mapOf(PanicPlanSection.HELPS to emptyList()), "Mäusel"))
    }

    @Test
    fun shareTextContainsOnlyFilledSectionsInOrder() {
        val text = panicPlanShareText(
            mapOf(
                PanicPlanSection.PARTNER to listOf("Hand halten"),
                PanicPlanSection.HELPS to listOf("Kaltes Wasser", "Langsam ausatmen")
            ),
            "Mäusel"
        )!!
        assertTrue(text.startsWith("Panik-Plan von Mäusel"))
        assertTrue(text.contains("• Kaltes Wasser"))
        assertTrue(text.contains("• Hand halten"))
        assertTrue(!text.contains(PanicPlanSection.DOES_NOT_HELP.title))
        assertTrue(text.indexOf(PanicPlanSection.HELPS.title) < text.indexOf(PanicPlanSection.PARTNER.title))
    }

    @Test
    fun shareTextWithoutNameUsesNeutralTitle() {
        val text = panicPlanShareText(mapOf(PanicPlanSection.HELPS to listOf("x")), "  ")!!
        assertTrue(text.startsWith("Mein Panik-Plan"))
    }

    // --- Beruhigung

    @Test
    fun reassuranceChangesAtPeakAndLater() {
        val early = panicReassurance(0)
        val justBeforePeak = panicReassurance(PANIC_PEAK_SECONDS - 1)
        val afterPeak = panicReassurance(PANIC_PEAK_SECONDS)
        val long = panicReassurance(PANIC_LONG_SECONDS)

        assertEquals(early, justBeforePeak)
        assertNotEquals(early, afterPeak)
        assertNotEquals(afterPeak, long)
        assertTrue(long.detail.contains("116117"))
    }

    @Test
    fun peakProgressIsClamped() {
        assertEquals(0f, panicPeakProgress(-5), 0f)
        assertEquals(0.5f, panicPeakProgress(PANIC_PEAK_SECONDS / 2), 0.0001f)
        assertEquals(1f, panicPeakProgress(PANIC_PEAK_SECONDS * 3), 0f)
    }

    @Test
    fun elapsedIsFormattedAsClock() {
        assertEquals("0:00", formatElapsed(0))
        assertEquals("0:07", formatElapsed(7))
        assertEquals("3:12", formatElapsed(192))
        assertEquals("12:00", formatElapsed(720))
        assertEquals("1:02:03", formatElapsed(3723))
        assertEquals("0:00", formatElapsed(-3))
    }
}

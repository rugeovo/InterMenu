package github.rugeovo.intermenu.menu.click

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ShiftClickSequenceTest {
    private var millis = 0L
    private val sequence = ShiftClickSequence { millis * 1_000_000 }

    @Test
    fun `recorded client sequence and continued hold dispatch only once`() {
        assertFalse(sequence.isRepeat(22, 90))
        for (time in listOf(17L, 63L, 113L, 163L, 213L, 263L, 313L, 363L)) {
            millis = time
            assertTrue(sequence.isRepeat(22, 90))
        }
        millis += 90
        assertFalse(sequence.isRepeat(22, 90))
    }

    @Test
    fun `different slots sessions and non quick moves break the sequence`() {
        assertFalse(sequence.isRepeat(22, 90))
        assertFalse(ShiftClickSequence().isRepeat(22, 90))
        assertFalse(sequence.isRepeat(23, 90))
        assertFalse(sequence.isRepeat(22, 90))
        assertFalse(sequence.isRepeat(null, 90))
        assertFalse(sequence.isRepeat(22, 90))
        assertFalse(sequence.isRepeat(22, 0))
        assertFalse(sequence.isRepeat(22, 90))
    }
}

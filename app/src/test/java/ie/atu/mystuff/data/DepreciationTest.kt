package ie.atu.mystuff.data

import org.junit.Assert.assertEquals
import org.junit.Test

// Checks the rule that counts how much a thing is worth today
class DepreciationTest {

    private val now = 1_765_000_000_000L
    private val year = 31_557_600_000L

    @Test
    fun boughtToday_keepsThePrice() {
        val value = currentValueOf(500.0, now, now, 10)

        assertEquals(500.0, value, DELTA)
    }

    @Test
    fun oneYearAtTenPercent_losesATenth() {
        val value = currentValueOf(500.0, now - year, now, 10)

        assertEquals(450.0, value, DELTA)
    }

    @Test
    fun halfAYearAtTwentyPercent_losesATenth() {
        val value = currentValueOf(500.0, now - year / 2, now, 20)

        assertEquals(450.0, value, DELTA)
    }

    @Test
    fun manyYears_stopsAtATenthOfThePrice() {
        val value = currentValueOf(500.0, now - 20 * year, now, 10)

        assertEquals(50.0, value, DELTA)
    }

    @Test
    fun zeroPercent_neverChangesTheValue() {
        val value = currentValueOf(500.0, now - 5 * year, now, 0)

        assertEquals(500.0, value, DELTA)
    }

    @Test
    fun dateInTheFuture_keepsThePrice() {
        val value = currentValueOf(500.0, now + year, now, 10)

        assertEquals(500.0, value, DELTA)
    }

    @Test
    fun theResult_isRoundedToCents() {
        val value = currentValueOf(199.99, now - year / 100, now, 10)

        assertEquals(199.79, value, DELTA)
    }

    private companion object {
        const val DELTA = 0.001
    }
}

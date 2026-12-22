package de.wolxxx.pokerhelp.domain.evaluator

import de.wolxxx.pokerhelp.domain.model.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PotOddsCalculatorTest {

    private fun player(id: String, bet: Int, stack: Int) =
        Player(id = id, name = id, betAmount = bet, startingStack = stack)

    @Test
    fun normalCall() {
        val a = player("a", 100, 1000)
        val odds = PotOddsCalculator.calculate(a, listOf(a, player("b", 300, 1000)))!!
        assertEquals(PotOdds(toCall = 200, winnablePot = 400), odds)
        assertEquals(1.0 / 3, odds.requiredEquity, 1e-9)
    }

    @Test
    fun shortStackOnlyCountsWinnableCoins() {
        val a = player("a", 0, 100)
        val odds = PotOddsCalculator.calculate(
            a, listOf(a, player("b", 500, 1000), player("c", 500, 1000))
        )
        assertEquals(PotOdds(toCall = 100, winnablePot = 200), odds)
    }

    @Test
    fun noOpenCall() {
        val a = player("a", 300, 1000)
        assertNull(PotOddsCalculator.calculate(a, listOf(a, player("b", 300, 1000))))
        val allIn = player("c", 100, 100)
        assertNull(PotOddsCalculator.calculate(allIn, listOf(allIn, a)))
    }
}

package de.wolxxx.pokerhelp.domain.evaluator

import de.wolxxx.pokerhelp.domain.model.Card
import de.wolxxx.pokerhelp.domain.model.Player
import de.wolxxx.pokerhelp.domain.model.Rank
import de.wolxxx.pokerhelp.domain.model.Suit
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EquityCalculatorTest {

    private fun pair(id: String, rank: Rank) = Player(
        id = id,
        name = id,
        holeCards = listOf(Card(rank, Suit.SPADES), Card(rank, Suit.HEARTS))
    )

    @Test
    fun acesAgainstKingsPreflop() = runTest {
        val result = EquityCalculator.calculate(
            listOf(pair("a", Rank.ACE), pair("k", Rank.KING)), emptyList(), Random(1)
        )!!
        assertFalse(result.isExact)
        assertEquals(0.82, result.byPlayerId.getValue("a"), 0.03)
        assertEquals(1.0, result.byPlayerId.values.sum(), 1e-6)
    }

    @Test
    fun decidedHandOnTurn() = runTest {
        // Vierling Asse; der Gegner hat keine Outs mehr.
        val board = listOf(
            Card(Rank.ACE, Suit.CLUBS), Card(Rank.ACE, Suit.DIAMONDS),
            Card(Rank.SEVEN, Suit.CLUBS), Card(Rank.TWO, Suit.DIAMONDS)
        )
        val result = EquityCalculator.calculate(
            listOf(pair("a", Rank.ACE), pair("k", Rank.KING)), board
        )!!
        assertTrue(result.isExact)
        assertEquals(1.0, result.byPlayerId.getValue("a"), 1e-9)
    }

    @Test
    fun guaranteedSplit() = runTest {
        val board = listOf(Rank.ACE, Rank.KING, Rank.QUEEN, Rank.JACK, Rank.TEN)
            .map { Card(it, Suit.CLUBS) }
        val result = EquityCalculator.calculate(
            listOf(pair("a", Rank.TWO), pair("b", Rank.THREE)), board
        )!!
        assertEquals(mapOf("a" to 0.5, "b" to 0.5), result.byPlayerId)
    }

    @Test
    fun unknownOpponentCardsAreDrawnRandomly() = runTest {
        val unknown = Player(id = "x", name = "x")
        val result = EquityCalculator.calculate(
            listOf(pair("a", Rank.ACE), unknown), emptyList(), Random(1)
        )!!
        assertEquals(setOf("a"), result.byPlayerId.keys)
        assertEquals(0.85, result.byPlayerId.getValue("a"), 0.03)
        assertNull(EquityCalculator.calculate(listOf(unknown, unknown.copy(id = "y")), emptyList()))
    }
}

package de.wolxxx.pokerhelp.domain.evaluator

import de.wolxxx.pokerhelp.domain.model.Card
import de.wolxxx.pokerhelp.domain.model.Player
import de.wolxxx.pokerhelp.domain.model.Rank
import de.wolxxx.pokerhelp.domain.model.Suit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SidePotCalculatorTest {

    @Test
    fun testMultiPlayerAllInSidePots() {
        // Player 1: 100 bet (All-in), Pair of Aces
        val p1 = Player(
            id = "p1",
            name = "Alice",
            holeCards = listOf(Card(Rank.ACE, Suit.SPADES), Card(Rank.ACE, Suit.HEARTS)),
            betAmount = 100,
            isAllIn = true
        )
        // Player 2: 300 bet (All-in), Pair of Kings
        val p2 = Player(
            id = "p2",
            name = "Bob",
            holeCards = listOf(Card(Rank.KING, Suit.SPADES), Card(Rank.KING, Suit.HEARTS)),
            betAmount = 300,
            isAllIn = true
        )
        // Player 3: 500 bet, Pair of Queens
        val p3 = Player(
            id = "p3",
            name = "Charlie",
            holeCards = listOf(Card(Rank.QUEEN, Suit.SPADES), Card(Rank.QUEEN, Suit.HEARTS)),
            betAmount = 500
        )

        val communityCards = listOf(
            Card(Rank.TEN, Suit.DIAMONDS),
            Card(Rank.EIGHT, Suit.CLUBS),
            Card(Rank.SIX, Suit.SPADES),
            Card(Rank.FOUR, Suit.HEARTS),
            Card(Rank.TWO, Suit.DIAMONDS)
        )

        val result = SidePotCalculator.calculateGame(listOf(p1, p2, p3), communityCards)

        assertEquals(700, result.totalPot)
        // Main pot: 100 * 3 = 300. Alice wins with Pair of Aces.
        // Side pot 1: (300-100) * 2 = 400. Eligible: Bob & Charlie. Bob wins with Pair of Kings.
        // Refund: 200 returned to Charlie.

        val p1Eval = result.playerEvaluations.find { it.player.id == "p1" }!!
        val p2Eval = result.playerEvaluations.find { it.player.id == "p2" }!!
        val p3Eval = result.playerEvaluations.find { it.player.id == "p3" }!!

        assertEquals(300, p1Eval.totalPayout)
        assertEquals(400, p2Eval.totalPayout)
        assertEquals(0, p3Eval.totalPayout)
        assertEquals(200, p3Eval.refund)
        assertEquals(listOf(300, 400), result.potBreakdown.map { it.potAmount })
    }

    @Test
    fun testFoldedPlayerContribution() {
        val p1 = Player(
            id = "p1",
            name = "Alice",
            holeCards = listOf(Card(Rank.ACE, Suit.SPADES), Card(Rank.KING, Suit.HEARTS)),
            betAmount = 100
        )
        val p2 = Player(
            id = "p2",
            name = "Bob",
            holeCards = emptyList(),
            betAmount = 50,
            isFolded = true
        )

        val community = listOf(
            Card(Rank.ACE, Suit.HEARTS),
            Card(Rank.NINE, Suit.CLUBS),
            Card(Rank.SEVEN, Suit.DIAMONDS),
            Card(Rank.FIVE, Suit.SPADES),
            Card(Rank.TWO, Suit.CLUBS)
        )

        val result = SidePotCalculator.calculateGame(listOf(p1, p2), community)
        val p1Eval = result.playerEvaluations.find { it.player.id == "p1" }!!
        // 50 von Alice sind nicht mitgegangen worden und gehen zurück.
        assertEquals(100, p1Eval.totalPayout)
        assertEquals(50, p1Eval.refund)
        assertEquals("Alle anderen haben gepasst", result.winningHandSummary)
        assertTrue(result.isFinal)
    }

    private val royalBoard = listOf(Rank.ACE, Rank.KING, Rank.QUEEN, Rank.JACK, Rank.TEN)
        .map { Card(it, Suit.SPADES) }

    private fun player(id: String, bet: Int, rank: Rank, folded: Boolean = false, stack: Int = 1000) =
        Player(
            id = id,
            name = id,
            holeCards = listOf(Card(rank, Suit.HEARTS), Card(rank, Suit.CLUBS)),
            betAmount = bet,
            isFolded = folded,
            startingStack = stack
        )

    @Test
    fun oddCoinsAreNotLostOnSplit() {
        val result = SidePotCalculator.calculateGame(
            listOf(
                player("a", 50, Rank.TWO),
                player("b", 50, Rank.THREE),
                player("c", 1, Rank.FOUR, folded = true)
            ),
            royalBoard
        )
        assertEquals(listOf(51, 50, 0), result.playerEvaluations.map { it.totalPayout })
        assertEquals(listOf(1001, 1000, 999), result.playerEvaluations.map { it.finalStack })
        assertEquals(1, result.potBreakdown.size)
    }

    @Test
    fun foldedPlayerWithHighestBetLosesEverything() {
        val result = SidePotCalculator.calculateGame(
            listOf(
                player("a", 100, Rank.TWO),
                player("b", 100, Rank.THREE),
                player("c", 200, Rank.FOUR, folded = true)
            ),
            royalBoard
        )
        assertEquals(listOf(200, 200, 0), result.playerEvaluations.map { it.totalPayout })
    }

    @Test
    fun missingCardsMakeResultProvisional() {
        val players = listOf(player("a", 100, Rank.TWO), player("b", 100, Rank.THREE))
        assertFalse(SidePotCalculator.calculateGame(players, royalBoard.take(4)).isFinal)
        assertTrue(SidePotCalculator.calculateGame(players, royalBoard).isFinal)
    }

    @Test
    fun coinsAreConservedForRandomHands() {
        val random = Random(42)
        val deck = Suit.entries.flatMap { suit -> Rank.entries.map { Card(it, suit) } }
        repeat(1000) { round ->
            val cards = deck.shuffled(random)
            val players = List(random.nextInt(2, 7)) { i ->
                Player(
                    id = "$i",
                    name = "$i",
                    holeCards = cards.subList(5 + i * 2, 7 + i * 2),
                    betAmount = random.nextInt(0, 6) * 37,
                    isFolded = i > 0 && random.nextBoolean(),
                    startingStack = 500
                )
            }
            val result = SidePotCalculator.calculateGame(players, cards.take(5))
            if (players.sumOf { it.betAmount } > 0) {
                assertEquals("Runde $round", players.size * 500, result.playerEvaluations.sumOf { it.finalStack })
                assertTrue(result.playerEvaluations.all { it.finalStack >= 0 })
            }
        }
    }
}

package de.wolxxx.pokerhelp.domain.evaluator

import de.wolxxx.pokerhelp.domain.model.Card
import de.wolxxx.pokerhelp.domain.model.HandType
import de.wolxxx.pokerhelp.domain.model.Rank
import de.wolxxx.pokerhelp.domain.model.Suit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PokerEvaluatorTest {

    @Test
    fun testRoyalFlush() {
        val holeCards = listOf(
            Card(Rank.ACE, Suit.HEARTS),
            Card(Rank.KING, Suit.HEARTS)
        )
        val communityCards = listOf(
            Card(Rank.QUEEN, Suit.HEARTS),
            Card(Rank.JACK, Suit.HEARTS),
            Card(Rank.TEN, Suit.HEARTS),
            Card(Rank.TWO, Suit.SPADES),
            Card(Rank.THREE, Suit.CLUBS)
        )

        val result = PokerEvaluator.evaluate7Cards(holeCards, communityCards)
        assertEquals(HandType.ROYAL_FLUSH, result.handType)
        assertTrue(result.descriptionGerman.contains("Royal Flush"))
    }

    @Test
    fun testAceLowStraight() {
        val cards = listOf(
            Card(Rank.ACE, Suit.SPADES),
            Card(Rank.TWO, Suit.HEARTS),
            Card(Rank.THREE, Suit.DIAMONDS),
            Card(Rank.FOUR, Suit.CLUBS),
            Card(Rank.FIVE, Suit.SPADES)
        )

        val result = PokerEvaluator.evaluate5Cards(cards)
        assertEquals(HandType.STRAIGHT, result.handType)
        assertEquals(Rank.FIVE, result.primaryRanks.first())
    }

    @Test
    fun testFullHouseOverFlush() {
        val hole1 = listOf(Card(Rank.ACE, Suit.SPADES), Card(Rank.ACE, Suit.HEARTS))
        val hole2 = listOf(Card(Rank.KING, Suit.CLUBS), Card(Rank.QUEEN, Suit.CLUBS))
        val community = listOf(
            Card(Rank.ACE, Suit.CLUBS),
            Card(Rank.KING, Suit.SPADES),
            Card(Rank.KING, Suit.HEARTS),
            Card(Rank.JACK, Suit.CLUBS),
            Card(Rank.NINE, Suit.CLUBS)
        )

        val hand1 = PokerEvaluator.evaluate7Cards(hole1, community) // Full House Aces full of Kings
        val hand2 = PokerEvaluator.evaluate7Cards(hole2, community) // Flush King-high

        assertEquals(HandType.FULL_HOUSE, hand1.handType)
        assertEquals(HandType.FLUSH, hand2.handType)
        assertTrue(hand1 > hand2)
    }

    @Test
    fun testKickerComparisonSamePair() {
        val hole1 = listOf(Card(Rank.ACE, Suit.SPADES), Card(Rank.KING, Suit.CLUBS))
        val hole2 = listOf(Card(Rank.ACE, Suit.HEARTS), Card(Rank.QUEEN, Suit.DIAMONDS))
        val community = listOf(
            Card(Rank.ACE, Suit.DIAMONDS),
            Card(Rank.NINE, Suit.SPADES),
            Card(Rank.SEVEN, Suit.HEARTS),
            Card(Rank.FIVE, Suit.CLUBS),
            Card(Rank.TWO, Suit.SPADES)
        )

        val hand1 = PokerEvaluator.evaluate7Cards(hole1, community)
        val hand2 = PokerEvaluator.evaluate7Cards(hole2, community)

        assertEquals(HandType.ONE_PAIR, hand1.handType)
        assertEquals(HandType.ONE_PAIR, hand2.handType)
        assertTrue(hand1 > hand2) // King kicker beats Queen kicker
    }
}

package de.wolxxx.pokerhelp.domain.evaluator

import de.wolxxx.pokerhelp.domain.model.Card
import de.wolxxx.pokerhelp.domain.model.HandType
import de.wolxxx.pokerhelp.domain.model.Rank
import de.wolxxx.pokerhelp.domain.model.Suit
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.random.Random

class FastHandScorerTest {

    @Test
    fun agreesWithPokerEvaluator() {
        val random = Random(7)
        val fullDeck = Suit.entries.flatMap { suit -> Rank.entries.map { Card(it, suit) } }
        // Kleine Decks machen seltene Hände (Vierling, Straight Flush) häufig.
        val lowDeck = fullDeck.filter { it.rank.value <= 6 || it.rank == Rank.ACE }
        val twoSuits = fullDeck.filter { it.suit.isRed }
        val seen = mutableSetOf<HandType>()

        for (deck in listOf(fullDeck, lowDeck, twoSuits)) {
            repeat(10_000) {
                val cards = deck.shuffled(random)
                val board = cards.take(5)
                val a = cards.subList(5, 7)
                val b = cards.subList(7, 9)
                val handA = PokerEvaluator.evaluate7Cards(a, board)
                val handB = PokerEvaluator.evaluate7Cards(b, board)
                seen += handA.handType
                assertEquals(
                    "$a gegen $b auf $board",
                    Integer.signum(handA.compareTo(handB)),
                    FastHandScorer.score(a, board).compareTo(FastHandScorer.score(b, board))
                )
            }
        }
        assertEquals(HandType.entries.toSet(), seen)
    }
}

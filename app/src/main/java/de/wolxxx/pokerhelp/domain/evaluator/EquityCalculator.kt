package de.wolxxx.pokerhelp.domain.evaluator

import de.wolxxx.pokerhelp.domain.model.Card
import de.wolxxx.pokerhelp.domain.model.Player
import de.wolxxx.pokerhelp.domain.model.Rank
import de.wolxxx.pokerhelp.domain.model.Suit
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlin.random.Random

/**
 * @property byPlayerId Anteil am Topf (0..1), nur für Spieler mit zwei bekannten Karten
 * @property isExact wahr, wenn alle möglichen Boards durchgerechnet wurden
 */
data class EquityResult(val byPlayerId: Map<String, Double>, val isExact: Boolean)

object EquityCalculator {

    private const val SIMULATIONS = 5_000
    private const val BOARD_SIZE = 5
    private const val HAND_SIZE = 2
    private const val MIN_BOARD_FOR_EXACT = 3
    private const val CANCELLATION_CHECK_INTERVAL = 32

    private val fullDeck = Suit.entries.flatMap { suit -> Rank.entries.map { Card(it, suit) } }

    suspend fun calculate(
        players: List<Player>,
        communityCards: List<Card>,
        random: Random = Random.Default
    ): EquityResult? {
        val live = players.filterNot { it.isFolded }
        if (live.size < 2 || live.none { it.holeCards.size == HAND_SIZE }) return null

        val knownCards = (players.flatMap { it.holeCards } + communityCards).toSet()
        val deck = fullDeck.filterNot { it in knownCards }
        val missingBoard = BOARD_SIZE - communityCards.size
        val isExact = communityCards.size >= MIN_BOARD_FOR_EXACT &&
            live.all { it.holeCards.size == HAND_SIZE }

        val shares = DoubleArray(live.size)
        var rounds = 0

        suspend fun playRound(hands: List<List<Card>>, board: List<Card>) {
            if (rounds % CANCELLATION_CHECK_INTERVAL == 0) currentCoroutineContext().ensureActive()
            addShares(hands, board, shares)
            rounds++
        }

        if (isExact) {
            val hands = live.map { it.holeCards }
            when (missingBoard) {
                0 -> playRound(hands, communityCards)
                1 -> for (card in deck) playRound(hands, communityCards + card)
                else -> for (i in deck.indices) {
                    for (j in i + 1 until deck.size) {
                        playRound(hands, communityCards + deck[i] + deck[j])
                    }
                }
            }
        } else {
            val missingCards = missingBoard + live.sumOf { HAND_SIZE - it.holeCards.size }
            if (missingCards > deck.size) return null
            val shuffled = deck.toMutableList()
            repeat(SIMULATIONS) {
                // Nur so viele Karten mischen, wie gebraucht werden.
                for (i in 0 until missingCards) {
                    val j = random.nextInt(i, shuffled.size)
                    val drawn = shuffled[j]
                    shuffled[j] = shuffled[i]
                    shuffled[i] = drawn
                }
                var next = missingBoard
                val hands = live.map { player ->
                    val missing = HAND_SIZE - player.holeCards.size
                    val hand = player.holeCards + shuffled.subList(next, next + missing)
                    next += missing
                    hand
                }
                playRound(hands, communityCards + shuffled.subList(0, missingBoard))
            }
        }

        val equities = live.withIndex()
            .filter { (_, player) -> player.holeCards.size == HAND_SIZE }
            .associate { (index, player) -> player.id to shares[index] / rounds }
        return EquityResult(equities, isExact)
    }

    private fun addShares(hands: List<List<Card>>, board: List<Card>, shares: DoubleArray) {
        val scores = hands.map { FastHandScorer.score(it, board) }
        val best = scores.max()
        val winnerCount = scores.count { it == best }
        scores.forEachIndexed { index, score ->
            if (score == best) shares[index] += 1.0 / winnerCount
        }
    }
}

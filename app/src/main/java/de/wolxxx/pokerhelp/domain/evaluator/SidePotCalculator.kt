package de.wolxxx.pokerhelp.domain.evaluator

import de.wolxxx.pokerhelp.domain.model.Card
import de.wolxxx.pokerhelp.domain.model.EvaluatedHand
import de.wolxxx.pokerhelp.domain.model.GameEvaluationResult
import de.wolxxx.pokerhelp.domain.model.Player
import de.wolxxx.pokerhelp.domain.model.PlayerEvaluation
import de.wolxxx.pokerhelp.domain.model.PotResult

object SidePotCalculator {

    fun calculateGame(
        players: List<Player>,
        communityCards: List<Card>
    ): GameEvaluationResult {
        val totalBets = players.sumOf { it.betAmount }
        val livePlayers = players.filterNot { it.isFolded }
        if (totalBets == 0 || livePlayers.isEmpty()) {
            return GameEvaluationResult(
                communityCards = communityCards,
                playerEvaluations = emptyList(),
                potBreakdown = emptyList(),
                totalPot = 0,
                overallWinnerNames = emptyList(),
                winningHandSummary = if (totalBets == 0) {
                    "Keine Einsätze vorhanden"
                } else {
                    "Alle Spieler haben gepasst"
                },
                isFinal = false
            )
        }

        val hands = livePlayers
            .filter { it.holeCards.isNotEmpty() }
            .associate { it.id to PokerEvaluator.evaluate7Cards(it.holeCards, communityCards) }

        val refunds = calculateRefund(players)
        val contributions = players.associate { it.id to it.betAmount - (refunds[it.id] ?: 0) }
        val pots = buildPots(players, livePlayers, contributions).mapIndexed { index, pot ->
            settlePot(
                name = if (index == 0) "Haupttopf" else "Nebentopf $index",
                pot = pot,
                hands = hands,
                wonByFold = livePlayers.size == 1
            )
        }

        val namesById = players.associate { it.id to it.name }
        val mainPot = pots.firstOrNull()

        return GameEvaluationResult(
            communityCards = communityCards,
            playerEvaluations = players.map { player ->
                PlayerEvaluation(
                    player = player,
                    evaluatedHand = hands[player.id],
                    totalPayout = pots.sumOf { it.payouts[player.id] ?: 0 },
                    refund = refunds[player.id] ?: 0
                )
            },
            potBreakdown = pots,
            totalPot = contributions.values.sum(),
            overallWinnerNames = mainPot?.winnerIds.orEmpty().map { namesById.getValue(it) },
            winningHandSummary = mainPot?.winningHandDescription ?: "Kein Gewinner",
            isFinal = livePlayers.size == 1 ||
                (communityCards.size == 5 && livePlayers.all { it.holeCards.size == 2 })
        )
    }

    /** Der Teil des höchsten aktiven Einsatzes, den niemand mitgegangen ist, geht zurück. */
    private fun calculateRefund(players: List<Player>): Map<String, Int> {
        val highest = players.filterNot { it.isFolded }.maxBy { it.betAmount }
        val highestOther = players.filter { it.id != highest.id }.maxOfOrNull { it.betAmount } ?: 0
        val uncalled = highest.betAmount - highestOther
        return if (uncalled > 0) mapOf(highest.id to uncalled) else emptyMap()
    }

    private data class Pot(val amount: Int, val eligiblePlayers: List<Player>)

    private fun buildPots(
        players: List<Player>,
        livePlayers: List<Player>,
        contributions: Map<String, Int>
    ): List<Pot> {
        // Nur Einsätze aktiver Spieler trennen Töpfe; Einsätze Gepasster sind totes Geld.
        val levels = livePlayers.map { contributions.getValue(it.id) }
            .filter { it > 0 }
            .distinct()
            .sorted()

        if (levels.size <= 1 || livePlayers.size == 1) {
            val level = levels.firstOrNull() ?: 0
            val pot = Pot(
                amount = contributions.values.sum(),
                eligiblePlayers = livePlayers.filter { contributions.getValue(it.id) >= level }
            )
            return if (pot.amount > 0) listOf(pot) else emptyList()
        }

        var previousLevel = 0
        return levels.map { level ->
            // Überschuss Gepasster oberhalb der höchsten Stufe landet im obersten Topf.
            val upperBound = if (level == levels.last()) Int.MAX_VALUE else level
            val amount = players.sumOf { player ->
                (minOf(contributions.getValue(player.id), upperBound) - previousLevel).coerceAtLeast(0)
            }
            previousLevel = level
            Pot(amount, livePlayers.filter { contributions.getValue(it.id) >= level })
        }
    }

    private fun settlePot(
        name: String,
        pot: Pot,
        hands: Map<String, EvaluatedHand>,
        wonByFold: Boolean
    ): PotResult {
        val bestHand = pot.eligiblePlayers.mapNotNull { hands[it.id] }.maxOrNull()
        val winners = if (wonByFold || bestHand == null) {
            pot.eligiblePlayers
        } else {
            pot.eligiblePlayers.filter { hands[it.id]?.compareTo(bestHand) == 0 }
        }
        val description = when {
            wonByFold -> "Alle anderen haben gepasst"
            bestHand == null -> "Geteilter Topf (Keine Karten aufgedeckt)"
            else -> bestHand.descriptionGerman
        }

        // Unteilbare Coins gehen einzeln in Sitzreihenfolge an die Gewinner.
        val share = pot.amount / winners.size
        val oddCoins = pot.amount % winners.size
        return PotResult(
            name = name,
            potAmount = pot.amount,
            eligiblePlayerIds = pot.eligiblePlayers.map { it.id },
            winnerIds = winners.map { it.id },
            winningHandDescription = description,
            payouts = winners.withIndex().associate { (index, winner) ->
                winner.id to share + if (index < oddCoins) 1 else 0
            }
        )
    }
}

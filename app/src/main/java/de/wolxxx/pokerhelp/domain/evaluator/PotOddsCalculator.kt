package de.wolxxx.pokerhelp.domain.evaluator

import de.wolxxx.pokerhelp.domain.model.Player

/**
 * @property toCall Coins, die der Spieler zum Mitgehen noch bringen muss
 * @property winnablePot Coins, die er mit dem Call höchstens gewinnen kann (ohne den Call selbst)
 */
data class PotOdds(val toCall: Int, val winnablePot: Int) {
    val requiredEquity: Double
        get() = toCall.toDouble() / (winnablePot + toCall)
}

object PotOddsCalculator {

    /** Liefert null, wenn für den Spieler kein Call offen ist. */
    fun calculate(player: Player, players: List<Player>): PotOdds? {
        if (player.isFolded || players.count { !it.isFolded } < 2) return null

        val highestBet = players.maxOf { it.betAmount }
        val toCall = minOf(highestBet - player.betAmount, player.remainingStack)
        if (toCall <= 0) return null

        val betAfterCall = player.betAmount + toCall
        val opponentsShare = players
            .filter { it.id != player.id }
            .sumOf { minOf(it.betAmount, betAfterCall) }
        return PotOdds(toCall = toCall, winnablePot = player.betAmount + opponentsShare)
    }
}

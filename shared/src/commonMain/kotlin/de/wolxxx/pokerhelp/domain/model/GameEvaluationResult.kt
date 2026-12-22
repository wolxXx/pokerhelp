package de.wolxxx.pokerhelp.domain.model

/**
 * @property totalPayout nur gewonnene Töpfe, ohne [refund]
 * @property refund nicht mitgegangener Teil des eigenen Einsatzes
 */
data class PlayerEvaluation(
    val player: Player,
    val evaluatedHand: EvaluatedHand?,
    val totalPayout: Int,
    val refund: Int
) {
    val netGain: Int
        get() = totalPayout + refund - player.betAmount

    val finalStack: Int
        get() = player.startingStack + netGain
}

data class GameEvaluationResult(
    val communityCards: List<Card>,
    val playerEvaluations: List<PlayerEvaluation>,
    val potBreakdown: List<PotResult>,
    val totalPot: Int,
    /** Gewinner des Haupttopfs, also die beste Hand am Tisch. */
    val overallWinnerNames: List<String>,
    val winningHandSummary: String,
    /** Falsch, solange Karten fehlen und sich das Ergebnis noch ändern kann. */
    val isFinal: Boolean
)

package de.wolxxx.pokerhelp.domain.model

data class PotResult(
    val name: String,
    val potAmount: Int,
    val eligiblePlayerIds: List<String>,
    val winnerIds: List<String>,
    val winningHandDescription: String,
    /** Auszahlung je Gewinner-ID. Bei ungerader Teilung unterscheiden sich die Beträge um 1 Coin. */
    val payouts: Map<String, Int>
)

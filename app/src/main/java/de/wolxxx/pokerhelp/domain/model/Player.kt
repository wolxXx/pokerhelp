package de.wolxxx.pokerhelp.domain.model

/**
 * @property startingStack Coins vor der Hand, inklusive des bereits gesetzten [betAmount].
 */
data class Player(
    val id: String,
    val name: String,
    val holeCards: List<Card> = emptyList(),
    val betAmount: Int = 0,
    val isFolded: Boolean = false,
    val isAllIn: Boolean = false,
    val startingStack: Int = 0
) {
    val remainingStack: Int
        get() = startingStack - betAmount

    val isBetTooHigh: Boolean
        get() = betAmount > startingStack

    /** Ohne Coins und ohne Einsatz nimmt der Spieler nicht an der Hand teil. */
    val isEliminated: Boolean
        get() = startingStack == 0 && betAmount == 0
}

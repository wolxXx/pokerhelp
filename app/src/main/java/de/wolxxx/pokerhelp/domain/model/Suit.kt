package de.wolxxx.pokerhelp.domain.model

enum class Suit(
    val symbol: String,
    val nameGerman: String,
    val isRed: Boolean
) {
    SPADES("♠", "Pik", false),
    HEARTS("♥", "Herz", true),
    DIAMONDS("♦", "Karo", true),
    CLUBS("♣", "Kreuz", false)
}

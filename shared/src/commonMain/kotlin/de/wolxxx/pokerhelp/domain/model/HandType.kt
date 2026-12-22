package de.wolxxx.pokerhelp.domain.model

enum class HandType(
    val score: Int,
    val nameGerman: String
) {
    HIGH_CARD(1, "Höchste Karte"),
    ONE_PAIR(2, "Ein Paar"),
    TWO_PAIR(3, "Zwei Paare"),
    THREE_OF_A_KIND(4, "Drilling"),
    STRAIGHT(5, "Straße"),
    FLUSH(6, "Flush"),
    FULL_HOUSE(7, "Full House"),
    FOUR_OF_A_KIND(8, "Vierling"),
    STRAIGHT_FLUSH(9, "Straight Flush"),
    ROYAL_FLUSH(10, "Royal Flush")
}

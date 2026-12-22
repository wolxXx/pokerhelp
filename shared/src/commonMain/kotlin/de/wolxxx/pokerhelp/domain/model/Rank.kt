package de.wolxxx.pokerhelp.domain.model

enum class Rank(
    val value: Int,
    val shortName: String,
    val nameGerman: String,
    val nameGermanPlural: String
) {
    TWO(2, "2", "Zwei", "Zweier"),
    THREE(3, "3", "Drei", "Dreier"),
    FOUR(4, "4", "Vier", "Vierer"),
    FIVE(5, "5", "Fünf", "Fünfer"),
    SIX(6, "6", "Sechs", "Sechser"),
    SEVEN(7, "7", "Sieben", "Siebener"),
    EIGHT(8, "8", "Acht", "Achter"),
    NINE(9, "9", "Neun", "Neuner"),
    TEN(10, "10", "Zehn", "Zehner"),
    JACK(11, "J", "Bube", "Buben"),
    QUEEN(12, "Q", "Dame", "Damen"),
    KING(13, "K", "König", "Könige"),
    ACE(14, "A", "Ass", "Assen");

    companion object {
        fun fromValue(value: Int): Rank? = entries.find { it.value == value }
    }
}

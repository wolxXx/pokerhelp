package de.wolxxx.pokerhelp.domain.model

data class Card(
    val rank: Rank,
    val suit: Suit
) : Comparable<Card> {
    override fun compareTo(other: Card): Int {
        return this.rank.value.compareTo(other.rank.value)
    }

    val displayString: String
        get() = "${rank.shortName}${suit.symbol}"
}

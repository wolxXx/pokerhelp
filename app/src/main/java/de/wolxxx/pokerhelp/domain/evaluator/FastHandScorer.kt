package de.wolxxx.pokerhelp.domain.evaluator

import de.wolxxx.pokerhelp.domain.model.Card

/**
 * Bewertet 7 Karten als vergleichbare Zahl, ohne die 21 Kombinationen des [PokerEvaluator]
 * durchzugehen. Gedacht für Simulationen, in denen nur zählt, welche Hand besser ist.
 */
internal object FastHandScorer {

    private const val ACE = 14

    fun score(holeCards: List<Card>, board: List<Card>): Int {
        val rankCounts = IntArray(ACE + 1)
        val suitCounts = IntArray(4)
        val suitMasks = IntArray(4)

        fun add(card: Card) {
            rankCounts[card.rank.value]++
            suitCounts[card.suit.ordinal]++
            suitMasks[card.suit.ordinal] = suitMasks[card.suit.ordinal] or (1 shl card.rank.value)
        }
        for (i in holeCards.indices) add(holeCards[i])
        for (i in board.indices) add(board[i])

        var allRanks = 0
        var quads = 0
        var trips = 0
        var pairs = 0
        for (rank in 2..ACE) {
            val bit = 1 shl rank
            if (rankCounts[rank] > 0) allRanks = allRanks or bit
            when (rankCounts[rank]) {
                4 -> quads = quads or bit
                3 -> trips = trips or bit
                2 -> pairs = pairs or bit
            }
        }

        val flushSuit = suitCounts.indexOfFirst { it >= 5 }
        if (flushSuit >= 0) {
            val high = straightHigh(suitMasks[flushSuit])
            if (high > 0) return encode(8, high)
        }
        if (quads != 0) {
            return encode(7, highest(quads), topRanks(allRanks and quads.inv(), 1), 1)
        }
        if (trips != 0) {
            val top = highest(trips)
            val rest = (trips or pairs) and (1 shl top).inv()
            if (rest != 0) return encode(6, top, highest(rest), 1)
        }
        if (flushSuit >= 0) return encode(5, 0, topRanks(suitMasks[flushSuit], 5), 5)
        val straight = straightHigh(allRanks)
        if (straight > 0) return encode(4, straight)
        if (trips != 0) {
            return encode(3, highest(trips), topRanks(allRanks and trips.inv(), 2), 2)
        }
        if (pairs != 0) {
            val top = highest(pairs)
            val otherPairs = pairs and (1 shl top).inv()
            if (otherPairs == 0) return encode(1, top, topRanks(allRanks and pairs.inv(), 3), 3)
            val second = highest(otherPairs)
            val rest = allRanks and (1 shl top).inv() and (1 shl second).inv()
            return encode(2, top, (second shl 4) or highest(rest), 2)
        }
        return encode(0, 0, topRanks(allRanks, 5), 5)
    }

    /** Kategorie in den obersten Bits, danach je Rang 4 Bit. */
    private fun encode(category: Int, main: Int, kickers: Int = 0, kickerCount: Int = 0): Int =
        (category shl 24) or (main shl (4 * kickerCount)) or kickers

    private fun highest(mask: Int): Int = 31 - Integer.numberOfLeadingZeros(mask)

    private fun topRanks(mask: Int, count: Int): Int {
        var rest = mask
        var result = 0
        repeat(count) {
            val rank = highest(rest)
            result = (result shl 4) or rank
            rest = rest and (1 shl rank).inv()
        }
        return result
    }

    private fun straightHigh(mask: Int): Int {
        // Das Ass zählt auch als 1.
        val withLowAce = if (mask and (1 shl ACE) != 0) mask or (1 shl 1) else mask
        for (high in ACE downTo 5) {
            val needed = 0b11111 shl (high - 4)
            if (withLowAce and needed == needed) return high
        }
        return 0
    }
}

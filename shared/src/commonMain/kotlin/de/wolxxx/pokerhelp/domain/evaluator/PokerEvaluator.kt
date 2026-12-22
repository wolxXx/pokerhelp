package de.wolxxx.pokerhelp.domain.evaluator

import de.wolxxx.pokerhelp.domain.model.Card
import de.wolxxx.pokerhelp.domain.model.EvaluatedHand
import de.wolxxx.pokerhelp.domain.model.HandType
import de.wolxxx.pokerhelp.domain.model.Rank
import de.wolxxx.pokerhelp.domain.model.Suit

object PokerEvaluator {

    fun evaluate7Cards(holeCards: List<Card>, communityCards: List<Card>): EvaluatedHand {
        val totalCards = (holeCards + communityCards).distinct()
        if (totalCards.size < 5) {
            val sorted = totalCards.sortedByDescending { it.rank.value }
            val ranks = sorted.map { it.rank }
            return EvaluatedHand(
                handType = HandType.HIGH_CARD,
                primaryRanks = ranks,
                kickers = emptyList(),
                best5Cards = sorted,
                descriptionGerman = if (ranks.isNotEmpty()) "Höchste Karte: ${ranks.first().nameGerman}" else "Keine Karten"
            )
        }

        val combinations = generateCombinations(totalCards, 5)
        var bestHand: EvaluatedHand? = null

        for (fiveCards in combinations) {
            val eval = evaluate5Cards(fiveCards)
            if (bestHand == null || eval > bestHand) {
                bestHand = eval
            }
        }

        return bestHand!!
    }

    private fun generateCombinations(cards: List<Card>, k: Int): List<List<Card>> {
        val result = mutableListOf<List<Card>>()
        fun helper(start: Int, current: MutableList<Card>) {
            if (current.size == k) {
                result.add(current.toList())
                return
            }
            for (i in start until cards.size) {
                current.add(cards[i])
                helper(i + 1, current)
                current.removeAt(current.size - 1)
            }
        }
        helper(0, mutableListOf())
        return result
    }

    fun evaluate5Cards(cards: List<Card>): EvaluatedHand {
        require(cards.size == 5) { "Evaluation requires exactly 5 cards" }
        val sortedCards = cards.sortedByDescending { it.rank.value }
        val isFlush = sortedCards.all { it.suit == sortedCards.first().suit }

        // Check straight
        val straightHighRank = getStraightHighRank(sortedCards)
        val isStraight = straightHighRank != null

        // Royal Flush & Straight Flush
        if (isFlush && isStraight) {
            return if (straightHighRank == Rank.ACE) {
                EvaluatedHand(
                    handType = HandType.ROYAL_FLUSH,
                    primaryRanks = listOf(Rank.ACE),
                    kickers = emptyList(),
                    best5Cards = sortedCards,
                    descriptionGerman = "Royal Flush in ${sortedCards.first().suit.nameGerman}"
                )
            } else {
                EvaluatedHand(
                    handType = HandType.STRAIGHT_FLUSH,
                    primaryRanks = listOf(straightHighRank!!),
                    kickers = emptyList(),
                    best5Cards = sortedCards,
                    descriptionGerman = "Straight Flush, ${straightHighRank.nameGerman}-hoch (${sortedCards.first().suit.nameGerman})"
                )
            }
        }

        // Group by rank
        val rankCounts = sortedCards.groupBy { it.rank }
            .mapValues { it.value.size }
            .entries
            .sortedWith(compareByDescending<Map.Entry<Rank, Int>> { it.value }.thenByDescending { it.key.value })

        // Four of a kind
        if (rankCounts[0].value == 4) {
            val fourRank = rankCounts[0].key
            val kickerRank = rankCounts[1].key
            return EvaluatedHand(
                handType = HandType.FOUR_OF_A_KIND,
                primaryRanks = listOf(fourRank),
                kickers = listOf(kickerRank),
                best5Cards = sortedCards,
                descriptionGerman = "Vierling: ${fourRank.nameGermanPlural} mit ${kickerRank.nameGerman}-Kicker"
            )
        }

        // Full House
        if (rankCounts[0].value == 3 && rankCounts[1].value == 2) {
            val tripsRank = rankCounts[0].key
            val pairRank = rankCounts[1].key
            return EvaluatedHand(
                handType = HandType.FULL_HOUSE,
                primaryRanks = listOf(tripsRank, pairRank),
                kickers = emptyList(),
                best5Cards = sortedCards,
                descriptionGerman = "Full House: ${tripsRank.nameGermanPlural} über ${pairRank.nameGermanPlural}"
            )
        }

        // Flush
        if (isFlush) {
            val ranks = sortedCards.map { it.rank }
            return EvaluatedHand(
                handType = HandType.FLUSH,
                primaryRanks = ranks,
                kickers = emptyList(),
                best5Cards = sortedCards,
                descriptionGerman = "Flush in ${sortedCards.first().suit.nameGerman} (${ranks.first().nameGerman}-hoch)"
            )
        }

        // Straight
        if (isStraight) {
            return EvaluatedHand(
                handType = HandType.STRAIGHT,
                primaryRanks = listOf(straightHighRank!!),
                kickers = emptyList(),
                best5Cards = sortedCards,
                descriptionGerman = "Straße, ${straightHighRank.nameGerman}-hoch"
            )
        }

        // Three of a kind
        if (rankCounts[0].value == 3) {
            val tripsRank = rankCounts[0].key
            val kickers = listOf(rankCounts[1].key, rankCounts[2].key)
            return EvaluatedHand(
                handType = HandType.THREE_OF_A_KIND,
                primaryRanks = listOf(tripsRank),
                kickers = kickers,
                best5Cards = sortedCards,
                descriptionGerman = "Drilling: ${tripsRank.nameGermanPlural}"
            )
        }

        // Two Pair
        if (rankCounts[0].value == 2 && rankCounts[1].value == 2) {
            val highPair = rankCounts[0].key
            val lowPair = rankCounts[1].key
            val kicker = rankCounts[2].key
            return EvaluatedHand(
                handType = HandType.TWO_PAIR,
                primaryRanks = listOf(highPair, lowPair),
                kickers = listOf(kicker),
                best5Cards = sortedCards,
                descriptionGerman = "Zwei Paare: ${highPair.nameGermanPlural} und ${lowPair.nameGermanPlural}"
            )
        }

        // One Pair
        if (rankCounts[0].value == 2) {
            val pairRank = rankCounts[0].key
            val kickers = listOf(rankCounts[1].key, rankCounts[2].key, rankCounts[3].key)
            return EvaluatedHand(
                handType = HandType.ONE_PAIR,
                primaryRanks = listOf(pairRank),
                kickers = kickers,
                best5Cards = sortedCards,
                descriptionGerman = "Ein Paar ${pairRank.nameGermanPlural}"
            )
        }

        // High Card
        val ranks = sortedCards.map { it.rank }
        return EvaluatedHand(
            handType = HandType.HIGH_CARD,
            primaryRanks = listOf(ranks.first()),
            kickers = ranks.drop(1),
            best5Cards = sortedCards,
            descriptionGerman = "Höchste Karte: ${ranks.first().nameGerman}"
        )
    }

    private fun getStraightHighRank(sortedCards: List<Card>): Rank? {
        val ranks = sortedCards.map { it.rank.value }.distinct()
        if (ranks.size != 5) return null

        // Standard straight: max - min == 4
        if (ranks[0] - ranks[4] == 4) {
            return Rank.fromValue(ranks[0])
        }

        // Ace-low straight (A, 5, 4, 3, 2)
        if (ranks == listOf(14, 5, 4, 3, 2)) {
            return Rank.FIVE
        }

        return null
    }
}

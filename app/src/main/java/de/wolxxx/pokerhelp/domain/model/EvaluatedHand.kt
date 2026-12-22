package de.wolxxx.pokerhelp.domain.model

data class EvaluatedHand(
    val handType: HandType,
    val primaryRanks: List<Rank>,
    val kickers: List<Rank>,
    val best5Cards: List<Card>,
    val descriptionGerman: String
) : Comparable<EvaluatedHand> {

    override fun compareTo(other: EvaluatedHand): Int {
        if (this.handType.score != other.handType.score) {
            return this.handType.score.compareTo(other.handType.score)
        }
        for (i in 0 until minOf(this.primaryRanks.size, other.primaryRanks.size)) {
            val comp = this.primaryRanks[i].value.compareTo(other.primaryRanks[i].value)
            if (comp != 0) return comp
        }
        for (i in 0 until minOf(this.kickers.size, other.kickers.size)) {
            val comp = this.kickers[i].value.compareTo(other.kickers[i].value)
            if (comp != 0) return comp
        }
        return 0
    }
}

package de.wolxxx.pokerhelp.domain.model

data class BlindPositions(
    val dealerId: String,
    val smallBlindId: String,
    val bigBlindId: String
) {
    companion object {
        /**
         * Verteilt die Positionen in Sitzreihenfolge. Zu zweit ist der Dealer der Small Blind.
         * Ist der Dealer ausgeschieden, rückt der nächste Spieler mit Coins nach.
         */
        fun of(players: List<Player>, dealerId: String): BlindPositions? {
            val active = players.filterNot { it.isEliminated }
            if (active.size < 2) return null
            val dealer = active.find { it.id == dealerId } ?: nextActive(players, dealerId) ?: return null
            val dealerIndex = active.indexOf(dealer)
            val smallBlindIndex = if (active.size == 2) dealerIndex else dealerIndex + 1
            return BlindPositions(
                dealerId = dealer.id,
                smallBlindId = active[smallBlindIndex % active.size].id,
                bigBlindId = active[(smallBlindIndex + 1) % active.size].id
            )
        }

        /** Der nächste Spieler mit Coins nach [playerId] in Sitzreihenfolge. */
        fun nextActive(players: List<Player>, playerId: String): Player? {
            val index = players.indexOfFirst { it.id == playerId }
            return (players.drop(index + 1) + players.take(index + 1)).firstOrNull { !it.isEliminated }
        }
    }
}

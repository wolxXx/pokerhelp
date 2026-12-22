package de.wolxxx.pokerhelp.data

import de.wolxxx.pokerhelp.domain.model.Card
import de.wolxxx.pokerhelp.domain.model.Player
import de.wolxxx.pokerhelp.domain.model.Rank
import de.wolxxx.pokerhelp.domain.model.Suit
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Alles, was nötig ist, um eine Runde nach dem Schließen der App fortzusetzen. */
data class SavedGame(
    val communityCards: List<Card?>,
    val players: List<Player>,
    val smallBlind: Int,
    val bigBlind: Int,
    val dealerId: String,
    val postedBlinds: Map<String, Int>,
    val outPlayerIds: Set<String> = emptySet()
)

@Serializable
internal data class CardJson(val rank: String, val suit: String)

@Serializable
internal data class PlayerJson(
    val id: String,
    val name: String,
    val holeCards: List<CardJson>,
    val betAmount: Int,
    val isFolded: Boolean,
    val isAllIn: Boolean,
    val startingStack: Int
)

@Serializable
internal data class SavedGameJson(
    val communityCards: List<CardJson?>,
    val players: List<PlayerJson>,
    val smallBlind: Int,
    val bigBlind: Int,
    val dealerId: String,
    val postedBlinds: Map<String, Int>,
    val outPlayerIds: Set<String> = emptySet()
)

object SavedGameCodec {

    private const val BOARD_SIZE = 5
    private const val MIN_PLAYERS = 2

    private val json = Json { ignoreUnknownKeys = true }

    fun encode(game: SavedGame): String = json.encodeToString(
        SavedGameJson(
            communityCards = game.communityCards.map { it?.toJson() },
            players = game.players.map { player ->
                PlayerJson(
                    id = player.id,
                    name = player.name,
                    holeCards = player.holeCards.map { it.toJson() },
                    betAmount = player.betAmount,
                    isFolded = player.isFolded,
                    isAllIn = player.isAllIn,
                    startingStack = player.startingStack
                )
            },
            smallBlind = game.smallBlind,
            bigBlind = game.bigBlind,
            dealerId = game.dealerId,
            postedBlinds = game.postedBlinds,
            outPlayerIds = game.outPlayerIds
        )
    )

    /** Liefert null, wenn der Text kein gültiger Spielstand ist. */
    fun decode(text: String): SavedGame? = try {
        json.decodeFromString<SavedGameJson>(text).toGame()
            .takeIf { it.communityCards.size == BOARD_SIZE && it.players.size >= MIN_PLAYERS }
    } catch (_: SerializationException) {
        null
    } catch (_: IllegalArgumentException) {
        // Unbekannter Kartenname
        null
    }

    private fun SavedGameJson.toGame() = SavedGame(
        communityCards = communityCards.map { it?.toCard() },
        players = players.map { player ->
            Player(
                id = player.id,
                name = player.name,
                holeCards = player.holeCards.map { it.toCard() },
                betAmount = player.betAmount,
                isFolded = player.isFolded,
                isAllIn = player.isAllIn,
                startingStack = player.startingStack
            )
        },
        smallBlind = smallBlind,
        bigBlind = bigBlind,
        dealerId = dealerId,
        postedBlinds = postedBlinds,
        outPlayerIds = outPlayerIds
    )

    private fun Card.toJson() = CardJson(rank.name, suit.name)

    private fun CardJson.toCard() = Card(Rank.valueOf(rank), Suit.valueOf(suit))
}

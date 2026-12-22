package de.wolxxx.pokerhelp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.wolxxx.pokerhelp.data.GameStorage
import de.wolxxx.pokerhelp.data.SavedGame
import de.wolxxx.pokerhelp.domain.evaluator.EquityCalculator
import de.wolxxx.pokerhelp.domain.evaluator.EquityResult
import de.wolxxx.pokerhelp.domain.evaluator.PotOdds
import de.wolxxx.pokerhelp.domain.evaluator.PotOddsCalculator
import de.wolxxx.pokerhelp.domain.evaluator.SidePotCalculator
import de.wolxxx.pokerhelp.domain.model.BlindPositions
import de.wolxxx.pokerhelp.domain.model.Card
import de.wolxxx.pokerhelp.domain.model.GameEvaluationResult
import de.wolxxx.pokerhelp.domain.model.Player
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private const val DEFAULT_STACK = 1000
private const val DEFAULT_SMALL_BLIND = 10
private const val DEFAULT_BIG_BLIND = 20

sealed interface CardPickerTarget {
    data class CommunitySlot(val index: Int) : CardPickerTarget
    data class PlayerHoleCard(val playerId: String, val cardIndex: Int) : CardPickerTarget
}

data class PokerUiState(
    val communityCards: List<Card?> = List(5) { null },
    val players: List<Player> = listOf(
        Player(id = "1", name = "Spieler 1", startingStack = DEFAULT_STACK),
        Player(id = "2", name = "Spieler 2", startingStack = DEFAULT_STACK)
    ),
    val activeCardPickerTarget: CardPickerTarget? = null,
    val gameResult: GameEvaluationResult? = null,
    val equity: EquityResult? = null,
    val smallBlind: Int = DEFAULT_SMALL_BLIND,
    val bigBlind: Int = DEFAULT_BIG_BLIND,
    val dealerId: String = "1",
    /** Zu Beginn der Hand automatisch gesetzte Blinds je Spieler-ID. */
    val postedBlinds: Map<String, Int> = emptyMap(),
    /** Spieler, die zu Beginn dieser Hand keine Coins mehr hatten. */
    val outPlayerIds: Set<String> = emptySet()
) {
    /**
     * Ausgeschiedene stehen unten. [players] selbst bleibt in Sitzreihenfolge, weil sich Dealer
     * und Blinds danach richten. Die Anzeige ändert sich nur von Hand zu Hand, damit beim
     * Eintippen von Coins keine Karte verspringt.
     */
    val playersForDisplay: List<Player>
        get() = players.sortedBy { it.id in outPlayerIds }

    /** Der Spieler, vor den [playerId] beim Hochschieben rückt; Ausgeschiedene bleiben unten. */
    fun playerAbove(playerId: String): Player? {
        val index = playersForDisplay.indexOfFirst { it.id == playerId }
        val above = playersForDisplay.getOrNull(index - 1) ?: return null
        return above.takeIf { (it.id in outPlayerIds) == (playerId in outPlayerIds) }
    }

    val blindPositions: BlindPositions?
        get() = BlindPositions.of(players, dealerId)

    /** Wahr, solange außer den Blinds noch nichts eingegeben wurde. */
    val isFreshHand: Boolean
        get() = communityCards.all { it == null } && players.all {
            it.holeCards.isEmpty() && !it.isFolded && it.betAmount == (postedBlinds[it.id] ?: 0)
        }

    /** Spieler ohne Coins sind ausgeschieden und nehmen nicht an der Hand teil. */
    val participants: List<Player>
        get() = players.filterNot { it.isEliminated }

    val hasInvalidBets: Boolean
        get() = players.any { it.isBetTooHigh }

    fun potOddsFor(player: Player): PotOdds? =
        if (hasInvalidBets || player.isEliminated) null
        else PotOddsCalculator.calculate(player, participants)

    val usedCards: Set<Card>
        get() {
            val comm = communityCards.filterNotNull().toSet()
            val hole = players.flatMap { it.holeCards }.toSet()
            return comm + hole
        }
}

class PokerViewModel(
    private val storage: GameStorage,
    private val equityDispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private data class EquityInput(val players: List<Player>, val board: List<Card>)

    private var equityInput: EquityInput? = null
    private var equityJob: Job? = null

    private val _uiState = MutableStateFlow(PokerUiState())
    val uiState: StateFlow<PokerUiState> = _uiState.asStateFlow()

    init {
        val saved = storage.load()
        _uiState.update { it.restoredFrom(saved) ?: it.withPostedBlinds() }
        calculateEvaluation()
    }

    @OptIn(ExperimentalUuidApi::class)
    fun addPlayer() {
        updateSetup { currentState ->
            val nextNum = currentState.players.size + 1
            val newPlayer = Player(
                id = Uuid.random().toString(),
                name = "Spieler $nextNum",
                betAmount = 0,
                startingStack = DEFAULT_STACK
            )
            currentState.copy(players = currentState.players + newPlayer)
        }
    }

    fun removePlayer(playerId: String) {
        updateSetup { currentState ->
            if (currentState.players.size <= 2) return@updateSetup currentState
            val updated = currentState.players.filterNot { it.id == playerId }
            val dealerId = if (currentState.dealerId == playerId) {
                // Der nächste Spieler am Tisch übernimmt den Dealer-Button.
                val index = currentState.players.indexOfFirst { it.id == playerId }
                updated[index % updated.size].id
            } else {
                currentState.dealerId
            }
            currentState.copy(players = updated, dealerId = dealerId)
        }
    }

    /** Setzt den Spieler einen Platz nach oben. Dealer und Blinds folgen der neuen Sitzreihenfolge. */
    fun movePlayerUp(playerId: String) {
        updateSetup { currentState ->
            val above = currentState.playerAbove(playerId) ?: return@updateSetup currentState
            val player = currentState.players.first { it.id == playerId }
            val reordered = currentState.players.toMutableList()
            reordered.remove(player)
            reordered.add(reordered.indexOf(above), player)
            currentState.copy(players = reordered)
        }
    }

    /** Neue Blinds gelten sofort, wenn die Hand noch unberührt ist, sonst ab der nächsten. */
    fun updateSmallBlind(amount: Int) = updateSetup { it.copy(smallBlind = amount) }

    fun updateBigBlind(amount: Int) = updateSetup { it.copy(bigBlind = amount) }

    fun moveDealer() = updateSetup { it.withDealerAfter(it.blindPositions?.dealerId ?: it.dealerId) }

    private fun updateSetup(change: (PokerUiState) -> PokerUiState) {
        _uiState.update { current ->
            val changed = change(current)
            if (current.isFreshHand) changed.withPostedBlinds() else changed
        }
        calculateEvaluation()
    }

    private fun PokerUiState.withDealerAfter(playerId: String): PokerUiState =
        copy(dealerId = BlindPositions.nextActive(players, playerId)?.id ?: dealerId)

    private fun PokerUiState.withPostedBlinds(): PokerUiState {
        val cleared = copy(players = players.map { it.copy(betAmount = 0, isAllIn = false) })
        val positions = cleared.blindPositions
        val posted = cleared.players.associate { player ->
            val blind = when (player.id) {
                positions?.smallBlindId -> smallBlind
                positions?.bigBlindId -> bigBlind
                else -> 0
            }
            player.id to minOf(blind, player.startingStack)
        }
        return cleared.copy(
            postedBlinds = posted,
            players = cleared.players.map { player ->
                val bet = posted.getValue(player.id)
                player.copy(betAmount = bet, isAllIn = bet > 0 && bet == player.startingStack)
            }
        )
    }

    fun updatePlayerName(playerId: String, newName: String) {
        _uiState.update { currentState ->
            val updated = currentState.players.map { p ->
                if (p.id == playerId) p.copy(name = newName) else p
            }
            currentState.copy(players = updated)
        }
        calculateEvaluation()
    }

    fun updatePlayerStack(playerId: String, newStack: Int) {
        updateSetup { currentState ->
            val updated = currentState.players.map { p ->
                if (p.id == playerId) {
                    p.copy(
                        startingStack = newStack,
                        betAmount = if (p.isAllIn) newStack else p.betAmount
                    )
                } else p
            }
            currentState.copy(players = updated)
        }
    }

    fun updatePlayerBet(playerId: String, newBet: Int) {
        _uiState.update { currentState ->
            val updated = currentState.players.map { p ->
                if (p.id == playerId) {
                    p.copy(betAmount = newBet, isAllIn = newBet > 0 && newBet == p.startingStack)
                } else p
            }
            currentState.copy(players = updated)
        }
        calculateEvaluation()
    }

    fun togglePlayerFold(playerId: String, isFolded: Boolean) {
        _uiState.update { currentState ->
            val updated = currentState.players.map { p ->
                if (p.id == playerId) p.copy(isFolded = isFolded) else p
            }
            currentState.copy(players = updated)
        }
        calculateEvaluation()
    }

    fun togglePlayerAllIn(playerId: String, isAllIn: Boolean) {
        _uiState.update { currentState ->
            val updated = currentState.players.map { p ->
                if (p.id == playerId) {
                    p.copy(isAllIn = isAllIn, betAmount = if (isAllIn) p.startingStack else 0)
                } else p
            }
            currentState.copy(players = updated)
        }
        calculateEvaluation()
    }

    fun openCardPicker(target: CardPickerTarget) {
        _uiState.update { it.copy(activeCardPickerTarget = target) }
    }

    fun closeCardPicker() {
        _uiState.update { it.copy(activeCardPickerTarget = null) }
    }

    fun selectCard(card: Card) {
        val target = _uiState.value.activeCardPickerTarget ?: return

        _uiState.update { currentState ->
            when (target) {
                is CardPickerTarget.CommunitySlot -> {
                    val newComm = currentState.communityCards.toMutableList()
                    if (target.index in newComm.indices) {
                        newComm[target.index] = card
                    }
                    currentState.copy(
                        communityCards = newComm,
                        activeCardPickerTarget = null
                    )
                }

                is CardPickerTarget.PlayerHoleCard -> {
                    val newPlayers = currentState.players.map { p ->
                        if (p.id == target.playerId) {
                            val newCards = p.holeCards.toMutableList()
                            if (target.cardIndex < newCards.size) {
                                newCards[target.cardIndex] = card
                            } else {
                                newCards.add(card)
                            }
                            p.copy(holeCards = newCards.take(2))
                        } else p
                    }
                    currentState.copy(
                        players = newPlayers,
                        activeCardPickerTarget = null
                    )
                }
            }
        }
        calculateEvaluation()
    }

    fun clearCardSlot(target: CardPickerTarget) {
        _uiState.update { currentState ->
            when (target) {
                is CardPickerTarget.CommunitySlot -> {
                    val newComm = currentState.communityCards.toMutableList()
                    if (target.index in newComm.indices) {
                        newComm[target.index] = null
                    }
                    currentState.copy(communityCards = newComm)
                }

                is CardPickerTarget.PlayerHoleCard -> {
                    val newPlayers = currentState.players.map { p ->
                        if (p.id == target.playerId) {
                            val newCards = p.holeCards.toMutableList()
                            if (target.cardIndex in newCards.indices) {
                                newCards.removeAt(target.cardIndex)
                            }
                            p.copy(holeCards = newCards)
                        } else p
                    }
                    currentState.copy(players = newPlayers)
                }
            }
        }
        calculateEvaluation()
    }

    fun clearAllCommunityCards() {
        _uiState.update { currentState ->
            currentState.copy(communityCards = List(5) { null })
        }
        calculateEvaluation()
    }

    /** Übernimmt die neuen Coin-Stände, schiebt den Dealer weiter und setzt die Blinds. */
    fun startNextHand() {
        val result = _uiState.value.gameResult?.takeIf { it.isFinal } ?: return
        val finalStacks = result.playerEvaluations.associate { it.player.id to it.finalStack }
        _uiState.update { currentState ->
            val cleared = currentState.copy(
                communityCards = List(5) { null },
                players = currentState.players.map { p ->
                    p.copy(
                        holeCards = emptyList(),
                        betAmount = 0,
                        isFolded = false,
                        isAllIn = false,
                        startingStack = finalStacks[p.id] ?: p.startingStack
                    )
                }
            )
            // Vom Dealer der gespielten Hand aus zählen, auch wenn er gerade ausgeschieden ist.
            val handDealerId = currentState.blindPositions?.dealerId ?: currentState.dealerId
            cleared
                .copy(outPlayerIds = cleared.players.filter { it.isEliminated }.map { it.id }.toSet())
                .withDealerAfter(handDealerId)
                .withPostedBlinds()
        }
        calculateEvaluation()
    }

    /** Setzt alles zurück: zwei neue Spieler, Start-Coins und Standard-Blinds. */
    fun resetGame() {
        _uiState.update { PokerUiState().withPostedBlinds() }
        calculateEvaluation()
    }

    private fun calculateEvaluation() {
        _uiState.update { state ->
            state.copy(
                gameResult = if (state.hasInvalidBets) null else SidePotCalculator.calculateGame(
                    players = state.participants,
                    communityCards = state.communityCards.filterNotNull()
                )
            )
        }
        storage.save(_uiState.value.toSavedGame())
        updateEquity()
    }

    private fun PokerUiState.toSavedGame() = SavedGame(
        communityCards = communityCards,
        players = players,
        smallBlind = smallBlind,
        bigBlind = bigBlind,
        dealerId = dealerId,
        postedBlinds = postedBlinds,
        outPlayerIds = outPlayerIds
    )

    private fun PokerUiState.restoredFrom(saved: SavedGame?): PokerUiState? = saved?.let {
        copy(
            communityCards = it.communityCards,
            players = it.players,
            smallBlind = it.smallBlind,
            bigBlind = it.bigBlind,
            dealerId = it.dealerId,
            postedBlinds = it.postedBlinds,
            outPlayerIds = it.outPlayerIds
        )
    }

    private fun updateEquity() {
        val state = _uiState.value
        val input = EquityInput(
            // Namen und Beträge beeinflussen die Gewinnchance nicht.
            players = state.participants.map {
                Player(id = it.id, name = "", holeCards = it.holeCards, isFolded = it.isFolded)
            },
            board = state.communityCards.filterNotNull()
        )
        if (input == equityInput) return
        equityInput = input

        equityJob?.cancel()
        _uiState.update { it.copy(equity = null) }
        equityJob = viewModelScope.launch {
            val equity = withContext(equityDispatcher) {
                EquityCalculator.calculate(input.players, input.board)
            }
            _uiState.update { it.copy(equity = equity) }
        }
    }
}

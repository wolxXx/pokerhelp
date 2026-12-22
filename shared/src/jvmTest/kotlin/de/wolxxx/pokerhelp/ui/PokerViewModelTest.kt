package de.wolxxx.pokerhelp.ui

import de.wolxxx.pokerhelp.data.GameStorage
import de.wolxxx.pokerhelp.data.SavedGame
import de.wolxxx.pokerhelp.data.SavedGameCodec
import de.wolxxx.pokerhelp.domain.model.Card
import de.wolxxx.pokerhelp.domain.model.Rank
import de.wolxxx.pokerhelp.domain.model.Suit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PokerViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val storage = object : GameStorage {
        var text: String? = null
        override fun load() = text?.let { SavedGameCodec.decode(it) }
        override fun save(game: SavedGame) {
            text = SavedGameCodec.encode(game)
        }
    }
    private lateinit var viewModel: PokerViewModel
    private val state get() = viewModel.uiState.value

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = PokerViewModel(storage, dispatcher)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun pick(target: CardPickerTarget, rank: Rank, suit: Suit) {
        viewModel.openCardPicker(target)
        viewModel.selectCard(Card(rank, suit))
    }

    @Test
    fun allInFollowsStackAndCanBeSwitchedOff() {
        viewModel.togglePlayerAllIn("1", true)
        assertEquals(1000, state.players[0].betAmount)
        viewModel.updatePlayerStack("1", 700)
        assertEquals(700, state.players[0].betAmount)
        viewModel.togglePlayerAllIn("1", false)
        assertEquals(0, state.players[0].betAmount)
        viewModel.updatePlayerBet("1", 700)
        assertTrue(state.players[0].isAllIn)
    }

    @Test
    fun betAboveStackBlocksEvaluation() {
        viewModel.updatePlayerBet("1", 1001)
        assertTrue(state.hasInvalidBets)
        assertNull(state.gameResult)
        viewModel.updatePlayerBet("1", 100)
        assertNotNull(state.gameResult)
    }

    @Test
    fun nextHandCarriesStacksAndEliminatesBrokePlayer() {
        viewModel.startNextHand()
        assertEquals("Vorläufiges Ergebnis darf nicht übernommen werden", "1", state.dealerId)

        viewModel.addPlayer()
        viewModel.updatePlayerStack("1", 300)
        viewModel.updatePlayerStack("2", 500)
        viewModel.togglePlayerAllIn("1", true)
        viewModel.togglePlayerAllIn("2", true)
        viewModel.togglePlayerFold(state.players[2].id, true)
        pick(CardPickerTarget.PlayerHoleCard("1", 0), Rank.KING, Suit.SPADES)
        pick(CardPickerTarget.PlayerHoleCard("1", 1), Rank.KING, Suit.HEARTS)
        pick(CardPickerTarget.PlayerHoleCard("2", 0), Rank.ACE, Suit.SPADES)
        pick(CardPickerTarget.PlayerHoleCard("2", 1), Rank.ACE, Suit.HEARTS)
        listOf(Rank.TEN, Rank.EIGHT, Rank.SIX, Rank.FOUR, Rank.TWO).forEachIndexed { i, rank ->
            pick(CardPickerTarget.CommunitySlot(i), rank, if (i % 2 == 0) Suit.CLUBS else Suit.DIAMONDS)
        }
        assertEquals(1.0, state.equity!!.byPlayerId.getValue("2"), 1e-9)

        viewModel.startNextHand()

        // Spieler 3 verliert beim Passen seinen Big Blind von 20.
        assertEquals(listOf(0, 820, 980), state.players.map { it.startingStack })
        assertTrue(state.players.all { it.holeCards.isEmpty() && !it.isFolded })
        assertEquals(2, state.participants.size)
        assertNull(state.equity)
        // Dealer wandert zu Spieler 2, der zu zweit auch Small Blind ist.
        assertEquals("2", state.dealerId)
        assertEquals(listOf(0, 10, 20), state.players.map { it.betAmount })

        viewModel.updatePlayerStack("1", 500)
        assertFalse(state.players[0].isEliminated)
    }

    @Test
    fun callMatchesHighestBetOrGoesAllIn() {
        fun call() {
            val player = state.players[1]
            viewModel.updatePlayerBet("2", player.betAmount + state.potOddsFor(player)!!.toCall)
        }
        viewModel.updatePlayerBet("1", 400)
        call()
        assertEquals(400, state.players[1].betAmount)
        assertFalse(state.players[1].isAllIn)
        assertNull(state.potOddsFor(state.players[1]))

        viewModel.updatePlayerStack("2", 600)
        viewModel.updatePlayerBet("1", 900)
        call()
        assertEquals(600, state.players[1].betAmount)
        assertTrue(state.players[1].isAllIn)
    }

    @Test
    fun blindsFollowDealerAndPlayerCount() {
        assertEquals(listOf(10, 20), state.players.map { it.betAmount })
        viewModel.addPlayer()
        assertEquals(listOf(0, 10, 20), state.players.map { it.betAmount })
        viewModel.moveDealer()
        assertEquals(listOf(20, 0, 10), state.players.map { it.betAmount })
        viewModel.updateBigBlind(50)
        assertEquals(listOf(50, 0, 10), state.players.map { it.betAmount })
        viewModel.removePlayer("2")
        assertEquals("Dealer-Button geht an den nächsten Spieler", state.players[1].id, state.dealerId)
        assertEquals(listOf(50, 10), state.players.map { it.betAmount })
    }

    @Test
    fun blindChangesDuringHandKeepBets() {
        viewModel.updatePlayerBet("1", 200)
        viewModel.updateBigBlind(100)
        assertEquals(listOf(200, 20), state.players.map { it.betAmount })
        viewModel.togglePlayerFold("2", true)
        viewModel.startNextHand()
        // Zu zweit wechselt der Dealer und damit der Small Blind zu Spieler 2.
        assertEquals(listOf(100, 10), state.players.map { it.betAmount })
    }

    @Test
    fun shortStackPostsBlindAllIn() {
        viewModel.updatePlayerStack("2", 0)
        viewModel.updatePlayerStack("2", 1)
        viewModel.updatePlayerStack("2", 15)
        assertEquals(listOf(10, 15), state.players.map { it.betAmount })
        assertTrue(state.players[1].isAllIn)
        viewModel.updatePlayerStack("2", 150)
        assertEquals(20, state.players[1].betAmount)
        assertFalse(state.players[1].isAllIn)
    }

    @Test
    fun resetRestoresInitialState() {
        val initial = state
        viewModel.addPlayer()
        viewModel.moveDealer()
        viewModel.updatePlayerName("1", "Alice")
        viewModel.updatePlayerStack("1", 300)
        viewModel.updateBigBlind(100)
        pick(CardPickerTarget.PlayerHoleCard("1", 0), Rank.ACE, Suit.SPADES)
        pick(CardPickerTarget.PlayerHoleCard("1", 1), Rank.ACE, Suit.HEARTS)
        pick(CardPickerTarget.CommunitySlot(0), Rank.TWO, Suit.CLUBS)
        assertNotNull(state.equity)

        viewModel.resetGame()

        assertEquals(initial, state)
    }

    @Test
    fun gameSurvivesRestart() {
        viewModel.addPlayer()
        viewModel.updatePlayerName("1", "Jörg \"Ass\"")
        viewModel.updatePlayerStack("2", 750)
        viewModel.updateBigBlind(40)
        viewModel.moveDealer()
        viewModel.togglePlayerAllIn("2", true)
        viewModel.togglePlayerFold(state.players[2].id, true)
        pick(CardPickerTarget.PlayerHoleCard("1", 0), Rank.ACE, Suit.SPADES)
        pick(CardPickerTarget.CommunitySlot(3), Rank.TWO, Suit.CLUBS)
        val before = state

        viewModel = PokerViewModel(storage, dispatcher)

        assertEquals(before, state)
    }

    @Test
    fun eliminatedPlayersMoveToBottomOnNextHand() {
        viewModel.addPlayer()
        val third = state.players[2].id
        // Spieler 1 verliert alles gegen Spieler 2, Spieler 3 passt.
        viewModel.togglePlayerAllIn("1", true)
        viewModel.togglePlayerAllIn("2", true)
        viewModel.togglePlayerFold(third, true)
        pick(CardPickerTarget.PlayerHoleCard("1", 0), Rank.KING, Suit.SPADES)
        pick(CardPickerTarget.PlayerHoleCard("1", 1), Rank.KING, Suit.HEARTS)
        pick(CardPickerTarget.PlayerHoleCard("2", 0), Rank.ACE, Suit.SPADES)
        pick(CardPickerTarget.PlayerHoleCard("2", 1), Rank.ACE, Suit.HEARTS)
        listOf(Rank.TEN, Rank.EIGHT, Rank.SIX, Rank.FOUR, Rank.TWO).forEachIndexed { i, rank ->
            pick(CardPickerTarget.CommunitySlot(i), rank, if (i % 2 == 0) Suit.CLUBS else Suit.DIAMONDS)
        }
        assertEquals(listOf("1", "2", third), state.playersForDisplay.map { it.id })

        viewModel.startNextHand()

        assertEquals(listOf("2", third, "1"), state.playersForDisplay.map { it.id })
        assertEquals("Sitzreihenfolge bleibt", listOf("1", "2", third), state.players.map { it.id })

        // Weder Tippen noch Neustart verschiebt die Karten während der Hand.
        viewModel.updatePlayerStack("1", 500)
        viewModel.updatePlayerStack("2", 0)
        assertEquals(listOf("2", third, "1"), state.playersForDisplay.map { it.id })
        viewModel = PokerViewModel(storage, dispatcher)
        assertEquals(listOf("2", third, "1"), state.playersForDisplay.map { it.id })

        // Nach dem Wiedereinstieg kehrt der Spieler zur nächsten Hand an seinen Platz zurück.
        viewModel.updatePlayerStack("2", 1000)
        viewModel.togglePlayerFold("2", true)
        viewModel.togglePlayerFold(third, true)
        viewModel.startNextHand()
        assertEquals(listOf("1", "2", third), state.playersForDisplay.map { it.id })
    }

    @Test
    fun movingPlayerUpChangesSeatsAndBlinds() {
        viewModel.addPlayer()
        val third = state.players[2].id
        assertNull(state.playerAbove("1"))

        viewModel.movePlayerUp(third)

        assertEquals(listOf("1", third, "2"), state.players.map { it.id })
        // Dealer bleibt Spieler 1, die Blinds folgen der neuen Reihenfolge.
        assertEquals(listOf(0, 10, 20), state.players.map { it.betAmount })

        viewModel.updatePlayerBet("2", 300)
        viewModel.movePlayerUp("2")
        assertEquals(listOf("1", "2", third), state.players.map { it.id })
        assertEquals("Einsätze bleiben in laufender Hand", listOf(0, 300, 10), state.players.map { it.betAmount })

        viewModel.movePlayerUp("1")
        assertEquals("Ganz oben passiert nichts", listOf("1", "2", third), state.players.map { it.id })
    }

    @Test
    fun movingSkipsEliminatedPlayers() {
        viewModel.addPlayer()
        val third = state.players[2].id
        val saved = storage.load()!!
        storage.save(
            saved.copy(
                players = saved.players.map { if (it.id == "2") it.copy(startingStack = 0, betAmount = 0) else it },
                outPlayerIds = setOf("2")
            )
        )
        viewModel = PokerViewModel(storage, dispatcher)
        assertEquals(listOf("1", third, "2"), state.playersForDisplay.map { it.id })
        assertNull("Ausgeschiedene bleiben unten", state.playerAbove("2"))

        viewModel.movePlayerUp(third)

        assertEquals(listOf(third, "1", "2"), state.playersForDisplay.map { it.id })
    }
}

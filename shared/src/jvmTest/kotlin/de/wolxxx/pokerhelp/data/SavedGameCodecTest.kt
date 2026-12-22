package de.wolxxx.pokerhelp.data

import de.wolxxx.pokerhelp.domain.model.Card
import de.wolxxx.pokerhelp.domain.model.Player
import de.wolxxx.pokerhelp.domain.model.Rank
import de.wolxxx.pokerhelp.domain.model.Suit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SavedGameCodecTest {

    @Test
    fun brokenDataIsIgnored() {
        val valid = SavedGameCodec.encode(
            SavedGame(
                communityCards = listOf(Card(Rank.ACE, Suit.SPADES), null, null, null, null),
                players = listOf(Player("1", "A"), Player("2", "B")),
                smallBlind = 10,
                bigBlind = 20,
                dealerId = "1",
                postedBlinds = emptyMap()
            )
        )
        assertEquals(2, SavedGameCodec.decode(valid)?.players?.size)

        for (broken in listOf("", "kein json", "{}", "null", valid.dropLast(5), valid.replace("ACE", "XYZ"))) {
            assertNull(broken, SavedGameCodec.decode(broken))
        }
    }

    /** Genau so haben ältere App-Versionen gespeichert; solche Stände müssen lesbar bleiben. */
    @Test
    fun readsGamesFromEarlierVersions() {
        val text = """{"communityCards":[{"rank":"TWO","suit":"CLUBS"},null,null,null,null],""" +
            """"players":[{"id":"1","name":"A","holeCards":[{"rank":"ACE","suit":"SPADES"}],""" +
            """"betAmount":10,"isFolded":false,"isAllIn":false,"startingStack":1000},""" +
            """{"id":"2","name":"B","holeCards":[],"betAmount":20,"isFolded":true,"isAllIn":false,""" +
            """"startingStack":900}],"smallBlind":10,"bigBlind":20,"dealerId":"1",""" +
            """"postedBlinds":{"1":10,"2":20}}"""
        val game = SavedGameCodec.decode(text)!!
        assertEquals(Card(Rank.TWO, Suit.CLUBS), game.communityCards[0])
        assertEquals(listOf(Card(Rank.ACE, Suit.SPADES)), game.players[0].holeCards)
        assertEquals(900, game.players[1].startingStack)
        assertEquals(text, SavedGameCodec.encode(game))
    }
}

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
}

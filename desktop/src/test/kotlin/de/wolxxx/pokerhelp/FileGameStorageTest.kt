package de.wolxxx.pokerhelp

import de.wolxxx.pokerhelp.data.SavedGame
import de.wolxxx.pokerhelp.domain.model.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Path
import kotlin.io.path.writeText

class FileGameStorageTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val game = SavedGame(
        communityCards = List(5) { null },
        players = listOf(Player("1", "Jörg", startingStack = 500), Player("2", "B")),
        smallBlind = 10,
        bigBlind = 20,
        dealerId = "1",
        postedBlinds = mapOf("1" to 10)
    )

    @Test
    fun savesAndOverwrites() {
        val file = folder.root.toPath().resolve("neu/game.json")
        assertNull(FileGameStorage(file).load())
        FileGameStorage(file).save(game)
        FileGameStorage(file).save(game.copy(bigBlind = 40))
        assertEquals(game.copy(bigBlind = 40), FileGameStorage(file).load())
    }

    @Test
    fun brokenFileStartsFresh() {
        val file = folder.root.toPath().resolve("game.json")
        file.writeText("kaputt")
        assertNull(FileGameStorage(file).load())
    }

    @Test
    fun usesUsualDataDirectories() {
        fun path(os: String, env: Map<String, String> = emptyMap()) =
            FileGameStorage.defaultFile(os, "/home/x", env)
        assertEquals(Path.of("/home/x/.local/share/PokerHelp/game.json"), path("Linux"))
        assertEquals(Path.of("/data/PokerHelp/game.json"), path("Linux", mapOf("XDG_DATA_HOME" to "/data")))
        assertEquals(Path.of("/home/x/Library/Application Support/PokerHelp/game.json"), path("Mac OS X"))
        assertEquals(Path.of("/roaming/PokerHelp/game.json"), path("Windows 11", mapOf("APPDATA" to "/roaming")))
    }
}

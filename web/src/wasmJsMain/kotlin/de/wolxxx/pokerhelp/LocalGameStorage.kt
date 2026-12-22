package de.wolxxx.pokerhelp

import de.wolxxx.pokerhelp.data.GameStorage
import de.wolxxx.pokerhelp.data.SavedGame
import de.wolxxx.pokerhelp.data.SavedGameCodec
import kotlinx.browser.localStorage

/** Speichert den Spielstand im Browser. Ist das gesperrt, läuft das Spiel ohne Speichern weiter. */
class LocalGameStorage : GameStorage {

    override fun load(): SavedGame? = try {
        localStorage.getItem(KEY)?.let { SavedGameCodec.decode(it) }
    } catch (e: Throwable) {
        println("Spielstand nicht lesbar: $e")
        null
    }

    override fun save(game: SavedGame) {
        try {
            localStorage.setItem(KEY, SavedGameCodec.encode(game))
        } catch (e: Throwable) {
            println("Spielstand nicht gespeichert: $e")
        }
    }

    private companion object {
        const val KEY = "pokerhelp.game"
    }
}

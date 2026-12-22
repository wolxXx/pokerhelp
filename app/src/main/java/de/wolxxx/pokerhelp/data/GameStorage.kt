package de.wolxxx.pokerhelp.data

import android.content.Context
import androidx.core.content.edit

interface GameStorage {
    fun load(): SavedGame?
    fun save(game: SavedGame)
}

/**
 * Speichert den Spielstand auf dem Gerät. Der Stand ist klein und wird beim Start synchron
 * gelesen, damit nicht kurz ein leeres Spiel erscheint.
 */
class PreferencesGameStorage(context: Context) : GameStorage {

    private val preferences =
        context.applicationContext.getSharedPreferences("saved_game", Context.MODE_PRIVATE)

    override fun load(): SavedGame? =
        preferences.getString(KEY_GAME, null)?.let { SavedGameCodec.decode(it) }

    override fun save(game: SavedGame) {
        preferences.edit { putString(KEY_GAME, SavedGameCodec.encode(game)) }
    }

    private companion object {
        const val KEY_GAME = "game"
    }
}

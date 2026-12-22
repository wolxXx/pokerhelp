package de.wolxxx.pokerhelp.data

/** Ablage für den einen Spielstand; jede Plattform bringt ihre eigene Umsetzung mit. */
interface GameStorage {
    fun load(): SavedGame?
    fun save(game: SavedGame)
}

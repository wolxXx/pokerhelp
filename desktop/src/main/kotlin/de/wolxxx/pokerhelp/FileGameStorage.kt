package de.wolxxx.pokerhelp

import de.wolxxx.pokerhelp.data.GameStorage
import de.wolxxx.pokerhelp.data.SavedGame
import de.wolxxx.pokerhelp.data.SavedGameCodec
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

/** Speichert den Spielstand als JSON-Datei im Datenordner des Benutzers. */
class FileGameStorage(private val file: Path = defaultFile()) : GameStorage {

    override fun load(): SavedGame? = try {
        if (file.exists()) SavedGameCodec.decode(file.readText()) else null
    } catch (e: IOException) {
        System.err.println("Spielstand nicht lesbar: $e")
        null
    }

    override fun save(game: SavedGame) {
        try {
            file.parent.createDirectories()
            // Erst daneben schreiben, damit ein Abbruch nie den alten Stand zerstört.
            val temporary = file.resolveSibling("${file.fileName}.tmp")
            temporary.writeText(SavedGameCodec.encode(game))
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING)
        } catch (e: IOException) {
            System.err.println("Spielstand nicht gespeichert: $e")
        }
    }

    companion object {
        fun defaultFile(
            osName: String = System.getProperty("os.name"),
            home: String = System.getProperty("user.home"),
            environment: Map<String, String> = System.getenv()
        ): Path {
            val dataDirectory = when {
                osName.startsWith("Mac") -> Path.of(home, "Library", "Application Support")
                osName.startsWith("Windows") ->
                    environment["APPDATA"]?.let { Path.of(it) } ?: Path.of(home, "AppData", "Roaming")
                else ->
                    environment["XDG_DATA_HOME"]?.takeIf { it.isNotBlank() }?.let { Path.of(it) }
                        ?: Path.of(home, ".local", "share")
            }
            return dataDirectory.resolve("PokerHelp").resolve("game.json")
        }
    }
}

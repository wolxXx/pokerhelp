package de.wolxxx.pokerhelp

import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runDesktopComposeUiTest
import de.wolxxx.pokerhelp.ui.PokerAppScreen
import de.wolxxx.pokerhelp.ui.theme.PokerhelpTheme
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalTestApi::class)
class DesktopAppTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val storage by lazy { FileGameStorage(folder.root.toPath().resolve("game.json")) }

    private fun DesktopComposeUiTest.showApp() = setContent {
        PokerhelpTheme(darkTheme = false) { PokerAppScreen(storage) }
    }

    /** Legt ein Bild unter build/screenshots ab, um das Layout ohne Fenster prüfen zu können. */
    private fun DesktopComposeUiTest.screenshot(name: String) {
        val image = Image.makeFromBitmap(onRoot().captureToImage().asSkiaBitmap())
        val file = File("build/screenshots/$name.png")
        file.parentFile.mkdirs()
        file.writeBytes(image.encodeToData(EncodedImageFormat.PNG)!!.bytes)
    }

    @Test
    fun wideWindowShowsInputAndResultTogether() = runDesktopComposeUiTest(width = 1200, height = 850) {
        showApp()
        onNodeWithText("Board").assertIsDisplayed()
        onNodeWithText("Pot-Aufschlüsselung (Side Pots)").assertIsDisplayed()
        onAllNodesWithText("Fold")[1].performClick()
        waitForIdle()
        screenshot("wide")
        assertEquals(true, storage.load()!!.players[1].isFolded)
    }

    @Test
    fun narrowWindowNavigatesToResultAndBack() = runDesktopComposeUiTest(width = 420, height = 850) {
        showApp()
        onAllNodesWithText("Fold")[1].performClick()
        waitForIdle()
        screenshot("narrow")
        onNodeWithText("Ergebnis berechnen", useUnmergedTree = true).performClick()
        onNodeWithText("Auswertung").assertIsDisplayed()
        onNodeWithContentDescription("Zurück").performClick()
        onNodeWithText("Board").assertIsDisplayed()
    }

    @Test
    fun arrowMovesPlayerUp() = runDesktopComposeUiTest(width = 412, height = 915) {
        showApp()
        onNodeWithText("Hinzufügen").performClick()
        waitForIdle()
        onAllNodesWithContentDescription("Spieler nach oben")[2].performClick()
        waitForIdle()
        screenshot("reordered")
        assertEquals(
            listOf("Spieler 1", "Spieler 3", "Spieler 2"),
            storage.load()!!.players.map { it.name }
        )
    }
}

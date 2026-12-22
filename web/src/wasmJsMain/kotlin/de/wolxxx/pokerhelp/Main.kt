package de.wolxxx.pokerhelp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.window.ComposeViewport
import de.wolxxx.pokerhelp.resources.Res
import de.wolxxx.pokerhelp.resources.emoji
import de.wolxxx.pokerhelp.resources.symbols
import de.wolxxx.pokerhelp.ui.PokerAppScreen
import de.wolxxx.pokerhelp.ui.theme.PokerhelpTheme
import kotlinx.browser.document
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.preloadFont

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val storage = LocalGameStorage()
    ComposeViewport(viewportContainerId = "app") {
        if (symbolFontsReady()) {
            LaunchedEffect(Unit) { document.getElementById("loading")?.remove() }
            PokerhelpTheme {
                PokerAppScreen(storage)
            }
        }
    }
}

/**
 * Der Standardschrift im Browser fehlen Zeichen wie ♠, 🏆 und →. Compose würde sie von
 * Google-Servern nachladen; deshalb liegen kleine Schriften nur mit diesen Zeichen bei.
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
private fun symbolFontsReady(): Boolean {
    val symbolFont by preloadFont(Res.font.symbols)
    val emojiFont by preloadFont(Res.font.emoji)
    val resolver = LocalFontFamilyResolver.current
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(symbolFont, emojiFont) {
        val fonts = listOfNotNull(symbolFont, emojiFont)
        if (fonts.size == 2) {
            fonts.forEach { resolver.preload(FontFamily(it)) }
            ready = true
        }
    }
    return ready
}

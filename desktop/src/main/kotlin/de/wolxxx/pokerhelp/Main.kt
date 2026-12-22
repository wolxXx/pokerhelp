package de.wolxxx.pokerhelp

import androidx.compose.runtime.remember
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import de.wolxxx.pokerhelp.ui.PokerAppScreen
import de.wolxxx.pokerhelp.ui.theme.PokerhelpTheme
import java.awt.Dimension

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        state = rememberWindowState(size = DpSize(1200.dp, 850.dp)),
        title = "PokerHelp",
        icon = painterResource("icon.png")
    ) {
        window.minimumSize = Dimension(420, 600)
        val storage = remember { FileGameStorage() }
        PokerhelpTheme {
            PokerAppScreen(storage)
        }
    }
}

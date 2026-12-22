package de.wolxxx.pokerhelp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import de.wolxxx.pokerhelp.ui.PokerAppScreen
import de.wolxxx.pokerhelp.ui.theme.PokerhelpTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PokerhelpTheme {
                PokerAppScreen()
            }
        }
    }
}

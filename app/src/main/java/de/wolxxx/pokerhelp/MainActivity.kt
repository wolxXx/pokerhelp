package de.wolxxx.pokerhelp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import de.wolxxx.pokerhelp.data.PreferencesGameStorage
import de.wolxxx.pokerhelp.ui.PokerAppScreen
import de.wolxxx.pokerhelp.ui.theme.PokerhelpTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val storage = PreferencesGameStorage(this)
        setContent {
            PokerhelpTheme {
                PokerAppScreen(storage)
            }
        }
    }
}

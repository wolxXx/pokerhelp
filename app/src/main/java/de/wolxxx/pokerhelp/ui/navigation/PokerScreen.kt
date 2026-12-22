package de.wolxxx.pokerhelp.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface PokerScreen : NavKey {
    @Serializable
    data object Setup : PokerScreen

    @Serializable
    data object Results : PokerScreen
}

package de.wolxxx.pokerhelp.ui.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
sealed interface PokerScreen : NavKey {
    @Serializable
    data object Setup : PokerScreen

    @Serializable
    data object Results : PokerScreen
}

/** Außerhalb von Android müssen die Seiten zum Speichern der Navigation angemeldet werden. */
internal val navigationConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(PokerScreen.Setup::class)
            subclass(PokerScreen.Results::class)
        }
    }
}

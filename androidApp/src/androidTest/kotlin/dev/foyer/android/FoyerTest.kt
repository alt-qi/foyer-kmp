package dev.foyer.android

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.espresso.Espresso.pressBack
import dev.foyer.DemoPreview
import org.junit.Rule
import org.junit.Test

class FoyerTest {
    @get:Rule val ui = createComposeRule()

    private fun text(label: String): SemanticsNodeInteraction {
        ui.waitUntil(10_000) {
            ui.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty()
        }
        return ui.onNodeWithText(label)
    }

    @Test fun catalogDetailsFavoritesAndSystemBack() {
        ui.setContent { DemoPreview() }
        text("Стеклянный берег").performClick()
        text("В избранное").performClick()
        text("Убрать из избранного").assertIsDisplayed()
        pressBack()
        text("Избранное").performClick()
        text("Стеклянный берег").performClick()
        text("Убрать из избранного").performClick()
        text("В избранное").assertIsDisplayed()
        pressBack()
        text("Здесь пока пусто").assertIsDisplayed()
        pressBack()
        text("Профиль").performClick()
        text("English").performClick()
        text("App language").assertIsDisplayed()
        text("Русский").performClick()
        text("Язык приложения").assertIsDisplayed()
    }
}

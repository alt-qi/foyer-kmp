package dev.foyer

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import kotlin.io.path.createTempFile
import org.junit.Rule
import org.junit.Test

class ScreenTest {
    @get:Rule val ui = createComposeRule()

    private fun text(label: String): SemanticsNodeInteraction {
        ui.waitUntil(10_000) {
            ui.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty()
        }
        return ui.onNodeWithText(label)
    }

    @Test fun profileSwitchesBothWays() {
        val file = createTempFile().toFile()
        ui.setContent { Foyer { openDesktopDatabase(file) } }
        text("Профиль").performClick()
        text("English").performClick()
        text("App language").assertIsDisplayed()
        text("Русский").performClick()
        text("Язык приложения").assertIsDisplayed()
    }
}

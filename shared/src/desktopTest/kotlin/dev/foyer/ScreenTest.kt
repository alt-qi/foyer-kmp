package dev.foyer

import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
        ui.setContent { Foyer(demo = true) { openDesktopDatabase(file) } }
        text("Профиль").performClick()
        text("English").performClick()
        text("App language").assertIsDisplayed()
        text("Русский").performClick()
        text("Язык приложения").assertIsDisplayed()
    }

    @Test fun saveResizeNavigateAndRemove() {
        val file = createTempFile().toFile()
        val width = mutableStateOf(400)
        ui.setContent {
            Box(Modifier.requiredWidth(width.value.dp)) {
                Foyer(demo = true) { openDesktopDatabase(file) }
            }
        }
        text("Стеклянный берег").performClick()
        text("В избранное").performClick()
        text("Убрать из избранного").assertIsDisplayed()
        ui.onNodeWithTag("catalog-grid").assertDoesNotExist()
        ui.runOnIdle { width.value = 980 }
        ui.onNodeWithTag("catalog-grid").assertExists()
        ui.onNodeWithTag("details-1").assertExists()
        ui.onNodeWithTag("film-2").performClick()
        ui.onNodeWithTag("details-2").assertExists()
        ui.runOnIdle { width.value = 400 }
        ui.onNodeWithTag("catalog-grid").assertDoesNotExist()
        ui.onNodeWithTag("details-2").assertExists()
        ui.onNodeWithContentDescription("Назад").performClick()
        text("Избранное").performClick()
        text("Стеклянный берег").performClick()
        text("Убрать из избранного").performClick()
        text("В избранное").assertIsDisplayed()
        ui.onNodeWithContentDescription("Назад").performClick()
        text("Здесь пока пусто").assertIsDisplayed()
    }

    @Test fun scrollToLastPageAndRestorePosition() {
        val file = createTempFile().toFile()
        ui.setContent { Foyer(demo = true) { openDesktopDatabase(file) } }
        text("Стеклянный берег")
        val grid = ui.onNodeWithTag("catalog-grid")
        for (index in listOf(5, 11, 16)) {
            ui.waitUntil(10_000) {
                val indexForKey = grid.fetchSemanticsNode().config[SemanticsProperties.IndexForKey]
                indexForKey(index + 1) == index
            }
            grid.performScrollToIndex(index)
        }
        text("Маленький оркестр").performClick()
        ui.onNodeWithTag("details-17").assertExists()
        ui.onNodeWithContentDescription("Назад").performClick()
        ui.onNodeWithTag("film-17").assertIsDisplayed()
    }
}

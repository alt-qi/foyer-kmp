package dev.foyer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import java.awt.GraphicsEnvironment
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.Assume.assumeFalse

class WindowTest {
    @Test fun resizableComposeWindow() {
        assumeFalse(GraphicsEnvironment.isHeadless())
        val file = kotlin.io.path.createTempFile().toFile()
        val widths = mutableListOf<Int>()
        application(exitProcessOnExit = false) {
            val state = rememberWindowState(width = 440.dp, height = 720.dp)
            var measured by remember { mutableStateOf(0) }
            Window(onCloseRequest = ::exitApplication, state = state, title = "Foyer · UI test") {
                Box(Modifier.fillMaxSize().onSizeChanged { measured = it.width }) {
                    DesktopDemo(file)
                }
                LaunchedEffect(Unit) {
                    try {
                        withTimeout(12_000) {
                            val initial = snapshotFlow { measured }.first { it > 0 }
                            widths.add(initial)
                            state.size = DpSize(1024.dp, 720.dp)
                            widths.add(snapshotFlow { measured }.first { it > initial * 1.5 })
                        }
                    } finally {
                        exitApplication()
                    }
                }
            }
        }
        assertTrue(widths.size == 2 && widths.last() > widths.first())
    }
}

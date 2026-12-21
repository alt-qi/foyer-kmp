package dev.foyer

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.*
import kotlinx.coroutines.delay

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Foyer", icon = painterResource("foyer.png"),
        state = rememberWindowState(width = 1080.dp, height = 780.dp)) {
        App()
        if (System.getenv("FOYER_SMOKE") == "1") {
            LaunchedEffect(Unit) {
                delay(2400)
                println("Foyer window ready")
                exitApplication()
            }
        }
    }
}

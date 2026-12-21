package dev.foyer

actual fun platformName() = "iOS"

fun MainViewController() = androidx.compose.ui.window.ComposeUIViewController { App() }

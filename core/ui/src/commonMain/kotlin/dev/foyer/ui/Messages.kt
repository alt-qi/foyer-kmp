package dev.foyer.ui

import androidx.compose.runtime.Composable
import dev.foyer.domain.Problem
import dev.foyer.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun Problem.message() = stringResource(when (this) {
    Problem.CONNECTION -> Res.string.connection
    Problem.ACCESS -> Res.string.access
    Problem.LIMIT -> Res.string.limit
    Problem.SERVICE -> Res.string.service
    Problem.FORMAT -> Res.string.format_error
    Problem.STORAGE -> Res.string.storage
})

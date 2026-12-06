package com.newsfeed.app.ui

import androidx.compose.runtime.Composable

/** Auf dem Desktop übernimmt die Esc-Taste (siehe Main.kt) die Zurück-Funktion. */
@Composable
@Suppress("UNUSED_PARAMETER")
fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit

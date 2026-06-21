package com.jackson.workoutapp

import androidx.compose.runtime.Composable

/** Intercepts the platform back gesture while [enabled]. No-op on platforms without one. */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)

/** Keeps the screen awake while this composable is in composition. */
@Composable
expect fun KeepScreenOn()

/** Plays a short audible cue when a countdown timer completes. */
expect fun playTimerTone()

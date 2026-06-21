package com.jackson.workoutapp

import androidx.compose.runtime.Composable

interface TextClipboard {
    fun setText(text: String)
    fun getText(): String?
}

@Composable
expect fun rememberTextClipboard(): TextClipboard

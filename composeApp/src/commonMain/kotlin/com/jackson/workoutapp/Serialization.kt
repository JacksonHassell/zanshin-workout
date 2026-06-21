package com.jackson.workoutapp

import kotlinx.serialization.json.Json

// Strict: used for importing AI-generated configs and for the copyable prompt.
// Rejects unknown keys so malformed AI output cannot silently create broken workouts.
val AppJson = Json {
    encodeDefaults = true
    ignoreUnknownKeys = false
    prettyPrint = true
}

// Lenient: used only for persisting/restoring LocalData. Tolerates unknown keys so a
// newer saved blob (extra fields) still loads on an older build instead of wiping data.
val StorageJson = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
    prettyPrint = false
}

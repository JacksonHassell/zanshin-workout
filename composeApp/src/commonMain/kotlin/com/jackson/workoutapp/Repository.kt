package com.jackson.workoutapp

interface AppStorage {
    fun read(key: String): String?
    fun write(key: String, value: String)
}

class WorkoutRepository(
    private val storage: AppStorage,
) {
    /**
     * Loads the saved blob, falling back to the rolling backup if the primary is
     * unreadable. Never silently overwrites; a corrupt/incompatible primary is left
     * in place (and preserved into the backup on the next save) so data is recoverable.
     */
    fun load(): LocalData =
        decode(storage.read(PrimaryKey))
            ?: decode(storage.read(BackupKey))
            ?: LocalData()

    fun save(data: LocalData) {
        val raw = StorageJson.encodeToString(LocalData.serializer(), data)
        val previous = storage.read(PrimaryKey)
        if (!previous.isNullOrBlank() && previous != raw) {
            storage.write(BackupKey, previous)
        }
        storage.write(PrimaryKey, raw)
    }

    private fun decode(raw: String?): LocalData? = raw
        ?.takeIf { it.isNotBlank() }
        ?.let { runCatching { StorageJson.decodeFromString(LocalData.serializer(), it) }.getOrNull() }

    private companion object {
        const val PrimaryKey = "local_data"
        const val BackupKey = "local_data_backup"
    }
}

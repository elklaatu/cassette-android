package fr.cassettelabs.cassette.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dj_settings")
internal data class DjSettingsEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    val llmBaseUrl: String,
    val encryptedLlmApiKey: String,
    val llmModel: String,
    val lastFmUsername: String,
    val encryptedLastFmApiKey: String,
    val lastFmEnabled: Boolean,
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}

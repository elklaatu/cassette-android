package fr.cassettelabs.cassette.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.cassettelabs.cassette.data.local.entities.DjSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface DjSettingsDao {
    @Query("SELECT * FROM dj_settings WHERE id = :id LIMIT 1")
    fun observeSettings(id: Int = DjSettingsEntity.SINGLETON_ID): Flow<DjSettingsEntity?>

    @Query("SELECT * FROM dj_settings WHERE id = :id LIMIT 1")
    suspend fun getSettings(id: Int = DjSettingsEntity.SINGLETON_ID): DjSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: DjSettingsEntity)
}

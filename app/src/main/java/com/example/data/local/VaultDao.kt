package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {

    @Query("SELECT * FROM saved_characters ORDER BY savedAt DESC")
    fun observeSavedCharacters(): Flow<List<SavedCharacterEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_characters WHERE id = :id)")
    fun observeIsCharacterSaved(id: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedCharacter(entity: SavedCharacterEntity)

    @Query("DELETE FROM saved_characters WHERE id = :id")
    suspend fun deleteSavedCharacter(id: String)

    @Query("SELECT * FROM saved_costumes ORDER BY savedAt DESC")
    fun observeSavedCostumes(): Flow<List<SavedCostumeEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_costumes WHERE id = :id)")
    fun observeIsCostumeSaved(id: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedCostume(entity: SavedCostumeEntity)

    @Query("DELETE FROM saved_costumes WHERE id = :id")
    suspend fun deleteSavedCostume(id: String)

    @Query("SELECT * FROM recent_characters ORDER BY visitedAt DESC LIMIT 20")
    fun observeRecentCharacters(): Flow<List<RecentCharacterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecentCharacter(entity: RecentCharacterEntity)

    @Query("DELETE FROM recent_characters")
    suspend fun clearRecentCharacters()
}

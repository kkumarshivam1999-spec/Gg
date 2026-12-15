package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_characters")
data class SavedCharacterEntity(
    @PrimaryKey val id: String,
    val wikiTitle: String,
    val name: String,
    val alterEgo: String,
    val universe: String,
    val alignment: String,
    val imageUrl: String?,
    val summary: String,
    val costumeCount: Int,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_costumes")
data class SavedCostumeEntity(
    @PrimaryKey val id: String,
    val characterId: String,
    val characterName: String,
    val costumeName: String,
    val eraLabel: String,
    val debutYear: String,
    val description: String,
    val primaryColorArgb: Long,
    val accentColorArgb: Long,
    val imageUrl: String?,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recent_characters")
data class RecentCharacterEntity(
    @PrimaryKey val id: String,
    val wikiTitle: String,
    val name: String,
    val alterEgo: String,
    val universe: String,
    val imageUrl: String?,
    val visitedAt: Long = System.currentTimeMillis()
)

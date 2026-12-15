package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SavedCharacterEntity::class,
        SavedCostumeEntity::class,
        RecentCharacterEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DcVaultDatabase : RoomDatabase() {
    abstract fun vaultDao(): VaultDao

    companion object {
        @Volatile
        private var INSTANCE: DcVaultDatabase? = null

        fun getInstance(context: Context): DcVaultDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DcVaultDatabase::class.java,
                    "dc_vault_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

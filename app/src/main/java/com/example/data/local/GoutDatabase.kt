package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.GoutFlareEntry
import com.example.data.model.UricAcidEntry
import com.example.data.model.WaterLog

@Database(
    entities = [UricAcidEntry::class, GoutFlareEntry::class, WaterLog::class],
    version = 1,
    exportSchema = false
)
abstract class GoutDatabase : RoomDatabase() {
    abstract val goutDao: GoutDao

    companion object {
        @Volatile
        private var INSTANCE: GoutDatabase? = null

        fun getDatabase(context: Context): GoutDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GoutDatabase::class.java,
                    "gout_tracker_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

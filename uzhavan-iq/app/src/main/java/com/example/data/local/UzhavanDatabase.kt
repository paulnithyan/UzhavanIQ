package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.*

@Database(
    entities = [
        User::class,
        CropPrice::class,
        Buyer::class,
        MarketAlert::class,
        VoiceQuery::class
    ],
    version = 1,
    exportSchema = false
)
abstract class UzhavanDatabase : RoomDatabase() {

    abstract fun uzhavanDao(): UzhavanDao

    companion object {
        @Volatile
        private var INSTANCE: UzhavanDatabase? = null

        fun getDatabase(context: Context): UzhavanDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    UzhavanDatabase::class.java,
                    "uzhavan_iq_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

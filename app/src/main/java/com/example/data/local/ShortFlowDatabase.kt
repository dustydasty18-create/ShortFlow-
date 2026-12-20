package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BrandProfileEntity::class,
        IdeaEntity::class,
        VideoProjectEntity::class,
        PostMortemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ShortFlowDatabase : RoomDatabase() {
    abstract fun brandProfileDao(): BrandProfileDao
    abstract fun ideaDao(): IdeaDao
    abstract fun videoProjectDao(): VideoProjectDao
    abstract fun postMortemDao(): PostMortemDao

    companion object {
        @Volatile
        private var INSTANCE: ShortFlowDatabase? = null

        fun getInstance(context: Context): ShortFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShortFlowDatabase::class.java,
                    "shortflow_ai.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

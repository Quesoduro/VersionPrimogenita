package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BusinessEntity::class,
        NewsEntity::class,
        JobEntity::class,
        CommunityPostEntity::class,
        EmergencyEntity::class,
        TransitRouteEntity::class,
        ClassifiedEntity::class,
        WeatherCacheEntity::class,
        BeachGuideEntity::class,
        SectorScheduleEntity::class,
        UserProfileEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class PrimogenitaDatabase : RoomDatabase() {
    abstract fun dao(): PrimogenitaDao

    companion object {
        @Volatile
        private var INSTANCE: PrimogenitaDatabase? = null

        fun getInstance(context: Context): PrimogenitaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PrimogenitaDatabase::class.java,
                    "primogenita_offline.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

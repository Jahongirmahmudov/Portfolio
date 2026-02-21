package com.fulcrum.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fulcrum.data.model.FocusSettingsEntity
import com.fulcrum.data.model.TaskEntity

@Database(entities = [FocusSettingsEntity::class, TaskEntity::class], version = 1)
abstract class FulcrumDatabase : RoomDatabase() {
    abstract fun dao(): FulcrumDao

    companion object {
        @Volatile
        private var INSTANCE: FulcrumDatabase? = null

        fun get(context: Context): FulcrumDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FulcrumDatabase::class.java,
                    "fulcrum.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

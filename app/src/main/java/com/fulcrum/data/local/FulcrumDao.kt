package com.fulcrum.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.fulcrum.data.model.FocusSettingsEntity
import com.fulcrum.data.model.TaskEntity

@Dao
interface FulcrumDao {
    @Query("SELECT * FROM focus_settings WHERE id = 1")
    suspend fun getSettings(): FocusSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: FocusSettingsEntity)

    @Query("SELECT * FROM tasks WHERE dayEpoch = :epochDay ORDER BY id ASC")
    suspend fun getTasksForDay(epochDay: Long): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE dayEpoch != :epochDay")
    suspend fun cleanupOldTasks(epochDay: Long)
}

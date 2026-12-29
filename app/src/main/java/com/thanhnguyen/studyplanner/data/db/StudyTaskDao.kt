package com.thanhnguyen.studyplanner.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.thanhnguyen.studyplanner.data.model.StudyTask
import kotlinx.coroutines.flow.Flow

/**
 * DAO truy cập bảng môn học trong Room Database.
 */
@Dao
interface StudyTaskDao {

    @Query("SELECT * FROM study_tasks ORDER BY deadlineDay ASC, priority DESC, id DESC")
    fun observeAll(): Flow<List<StudyTask>>

    @Query("SELECT * FROM study_tasks ORDER BY deadlineDay ASC, priority DESC, id DESC")
    suspend fun getAll(): List<StudyTask>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: StudyTask): Long

    @Update
    suspend fun update(task: StudyTask)

    @Delete
    suspend fun delete(task: StudyTask)

    @Query("DELETE FROM study_tasks")
    suspend fun clearAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<StudyTask>)
}

package com.thanhnguyen.studyplanner.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.thanhnguyen.studyplanner.data.model.StudyTask

/**
 * Room Database cục bộ cho ứng dụng (offline 100%).
 */
@Database(entities = [StudyTask::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun studyTaskDao(): StudyTaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "study_planner.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

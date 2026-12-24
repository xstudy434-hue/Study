package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TimetableEntry::class,
        HomeworkTask::class,
        StudyNote::class,
        StudyReminder::class,
        ExamEntry::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StudyXDatabase : RoomDatabase() {
    abstract fun studyXDao(): StudyXDao

    companion object {
        @Volatile
        private var INSTANCE: StudyXDatabase? = null

        fun getDatabase(context: Context): StudyXDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudyXDatabase::class.java,
                    "studyx_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

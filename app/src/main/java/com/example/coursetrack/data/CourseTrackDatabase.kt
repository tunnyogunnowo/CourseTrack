package com.example.coursetrack.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Course::class, Assignment::class], version = 1, exportSchema = false)
abstract class CourseTrackDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun assignmentDao(): AssignmentDao

    companion object {
        @Volatile
        private var Instance: CourseTrackDatabase? = null

        fun getDatabase(context: Context): CourseTrackDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, CourseTrackDatabase::class.java, "coursetrack_database")
                    .build()
                    .also { Instance = it }
            }
        }
    }
}

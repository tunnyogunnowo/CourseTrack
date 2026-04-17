package com.example.coursetrack

import android.content.Context
import com.example.coursetrack.data.CourseRepository
import com.example.coursetrack.data.CourseTrackDatabase

interface AppContainer {
    val courseRepository: CourseRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val database = CourseTrackDatabase.getDatabase(context)
    override val courseRepository = CourseRepository(database.courseDao(), database.assignmentDao())
}

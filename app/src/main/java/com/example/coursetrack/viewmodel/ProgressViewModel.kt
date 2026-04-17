package com.example.coursetrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.coursetrack.CourseTrackApplication
import com.example.coursetrack.data.Assignment
import com.example.coursetrack.data.Course
import com.example.coursetrack.data.CourseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ProgressViewModel(private val repository: CourseRepository) : ViewModel() {

    val allCourses: StateFlow<List<Course>> = repository.getAllCourses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val allAssignments: StateFlow<List<Assignment>> = repository.getAllAssignments()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun getTotalAssignmentsForCourse(courseId: Int, assignments: List<Assignment>): Int =
        assignments.count { it.courseOwnerId == courseId }

    fun getCompletedAssignmentsForCourse(courseId: Int, assignments: List<Assignment>): Int =
        assignments.count { it.courseOwnerId == courseId && it.isCompleted }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = checkNotNull(extras[APPLICATION_KEY])
                val repository = (application as CourseTrackApplication).container.courseRepository
                return ProgressViewModel(repository) as T
            }
        }
    }
}

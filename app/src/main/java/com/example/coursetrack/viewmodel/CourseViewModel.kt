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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CourseViewModel(private val repository: CourseRepository) : ViewModel() {

    val uiState: StateFlow<List<Course>> = repository.getAllCourses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val dueSoonAssignments: StateFlow<List<Assignment>> = repository.getAllAssignments()
        .map { assignments ->
            assignments.filter { assignment ->
                try {
                    val dueDate = java.time.LocalDate.parse(assignment.dueDate)
                    val dueDateMillis = dueDate
                        .atStartOfDay(java.time.ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()
                    val now = System.currentTimeMillis()
                    val next24Hours = now + (24 * 60 * 60 * 1000)
                    dueDateMillis in now..next24Hours
                } catch (e: Exception) {
                    false
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addCourse(name: String, instructor: String, description: String) {
        viewModelScope.launch {
            repository.insertCourse(Course(courseName = name, instructor = instructor, description = description))
        }
    }

    fun updateCourse(course: Course) {
        viewModelScope.launch {
            repository.updateCourse(course)
        }
    }

    fun deleteCourse(course: Course) {
        viewModelScope.launch {
            repository.deleteCourse(course)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = checkNotNull(extras[APPLICATION_KEY])
                val repository = (application as CourseTrackApplication).container.courseRepository
                return CourseViewModel(repository) as T
            }
        }
    }
}

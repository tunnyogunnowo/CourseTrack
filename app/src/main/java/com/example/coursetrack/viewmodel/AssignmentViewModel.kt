package com.example.coursetrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.coursetrack.CourseTrackApplication
import com.example.coursetrack.data.Assignment
import com.example.coursetrack.data.CourseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AssignmentViewModel(private val repository: CourseRepository) : ViewModel() {

    private val _allAssignments: StateFlow<List<Assignment>> = repository.getAllAssignments()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun getAllAssignmentsState(): StateFlow<List<Assignment>> = _allAssignments

    fun getAssignmentsForCourse(courseId: Int): StateFlow<List<Assignment>> =
        repository.getAssignmentsForCourse(courseId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    fun addAssignment(title: String, dueDate: String, description: String, courseOwnerId: Int) {
        viewModelScope.launch {
            repository.insertAssignment(
                Assignment(
                    title = title,
                    dueDate = dueDate,
                    description = description,
                    courseOwnerId = courseOwnerId
                )
            )
        }
    }

    fun updateAssignment(assignment: Assignment) {
        viewModelScope.launch {
            repository.updateAssignment(assignment)
        }
    }

    fun deleteAssignment(assignment: Assignment) {
        viewModelScope.launch {
            repository.deleteAssignment(assignment)
        }
    }

    fun toggleComplete(assignment: Assignment) {
        viewModelScope.launch {
            repository.updateAssignment(assignment.copy(isCompleted = !assignment.isCompleted))
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = checkNotNull(extras[APPLICATION_KEY])
                val repository = (application as CourseTrackApplication).container.courseRepository
                return AssignmentViewModel(repository) as T
            }
        }
    }
}

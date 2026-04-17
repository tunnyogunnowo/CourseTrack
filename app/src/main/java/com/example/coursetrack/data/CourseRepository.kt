package com.example.coursetrack.data

import kotlinx.coroutines.flow.Flow

class CourseRepository(
    private val courseDao: CourseDao,
    private val assignmentDao: AssignmentDao
) {
    fun getAllCourses(): Flow<List<Course>> = courseDao.getAllCourses()
    fun getCourseById(courseId: Int): Flow<Course> = courseDao.getCourseById(courseId)
    suspend fun insertCourse(course: Course) = courseDao.insertCourse(course)
    suspend fun updateCourse(course: Course) = courseDao.updateCourse(course)
    suspend fun deleteCourse(course: Course) = courseDao.deleteCourse(course)

    fun getAssignmentsForCourse(courseOwnerId: Int): Flow<List<Assignment>> =
        assignmentDao.getAssignmentsForCourse(courseOwnerId)
    fun getAllAssignments(): Flow<List<Assignment>> = assignmentDao.getAllAssignments()
    suspend fun insertAssignment(assignment: Assignment) = assignmentDao.insertAssignment(assignment)
    suspend fun updateAssignment(assignment: Assignment) = assignmentDao.updateAssignment(assignment)
    suspend fun deleteAssignment(assignment: Assignment) = assignmentDao.deleteAssignment(assignment)
}

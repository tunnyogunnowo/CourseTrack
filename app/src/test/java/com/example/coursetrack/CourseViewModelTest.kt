package com.example.coursetrack

import com.example.coursetrack.data.Assignment
import com.example.coursetrack.data.Course
import com.example.coursetrack.data.CourseRepository
import com.example.coursetrack.viewmodel.CourseViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CourseViewModelTest {

    private lateinit var repository: CourseRepository
    private lateinit var viewModel: CourseViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val sampleCourses = listOf(
        Course(courseId = 1, courseName = "Math 101", instructor = "Dr. Smith", description = "Intro to Math"),
        Course(courseId = 2, courseName = "CS 201", instructor = "Prof. Jane", description = "Data Structures")
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        every { repository.getAllCourses() } returns flowOf(sampleCourses)
        viewModel = CourseViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `addCourse inserts course correctly`() = runTest {
        coEvery { repository.insertCourse(any()) } returns Unit

        viewModel.addCourse("Physics 101", "Dr. Brown", "Intro to Physics")
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify {
            repository.insertCourse(
                match {
                    it.courseName == "Physics 101" &&
                    it.instructor == "Dr. Brown" &&
                    it.description == "Intro to Physics"
                }
            )
        }
    }

    @Test
    fun `deleteCourse removes course correctly`() = runTest {
        val course = sampleCourses[0]
        coEvery { repository.deleteCourse(course) } returns Unit

        viewModel.deleteCourse(course)
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { repository.deleteCourse(course) }
    }

    @Test
    fun `updateCourse updates course correctly`() = runTest {
        val updatedCourse = sampleCourses[0].copy(courseName = "Math 201")
        coEvery { repository.updateCourse(updatedCourse) } returns Unit

        viewModel.updateCourse(updatedCourse)
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { repository.updateCourse(updatedCourse) }
    }
}

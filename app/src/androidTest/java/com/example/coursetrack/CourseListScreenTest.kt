package com.example.coursetrack

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CourseListScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun courseListScreen_displaysCorrectly() {
        composeTestRule.onNodeWithText("CourseTrack").assertIsDisplayed()
        composeTestRule.onNodeWithText("Progress").assertIsDisplayed()
    }

    @Test
    fun clickFab_navigatesToAddCourse() {
        composeTestRule.onNodeWithContentDescription("Add Course").performClick()
        composeTestRule.onNodeWithText("Add Course").assertIsDisplayed()
        composeTestRule.onNodeWithText("Course Name").assertIsDisplayed()
        composeTestRule.onNodeWithText("Instructor").assertIsDisplayed()
    }

    @Test
    fun addCourse_showsInList() {
        // Navigate to Add Course
        composeTestRule.onNodeWithContentDescription("Add Course").performClick()

        // Fill in the fields
        composeTestRule.onNodeWithText("Course Name").performTextInput("Test Course")
        composeTestRule.onNodeWithText("Instructor").performTextInput("Test Instructor")

        // Save
        composeTestRule.onNodeWithText("Save").performClick()

        // Verify we're back on list and course appears
        composeTestRule.onNodeWithText("Test Course").assertIsDisplayed()
        composeTestRule.onNodeWithText("Instructor: Test Instructor").assertIsDisplayed()
    }
}

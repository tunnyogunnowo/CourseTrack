package com.example.coursetrack.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.coursetrack.ui.screens.*
import com.example.coursetrack.viewmodel.AssignmentViewModel
import com.example.coursetrack.viewmodel.CourseViewModel
import com.example.coursetrack.viewmodel.ProgressViewModel

sealed class Screen(val route: String) {
    object CourseList : Screen("course_list")
    object AddCourse : Screen("add_course")
    object CourseDetail : Screen("course_detail/{courseId}") {
        fun createRoute(courseId: Int) = "course_detail/$courseId"
    }
    object AddAssignment : Screen("add_assignment/{courseId}") {
        fun createRoute(courseId: Int) = "add_assignment/$courseId"
    }
    object EditCourse : Screen("edit_course/{courseId}") {
        fun createRoute(courseId: Int) = "edit_course/$courseId"
    }
    object EditAssignment : Screen("edit_assignment/{assignmentId}") {
        fun createRoute(assignmentId: Int) = "edit_assignment/$assignmentId"
    }
    object Progress : Screen("progress")
}

@Composable
fun CourseTrackNavGraph(
    navController: NavHostController = rememberNavController(),
    courseViewModel: CourseViewModel = viewModel(factory = CourseViewModel.Factory),
    assignmentViewModel: AssignmentViewModel = viewModel(factory = AssignmentViewModel.Factory),
    progressViewModel: ProgressViewModel = viewModel(factory = ProgressViewModel.Factory)
) {
    NavHost(
        navController = navController,
        startDestination = Screen.CourseList.route
    ) {
        composable(Screen.CourseList.route) {
            CourseListScreen(
                viewModel = courseViewModel,
                onAddCourse = { navController.navigate(Screen.AddCourse.route) },
                onViewCourse = { courseId -> navController.navigate(Screen.CourseDetail.createRoute(courseId)) },
                onEditCourse = { courseId -> navController.navigate(Screen.EditCourse.createRoute(courseId)) },
                onProgressClick = { navController.navigate(Screen.Progress.route) }
            )
        }

        composable(Screen.AddCourse.route) {
            AddCourseScreen(
                viewModel = courseViewModel,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.CourseDetail.route,
            arguments = listOf(navArgument("courseId") { type = NavType.IntType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getInt("courseId") ?: return@composable
            CourseDetailScreen(
                courseId = courseId,
                courseViewModel = courseViewModel,
                assignmentViewModel = assignmentViewModel,
                onBack = { navController.popBackStack() },
                onAddAssignment = { navController.navigate(Screen.AddAssignment.createRoute(courseId)) },
                onEditAssignment = { assignmentId -> navController.navigate(Screen.EditAssignment.createRoute(assignmentId)) }
            )
        }

        composable(
            route = Screen.AddAssignment.route,
            arguments = listOf(navArgument("courseId") { type = NavType.IntType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getInt("courseId") ?: return@composable
            AddAssignmentScreen(
                courseId = courseId,
                viewModel = assignmentViewModel,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditCourse.route,
            arguments = listOf(navArgument("courseId") { type = NavType.IntType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getInt("courseId") ?: return@composable
            EditCourseScreen(
                courseId = courseId,
                viewModel = courseViewModel,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditAssignment.route,
            arguments = listOf(navArgument("assignmentId") { type = NavType.IntType })
        ) { backStackEntry ->
            val assignmentId = backStackEntry.arguments?.getInt("assignmentId") ?: return@composable
            EditAssignmentScreen(
                assignmentId = assignmentId,
                viewModel = assignmentViewModel,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(Screen.Progress.route) {
            ProgressScreen(
                viewModel = progressViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

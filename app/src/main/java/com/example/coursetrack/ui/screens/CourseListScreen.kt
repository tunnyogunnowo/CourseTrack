package com.example.coursetrack.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coursetrack.data.Assignment
import com.example.coursetrack.data.Course
import com.example.coursetrack.ui.theme.ThemePreference
import com.example.coursetrack.viewmodel.CourseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseListScreen(
    viewModel: CourseViewModel,
    onAddCourse: () -> Unit,
    onViewCourse: (Int) -> Unit,
    onEditCourse: (Int) -> Unit,
    onProgressClick: () -> Unit
) {
    val courses by viewModel.uiState.collectAsState()
    val dueSoonAssignments by viewModel.dueSoonAssignments.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val filteredCourses = courses.filter {
        it.courseName.contains(searchQuery, ignoreCase = true) ||
        it.instructor.contains(searchQuery, ignoreCase = true)
    }

    val darkModeIconTint by animateColorAsState(
        targetValue = if (ThemePreference.isDarkMode) Color(0xFFFFD54F) else Color.White,
        animationSpec = tween(durationMillis = 400),
        label = "darkModeIconTint"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CourseTrack") },
                actions = {
                    IconButton(onClick = { ThemePreference.isDarkMode = !ThemePreference.isDarkMode }) {
                        Icon(
                            imageVector = if (ThemePreference.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (ThemePreference.isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                            tint = darkModeIconTint
                        )
                    }
                    TextButton(onClick = onProgressClick) {
                        Text("Progress", color = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddCourse,
                containerColor = MaterialTheme.colorScheme.secondary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Course")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search courses...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                )
            }

            item {
                AnimatedVisibility(
                    visible = dueSoonAssignments.isNotEmpty(),
                    enter = fadeIn() + expandVertically()
                ) {
                    DueSoonBanner(dueSoonAssignments)
                }
            }

            if (filteredCourses.isEmpty() && searchQuery.isNotEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No courses found for \"$searchQuery\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                itemsIndexed(filteredCourses) { index, course ->
                    val hasDueSoon = dueSoonAssignments.any { it.courseOwnerId == course.courseId }
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
                    ) {
                        CourseCard(
                            course = course,
                            hasDueSoon = hasDueSoon,
                            onView = { onViewCourse(course.courseId) },
                            onEdit = { onEditCourse(course.courseId) },
                            onDelete = { viewModel.deleteCourse(course) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DueSoonBanner(assignments: List<Assignment>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFFFF3E0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(Color(0xFFE65100))
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = Color(0xFFE65100),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "You have ${assignments.size} assignment(s) due within 24 hours!",
                        color = Color(0xFF212121),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                assignments.forEach { assignment ->
                    Text(
                        text = "${assignment.title} — Due: ${assignment.dueDate}",
                        color = Color(0xFF424242),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(start = 26.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CourseCard(
    course: Course,
    hasDueSoon: Boolean = false,
    onView: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Card(
            shape = MaterialTheme.shapes.medium,
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = course.courseName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Instructor: ${course.instructor}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (course.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = course.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onView) { Text("View") }
                    OutlinedButton(onClick = onEdit) { Text("Edit") }
                    OutlinedButton(onClick = onDelete) { Text("Delete") }
                }
            }
        }

        if (hasDueSoon) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFD32F2F))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Due Soon!",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
        }
    }
}

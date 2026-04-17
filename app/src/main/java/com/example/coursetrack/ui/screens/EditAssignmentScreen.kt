package com.example.coursetrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.coursetrack.viewmodel.AssignmentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditAssignmentScreen(
    assignmentId: Int,
    viewModel: AssignmentViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    // We collect all assignments and find the one matching assignmentId
    // Using a state that gets populated when the assignment is found
    var title by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isCompleted by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    var courseOwnerId by remember { mutableStateOf(0) }

    // We need to get assignment by id - use a side effect approach
    // The assignment list for the course is not available here directly,
    // so we'll use a workaround with the viewmodel's getAllAssignments equivalent
    // Since AssignmentViewModel doesn't have getAllAssignments, we collect from courseId = 0 as fallback
    // Instead, we store the assignment in the nav argument's backstackEntry savedStateHandle
    // For simplicity, we get it from the viewModel's state using a special flow

    // Workaround: use a remembered mutable state that gets updated via LaunchedEffect
    val assignmentState = viewModel.getAllAssignmentsState().collectAsState()

    LaunchedEffect(assignmentState.value, assignmentId) {
        val assignment = assignmentState.value.find { it.assignmentId == assignmentId }
        if (assignment != null && !loaded) {
            title = assignment.title
            dueDate = assignment.dueDate
            description = assignment.description
            isCompleted = assignment.isCompleted
            courseOwnerId = assignment.courseOwnerId
            loaded = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Assignment") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = dueDate,
                onValueChange = { dueDate = it },
                label = { Text("Due Date") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("yyyy-MM-dd (e.g. 2026-04-16)") }
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = isCompleted,
                    onCheckedChange = { isCompleted = it }
                )
                Text("Completed")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        if (title.isNotBlank() && loaded) {
                            val assignment = assignmentState.value.find { it.assignmentId == assignmentId }
                            assignment?.let {
                                viewModel.updateAssignment(
                                    it.copy(
                                        title = title.trim(),
                                        dueDate = dueDate.trim(),
                                        description = description.trim(),
                                        isCompleted = isCompleted
                                    )
                                )
                            }
                            onSaved()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}

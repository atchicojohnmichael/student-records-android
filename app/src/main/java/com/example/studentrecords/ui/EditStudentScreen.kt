package com.example.studentrecords.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studentrecords.StudentViewModel
import com.example.studentrecords.data.Student
import com.example.studentrecords.util.validateStudent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditStudentScreen(
    viewModel: StudentViewModel,
    studentId: Int,
    onDone: () -> Unit
) {
    var loadedStudent by remember(studentId) { mutableStateOf<Student?>(null) }
    var isLoading by remember(studentId) { mutableStateOf(true) }
    var name by remember(studentId) { mutableStateOf("") }
    var course by remember(studentId) { mutableStateOf("") }
    var yearText by remember(studentId) { mutableStateOf("") }
    var errorMessage by remember(studentId) { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember(studentId) { mutableStateOf(false) }

    LaunchedEffect(studentId) {
        isLoading = true
        val existing = viewModel.getStudent(studentId)
        loadedStudent = existing
        if (existing != null) {
            name = existing.name
            course = existing.course
            yearText = existing.yearLevel.toString()
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Student") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isLoading) {
                Text("Loading student record...")
                return@Column
            }

            val currentStudent = loadedStudent
            if (currentStudent == null) {
                Text(
                    text = "Student record not found.",
                    color = MaterialTheme.colorScheme.error
                )
                OutlinedButton(onClick = onDone) {
                    Text("Back")
                }
                return@Column
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMessage = null
                },
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = course,
                onValueChange = {
                    course = it
                    errorMessage = null
                },
                label = { Text("Course") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = yearText,
                onValueChange = {
                    yearText = it
                    errorMessage = null
                },
                label = { Text("Year Level (1-5)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val validationError = validateStudentFallback(name, course, yearText)
                        if (validationError != null) {
                            errorMessage = validationError
                        } else {
                            val updatedStudent = currentStudent.copy(
                                name = name.trim(),
                                course = course.trim(),
                                yearLevel = yearText.trim().toInt()
                            )
                            viewModel.updateStudent(updatedStudent)
                            onDone()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }

                OutlinedButton(
                    onClick = onDone,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
            }

            Button(
                onClick = { showDeleteDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete")
            }
        }
    }

    if (showDeleteDialog) {
        val targetStudent = loadedStudent
        if (targetStudent != null) {
            DeleteConfirmDialog(
                studentName = targetStudent.name,
                onConfirm = {
                    showDeleteDialog = false
                    viewModel.deleteStudent(targetStudent)
                    onDone()
                },
                onDismiss = {
                    showDeleteDialog = false
                }
            )
        }
    }
}

private fun validateStudentFallback(name: String, course: String, yearText: String): String? {
    if (name.isBlank()) return "Name cannot be blank."
    if (course.isBlank()) return "Course cannot be blank."
    val year = yearText.trim().toIntOrNull()
    if (year == null || year !in 1..5) return "Year level must be a number from 1 to 5."
    return null
}
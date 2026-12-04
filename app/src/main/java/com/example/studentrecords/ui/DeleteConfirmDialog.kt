package com.example.studentrecords.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.studentrecords.ui.theme.StudentRecordsTheme

@Composable
fun DeleteConfirmDialog(
    studentName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Delete student?")
        },
        text = {
            Text(text = "Delete $studentName? This cannot be undone.")
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text(text = "Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun DeleteConfirmDialogLightPreview() {
    StudentRecordsTheme(darkTheme = false) {
        DeleteConfirmDialog(
            studentName = "Juan Dela Cruz",
            onConfirm = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeleteConfirmDialogDarkPreview() {
    StudentRecordsTheme(darkTheme = true) {
        DeleteConfirmDialog(
            studentName = "Juan Dela Cruz",
            onConfirm = {},
            onDismiss = {}
        )
    }
}

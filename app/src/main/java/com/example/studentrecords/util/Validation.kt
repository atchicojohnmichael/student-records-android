
package com.example.studentrecords.util

fun validateStudent(
    name: String,
    course: String,
    yearText: String
): String? {

    if (name.isBlank()) {
        return "Student name is required."
    }

    if (course.isBlank()) {
        return "Course is required."
    }

    val yearLevel = yearText.toIntOrNull()

    if (yearLevel == null || yearLevel !in 1..5) {
        return "Year level must be between 1 and 5."
    }

    return null
}
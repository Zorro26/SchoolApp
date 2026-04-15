package com.example.panhalavalley.models

/**
 * Model representing an attendance entry.
 */
data class Attendance(
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val date: String = "", // Format: yyyy-MM-dd
    val status: String = "Present" // "Present" or "Absent"
)

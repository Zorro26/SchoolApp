package com.example.panhalavalley.models

data class AdminStats(
    val totalStudents: Int = 0,
    val totalFaculty: Int = 0,
    val totalFeesCollected: Double = 0.0,
    val totalPendingFees: Double = 0.0,
    val attendanceRate: Float = 0f
)

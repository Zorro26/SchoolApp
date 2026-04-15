package com.example.panhalavalley.models

data class Fee(
    val studentId: String = "",
    val studentName: String = "",
    val totalFees: Double = 0.0,
    val paidFees: Double = 0.0,
    val pendingFees: Double = 0.0,
    val lastUpdated: Long = System.currentTimeMillis()
)

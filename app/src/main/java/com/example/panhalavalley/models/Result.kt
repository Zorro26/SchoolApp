package com.example.panhalavalley.models

data class Result(
    val studentId: String = "",
    val studentName: String = "",
    val subject: String = "",
    val marksObtained: Int = 0,
    val totalMarks: Int = 100,
    val date: String = ""
)

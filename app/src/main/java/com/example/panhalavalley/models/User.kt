package com.example.panhalavalley.models

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "", // "Student", "Faculty", "Admin"
    val classId: String = "",
    val studentId: String = "",
    val profileImageUrl: String = ""
)

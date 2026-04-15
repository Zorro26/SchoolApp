package com.example.panhalavalley.models

data class Notification(
    val title: String = "",
    val message: String = "",
    val target: String = "All", // "All", "Student", "Faculty", or specific ClassID
    val date: String = ""
)

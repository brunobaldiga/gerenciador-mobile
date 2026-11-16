package com.example.mobilemanager.data.model

data class Category(val id: Long, val name: String)
data class Project(
    val id: Long,
    val name: String,
    val description: String,
    val categoryId: Long,
    val archived: Boolean
)

data class Task(
    val id: Long,
    val projectId: Long,
    val title: String,
    val priority: String,
    val completed: Boolean
)


package com.example.mobilemanager.data.repository

import com.example.mobilemanager.data.local.AppDatabase
import com.example.mobilemanager.data.model.Category
import com.example.mobilemanager.data.model.Project
import com.example.mobilemanager.data.model.Task

class ManagerRepository(
    private val database: AppDatabase
) {
    fun categories(): List<Category> {
        return database.categories()
    }

    fun saveCategory(id: Long?, name: String) {
        database.saveCategory(id, name)
    }

    fun deleteCategory(id: Long): Int {
        return database.deleteCategory(id)
    }

    fun projects(search: String = ""): List<Project> {
        return database.projects(search)
    }

    fun saveProject(
        id: Long?,
        name: String,
        description: String,
        categoryId: Long,
        archived: Boolean
    ) {
        database.saveProject(
            id,
            name,
            description,
            categoryId,
            archived
        )
    }

    fun deleteProject(id: Long): Int {
        return database.deleteProject(id)
    }

    fun tasks(
        projectId: Long,
        search: String = ""
    ): List<Task> {
        return database.tasks(projectId, search)
    }

    fun saveTask(
        id: Long?,
        projectId: Long,
        title: String,
        priority: String,
        completed: Boolean
    ) {
        database.saveTask(
            id,
            projectId,
            title,
            priority,
            completed
        )
    }

    fun deleteTask(id: Long): Int {
        return database.deleteTask(id)
    }
}

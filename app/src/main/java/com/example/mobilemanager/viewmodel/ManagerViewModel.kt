
package com.example.mobilemanager.viewmodel

import androidx.lifecycle.ViewModel
import com.example.mobilemanager.data.model.Category
import com.example.mobilemanager.data.model.Project
import com.example.mobilemanager.data.model.Task
import com.example.mobilemanager.data.repository.ManagerRepository

class ManagerViewModel : ViewModel() {

    lateinit var repository: ManagerRepository

    // Categories

    fun categories(): List<Category> {
        return repository.categories()
    }

    fun saveCategory(id: Long?, name: String) {
        repository.saveCategory(id, name)
    }

    fun deleteCategory(id: Long): Int {
        return repository.deleteCategory(id)
    }

    // Projects

    fun projects(query: String = ""): List<Project> {
        return repository.projects(query)
    }

    fun saveProject(
        id: Long?,
        name: String,
        description: String,
        categoryId: Long,
        archived: Boolean
    ) {
        repository.saveProject(
            id,
            name,
            description,
            categoryId,
            archived
        )
    }

    fun deleteProject(id: Long): Int {
        return repository.deleteProject(id)
    }

    fun tasks(
        projectId: Long,
        query: String = ""
    ): List<Task> {
        return repository.tasks(projectId, query)
    }

    fun saveTask(
        id: Long?,
        projectId: Long,
        title: String,
        priority: String,
        completed: Boolean
    ) {
        repository.saveTask(
            id,
            projectId,
            title,
            priority,
            completed
        )
    }

    fun deleteTask(id: Long): Int {
        return repository.deleteTask(id)
    }
}

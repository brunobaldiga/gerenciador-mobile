package com.example.mobilemanager.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.mobilemanager.data.model.*

class AppDatabase(context: Context) : SQLiteOpenHelper(context, "mobile_manager.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE categories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE)")
        db.execSQL("CREATE TABLE projects (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, description TEXT NOT NULL, category_id INTEGER NOT NULL, archived INTEGER NOT NULL DEFAULT 0, FOREIGN KEY(category_id) REFERENCES categories(id))")
        db.execSQL("CREATE TABLE tasks (id INTEGER PRIMARY KEY AUTOINCREMENT, project_id INTEGER NOT NULL, title TEXT NOT NULL, priority TEXT NOT NULL, completed INTEGER NOT NULL DEFAULT 0, FOREIGN KEY(project_id) REFERENCES projects(id) ON DELETE CASCADE)")
        db.execSQL("INSERT INTO categories(name) VALUES ('Estudos'), ('Trabalho'), ('Pessoal')")
    }

    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
    fun categories(): List<Category> =
        readableDatabase.rawQuery("SELECT id,name FROM categories ORDER BY name", null).use { c ->
            buildList {
                while (c.moveToNext()) add(
                    Category(
                        c.getLong(0),
                        c.getString(1)
                    )
                )
            }
        }

    fun projects(search: String = ""): List<Project> = readableDatabase.rawQuery(
        "SELECT id,name,description,category_id,archived FROM projects WHERE name LIKE ? ORDER BY id DESC",
        arrayOf("%$search%")
    ).use { c ->
        buildList {
            while (c.moveToNext()) add(
                Project(
                    c.getLong(0),
                    c.getString(1),
                    c.getString(2),
                    c.getLong(3),
                    c.getInt(4) == 1
                )
            )
        }
    }

    fun tasks(projectId: Long, search: String = ""): List<Task> = readableDatabase.rawQuery(
        "SELECT id,project_id,title,priority,completed FROM tasks WHERE project_id=? AND title LIKE ? ORDER BY completed ASC,id DESC",
        arrayOf(projectId.toString(), "%$search%")
    ).use { c ->
        buildList {
            while (c.moveToNext()) add(
                Task(
                    c.getLong(0),
                    c.getLong(1),
                    c.getString(2),
                    c.getString(3),
                    c.getInt(4) == 1
                )
            )
        }
    }

    fun saveCategory(id: Long?, name: String) {
        val v = ContentValues().apply {
            put(
                "name",
                name
            )
        }; if (id == null) writableDatabase.insertOrThrow(
            "categories",
            null,
            v
        ) else writableDatabase.update("categories", v, "id=?", arrayOf(id.toString()))
    }

    fun deleteCategory(id: Long) =
        writableDatabase.delete("categories", "id=?", arrayOf(id.toString()))

    fun saveProject(
        id: Long?,
        name: String,
        description: String,
        categoryId: Long,
        archived: Boolean
    ) {
        val v = ContentValues().apply {
            put("name", name); put(
            "description",
            description
        ); put("category_id", categoryId); put("archived", if (archived) 1 else 0)
        }; if (id == null) writableDatabase.insertOrThrow(
            "projects",
            null,
            v
        ) else writableDatabase.update("projects", v, "id=?", arrayOf(id.toString()))
    }

    fun deleteProject(id: Long) =
        writableDatabase.delete("projects", "id=?", arrayOf(id.toString()))

    fun saveTask(id: Long?, projectId: Long, title: String, priority: String, completed: Boolean) {
        val v = ContentValues().apply {
            put("project_id", projectId); put(
            "title",
            title
        ); put("priority", priority); put("completed", if (completed) 1 else 0)
        }; if (id == null) writableDatabase.insertOrThrow(
            "tasks",
            null,
            v
        ) else writableDatabase.update("tasks", v, "id=?", arrayOf(id.toString()))
    }

    fun deleteTask(id: Long) = writableDatabase.delete("tasks", "id=?", arrayOf(id.toString()))
}

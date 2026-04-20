package com.claude.galaxywatch.data.repository

import com.claude.galaxywatch.data.db.TaskDao
import com.claude.galaxywatch.data.db.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val dao: TaskDao) {

    val allTasks: Flow<List<TaskEntity>> = dao.getAllTasks()

    suspend fun addTask(title: String) {
        dao.insert(TaskEntity(title = title))
    }

    suspend fun completeTask(id: Long) {
        dao.complete(id)
    }

    suspend fun deleteTask(task: TaskEntity) {
        dao.delete(task)
    }

    suspend fun setActiveTask(id: Long) {
        dao.clearActive()
        dao.setActive(id)
    }

    suspend fun getActiveTask(): TaskEntity? = dao.getActiveTask()
}

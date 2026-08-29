package com.example.data.repository

import com.example.data.local.TaskDao
import com.example.data.model.TaskEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Repository interface defining task persistence operations.
 */
interface ITaskRepository {
    val allTasks: Flow<List<TaskEntity>>
    val pendingTasks: Flow<List<TaskEntity>>
    val completedTasks: Flow<List<TaskEntity>>
    val pendingTasksCount: Flow<Int>

    fun getTasksByCourse(courseCode: String): Flow<List<TaskEntity>>
    fun getTasksByCategory(category: String): Flow<List<TaskEntity>>
    fun getTaskByIdFlow(id: String): Flow<TaskEntity?>

    suspend fun getTaskById(id: String): TaskEntity?
    suspend fun saveTask(task: TaskEntity)
    suspend fun saveTasks(tasks: List<TaskEntity>)
    suspend fun updateTask(task: TaskEntity)
    suspend fun toggleTaskCompleted(task: TaskEntity)
    suspend fun deleteTask(id: String)
    suspend fun hardDeleteTask(task: TaskEntity)
    suspend fun clearCompleted()
}

/**
 * Concrete Room Repository implementation for local device storage.
 */
class TaskRepository(
    private val taskDao: TaskDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ITaskRepository {

    override val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()
    override val pendingTasks: Flow<List<TaskEntity>> = taskDao.getPendingTasks()
    override val completedTasks: Flow<List<TaskEntity>> = taskDao.getCompletedTasks()
    override val pendingTasksCount: Flow<Int> = taskDao.getPendingTasksCount()

    override fun getTasksByCourse(courseCode: String): Flow<List<TaskEntity>> =
        taskDao.getTasksByCourse(courseCode)

    override fun getTasksByCategory(category: String): Flow<List<TaskEntity>> =
        taskDao.getTasksByCategory(category)

    override fun getTaskByIdFlow(id: String): Flow<TaskEntity?> =
        taskDao.getTaskByIdFlow(id)

    override suspend fun getTaskById(id: String): TaskEntity? = withContext(ioDispatcher) {
        taskDao.getTaskById(id)
    }

    override suspend fun saveTask(task: TaskEntity): Unit = withContext(ioDispatcher) {
        val updated = task.copy(
            updatedAtEpochMs = System.currentTimeMillis()
        )
        taskDao.insertTask(updated)
    }

    override suspend fun saveTasks(tasks: List<TaskEntity>): Unit = withContext(ioDispatcher) {
        val now = System.currentTimeMillis()
        val updated = tasks.map { it.copy(updatedAtEpochMs = now) }
        taskDao.insertTasks(updated)
    }

    override suspend fun updateTask(task: TaskEntity): Unit = withContext(ioDispatcher) {
        val updated = task.copy(updatedAtEpochMs = System.currentTimeMillis())
        taskDao.updateTask(updated)
    }

    override suspend fun toggleTaskCompleted(task: TaskEntity): Unit = withContext(ioDispatcher) {
        val nextCompleted = !task.isCompleted
        taskDao.updateTaskCompletion(
            id = task.id,
            isCompleted = nextCompleted,
            status = if (nextCompleted) "COMPLETED" else "TODO",
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun deleteTask(id: String): Unit = withContext(ioDispatcher) {
        taskDao.softDeleteTask(id, System.currentTimeMillis())
    }

    override suspend fun hardDeleteTask(task: TaskEntity): Unit = withContext(ioDispatcher) {
        taskDao.deleteTask(task)
    }

    override suspend fun clearCompleted(): Unit = withContext(ioDispatcher) {
        taskDao.clearCompletedTasks()
    }
}

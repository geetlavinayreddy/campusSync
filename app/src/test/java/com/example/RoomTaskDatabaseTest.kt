package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.TaskCategory
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.data.repository.TaskRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoomTaskDatabaseTest {

    private lateinit var db: AppDatabase
    private lateinit var taskRepository: TaskRepository

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        taskRepository = TaskRepository(db.taskDao())
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun `insert and retrieve task from Room database`() = runBlocking {
        val task = TaskEntity(
            id = "task-1",
            title = "CS 225 Lab 4",
            courseCode = "CS 225",
            courseName = "Data Structures",
            dueDateEpochMs = System.currentTimeMillis() + 86400000L,
            priority = TaskPriority.HIGH.name,
            category = TaskCategory.LAB_REPORT.name
        )

        taskRepository.saveTask(task)

        val retrieved = taskRepository.getTaskById("task-1")
        assertNotNull(retrieved)
        assertEquals("CS 225 Lab 4", retrieved?.title)
        assertEquals("CS 225", retrieved?.courseCode)
        assertFalse(retrieved?.isCompleted ?: true)

        val allTasks = taskRepository.allTasks.first()
        assertEquals(1, allTasks.size)
        assertEquals("task-1", allTasks[0].id)
    }

    @Test
    fun `toggle task completed updates status reactively`() = runBlocking {
        val task = TaskEntity(
            id = "task-2",
            title = "ECE 210 Problem Set 5",
            courseCode = "ECE 210",
            dueDateEpochMs = System.currentTimeMillis() + 500000L,
            isCompleted = false
        )

        taskRepository.saveTask(task)

        val pendingBefore = taskRepository.pendingTasks.first()
        assertEquals(1, pendingBefore.size)

        taskRepository.toggleTaskCompleted(task)

        val pendingAfter = taskRepository.pendingTasks.first()
        assertEquals(0, pendingAfter.size)

        val completedList = taskRepository.completedTasks.first()
        assertEquals(1, completedList.size)
        assertTrue(completedList[0].isCompleted)
        assertEquals(TaskStatus.COMPLETED.name, completedList[0].status)
    }

    @Test
    fun `soft delete hides task from active queries`() = runBlocking {
        val task = TaskEntity(
            id = "task-3",
            title = "ME 200 Thermo Essay",
            courseCode = "ME 200",
            dueDateEpochMs = System.currentTimeMillis() + 1000000L
        )

        taskRepository.saveTask(task)
        assertEquals(1, taskRepository.allTasks.first().size)

        taskRepository.deleteTask("task-3")
        assertEquals(0, taskRepository.allTasks.first().size)
    }

    @Test
    fun `filter tasks by category and course code`() = runBlocking {
        val task1 = TaskEntity(
            id = "t-1",
            title = "CS 225 MP1",
            courseCode = "CS 225",
            category = TaskCategory.PROJECT.name
        )
        val task2 = TaskEntity(
            id = "t-2",
            title = "CS 225 Lab 3",
            courseCode = "CS 225",
            category = TaskCategory.LAB_REPORT.name
        )
        val task3 = TaskEntity(
            id = "t-3",
            title = "ECE 210 Lab 1",
            courseCode = "ECE 210",
            category = TaskCategory.LAB_REPORT.name
        )

        taskRepository.saveTasks(listOf(task1, task2, task3))

        val labReports = taskRepository.getTasksByCategory(TaskCategory.LAB_REPORT.name).first()
        assertEquals(2, labReports.size)
        assertTrue(labReports.all { it.category == TaskCategory.LAB_REPORT.name })

        val cs225Tasks = taskRepository.getTasksByCourse("CS 225").first()
        assertEquals(2, cs225Tasks.size)
        assertTrue(cs225Tasks.all { it.courseCode == "CS 225" })
    }
}

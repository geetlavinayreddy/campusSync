package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.DeadlineEntity
import com.example.data.model.DeadlinePriority
import com.example.data.model.DeadlineStatus
import com.example.data.model.ExamEntity
import com.example.data.model.JobShiftEntity
import com.example.data.model.ShiftStatus
import com.example.data.model.TaskEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.IdeaEntity
import com.example.data.remote.SyncManager
import com.example.data.remote.SyncState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class ScheduleConflict(
    val shift: JobShiftEntity,
    val conflictingExam: ExamEntity? = null,
    val conflictingDeadlines: List<DeadlineEntity> = emptyList(),
    val message: String,
    val severity: ConflictSeverity
)

enum class ConflictSeverity {
    HIGH,   // Shift overlaps with an Exam on same date
    MEDIUM  // Shift is on same day as Urgent/High priority deadline
}

class CampusRepository(
    private val database: AppDatabase,
    private val syncManager: SyncManager,
    private val scope: CoroutineScope
) {
    val taskRepository: ITaskRepository = TaskRepository(database.taskDao())

    val allDeadlines: Flow<List<DeadlineEntity>> = database.deadlineDao().getAllActiveDeadlines()
    val pendingDeadlines: Flow<List<DeadlineEntity>> = database.deadlineDao().getPendingDeadlines()
    val allTasks: Flow<List<TaskEntity>> = taskRepository.allTasks
    val pendingTasks: Flow<List<TaskEntity>> = taskRepository.pendingTasks
    val allExams: Flow<List<ExamEntity>> = database.examDao().getAllActiveExams()
    val allShifts: Flow<List<JobShiftEntity>> = database.jobShiftDao().getAllActiveShifts()
    val userProfile: Flow<UserProfileEntity?> = database.userProfileDao().getUserProfileFlow()
    val allIdeas: Flow<List<IdeaEntity>> = database.ideaDao().getAllIdeas()

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    suspend fun saveIdea(idea: IdeaEntity) {
        database.ideaDao().insertIdea(idea)
    }

    suspend fun deleteIdea(idea: IdeaEntity) {
        database.ideaDao().deleteIdea(idea)
    }

    fun triggerSync(customKey: String? = null) {
        scope.launch(Dispatchers.IO) {
            _syncState.value = SyncState.Syncing
            val profile = database.userProfileDao().getUserProfile()
            val key = customKey ?: profile?.syncKey ?: "CAMPUS-SYNC"
            val result = syncManager.performCloudSync(key)
            result.fold(
                onSuccess = { msg ->
                    _syncState.value = SyncState.Success(msg)
                },
                onFailure = { err ->
                    _syncState.value = SyncState.Error(err.localizedMessage ?: "Sync error")
                }
            )
        }
    }

    // Deadlines & Tasks CRUD
    suspend fun saveDeadline(deadline: DeadlineEntity) {
        val updated = deadline.copy(updatedAtEpochMs = System.currentTimeMillis())
        database.deadlineDao().insertDeadline(updated)
        // Keep task table in sync
        taskRepository.saveTask(TaskEntity.fromDeadline(updated))
        autoSyncIfEnabled()
    }

    suspend fun saveTask(task: TaskEntity) {
        taskRepository.saveTask(task)
        database.deadlineDao().insertDeadline(task.toDeadlineEntity())
        autoSyncIfEnabled()
    }

    suspend fun toggleDeadlineComplete(deadline: DeadlineEntity) {
        val newStatus = if (deadline.status == DeadlineStatus.COMPLETED.name) {
            DeadlineStatus.PENDING.name
        } else {
            DeadlineStatus.COMPLETED.name
        }
        database.deadlineDao().updateStatus(deadline.id, newStatus, System.currentTimeMillis())
        taskRepository.toggleTaskCompleted(TaskEntity.fromDeadline(deadline))
        autoSyncIfEnabled()
    }

    suspend fun deleteDeadline(id: String) {
        database.deadlineDao().softDelete(id, System.currentTimeMillis())
        taskRepository.deleteTask(id)
        autoSyncIfEnabled()
    }

    // Exams CRUD
    suspend fun saveExam(exam: ExamEntity) {
        val updated = exam.copy(updatedAtEpochMs = System.currentTimeMillis())
        database.examDao().insertExam(updated)
        autoSyncIfEnabled()
    }

    suspend fun updateExamStudyStatus(id: String, status: String) {
        database.examDao().updateStudyStatus(id, status, System.currentTimeMillis())
        autoSyncIfEnabled()
    }

    suspend fun deleteExam(id: String) {
        database.examDao().softDelete(id, System.currentTimeMillis())
        autoSyncIfEnabled()
    }

    // Shifts CRUD
    suspend fun saveShift(shift: JobShiftEntity) {
        val updated = shift.copy(updatedAtEpochMs = System.currentTimeMillis())
        database.jobShiftDao().insertShift(updated)
        autoSyncIfEnabled()
    }

    suspend fun updateShiftStatus(id: String, status: String) {
        database.jobShiftDao().updateShiftStatus(id, status, System.currentTimeMillis())
        autoSyncIfEnabled()
    }

    suspend fun deleteShift(id: String) {
        database.jobShiftDao().softDelete(id, System.currentTimeMillis())
        autoSyncIfEnabled()
    }

    // User Profile
    suspend fun updateProfile(profile: UserProfileEntity) {
        database.userProfileDao().saveUserProfile(profile.copy(updatedAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun updateSyncKey(newKey: String) {
        database.userProfileDao().updateSyncKey(newKey.trim().uppercase())
        triggerSync(newKey)
    }

    suspend fun exportJson(): String {
        return syncManager.exportWorkspaceToJson()
    }

    suspend fun importJson(json: String): Result<Int> {
        return syncManager.importWorkspaceFromJson(json)
    }

    private fun autoSyncIfEnabled() {
        scope.launch(Dispatchers.IO) {
            val profile = database.userProfileDao().getUserProfile()
            if (profile?.autoSyncEnabled == true) {
                triggerSync(profile.syncKey)
            }
        }
    }

    /**
     * Identifies conflicts between Job Shifts, Exams, and Deadlines on the same calendar day.
     */
    fun findConflicts(
        shifts: List<JobShiftEntity>,
        exams: List<ExamEntity>,
        deadlines: List<DeadlineEntity>
    ): List<ScheduleConflict> {
        val conflicts = mutableListOf<ScheduleConflict>()

        for (shift in shifts.filter { it.status != ShiftStatus.CANCELLED.name }) {
            val shiftCal = Calendar.getInstance().apply { timeInMillis = shift.shiftDateEpochMs }
            val shiftYear = shiftCal.get(Calendar.YEAR)
            val shiftDayOfYear = shiftCal.get(Calendar.DAY_OF_YEAR)

            // Check Exams on same day
            val sameDayExams = exams.filter { exam ->
                val examCal = Calendar.getInstance().apply { timeInMillis = exam.examDateEpochMs }
                examCal.get(Calendar.YEAR) == shiftYear && examCal.get(Calendar.DAY_OF_YEAR) == shiftDayOfYear
            }

            for (exam in sameDayExams) {
                conflicts.add(
                    ScheduleConflict(
                        shift = shift,
                        conflictingExam = exam,
                        message = "Exam Clash: You have '${exam.title}' (${exam.startTimeString}) during your shift at '${shift.workplaceName}' (${shift.startTime}).",
                        severity = ConflictSeverity.HIGH
                    )
                )
            }

            // Check Urgent / High priority deadlines on same day
            val sameDayDeadlines = deadlines.filter { d ->
                if (d.status == DeadlineStatus.COMPLETED.name) return@filter false
                val dCal = Calendar.getInstance().apply { timeInMillis = d.dueDateEpochMs }
                val isSameDay = dCal.get(Calendar.YEAR) == shiftYear && dCal.get(Calendar.DAY_OF_YEAR) == shiftDayOfYear
                val isUrgent = d.priority == DeadlinePriority.URGENT.name || d.priority == DeadlinePriority.HIGH.name
                isSameDay && isUrgent
            }

            if (sameDayDeadlines.isNotEmpty() && sameDayExams.isEmpty()) {
                val titles = sameDayDeadlines.joinToString { it.title }
                conflicts.add(
                    ScheduleConflict(
                        shift = shift,
                        conflictingDeadlines = sameDayDeadlines,
                        message = "Workload Alert: ${sameDayDeadlines.size} high-priority deadline(s) due on your shift day ($titles).",
                        severity = ConflictSeverity.MEDIUM
                    )
                )
            }
        }

        return conflicts
    }
}

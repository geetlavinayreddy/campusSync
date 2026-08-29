package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AssignmentType
import com.example.data.model.CoursePreset
import com.example.data.model.DeadlineEntity
import com.example.data.model.DeadlinePriority
import com.example.data.model.DeadlineStatus
import com.example.data.model.EngineeringBranch
import com.example.data.model.ExamEntity
import com.example.data.model.JobShiftEntity
import com.example.data.model.ShiftStatus
import com.example.data.model.StudyStatus
import com.example.data.model.UserProfileEntity
import com.example.data.model.IdeaEntity
import com.example.data.remote.SyncManager
import com.example.data.remote.SyncState
import com.example.data.repository.CampusRepository
import com.example.data.repository.ScheduleConflict
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AddEntryMode {
    DEADLINE,
    SHIFT,
    EXAM
}

enum class AppNavTab(val title: String) {
    DASHBOARD("Overview"),
    DEADLINES("Deadlines"),
    EXAMS("Exams"),
    SHIFTS("Job Shifts"),
    SCHEDULE("Timeline"),
    ADD_ENTRY("Add New"),
    FOCUS("Focus Timer"),
    GPA_CALC("GPA & Grades"),
    WORKSPACE("Workspace")
}

data class DashboardStats(
    val pendingDeadlinesCount: Int = 0,
    val urgentDeadlinesCount: Int = 0,
    val nextExam: ExamEntity? = null,
    val nextExamDaysRemaining: Int = -1,
    val weeklyShiftsCount: Int = 0,
    val weeklyEarnings: Double = 0.0,
    val weeklyShiftHours: Double = 0.0,
    val activeConflictsCount: Int = 0
)

data class CourseGpaItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val courseCode: String,
    val courseName: String,
    val credits: Int = 3,
    val currentGradePercent: Double = 85.0,
    val finalExamWeightPercent: Double = 30.0,
    val targetGradePercent: Double = 90.0,
    val letterGrade: String = "A-"
)

class CampusViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val syncManager = SyncManager(database)
    private val repository = CampusRepository(database, syncManager, viewModelScope)

    val allDeadlines: StateFlow<List<DeadlineEntity>> = repository.allDeadlines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExams: StateFlow<List<ExamEntity>> = repository.allExams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allShifts: StateFlow<List<JobShiftEntity>> = repository.allShifts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allIdeas: StateFlow<List<IdeaEntity>> = repository.allIdeas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentBranchOverride = MutableStateFlow<EngineeringBranch?>(null)
    val selectedBranch: StateFlow<EngineeringBranch> = combine(userProfile, _currentBranchOverride) { profile, override ->
        override ?: EngineeringBranch.fromCode(profile?.branchCode ?: profile?.major)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EngineeringBranch.CSE_AIML)

    val syncState: StateFlow<SyncState> = repository.syncState

    private val _selectedTab = MutableStateFlow(AppNavTab.DASHBOARD)
    val selectedTab: StateFlow<AppNavTab> = _selectedTab.asStateFlow()

    private val _deadlineFilter = MutableStateFlow("ALL")
    val deadlineFilter: StateFlow<String> = _deadlineFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _categoryFilter = MutableStateFlow("ALL")
    val categoryFilter: StateFlow<String> = _categoryFilter.asStateFlow()

    // Dialog States
    private val _showDeadlineDialog = MutableStateFlow(false)
    val showDeadlineDialog: StateFlow<Boolean> = _showDeadlineDialog.asStateFlow()
    private val _editingDeadline = MutableStateFlow<DeadlineEntity?>(null)
    val editingDeadline: StateFlow<DeadlineEntity?> = _editingDeadline.asStateFlow()

    private val _showExamDialog = MutableStateFlow(false)
    val showExamDialog: StateFlow<Boolean> = _showExamDialog.asStateFlow()
    private val _editingExam = MutableStateFlow<ExamEntity?>(null)
    val editingExam: StateFlow<ExamEntity?> = _editingExam.asStateFlow()

    private val _showShiftDialog = MutableStateFlow(false)
    val showShiftDialog: StateFlow<Boolean> = _showShiftDialog.asStateFlow()
    private val _editingShift = MutableStateFlow<JobShiftEntity?>(null)
    val editingShift: StateFlow<JobShiftEntity?> = _editingShift.asStateFlow()

    private val _showSyncDialog = MutableStateFlow(false)
    val showSyncDialog: StateFlow<Boolean> = _showSyncDialog.asStateFlow()

    private val _showProfileDialog = MutableStateFlow(false)
    val showProfileDialog: StateFlow<Boolean> = _showProfileDialog.asStateFlow()

    private val _showQuickAddDialog = MutableStateFlow(false)
    val showQuickAddDialog: StateFlow<Boolean> = _showQuickAddDialog.asStateFlow()

    private val _quickAddInitialTab = MutableStateFlow("DEADLINE")
    val quickAddInitialTab: StateFlow<String> = _quickAddInitialTab.asStateFlow()

    private val _addEntryMode = MutableStateFlow(AddEntryMode.DEADLINE)
    val addEntryMode: StateFlow<AddEntryMode> = _addEntryMode.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // Focus Pomodoro Timer State
    private val _timerTotalSeconds = MutableStateFlow(25 * 60)
    val timerTotalSeconds: StateFlow<Int> = _timerTotalSeconds.asStateFlow()

    private val _timerRemainingSeconds = MutableStateFlow(25 * 60)
    val timerRemainingSeconds: StateFlow<Int> = _timerRemainingSeconds.asStateFlow()

    private val _timerIsRunning = MutableStateFlow(false)
    val timerIsRunning: StateFlow<Boolean> = _timerIsRunning.asStateFlow()

    private val _timerIsBreak = MutableStateFlow(false)
    val timerIsBreak: StateFlow<Boolean> = _timerIsBreak.asStateFlow()

    private val _timerSessionMode = MutableStateFlow("25m Pomodoro")
    val timerSessionMode: StateFlow<String> = _timerSessionMode.asStateFlow()

    private val _timerLinkedDeadlineId = MutableStateFlow<String?>(null)
    val timerLinkedDeadlineId: StateFlow<String?> = _timerLinkedDeadlineId.asStateFlow()

    private val _timerLinkedExamId = MutableStateFlow<String?>(null)
    val timerLinkedExamId: StateFlow<String?> = _timerLinkedExamId.asStateFlow()

    private val _timerAmbientSound = MutableStateFlow("None")
    val timerAmbientSound: StateFlow<String> = _timerAmbientSound.asStateFlow()

    private val _completedSessionsToday = MutableStateFlow(2)
    val completedSessionsToday: StateFlow<Int> = _completedSessionsToday.asStateFlow()

    private val _totalFocusMinutesToday = MutableStateFlow(50)
    val totalFocusMinutesToday: StateFlow<Int> = _totalFocusMinutesToday.asStateFlow()

    private var timerJob: kotlinx.coroutines.Job? = null

    // GPA & Course Calculator State
    private val _gpaCourses = MutableStateFlow<List<CourseGpaItem>>(
        listOf(
            CourseGpaItem(
                courseCode = "ECE 391",
                courseName = "Computer Systems Engineering",
                credits = 4,
                currentGradePercent = 88.5,
                finalExamWeightPercent = 35.0,
                targetGradePercent = 90.0,
                letterGrade = "A-"
            ),
            CourseGpaItem(
                courseCode = "CS 225",
                courseName = "Data Structures & Algorithms",
                credits = 4,
                currentGradePercent = 92.0,
                finalExamWeightPercent = 30.0,
                targetGradePercent = 93.0,
                letterGrade = "A"
            ),
            CourseGpaItem(
                courseCode = "MATH 285",
                courseName = "Diff Equations",
                credits = 3,
                currentGradePercent = 81.0,
                finalExamWeightPercent = 40.0,
                targetGradePercent = 85.0,
                letterGrade = "B"
            ),
            CourseGpaItem(
                courseCode = "PHYS 212",
                courseName = "University Physics: E&M",
                credits = 4,
                currentGradePercent = 86.0,
                finalExamWeightPercent = 25.0,
                targetGradePercent = 88.0,
                letterGrade = "B+"
            )
        )
    )
    val gpaCourses: StateFlow<List<CourseGpaItem>> = _gpaCourses.asStateFlow()

    // Combined Conflicts
    val conflicts: StateFlow<List<ScheduleConflict>> = combine(
        allShifts,
        allExams,
        allDeadlines
    ) { shifts, exams, deadlines ->
        repository.findConflicts(shifts, exams, deadlines)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Combined Dashboard Stats
    val dashboardStats: StateFlow<DashboardStats> = combine(
        allDeadlines,
        allExams,
        allShifts,
        conflicts
    ) { deadlines, exams, shifts, conflictsList ->
        val now = System.currentTimeMillis()
        val pending = deadlines.filter { it.status != DeadlineStatus.COMPLETED.name }
        val urgent = pending.filter { it.priority == DeadlinePriority.URGENT.name || it.priority == DeadlinePriority.HIGH.name }

        val upcomingExams = exams.filter { it.examDateEpochMs >= (now - 3_600_000 * 4) }
            .sortedBy { it.examDateEpochMs }
        val nextExam = upcomingExams.firstOrNull()

        val daysRemaining = if (nextExam != null) {
            val diffMs = nextExam.examDateEpochMs - now
            (diffMs / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(0)
        } else -1

        // Weekly shifts (this week)
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        val startOfWeek = cal.timeInMillis
        cal.add(Calendar.DAY_OF_WEEK, 7)
        val endOfWeek = cal.timeInMillis

        val weekShifts = shifts.filter {
            it.shiftDateEpochMs in startOfWeek..endOfWeek && it.status != ShiftStatus.CANCELLED.name
        }
        val weeklyHours = weekShifts.sumOf { it.durationHours }
        val weeklyEarnings = weekShifts.sumOf { it.totalEarnings }

        DashboardStats(
            pendingDeadlinesCount = pending.size,
            urgentDeadlinesCount = urgent.size,
            nextExam = nextExam,
            nextExamDaysRemaining = daysRemaining,
            weeklyShiftsCount = weekShifts.size,
            weeklyEarnings = weeklyEarnings,
            weeklyShiftHours = weeklyHours,
            activeConflictsCount = conflictsList.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    fun selectTab(tab: AppNavTab) {
        _selectedTab.value = tab
    }

    fun setDeadlineFilter(filter: String) {
        _deadlineFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String) {
        _categoryFilter.value = category
    }

    fun showSnackbar(message: String) {
        _snackbarMessage.value = message
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    // Add Entry Screen Actions
    fun openAddEntry(mode: AddEntryMode = AddEntryMode.DEADLINE) {
        _addEntryMode.value = mode
        _selectedTab.value = AppNavTab.ADD_ENTRY
    }

    fun setAddEntryMode(mode: AddEntryMode) {
        _addEntryMode.value = mode
    }

    fun saveDeadlineFromForm(item: DeadlineEntity, andAddAnother: Boolean = false) {
        viewModelScope.launch {
            repository.saveDeadline(item)
            showSnackbar("Saved deadline: ${item.title}")
            if (!andAddAnother) {
                _selectedTab.value = AppNavTab.DEADLINES
            }
        }
    }

    fun saveShiftFromForm(item: JobShiftEntity, andAddAnother: Boolean = false) {
        viewModelScope.launch {
            repository.saveShift(item)
            showSnackbar("Saved shift at ${item.workplaceName}")
            if (!andAddAnother) {
                _selectedTab.value = AppNavTab.SHIFTS
            }
        }
    }

    fun saveExamFromForm(item: ExamEntity, andAddAnother: Boolean = false) {
        viewModelScope.launch {
            repository.saveExam(item)
            showSnackbar("Scheduled exam: ${item.title}")
            if (!andAddAnother) {
                _selectedTab.value = AppNavTab.EXAMS
            }
        }
    }

    // Deadline Actions
    fun openAddDeadline() {
        _editingDeadline.value = null
        _showDeadlineDialog.value = true
    }

    fun openEditDeadline(item: DeadlineEntity) {
        _editingDeadline.value = item
        _showDeadlineDialog.value = true
    }

    fun closeDeadlineDialog() {
        _showDeadlineDialog.value = false
        _editingDeadline.value = null
    }

    fun saveDeadline(item: DeadlineEntity) {
        viewModelScope.launch {
            repository.saveDeadline(item)
            
            // Schedule reminder 1 hour before
            val delay = (item.dueDateEpochMs - 60 * 60 * 1000 - System.currentTimeMillis()) / 60000
            if (delay > 0) {
                com.example.workers.NotificationScheduler.scheduleReminder(getApplication(), "Deadline approaching!", "Deadline: ${item.title}", delay)
            }
            
            closeDeadlineDialog()
            showSnackbar("Deadline saved: ${item.title}")
        }
    }

    fun toggleDeadlineStatus(item: DeadlineEntity) {
        viewModelScope.launch {
            repository.toggleDeadlineComplete(item)
            val msg = if (item.status == DeadlineStatus.COMPLETED.name) "Marked active" else "Completed: ${item.title}"
            showSnackbar(msg)
        }
    }

    fun deleteDeadline(id: String) {
        viewModelScope.launch {
            repository.deleteDeadline(id)
            showSnackbar("Deadline removed")
        }
    }

    // Exam Actions
    fun openAddExam() {
        _editingExam.value = null
        _showExamDialog.value = true
    }

    fun openEditExam(item: ExamEntity) {
        _editingExam.value = item
        _showExamDialog.value = true
    }

    fun closeExamDialog() {
        _showExamDialog.value = false
        _editingExam.value = null
    }

    fun saveExam(item: ExamEntity) {
        viewModelScope.launch {
            repository.saveExam(item)
            closeExamDialog()
            showSnackbar("Exam scheduled: ${item.title}")
        }
    }

    fun updateExamStudyStatus(id: String, status: String) {
        viewModelScope.launch {
            repository.updateExamStudyStatus(id, status)
            showSnackbar("Study status updated")
        }
    }

    fun deleteExam(id: String) {
        viewModelScope.launch {
            repository.deleteExam(id)
            showSnackbar("Exam removed")
        }
    }

    // Shift Actions
    fun openAddShift() {
        _editingShift.value = null
        _showShiftDialog.value = true
    }

    fun openEditShift(item: JobShiftEntity) {
        _editingShift.value = item
        _showShiftDialog.value = true
    }

    fun closeShiftDialog() {
        _showShiftDialog.value = false
        _editingShift.value = null
    }

    fun saveShift(item: JobShiftEntity) {
        viewModelScope.launch {
            repository.saveShift(item)
            
            // Schedule reminder 1 hour before shift
            try {
                val timeParts = item.startTime.split(":")
                val hours = timeParts[0].toInt()
                val minutes = timeParts[1].toInt()
                val shiftTime = item.shiftDateEpochMs + hours * 60 * 60 * 1000 + minutes * 60 * 1000
                val reminderTime = shiftTime - 60 * 60 * 1000 // 1 hour before
                val delay = (reminderTime - System.currentTimeMillis()) / 60000
                if (delay > 0) {
                    com.example.workers.NotificationScheduler.scheduleReminder(getApplication(), "Shift starting soon!", "Shift at ${item.workplaceName} starts in 1 hour", delay)
                }
            } catch (e: Exception) {
                // Ignore errors in time calculation
            }
            
            closeShiftDialog()
            showSnackbar("Shift saved at ${item.workplaceName}")
        }
    }

    fun updateShiftStatus(id: String, status: String) {
        viewModelScope.launch {
            repository.updateShiftStatus(id, status)
            showSnackbar("Shift status: $status")
        }
    }

    fun deleteShift(id: String) {
        viewModelScope.launch {
            repository.deleteShift(id)
            showSnackbar("Shift removed")
        }
    }

    // Quick Add Modal Actions
    fun openQuickAddDialog(initialTab: String = "DEADLINE") {
        _quickAddInitialTab.value = initialTab
        _showQuickAddDialog.value = true
    }

    fun closeQuickAddDialog() {
        _showQuickAddDialog.value = false
    }

    fun saveQuickDeadline(item: DeadlineEntity) {
        viewModelScope.launch {
            repository.saveDeadline(item)
            closeQuickAddDialog()
            showSnackbar("Added deadline: ${item.title}")
        }
    }

    fun saveQuickShift(item: JobShiftEntity) {
        viewModelScope.launch {
            repository.saveShift(item)
            closeQuickAddDialog()
            showSnackbar("Added shift at ${item.workplaceName}")
        }
    }

    // Sync Actions
    fun openSyncDialog() {
        _showSyncDialog.value = true
    }

    fun closeSyncDialog() {
        _showSyncDialog.value = false
    }

    fun triggerCloudSync(customKey: String? = null) {
        repository.triggerSync(customKey)
    }

    fun updateSyncKey(newKey: String) {
        viewModelScope.launch {
            repository.updateSyncKey(newKey)
            showSnackbar("Device Sync Key updated to $newKey")
        }
    }

    fun importDeadlineToCalendar(deadline: DeadlineEntity) {
        // Implement Google Calendar API integration here
        showSnackbar("Importing '${deadline.title}' to Google Calendar...")
    }

    fun importShiftToCalendar(shift: JobShiftEntity) {
        // Implement Google Calendar API integration here
        showSnackbar("Importing shift at '${shift.workplaceName}' to Google Calendar...")
    }

    fun openProfileDialog() {
        _showProfileDialog.value = true
    }

    fun closeProfileDialog() {
        _showProfileDialog.value = false
    }

    fun switchBranch(branch: EngineeringBranch) {
        _currentBranchOverride.value = branch
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            val updated = current.copy(
                major = branch.fullName,
                branchCode = branch.code,
                updatedAtEpochMs = System.currentTimeMillis()
            )
            repository.updateProfile(updated)
            showSnackbar("Switched Engineering Branch to ${branch.shortName}")
        }
    }

    fun saveProfile(profile: UserProfileEntity) {
        _currentBranchOverride.value = EngineeringBranch.fromCode(profile.branchCode.ifEmpty { profile.major })
        viewModelScope.launch {
            repository.updateProfile(profile)
            closeProfileDialog()
            showSnackbar("Profile & Engineering Branch updated")
        }
    }

    fun importWorkspace(json: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = repository.importJson(json)
            result.fold(
                onSuccess = { count ->
                    showSnackbar("Successfully imported $count items!")
                    onResult(true, "Imported $count items")
                },
                onFailure = { error ->
                    onResult(false, error.localizedMessage ?: "Invalid backup file format")
                }
            )
        }
    }

    fun exportWorkspace(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportJson()
            onResult(json)
        }
    }

    fun exportDeadlinesToCsv(onResult: (String) -> Unit) {
        val csv = com.example.util.CsvExportUtility.generateDeadlinesCsv(allDeadlines.value)
        onResult(csv)
    }

    fun exportShiftsToCsv(onResult: (String) -> Unit) {
        val csv = com.example.util.CsvExportUtility.generateShiftsCsv(allShifts.value)
        onResult(csv)
    }

    // Focus Pomodoro Timer Methods
    fun startTimer() {
        if (_timerIsRunning.value) return
        _timerIsRunning.value = true
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timerRemainingSeconds.value > 0 && _timerIsRunning.value) {
                kotlinx.coroutines.delay(1000L)
                _timerRemainingSeconds.value = _timerRemainingSeconds.value - 1
            }
            if (_timerRemainingSeconds.value <= 0) {
                _timerIsRunning.value = false
                if (!_timerIsBreak.value) {
                    _completedSessionsToday.value += 1
                    _totalFocusMinutesToday.value += (_timerTotalSeconds.value / 60)
                    showSnackbar("Focus Block Completed! Great job! Time for a short break.")
                    // Auto setup 5m break
                    setTimerMode("5m Short Break", 5, isBreak = true)
                } else {
                    showSnackbar("Break Over! Ready for your next focus session?")
                    setTimerMode("25m Pomodoro", 25, isBreak = false)
                }
            }
        }
    }

    fun pauseTimer() {
        _timerIsRunning.value = false
        timerJob?.cancel()
    }

    fun resetTimer() {
        pauseTimer()
        _timerRemainingSeconds.value = _timerTotalSeconds.value
    }

    fun skipTimerPhase() {
        pauseTimer()
        if (!_timerIsBreak.value) {
            setTimerMode("5m Short Break", 5, isBreak = true)
        } else {
            setTimerMode("25m Pomodoro", 25, isBreak = false)
        }
    }

    fun setTimerMode(mode: String, minutes: Int, isBreak: Boolean = false) {
        pauseTimer()
        _timerSessionMode.value = mode
        _timerIsBreak.value = isBreak
        _timerTotalSeconds.value = minutes * 60
        _timerRemainingSeconds.value = minutes * 60
    }

    fun setLinkedDeadline(id: String?) {
        _timerLinkedDeadlineId.value = id
        _timerLinkedExamId.value = null
    }

    fun setLinkedExam(id: String?) {
        _timerLinkedExamId.value = id
        _timerLinkedDeadlineId.value = null
    }

    fun setAmbientSound(sound: String) {
        _timerAmbientSound.value = sound
        showSnackbar(if (sound == "None") "Ambient sound disabled" else "Ambient mode: $sound")
    }

    // GPA Calculator Course Management
    fun addGpaCourse(item: CourseGpaItem) {
        _gpaCourses.value = _gpaCourses.value + item
        showSnackbar("Added course: ${item.courseCode}")
    }

    fun updateGpaCourse(item: CourseGpaItem) {
        _gpaCourses.value = _gpaCourses.value.map { if (it.id == item.id) item else it }
    }

    fun deleteGpaCourse(id: String) {
        _gpaCourses.value = _gpaCourses.value.filter { it.id != id }
        showSnackbar("Course removed from GPA calculator")
    }

    // AI Academic Milestone & Study Plan Generator
    fun generateMilestones(courseCode: String, title: String, platform: String): List<String> {
        val courseLower = courseCode.lowercase()
        val titleLower = title.lowercase()
        val platLower = platform.lowercase()

        return when {
            platLower.contains("gradescope") -> listOf(
                "Step 1: Set up LaTeX document template & problem headers",
                "Step 2: Solve analytical equations & cross-verify derivations",
                "Step 3: Export clean PDF & check page margins & readability",
                "Step 4: Upload to Gradescope & map page numbers accurately to each rubric question",
                "Step 5: Verify autograder test suite score & check submission receipt"
            )
            platLower.contains("github") || courseLower.contains("cs") || titleLower.contains("lab") || titleLower.contains("mp") -> listOf(
                "Step 1: Clone repo and review starter code documentation & test suite",
                "Step 2: Implement core algorithm / data structures & helper functions",
                "Step 3: Run local unit tests (make test / pytest) & address edge cases",
                "Step 4: Run memory leak sanitizers (Valgrind / AddressSanitizer)",
                "Step 5: Git commit clean changes with descriptive message",
                "Step 6: Git push to origin main & verify GitHub Actions CI passes with green check"
            )
            platLower.contains("prairielearn") || platLower.contains("zybooks") -> listOf(
                "Step 1: Review lecture notes on core topic formulas & theorem definitions",
                "Step 2: Complete introductory practice seed variations",
                "Step 3: Tackle multi-step challenge problems before time decay timer",
                "Step 4: Confirm 100% mastery score recorded in gradebook"
            )
            else -> listOf(
                "Step 1: Review assignment prompt, syllabus rubric, and prerequisite concepts",
                "Step 2: Outline solution architecture and draft initial implementation",
                "Step 3: Test against standard and boundary edge cases",
                "Step 4: Perform final formatting, proofreading, and submit before portal deadline"
            )
        }
    }

    fun applyMilestonesToDeadline(deadlineId: String, newMilestones: List<String>) {
        viewModelScope.launch {
            val deadline = allDeadlines.value.find { it.id == deadlineId }
            if (deadline != null) {
                val formatted = newMilestones.joinToString("\n")
                val updated = deadline.copy(checklistItems = formatted)
                repository.saveDeadline(updated)
                showSnackbar("AI Milestones applied to ${deadline.courseCode}!")
            }
        }
    }

    fun saveIdea(content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.saveIdea(IdeaEntity(content = content))
        }
    }

    fun deleteIdea(idea: IdeaEntity) {
        viewModelScope.launch {
            repository.deleteIdea(idea)
        }
    }
}


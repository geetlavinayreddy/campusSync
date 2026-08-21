package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.remote.SyncState
import com.example.ui.dialogs.CloudSyncDialog
import com.example.ui.dialogs.DeadlineEditDialog
import com.example.ui.dialogs.ExamEditDialog
import com.example.ui.dialogs.ProfileDialog
import com.example.ui.dialogs.ShiftEditDialog
import com.example.ui.screens.AddEntryScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DeadlinesScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.FocusTimerScreen
import com.example.ui.screens.GpaCalculatorScreen
import com.example.ui.screens.ShiftsScreen
import com.example.ui.screens.SolverScreen
import com.example.ui.screens.TimelineScreen
import com.example.ui.viewmodel.AddEntryMode
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.CampusViewModel
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Timer

data class NavItem(
    val tab: AppNavTab,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusMainApp(
    viewModel: CampusViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val deadlines by viewModel.allDeadlines.collectAsState()
    val exams by viewModel.allExams.collectAsState()
    val shifts by viewModel.allShifts.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val syncState by viewModel.syncState.collectAsState()
    val conflicts by viewModel.conflicts.collectAsState()
    val stats by viewModel.dashboardStats.collectAsState()
    val addEntryMode by viewModel.addEntryMode.collectAsState()

    // Focus Timer State
    val timerTotalSeconds by viewModel.timerTotalSeconds.collectAsState()
    val timerRemainingSeconds by viewModel.timerRemainingSeconds.collectAsState()
    val timerIsRunning by viewModel.timerIsRunning.collectAsState()
    val timerIsBreak by viewModel.timerIsBreak.collectAsState()
    val timerSessionMode by viewModel.timerSessionMode.collectAsState()
    val timerLinkedDeadlineId by viewModel.timerLinkedDeadlineId.collectAsState()
    val timerLinkedExamId by viewModel.timerLinkedExamId.collectAsState()
    val timerAmbientSound by viewModel.timerAmbientSound.collectAsState()
    val completedSessionsToday by viewModel.completedSessionsToday.collectAsState()
    val totalFocusMinutesToday by viewModel.totalFocusMinutesToday.collectAsState()

    // GPA Courses State
    val gpaCourses by viewModel.gpaCourses.collectAsState()

    // Dialog states
    val showDeadlineDialog by viewModel.showDeadlineDialog.collectAsState()
    val editingDeadline by viewModel.editingDeadline.collectAsState()

    val showExamDialog by viewModel.showExamDialog.collectAsState()
    val editingExam by viewModel.editingExam.collectAsState()

    val showShiftDialog by viewModel.showShiftDialog.collectAsState()
    val editingShift by viewModel.editingShift.collectAsState()

    val showSyncDialog by viewModel.showSyncDialog.collectAsState()
    val showProfileDialog by viewModel.showProfileDialog.collectAsState()

    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Intercept back button when on non-dashboard tabs to smoothly return to Dashboard
    BackHandler(enabled = selectedTab != AppNavTab.DASHBOARD) {
        viewModel.selectTab(AppNavTab.DASHBOARD)
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val navItems = listOf(
        NavItem(AppNavTab.DASHBOARD, "Overview", Icons.Default.Dashboard),
        NavItem(AppNavTab.DEADLINES, "Deadlines", Icons.Default.Assignment),
        NavItem(AppNavTab.ADD_ENTRY, "+ Add", Icons.Default.AddCircle),
        NavItem(AppNavTab.EXAMS, "Exams", Icons.Default.School),
        NavItem(AppNavTab.SHIFTS, "Shifts", Icons.Default.Work),
        NavItem(AppNavTab.SCHEDULE, "Timeline", Icons.Default.Timeline),
        NavItem(AppNavTab.FOCUS, "Focus", Icons.Default.Timer),
        NavItem(AppNavTab.SOLVER, "Solver", Icons.Default.Engineering)
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Campus",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Sync",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.openProfileDialog() },
                        modifier = Modifier.testTag("top_bar_profile_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                actions = {
                    // Quick Add Entry action
                    IconButton(
                        onClick = { viewModel.openAddEntry(AddEntryMode.DEADLINE) },
                        modifier = Modifier.testTag("top_bar_quick_add_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "Add New Deliverable or Shift",
                            tint = if (selectedTab == AppNavTab.ADD_ENTRY) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // GPA & Grade Target Solver quick action
                    IconButton(
                        onClick = { viewModel.selectTab(AppNavTab.GPA_CALC) },
                        modifier = Modifier.testTag("top_bar_gpa_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = "GPA Solver",
                            tint = if (selectedTab == AppNavTab.GPA_CALC) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Multi-Device Cloud Sync action button with badge
                    IconButton(
                        onClick = { viewModel.openSyncDialog() },
                        modifier = Modifier.testTag("top_bar_sync_btn")
                    ) {
                        BadgedBox(badge = {
                            if (syncState is SyncState.Syncing) {
                                Badge(containerColor = MaterialTheme.colorScheme.primary)
                            } else if (conflicts.isNotEmpty()) {
                                Badge(containerColor = MaterialTheme.colorScheme.error)
                            }
                        }) {
                            Icon(
                                imageVector = when (syncState) {
                                    is SyncState.Syncing -> Icons.Default.Sync
                                    else -> Icons.Default.CloudDone
                                },
                                contentDescription = "Sync",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                navItems.forEach { item ->
                    val isSelected = selectedTab == item.tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.selectTab(item.tab) },
                        icon = {
                            BadgedBox(badge = {
                                if (item.tab == AppNavTab.DEADLINES && stats.urgentDeadlinesCount > 0) {
                                    Badge(containerColor = MaterialTheme.colorScheme.error) {
                                        Text("${stats.urgentDeadlinesCount}")
                                    }
                                } else if (item.tab == AppNavTab.SOLVER && conflicts.isNotEmpty()) {
                                    Badge(containerColor = MaterialTheme.colorScheme.error) {
                                        Text("${conflicts.size}")
                                    }
                                }
                            }) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        label = {
                            Text(
                                text = item.label,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("nav_tab_${item.tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ScreenTransition"
            ) { tab ->
                when (tab) {
                    AppNavTab.DASHBOARD -> DashboardScreen(
                        stats = stats,
                        deadlines = deadlines,
                        exams = exams,
                        shifts = shifts,
                        conflicts = conflicts,
                        userProfile = userProfile,
                        onNavigateTab = { viewModel.selectTab(it) },
                        onAddDeadline = { viewModel.openAddEntry(AddEntryMode.DEADLINE) },
                        onAddExam = { viewModel.openAddEntry(AddEntryMode.EXAM) },
                        onAddShift = { viewModel.openAddEntry(AddEntryMode.SHIFT) },
                        onToggleDeadline = { viewModel.toggleDeadlineStatus(it) },
                        onOpenSync = { viewModel.openSyncDialog() },
                        onOpenProfile = { viewModel.openProfileDialog() },
                        onEditDeadline = { viewModel.openEditDeadline(it) },
                        onEditExam = { viewModel.openEditExam(it) },
                        onEditShift = { viewModel.openEditShift(it) }
                    )
                    AppNavTab.DEADLINES -> DeadlinesScreen(
                        deadlines = deadlines,
                        onAddDeadline = { viewModel.openAddEntry(AddEntryMode.DEADLINE) },
                        onEditDeadline = { viewModel.openEditDeadline(it) },
                        onDeleteDeadline = { viewModel.deleteDeadline(it) },
                        onToggleDeadline = { viewModel.toggleDeadlineStatus(it) }
                    )
                    AppNavTab.EXAMS -> ExamsScreen(
                        exams = exams,
                        onAddExam = { viewModel.openAddEntry(AddEntryMode.EXAM) },
                        onEditExam = { viewModel.openEditExam(it) },
                        onDeleteExam = { viewModel.deleteExam(it) },
                        onUpdateStudyStatus = { id, status -> viewModel.updateExamStudyStatus(id, status) }
                    )
                    AppNavTab.SHIFTS -> ShiftsScreen(
                        shifts = shifts,
                        onAddShift = { viewModel.openAddEntry(AddEntryMode.SHIFT) },
                        onEditShift = { viewModel.openEditShift(it) },
                        onDeleteShift = { viewModel.deleteShift(it) },
                        onUpdateShiftStatus = { id, status -> viewModel.updateShiftStatus(id, status) }
                    )
                    AppNavTab.ADD_ENTRY -> {
                        val defaultRate = userProfile?.defaultHourlyRate ?: 17.50
                        AddEntryScreen(
                            currentMode = addEntryMode,
                            defaultHourlyWage = defaultRate,
                            onModeChange = { viewModel.setAddEntryMode(it) },
                            onSaveDeadline = { item, andAnother -> viewModel.saveDeadlineFromForm(item, andAnother) },
                            onSaveShift = { item, andAnother -> viewModel.saveShiftFromForm(item, andAnother) },
                            onSaveExam = { item, andAnother -> viewModel.saveExamFromForm(item, andAnother) }
                        )
                    }
                    AppNavTab.SCHEDULE -> TimelineScreen(
                        deadlines = deadlines,
                        exams = exams,
                        shifts = shifts,
                        conflicts = conflicts,
                        onEditDeadline = { viewModel.openEditDeadline(it) },
                        onEditExam = { viewModel.openEditExam(it) },
                        onEditShift = { viewModel.openEditShift(it) }
                    )
                    AppNavTab.FOCUS -> FocusTimerScreen(
                        totalSeconds = timerTotalSeconds,
                        remainingSeconds = timerRemainingSeconds,
                        isRunning = timerIsRunning,
                        isBreak = timerIsBreak,
                        sessionMode = timerSessionMode,
                        linkedDeadlineId = timerLinkedDeadlineId,
                        linkedExamId = timerLinkedExamId,
                        ambientSound = timerAmbientSound,
                        completedSessions = completedSessionsToday,
                        totalFocusMinutes = totalFocusMinutesToday,
                        deadlines = deadlines,
                        exams = exams,
                        onStartTimer = { viewModel.startTimer() },
                        onPauseTimer = { viewModel.pauseTimer() },
                        onResetTimer = { viewModel.resetTimer() },
                        onSkipPhase = { viewModel.skipTimerPhase() },
                        onSetMode = { mode, mins, isBreak -> viewModel.setTimerMode(mode, mins, isBreak) },
                        onLinkDeadline = { viewModel.setLinkedDeadline(it) },
                        onLinkExam = { viewModel.setLinkedExam(it) },
                        onSetAmbientSound = { viewModel.setAmbientSound(it) }
                    )
                    AppNavTab.GPA_CALC -> GpaCalculatorScreen(
                        courses = gpaCourses,
                        onAddCourse = { viewModel.addGpaCourse(it) },
                        onUpdateCourse = { viewModel.updateGpaCourse(it) },
                        onDeleteCourse = { viewModel.deleteGpaCourse(it) }
                    )
                    AppNavTab.SOLVER -> SolverScreen(
                        deadlines = deadlines,
                        exams = exams,
                        shifts = shifts,
                        conflicts = conflicts,
                        userProfile = userProfile,
                        onOpenSyncDialog = { viewModel.openSyncDialog() },
                        onApplyMilestones = { id, list -> viewModel.applyMilestonesToDeadline(id, list) },
                        onGenerateMilestones = { c, t, p -> viewModel.generateMilestones(c, t, p) }
                    )
                }
            }
        }

        // Dialogs
        if (showDeadlineDialog) {
            DeadlineEditDialog(
                initialDeadline = editingDeadline,
                onDismiss = { viewModel.closeDeadlineDialog() },
                onSave = { viewModel.saveDeadline(it) }
            )
        }

        if (showExamDialog) {
            ExamEditDialog(
                initialExam = editingExam,
                onDismiss = { viewModel.closeExamDialog() },
                onSave = { viewModel.saveExam(it) }
            )
        }

        if (showShiftDialog) {
            val defaultRate = userProfile?.defaultHourlyRate ?: 17.50
            ShiftEditDialog(
                initialShift = editingShift,
                defaultHourlyWage = defaultRate,
                onDismiss = { viewModel.closeShiftDialog() },
                onSave = { viewModel.saveShift(it) }
            )
        }

        if (showSyncDialog) {
            CloudSyncDialog(
                userProfile = userProfile,
                syncState = syncState,
                onDismiss = { viewModel.closeSyncDialog() },
                onSyncNow = { key -> viewModel.triggerCloudSync(key) },
                onUpdateSyncKey = { key -> viewModel.updateSyncKey(key) },
                onExportJson = { callback -> viewModel.exportWorkspace(callback) },
                onImportJson = { json, cb -> viewModel.importWorkspace(json, cb) }
            )
        }

        if (showProfileDialog) {
            ProfileDialog(
                initialProfile = userProfile,
                onDismiss = { viewModel.closeProfileDialog() },
                onSave = { viewModel.saveProfile(it) }
            )
        }
    }
}

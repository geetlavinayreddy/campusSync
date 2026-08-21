package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DeadlineEntity
import com.example.data.model.DeadlinePriority
import com.example.data.model.DeadlineStatus
import com.example.data.model.EngineeringBranch
import com.example.data.model.ExamEntity
import com.example.data.model.JobShiftEntity
import com.example.data.model.UserProfileEntity
import com.example.data.repository.ScheduleConflict
import com.example.ui.components.ConflictAlertBanner
import com.example.ui.components.DashboardDeadlineItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PlatformBadge
import com.example.ui.components.PriorityBadge
import com.example.ui.components.UrgencyBadge
import com.example.ui.components.formatEpochDate
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DeadlinePrimary
import com.example.ui.theme.ExamPrimary
import com.example.ui.theme.ShiftPrimary
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.DashboardStats
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.SwapHoriz

@Composable
fun DashboardScreen(
    stats: DashboardStats,
    deadlines: List<DeadlineEntity>,
    exams: List<ExamEntity>,
    shifts: List<JobShiftEntity>,
    conflicts: List<ScheduleConflict>,
    userProfile: UserProfileEntity?,
    selectedBranch: EngineeringBranch,
    onSwitchBranch: (EngineeringBranch) -> Unit,
    onNavigateTab: (AppNavTab) -> Unit,
    onAddDeadline: () -> Unit,
    onAddExam: () -> Unit,
    onAddShift: () -> Unit,
    onToggleDeadline: (DeadlineEntity) -> Unit,
    onOpenSync: () -> Unit,
    onOpenProfile: () -> Unit,
    onEditDeadline: (DeadlineEntity) -> Unit,
    onEditExam: (ExamEntity) -> Unit,
    onEditShift: (JobShiftEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val pendingDeadlines = deadlines.filter { it.status != DeadlineStatus.COMPLETED.name }
        .sortedBy { it.dueDateEpochMs }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Welcome Header
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hello, ${userProfile?.studentName ?: "Engineer"}!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${selectedBranch.fullName} • ${userProfile?.termOrSemester ?: "Active Term"}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    modifier = Modifier
                        .clickable(onClick = onOpenSync)
                        .testTag("dashboard_sync_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = "Cloud Sync",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = userProfile?.syncKey ?: "SYNC",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Engineering Branch Switcher Bar
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(selectedBranch.highlightColorHex).copy(alpha = 0.08f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(selectedBranch.highlightColorHex).copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("engineering_branch_switcher_card")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Engineering,
                                contentDescription = null,
                                tint = Color(selectedBranch.highlightColorHex),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Engineering Branch",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(selectedBranch.highlightColorHex),
                            modifier = Modifier.clickable(onClick = onOpenProfile)
                        ) {
                            Text(
                                text = selectedBranch.shortName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Horizontal scrolling branch selector chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        EngineeringBranch.entries.forEach { branch ->
                            val isSelected = selectedBranch == branch
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(branch.highlightColorHex) else MaterialTheme.colorScheme.surface,
                                border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .clickable { onSwitchBranch(branch) }
                                    .testTag("dash_branch_${branch.code}")
                            ) {
                                Text(
                                    text = branch.shortName,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Conflict Warning Alert Banner
        if (conflicts.isNotEmpty()) {
            item {
                ConflictAlertBanner(
                    conflicts = conflicts,
                    onRequestShiftSwap = { onNavigateTab(AppNavTab.SHIFTS) },
                    onViewConflictDetails = { onNavigateTab(AppNavTab.SCHEDULE) }
                )
            }
        }

        // Key Metrics Summary Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Pending Deadlines Metric
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateTab(AppNavTab.DEADLINES) }
                        .testTag("metric_deadlines_card"),
                    shape = RoundedCornerShape(16.dp),
                    color = DeadlinePrimary.copy(alpha = 0.1f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DeadlinePrimary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(DeadlinePrimary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Assignment, contentDescription = null, tint = DeadlinePrimary, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            if (stats.urgentDeadlinesCount > 0) {
                                PriorityBadge(priority = "URGENT")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${stats.pendingDeadlinesCount}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeadlinePrimary
                        )
                        Text(
                            text = "Active Deadlines",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Weekly Shift Hours & Pay Metric
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateTab(AppNavTab.SHIFTS) }
                        .testTag("metric_shifts_card"),
                    shape = RoundedCornerShape(16.dp),
                    color = ShiftPrimary.copy(alpha = 0.1f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ShiftPrimary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(ShiftPrimary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Work, contentDescription = null, tint = ShiftPrimary, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "$${String.format("%.0f", stats.weeklyEarnings)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ShiftPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${String.format("%.1f", stats.weeklyShiftHours)}h",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = ShiftPrimary
                        )
                        Text(
                            text = "Work This Week",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Next Upcoming Exam Spotlight
        if (stats.nextExam != null) {
            val exam = stats.nextExam
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditExam(exam) }
                        .testTag("next_exam_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ExamPrimary.copy(alpha = 0.08f)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, ExamPrimary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ExamPrimary
                                ) {
                                    Text(
                                        text = exam.courseCode,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "NEXT EXAM",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ExamPrimary,
                                    letterSpacing = 0.8.sp
                                )
                            }

                            val days = stats.nextExamDaysRemaining
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (days <= 2) AlertRed.copy(alpha = 0.15f) else ExamPrimary.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = if (days == 0) "TODAY" else if (days == 1) "TOMORROW" else "in $days days",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (days <= 2) AlertRed else ExamPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = exam.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${formatEpochDate(exam.examDateEpochMs, "EEE, MMM d")} at ${exam.startTimeString} • ${exam.location}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (exam.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Allowed: ${exam.notes}",
                                fontSize = 11.sp,
                                color = ExamPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Urgent Deadlines Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Upcoming Academic Deadlines",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "View All (${pendingDeadlines.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onNavigateTab(AppNavTab.DEADLINES) }
                )
            }
        }

        if (pendingDeadlines.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.CheckCircle,
                    title = "All Caught Up!",
                    subtitle = "No upcoming deadlines on your online portals.",
                    actionLabel = "+ Add Deadline",
                    onAction = onAddDeadline
                )
            }
        } else {
            items(pendingDeadlines.take(4)) { deadline ->
                DashboardDeadlineItem(
                    deadline = deadline,
                    onToggleComplete = { onToggleDeadline(deadline) },
                    onClick = { onEditDeadline(deadline) }
                )
            }
        }

        // Academic Power Tools Hub
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Academic Power Tools",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Focus Pomodoro Timer Tile
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateTab(AppNavTab.FOCUS) }
                        .testTag("dashboard_focus_tool_tile"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(ShiftPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = ShiftPrimary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Focus Timer", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Pomodoro & Deep Work", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // GPA & Grade Target Calculator Tile
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateTab(AppNavTab.GPA_CALC) }
                        .testTag("dashboard_gpa_tool_tile"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(DeadlinePrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Calculate, contentDescription = null, tint = DeadlinePrimary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("GPA Solver", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Exam target grades", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Quick Action Shortcuts
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Quick Creation Shortcuts",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onAddDeadline,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_deadline_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Deadline", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onAddExam,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_exam_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Exam", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onAddShift,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_shift_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Job Shift", fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun DashboardDeadlineItem(
    deadline: DeadlineEntity,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = deadline.status == DeadlineStatus.COMPLETED.name
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("dashboard_deadline_${deadline.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Toggle Complete",
                    tint = if (isCompleted) ShiftPrimary else MaterialTheme.colorScheme.outline
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = deadline.courseCode,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeadlinePrimary
                    )
                    PlatformBadge(platformName = deadline.submissionPlatform)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = deadline.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    UrgencyBadge(dueDateEpochMs = deadline.dueDateEpochMs)
                    Text(
                        text = "Due " + formatEpochDate(deadline.dueDateEpochMs, "MMM d, h:mm a"),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

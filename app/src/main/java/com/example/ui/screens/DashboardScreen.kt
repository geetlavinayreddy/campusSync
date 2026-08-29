package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DeadlineEntity
import com.example.data.model.EngineeringBranch
import com.example.data.model.ExamEntity
import com.example.data.model.JobShiftEntity
import com.example.data.model.UserProfileEntity
import com.example.data.repository.ScheduleConflict
import com.example.ui.components.FeedPostCard
import com.example.ui.components.StoryItem
import com.example.ui.components.StoryRow
import com.example.ui.components.TodayTasksSummaryCard
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.DashboardStats
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    stats: DashboardStats,
    deadlines: List<DeadlineEntity>,
    exams: List<ExamEntity>,
    shifts: List<JobShiftEntity>,
    conflicts: List<ScheduleConflict>,
    userProfile: UserProfileEntity?,
    selectedBranch: EngineeringBranch,
    searchQuery: String = "",
    categoryFilter: String = "ALL",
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
    val filteredDeadlines = remember(deadlines, searchQuery, categoryFilter) {
        deadlines.filter { item ->
            val matchesSearch = searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.courseCode.contains(searchQuery, ignoreCase = true) ||
                    item.notes.contains(searchQuery, ignoreCase = true)
            val matchesCategory = if (categoryFilter == "ALL" || categoryFilter.isBlank()) true else {
                item.type.equals(categoryFilter, ignoreCase = true)
            }
            matchesSearch && matchesCategory
        }.sortedByDescending { it.dueDateEpochMs }
    }

    val stories = remember(selectedBranch) {
        selectedBranch.courses.map { course ->
            val color = when {
                course.code.contains("CS", ignoreCase = true) -> Color(0xFF2563EB)
                course.code.contains("ECE", ignoreCase = true) -> Color(0xFFEA580C)
                course.code.contains("ME", ignoreCase = true) -> Color(0xFFDC2626)
                course.code.contains("CEE", ignoreCase = true) -> Color(0xFF0D9488)
                else -> Color(0xFF7C3AED)
            }
            StoryItem(
                id = course.code,
                title = course.code,
                color = color
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(SurfaceGradient))
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                item {
                    StoryRow(
                        stories = stories,
                        onStoryClick = { /* Optional: filter by course */ },
                        onAddClick = onAddDeadline
                    )
                }
                
                item {
                    TodayTasksSummaryCard(deadlines = deadlines)
                }
                
                if (filteredDeadlines.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "No recent updates",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Your workspace is clear.",
                                    color = TextDim
                                )
                            }
                        }
                    }
                } else {
                    items(filteredDeadlines) { deadline ->
                        FeedPostCard(
                            deadline = deadline,
                            onCompleteToggle = { onToggleDeadline(deadline) },
                            onEdit = { onEditDeadline(deadline) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

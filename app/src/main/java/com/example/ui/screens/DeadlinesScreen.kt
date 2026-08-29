package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.EngineeringPlatform
import com.example.ui.components.PlatformBadge
import com.example.ui.components.PriorityBadge
import com.example.ui.components.UrgencyBadge
import com.example.ui.components.formatEpochDate
import com.example.ui.components.formatEpochTime
import com.example.ui.theme.SecondaryBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeadlinesScreen(
    deadlines: List<DeadlineEntity>,
    onAddDeadline: () -> Unit,
    onEditDeadline: (DeadlineEntity) -> Unit,
    onDeleteDeadline: (String) -> Unit,
    onToggleDeadline: (DeadlineEntity) -> Unit,
    onImportToCalendar: (DeadlineEntity) -> Unit,
    externalSearchQuery: String = "",
    categoryFilter: String = "ALL",
    modifier: Modifier = Modifier
) {
    var searchQuery by remember(externalSearchQuery) { mutableStateOf(externalSearchQuery) }
    var selectedPlatformFilter by remember { mutableStateOf("ALL") }
    var selectedStatusFilter by remember { mutableStateOf("PENDING") }

    val platformOptions = listOf("ALL", "Gradescope", "GitHub", "Canvas", "PrairieLearn", "zyBooks")
    val statusOptions = listOf("PENDING", "ALL", "COMPLETED", "URGENT")

    val filteredDeadlines = deadlines.filter { item ->
        val query = if (searchQuery.isNotBlank()) searchQuery else externalSearchQuery
        val matchesSearch = query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.courseCode.contains(query, ignoreCase = true) ||
                item.notes.contains(query, ignoreCase = true) ||
                item.type.contains(query, ignoreCase = true)

        val matchesCategory = if (categoryFilter == "ALL" || categoryFilter.isBlank()) true else {
            item.type.equals(categoryFilter, ignoreCase = true)
        }

        val matchesPlatform = if (selectedPlatformFilter == "ALL") true else {
            item.submissionPlatform.contains(selectedPlatformFilter, ignoreCase = true)
        }

        val matchesStatus = when (selectedStatusFilter) {
            "PENDING" -> item.status != DeadlineStatus.COMPLETED.name
            "COMPLETED" -> item.status == DeadlineStatus.COMPLETED.name
            "URGENT" -> (item.priority == DeadlinePriority.URGENT.name || item.priority == DeadlinePriority.HIGH.name) && item.status != DeadlineStatus.COMPLETED.name
            else -> true
        }

        matchesSearch && matchesCategory && matchesPlatform && matchesStatus
    }.sortedWith(
        compareBy<DeadlineEntity> { it.status == DeadlineStatus.COMPLETED.name }
            .thenBy { it.dueDateEpochMs }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search HW, labs, autograders, courses...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deadlines_search_input"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Status Filter Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                statusOptions.forEach { status ->
                    val isSelected = selectedStatusFilter == status
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedStatusFilter = status }
                            .testTag("status_filter_$status")
                    ) {
                        Text(
                            text = status.lowercase().replaceFirstChar { it.uppercase() },
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 6.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Platform Filter Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                platformOptions.forEach { plat ->
                    val isSelected = selectedPlatformFilter == plat
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) SecondaryBlue.copy(alpha = 0.15f) else Color.Transparent,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) SecondaryBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.clickable { selectedPlatformFilter = plat }
                    ) {
                        Text(
                            text = plat,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) SecondaryBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // List of Deadlines
            if (filteredDeadlines.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.Assignment,
                    title = "No Deliverables Found",
                    subtitle = if (searchQuery.isNotEmpty()) "Try clearing search or filters" else "Add your engineering homework, labs, or projects.",
                    actionLabel = "+ Add Deadline",
                    onAction = onAddDeadline
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredDeadlines, key = { it.id }) { deadline ->
                        DeadlineCard(
                            deadline = deadline,
                            onToggleComplete = { onToggleDeadline(deadline) },
                            onEdit = { onEditDeadline(deadline) },
                            onDelete = { onDeleteDeadline(deadline.id) },
                            onImportToCalendar = { onImportToCalendar(deadline) }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(70.dp))
                    }
                }
            }
        }
    }

@Composable
fun DeadlineCard(
    deadline: DeadlineEntity,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onImportToCalendar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    val isCompleted = deadline.status == DeadlineStatus.COMPLETED.name

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
            .testTag("deadline_card_${deadline.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isCompleted) Color.Transparent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("toggle_complete_${deadline.id}")
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = "Toggle Complete",
                        tint = if (isCompleted) Color(0xFF059669) else MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = deadline.courseCode,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else SecondaryBlue
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            PlatformBadge(platformName = deadline.submissionPlatform)
                        }

                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = deadline.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        style = if (isCompleted) MaterialTheme.typography.bodyLarge.copy(
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                        ) else MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        UrgencyBadge(dueDateEpochMs = deadline.dueDateEpochMs)
                        PriorityBadge(priority = deadline.priority)
                        if (deadline.estimatedHours > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("${deadline.estimatedHours}h", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Date detail
                    Text(
                        text = "Due: ${formatEpochDate(deadline.dueDateEpochMs, "EEEE, MMMM d, yyyy")} at ${formatEpochTime(deadline.dueDateEpochMs)}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Platform submission details
                    val engPlatform = EngineeringPlatform.fromString(deadline.submissionPlatform)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Portal Tip: ${engPlatform.sampleTip}",
                        fontSize = 12.sp,
                        color = engPlatform.brandColor,
                        fontWeight = FontWeight.Medium
                    )

                    // Checklist items if any
                    if (deadline.checklistItems.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Milestones & Requirements:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val items = deadline.checklistItems.lines().filter { it.isNotBlank() }
                        items.forEach { checkItem ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Icon(
                                    Icons.Default.CheckCircleOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(checkItem, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    // Notes
                    if (deadline.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Notes: ${deadline.notes}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_deadline_${deadline.id}")
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                        IconButton(
                            onClick = onImportToCalendar,
                            modifier = Modifier.testTag("calendar_deadline_${deadline.id}")
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Import to Calendar", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.testTag("edit_deadline_${deadline.id}")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

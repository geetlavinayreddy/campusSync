package com.example.ui.dialogs

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AssignmentType
import com.example.data.model.DeadlineEntity
import com.example.data.model.DeadlinePriority
import com.example.data.model.DeadlineStatus
import com.example.ui.components.EngineeringPlatform
import com.example.ui.components.formatEpochDate
import com.example.ui.components.formatEpochTime
import java.util.Calendar
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeadlineEditDialog(
    initialDeadline: DeadlineEntity?,
    onDismiss: () -> Unit,
    onSave: (DeadlineEntity) -> Unit
) {
    val context = LocalContext.current
    val isEditing = initialDeadline != null

    var title by remember { mutableStateOf(initialDeadline?.title ?: "") }
    var courseCode by remember { mutableStateOf(initialDeadline?.courseCode ?: "CS 301") }
    var courseName by remember { mutableStateOf(initialDeadline?.courseName ?: "") }
    var dueDateEpochMs by remember {
        mutableStateOf(initialDeadline?.dueDateEpochMs ?: run {
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, 2)
            c.set(Calendar.HOUR_OF_DAY, 23)
            c.set(Calendar.MINUTE, 59)
            c.timeInMillis
        })
    }
    var priority by remember { mutableStateOf(initialDeadline?.priority ?: DeadlinePriority.MEDIUM.name) }
    var status by remember { mutableStateOf(initialDeadline?.status ?: DeadlineStatus.PENDING.name) }
    var assignmentType by remember { mutableStateOf(initialDeadline?.type ?: AssignmentType.ASSIGNMENT.name) }
    var estimatedHours by remember { mutableStateOf(initialDeadline?.estimatedHours?.toString() ?: "3.0") }
    var notes by remember { mutableStateOf(initialDeadline?.notes ?: "") }
    var checklistItems by remember { mutableStateOf(initialDeadline?.checklistItems ?: "") }
    var submissionPlatform by remember { mutableStateOf(initialDeadline?.submissionPlatform ?: "Gradescope") }

    val platformOptions = listOf(
        "Gradescope",
        "GitHub Classroom",
        "Canvas LMS",
        "PrairieLearn",
        "zyBooks",
        "Blackboard",
        "LeetCode / Portal"
    )

    val popularCourses = listOf("CS 301", "ECE 220", "MATH 285", "PHYS 212", "CHEM 210", "ME 310")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp)
                .padding(vertical = 16.dp)
                .testTag("deadline_dialog_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isEditing) "Edit Engineering Deadline" else "New Academic Deadline",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Syncs across your devices automatically",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_deadline_dialog")) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Deliverable Title *") },
                    placeholder = { Text("e.g. Lab 4 FPGA Circuit Simulation / HW 3 Bellman-Ford") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deadline_title_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Course Code & Quick Pick
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = courseCode,
                        onValueChange = { courseCode = it },
                        label = { Text("Course Code *") },
                        placeholder = { Text("CS 301") },
                        modifier = Modifier
                            .weight(0.45f)
                            .testTag("deadline_course_code_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = estimatedHours,
                        onValueChange = { estimatedHours = it },
                        label = { Text("Est. Hours") },
                        placeholder = { Text("3.0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(0.55f)
                            .testTag("deadline_hours_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Quick course pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    popularCourses.take(4).forEach { code ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (courseCode == code) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { courseCode = code }
                        ) {
                            Text(
                                text = code,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (courseCode == code) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Engineering Submission Platform
                Text(
                    text = "Submission Platform (Multi-Portal Sync)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    platformOptions.forEach { plat ->
                        val isSelected = submissionPlatform.equals(plat, ignoreCase = true)
                        val engPlat = EngineeringPlatform.fromString(plat)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) engPlat.brandColor else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { submissionPlatform = plat }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = plat,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Date & Time Picker
                Text(
                    text = "Due Date & Submission Cutoff",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .clickable {
                                val cal = Calendar.getInstance().apply { timeInMillis = dueDateEpochMs }
                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        cal.set(Calendar.YEAR, year)
                                        cal.set(Calendar.MONTH, month)
                                        cal.set(Calendar.DAY_OF_MONTH, day)
                                        dueDateEpochMs = cal.timeInMillis
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }
                            .padding(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(formatEpochDate(dueDateEpochMs, "EEE, MMM d"), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .clickable {
                                val cal = Calendar.getInstance().apply { timeInMillis = dueDateEpochMs }
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute ->
                                        cal.set(Calendar.HOUR_OF_DAY, hour)
                                        cal.set(Calendar.MINUTE, minute)
                                        dueDateEpochMs = cal.timeInMillis
                                    },
                                    cal.get(Calendar.HOUR_OF_DAY),
                                    cal.get(Calendar.MINUTE),
                                    false
                                ).show()
                            }
                            .padding(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(formatEpochTime(dueDateEpochMs), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Priority Selection
                Text(
                    text = "Priority Level",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DeadlinePriority.entries.forEach { p ->
                        val isSelected = priority.equals(p.name, ignoreCase = true)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { priority = p.name },
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = p.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .padding(vertical = 8.dp)
                                    .fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Subtask Checklist items (multiline)
                OutlinedTextField(
                    value = checklistItems,
                    onValueChange = { checklistItems = it },
                    label = { Text("Milestone Checklist (one item per line)") },
                    placeholder = { Text("Draft proof of correctness\nImplement in C++ / Python\nPass Autograder test cases\nSubmit PDF export") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deadline_checklist_input"),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Notes & Submission instructions
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Submission Guidelines & Notes") },
                    placeholder = { Text("Gradescope page matching required. 5 grace late days total.") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deadline_notes_input"),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_deadline_btn")) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank() && courseCode.isNotBlank()) {
                                val item = initialDeadline?.copy(
                                    title = title.trim(),
                                    courseCode = courseCode.trim().uppercase(),
                                    courseName = courseName.trim(),
                                    dueDateEpochMs = dueDateEpochMs,
                                    priority = priority,
                                    status = status,
                                    type = assignmentType,
                                    estimatedHours = estimatedHours.toDoubleOrNull() ?: 2.0,
                                    notes = notes.trim(),
                                    checklistItems = checklistItems.trim(),
                                    submissionPlatform = submissionPlatform
                                ) ?: DeadlineEntity(
                                    id = UUID.randomUUID().toString(),
                                    title = title.trim(),
                                    courseCode = courseCode.trim().uppercase(),
                                    courseName = courseName.trim(),
                                    dueDateEpochMs = dueDateEpochMs,
                                    priority = priority,
                                    status = status,
                                    type = assignmentType,
                                    estimatedHours = estimatedHours.toDoubleOrNull() ?: 2.0,
                                    notes = notes.trim(),
                                    checklistItems = checklistItems.trim(),
                                    submissionPlatform = submissionPlatform
                                )
                                onSave(item)
                            }
                        },
                        enabled = title.isNotBlank() && courseCode.isNotBlank(),
                        modifier = Modifier.testTag("save_deadline_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isEditing) "Update Deadline" else "Save Deadline")
                    }
                }
            }
        }
    }
}

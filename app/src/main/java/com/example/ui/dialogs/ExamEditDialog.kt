package com.example.ui.dialogs

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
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
import com.example.data.model.ExamEntity
import com.example.data.model.ExamType
import com.example.data.model.StudyStatus
import com.example.ui.components.formatEpochDate
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun ExamEditDialog(
    initialExam: ExamEntity?,
    onDismiss: () -> Unit,
    onSave: (ExamEntity) -> Unit
) {
    val context = LocalContext.current
    val isEditing = initialExam != null

    var courseCode by remember { mutableStateOf(initialExam?.courseCode ?: "CS 301") }
    var courseName by remember { mutableStateOf(initialExam?.courseName ?: "") }
    var title by remember { mutableStateOf(initialExam?.title ?: "") }
    var examType by remember { mutableStateOf(initialExam?.examType ?: ExamType.MIDTERM.name) }
    var examDateEpochMs by remember {
        mutableStateOf(initialExam?.examDateEpochMs ?: run {
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, 5)
            c.set(Calendar.HOUR_OF_DAY, 10)
            c.set(Calendar.MINUTE, 0)
            c.timeInMillis
        })
    }
    var startTimeString by remember { mutableStateOf(initialExam?.startTimeString ?: "10:00 AM") }
    var endTimeString by remember { mutableStateOf(initialExam?.endTimeString ?: "12:00 PM") }
    var durationMinutes by remember { mutableStateOf(initialExam?.durationMinutes?.toString() ?: "120") }
    var location by remember { mutableStateOf(initialExam?.location ?: "Hall A - Room 101") }
    var seatNumber by remember { mutableStateOf(initialExam?.seatNumber ?: "") }
    var weightagePercent by remember { mutableStateOf(initialExam?.weightagePercent?.toString() ?: "25") }
    var syllabusTopics by remember { mutableStateOf(initialExam?.syllabusTopics ?: "") }
    var studyStatus by remember { mutableStateOf(initialExam?.studyStatus ?: StudyStatus.NOT_STARTED.name) }
    var targetScore by remember { mutableStateOf(initialExam?.targetScore ?: "A") }
    var notes by remember { mutableStateOf(initialExam?.notes ?: "") }

    val examTypes = ExamType.entries.toList()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp)
                .padding(vertical = 16.dp)
                .testTag("exam_dialog_card"),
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
                            text = if (isEditing) "Edit Exam Schedule" else "Add Engineering Exam",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Track prep readiness and avoid work shifts collision",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_exam_dialog")) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Title & Course
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Exam Title *") },
                    placeholder = { Text("e.g. Midterm #1 - Reaction Mechanisms / Final Algorithm Exam") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exam_title_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = courseCode,
                        onValueChange = { courseCode = it },
                        label = { Text("Course Code *") },
                        placeholder = { Text("CS 301") },
                        modifier = Modifier
                            .weight(0.5f)
                            .testTag("exam_course_code_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = weightagePercent,
                        onValueChange = { weightagePercent = it },
                        label = { Text("Weightage (%)") },
                        placeholder = { Text("30") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(0.5f)
                            .testTag("exam_weightage_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Exam Type selector
                Text(
                    text = "Assessment Type",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    examTypes.take(3).forEach { type ->
                        val isSelected = examType == type.name
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { examType = type.name },
                            color = if (isSelected) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = type.label.split(" ").first(),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .padding(vertical = 7.dp)
                                    .fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Date & Time
                Text(
                    text = "Exam Date & Time Slot",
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
                                val cal = Calendar.getInstance().apply { timeInMillis = examDateEpochMs }
                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        cal.set(Calendar.YEAR, year)
                                        cal.set(Calendar.MONTH, month)
                                        cal.set(Calendar.DAY_OF_MONTH, day)
                                        examDateEpochMs = cal.timeInMillis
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
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(formatEpochDate(examDateEpochMs, "EEE, MMM d"), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .clickable {
                                val cal = Calendar.getInstance().apply { timeInMillis = examDateEpochMs }
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute ->
                                        cal.set(Calendar.HOUR_OF_DAY, hour)
                                        cal.set(Calendar.MINUTE, minute)
                                        examDateEpochMs = cal.timeInMillis
                                        val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(cal.timeInMillis))
                                        startTimeString = timeStr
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
                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(startTimeString, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Location & Seat Number
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Hall / Building / Room") },
                        placeholder = { Text("Engineering Hall 204") },
                        modifier = Modifier
                            .weight(0.6f)
                            .testTag("exam_location_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = seatNumber,
                        onValueChange = { seatNumber = it },
                        label = { Text("Assigned Seat") },
                        placeholder = { Text("Desk 14B") },
                        modifier = Modifier
                            .weight(0.4f)
                            .testTag("exam_seat_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Study Status
                Text(
                    text = "Prep & Study Status",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StudyStatus.entries.forEach { status ->
                        val isSelected = studyStatus == status.name
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { studyStatus = status.name },
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = status.label.split(" ").first(),
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(vertical = 6.dp)
                                    .fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Syllabus Topics
                OutlinedTextField(
                    value = syllabusTopics,
                    onValueChange = { syllabusTopics = it },
                    label = { Text("Key Syllabus Topics / Chapters") },
                    placeholder = { Text("Dynamic Programming, Graph Dijkstra, Master Theorem, Amortized Analysis") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exam_syllabus_input"),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Cheat Sheet & Rules Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Exam Rules, Allowed Materials & Calculator") },
                    placeholder = { Text("1 hand-written double-sided cheat sheet allowed. Bring scientific calculator.") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exam_notes_input"),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_exam_btn")) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank() && courseCode.isNotBlank()) {
                                val item = initialExam?.copy(
                                    courseCode = courseCode.trim().uppercase(),
                                    courseName = courseName.trim(),
                                    title = title.trim(),
                                    examType = examType,
                                    examDateEpochMs = examDateEpochMs,
                                    startTimeString = startTimeString,
                                    endTimeString = endTimeString,
                                    durationMinutes = durationMinutes.toIntOrNull() ?: 120,
                                    location = location.trim(),
                                    seatNumber = seatNumber.trim(),
                                    weightagePercent = weightagePercent.toIntOrNull() ?: 25,
                                    syllabusTopics = syllabusTopics.trim(),
                                    studyStatus = studyStatus,
                                    targetScore = targetScore.trim(),
                                    notes = notes.trim()
                                ) ?: ExamEntity(
                                    id = UUID.randomUUID().toString(),
                                    courseCode = courseCode.trim().uppercase(),
                                    courseName = courseName.trim(),
                                    title = title.trim(),
                                    examType = examType,
                                    examDateEpochMs = examDateEpochMs,
                                    startTimeString = startTimeString,
                                    endTimeString = endTimeString,
                                    durationMinutes = durationMinutes.toIntOrNull() ?: 120,
                                    location = location.trim(),
                                    seatNumber = seatNumber.trim(),
                                    weightagePercent = weightagePercent.toIntOrNull() ?: 25,
                                    syllabusTopics = syllabusTopics.trim(),
                                    studyStatus = studyStatus,
                                    targetScore = targetScore.trim(),
                                    notes = notes.trim()
                                )
                                onSave(item)
                            }
                        },
                        enabled = title.isNotBlank() && courseCode.isNotBlank(),
                        modifier = Modifier.testTag("save_exam_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isEditing) "Update Exam" else "Schedule Exam")
                    }
                }
            }
        }
    }
}

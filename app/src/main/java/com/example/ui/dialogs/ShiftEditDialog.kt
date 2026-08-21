package com.example.ui.dialogs

import android.app.DatePickerDialog
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Work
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
import com.example.data.model.JobShiftEntity
import com.example.data.model.ShiftStatus
import com.example.ui.components.formatEpochDate
import java.util.Calendar
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShiftEditDialog(
    initialShift: JobShiftEntity?,
    defaultHourlyWage: Double,
    onDismiss: () -> Unit,
    onSave: (JobShiftEntity) -> Unit
) {
    val context = LocalContext.current
    val isEditing = initialShift != null

    var workplaceName by remember { mutableStateOf(initialShift?.workplaceName ?: "Campus Library") }
    var roleTitle by remember { mutableStateOf(initialShift?.roleTitle ?: "Student Assistant") }
    var shiftDateEpochMs by remember {
        mutableStateOf(initialShift?.shiftDateEpochMs ?: run {
            val c = Calendar.getInstance()
            c.set(Calendar.HOUR_OF_DAY, 14)
            c.set(Calendar.MINUTE, 0)
            c.timeInMillis
        })
    }
    var startTime by remember { mutableStateOf(initialShift?.startTime ?: "02:00 PM") }
    var endTime by remember { mutableStateOf(initialShift?.endTime ?: "06:00 PM") }
    var durationHours by remember { mutableStateOf(initialShift?.durationHours?.toString() ?: "4.0") }
    var hourlyWage by remember { mutableStateOf(initialShift?.hourlyWage?.toString() ?: defaultHourlyWage.toString()) }
    var unpaidBreakMinutes by remember { mutableStateOf(initialShift?.unpaidBreakMinutes?.toString() ?: "0") }
    var status by remember { mutableStateOf(initialShift?.status ?: ShiftStatus.SCHEDULED.name) }
    var location by remember { mutableStateOf(initialShift?.location ?: "Science Library 1st Floor") }
    var supervisorOrContact by remember { mutableStateOf(initialShift?.supervisorOrContact ?: "") }
    var notes by remember { mutableStateOf(initialShift?.notes ?: "") }

    val popularJobs = listOf(
        "Campus Library",
        "STEM Tutoring Lab",
        "Dining Services",
        "IT Help Desk",
        "Research Lab",
        "Athletics Desk"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp)
                .padding(vertical = 16.dp)
                .testTag("shift_dialog_card"),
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
                            text = if (isEditing) "Edit Part-Time Shift" else "Log Part-Time Job Shift",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tracks wages & prevents study/exam schedule clashes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_shift_dialog")) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Workplace
                OutlinedTextField(
                    value = workplaceName,
                    onValueChange = { workplaceName = it },
                    label = { Text("Workplace / Department *") },
                    placeholder = { Text("e.g. Science Library, IT Helpdesk, Dining Hall") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shift_workplace_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                // Quick picks
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    popularJobs.take(3).forEach { job ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (workplaceName == job) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { workplaceName = job }
                        ) {
                            Text(
                                text = job,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (workplaceName == job) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Role Title & Location
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = roleTitle,
                        onValueChange = { roleTitle = it },
                        label = { Text("Job Role") },
                        placeholder = { Text("Circulation Assistant") },
                        modifier = Modifier.weight(0.5f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Location") },
                        placeholder = { Text("Student Center") },
                        modifier = Modifier.weight(0.5f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Shift Date
                Text(
                    text = "Shift Date",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .clickable {
                            val cal = Calendar.getInstance().apply { timeInMillis = shiftDateEpochMs }
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    cal.set(Calendar.YEAR, year)
                                    cal.set(Calendar.MONTH, month)
                                    cal.set(Calendar.DAY_OF_MONTH, day)
                                    shiftDateEpochMs = cal.timeInMillis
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
                        Text(formatEpochDate(shiftDateEpochMs, "EEEE, MMMM d, yyyy"), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Start & End Time
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start Time") },
                        placeholder = { Text("02:00 PM") },
                        modifier = Modifier.weight(0.5f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("End Time") },
                        placeholder = { Text("06:00 PM") },
                        modifier = Modifier.weight(0.5f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Shift Hours & Hourly Pay
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = durationHours,
                        onValueChange = { durationHours = it },
                        label = { Text("Total Hours *") },
                        placeholder = { Text("4.0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(0.5f)
                            .testTag("shift_hours_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = hourlyWage,
                        onValueChange = { hourlyWage = it },
                        label = { Text("Hourly Pay ($)") },
                        placeholder = { Text("17.50") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(0.5f)
                            .testTag("shift_wage_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Estimated earnings calculation box
                val hrs = durationHours.toDoubleOrNull() ?: 0.0
                val wage = hourlyWage.toDoubleOrNull() ?: 0.0
                val totalEst = (hrs * wage).coerceAtLeast(0.0)

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Projected Shift Pay:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("$${String.format("%.2f", totalEst)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Supervisor / Shift Notes
                OutlinedTextField(
                    value = supervisorOrContact,
                    onValueChange = { supervisorOrContact = it },
                    label = { Text("Supervisor Contact / Notes") },
                    placeholder = { Text("Sarah (Desk Manager) - Covering desk swap") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_shift_btn")) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (workplaceName.isNotBlank()) {
                                val item = initialShift?.copy(
                                    workplaceName = workplaceName.trim(),
                                    roleTitle = roleTitle.trim(),
                                    shiftDateEpochMs = shiftDateEpochMs,
                                    startTime = startTime.trim(),
                                    endTime = endTime.trim(),
                                    durationHours = durationHours.toDoubleOrNull() ?: 4.0,
                                    hourlyWage = hourlyWage.toDoubleOrNull() ?: defaultHourlyWage,
                                    unpaidBreakMinutes = unpaidBreakMinutes.toIntOrNull() ?: 0,
                                    status = status,
                                    location = location.trim(),
                                    supervisorOrContact = supervisorOrContact.trim(),
                                    notes = notes.trim()
                                ) ?: JobShiftEntity(
                                    id = UUID.randomUUID().toString(),
                                    workplaceName = workplaceName.trim(),
                                    roleTitle = roleTitle.trim(),
                                    shiftDateEpochMs = shiftDateEpochMs,
                                    startTime = startTime.trim(),
                                    endTime = endTime.trim(),
                                    durationHours = durationHours.toDoubleOrNull() ?: 4.0,
                                    hourlyWage = hourlyWage.toDoubleOrNull() ?: defaultHourlyWage,
                                    unpaidBreakMinutes = unpaidBreakMinutes.toIntOrNull() ?: 0,
                                    status = status,
                                    location = location.trim(),
                                    supervisorOrContact = supervisorOrContact.trim(),
                                    notes = notes.trim()
                                )
                                onSave(item)
                            }
                        },
                        enabled = workplaceName.isNotBlank(),
                        modifier = Modifier.testTag("save_shift_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isEditing) "Update Shift" else "Log Shift")
                    }
                }
            }
        }
    }
}

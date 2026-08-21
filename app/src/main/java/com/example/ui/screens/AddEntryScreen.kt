package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.data.model.AssignmentType
import com.example.data.model.DeadlineEntity
import com.example.data.model.DeadlinePriority
import com.example.data.model.DeadlineStatus
import com.example.data.model.ExamEntity
import com.example.data.model.ExamType
import com.example.data.model.JobShiftEntity
import com.example.data.model.ShiftStatus
import com.example.data.model.StudyStatus
import com.example.ui.components.EngineeringPlatform
import com.example.ui.components.PlatformBadge
import com.example.ui.components.PriorityBadge
import com.example.ui.components.formatEpochDate
import com.example.ui.components.formatEpochTime
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DeadlinePrimary
import com.example.ui.theme.ExamPrimary
import com.example.ui.theme.ShiftPrimary
import com.example.ui.viewmodel.AddEntryMode
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEntryScreen(
    currentMode: AddEntryMode,
    defaultHourlyWage: Double,
    onModeChange: (AddEntryMode) -> Unit,
    onSaveDeadline: (DeadlineEntity, Boolean) -> Unit,
    onSaveShift: (JobShiftEntity, Boolean) -> Unit,
    onSaveExam: (ExamEntity, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Common course presets
    val popularCourses = listOf("CS 225", "ECE 120", "MATH 241", "PHYS 211", "CS 374", "STAT 400", "CHEM 102")
    val popularWorkplaces = listOf("Campus Library", "IT Helpdesk", "Dining Hall", "STEM Tutoring", "Research Lab", "Recreation Gym")
    val platformOptions = listOf("Canvas", "Gradescope", "GitHub", "PrairieLearn", "Blackboard", "Compass2g")

    // ==========================================
    // DEADLINE FORM STATE
    // ==========================================
    var dlCourseCode by remember { mutableStateOf("CS 225") }
    var dlCourseName by remember { mutableStateOf("Data Structures") }
    var dlTitle by remember { mutableStateOf("") }
    var dlType by remember { mutableStateOf(AssignmentType.ASSIGNMENT.name) }
    var dlDueDateEpochMs by remember {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 2)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 0)
        }
        mutableLongStateOf(cal.timeInMillis)
    }
    var dlPriority by remember { mutableStateOf(DeadlinePriority.HIGH.name) }
    var dlPlatform by remember { mutableStateOf("Canvas") }
    var dlEstimatedHours by remember { mutableDoubleStateOf(4.0) }
    var dlNotes by remember { mutableStateOf("") }
    var dlMilestones by remember { mutableStateOf(listOf("Understand problem spec", "Implement core algorithm", "Run automated unit test cases", "Submit final repository")) }
    var newMilestoneInput by remember { mutableStateOf("") }
    var dlTitleError by remember { mutableStateOf(false) }

    // ==========================================
    // SHIFT FORM STATE
    // ==========================================
    var shiftWorkplace by remember { mutableStateOf("Campus Library") }
    var shiftRole by remember { mutableStateOf("Circulation Desk Staff") }
    var shiftLocation by remember { mutableStateOf("Main Library 1st Floor") }
    var shiftDateEpochMs by remember {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 13)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
        mutableLongStateOf(cal.timeInMillis)
    }
    var shiftStartTimeStr by remember { mutableStateOf("01:00 PM") }
    var shiftEndTimeStr by remember { mutableStateOf("05:00 PM") }
    var shiftDurationHours by remember { mutableDoubleStateOf(4.0) }
    var shiftHourlyWageStr by remember { mutableStateOf(defaultHourlyWage.toString()) }
    var shiftUnpaidBreakMins by remember { mutableIntStateOf(0) }
    var shiftSupervisor by remember { mutableStateOf("") }
    var shiftNotes by remember { mutableStateOf("") }
    var shiftWorkplaceError by remember { mutableStateOf(false) }

    // ==========================================
    // EXAM FORM STATE
    // ==========================================
    var exCourseCode by remember { mutableStateOf("MATH 241") }
    var exCourseName by remember { mutableStateOf("Calculus III") }
    var exTitle by remember { mutableStateOf("Midterm Exam 2") }
    var exType by remember { mutableStateOf(ExamType.MIDTERM.name) }
    var exDateEpochMs by remember {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 7)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }
        mutableLongStateOf(cal.timeInMillis)
    }
    var exStartTimeStr by remember { mutableStateOf("09:00 AM") }
    var exEndTimeStr by remember { mutableStateOf("11:00 AM") }
    var exDurationMins by remember { mutableIntStateOf(120) }
    var exLocation by remember { mutableStateOf("Foellinger Auditorium") }
    var exSeatNumber by remember { mutableStateOf("Row G, Seat 14") }
    var exWeightage by remember { mutableIntStateOf(25) }
    var exTargetGrade by remember { mutableStateOf("A") }
    var exNotes by remember { mutableStateOf("Covers Chapters 4-7: Multiple Integrals & Vector Fields") }
    var exTitleError by remember { mutableStateOf(false) }

    // Helper functions for date math
    fun setDateOffsetDays(days: Int, setHours: Int? = null, setMinutes: Int? = null): Long {
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_YEAR, days)
        if (setHours != null) c.set(Calendar.HOUR_OF_DAY, setHours)
        if (setMinutes != null) c.set(Calendar.MINUTE, setMinutes)
        return c.timeInMillis
    }

    fun setNextDayOfWeek(dayOfWeek: Int, setHours: Int? = null, setMinutes: Int? = null): Long {
        val c = Calendar.getInstance()
        while (c.get(Calendar.DAY_OF_WEEK) != dayOfWeek) {
            c.add(Calendar.DAY_OF_YEAR, 1)
        }
        if (setHours != null) c.set(Calendar.HOUR_OF_DAY, setHours)
        if (setMinutes != null) c.set(Calendar.MINUTE, setMinutes)
        return c.timeInMillis
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
            .testTag("add_entry_screen_root"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Section
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Add Academic Deliverable",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Unified creator with date & time pickers",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Segmented Mode Selector
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val modes = listOf(
                        Triple(AddEntryMode.DEADLINE, "Assignment", Icons.Default.Assignment),
                        Triple(AddEntryMode.SHIFT, "Job Shift", Icons.Default.Work),
                        Triple(AddEntryMode.EXAM, "Exam", Icons.Default.School)
                    )

                    modes.forEach { (mode, label, icon) ->
                        val isSelected = currentMode == mode
                        val (btnBg, btnTint) = when {
                            isSelected && mode == AddEntryMode.DEADLINE -> Pair(DeadlinePrimary, Color.White)
                            isSelected && mode == AddEntryMode.SHIFT -> Pair(ShiftPrimary, Color.White)
                            isSelected && mode == AddEntryMode.EXAM -> Pair(ExamPrimary, Color.White)
                            else -> Pair(Color.Transparent, MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onModeChange(mode) }
                                .testTag("mode_tab_${mode.name.lowercase()}"),
                            shape = RoundedCornerShape(10.dp),
                            color = btnBg
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = btnTint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = btnTint
                                )
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // MODE 1: NEW DEADLINE FORM
        // =========================================================================
        if (currentMode == AddEntryMode.DEADLINE) {
            // Live Preview Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DeadlinePrimary.copy(alpha = 0.08f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DeadlinePrimary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = DeadlinePrimary
                                ) {
                                    Text(
                                        text = dlCourseCode.ifBlank { "COURSE" },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                PlatformBadge(platformName = dlPlatform)
                            }
                            PriorityBadge(priority = dlPriority)
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = dlTitle.ifBlank { "Untitled Deliverable" },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = DeadlinePrimary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${formatEpochDate(dlDueDateEpochMs, "EEE, MMM d")} at ${formatEpochTime(dlDueDateEpochMs)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "~${dlEstimatedHours}h effort",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DeadlinePrimary
                            )
                        }
                    }
                }
            }

            // Course & Title Input
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Course Information", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = dlCourseCode,
                                onValueChange = { dlCourseCode = it.uppercase() },
                                label = { Text("Course Code *") },
                                placeholder = { Text("CS 225") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(0.45f)
                                    .testTag("dl_course_code_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = dlCourseName,
                                onValueChange = { dlCourseName = it },
                                label = { Text("Course Name") },
                                placeholder = { Text("Data Structures") },
                                singleLine = true,
                                modifier = Modifier.weight(0.55f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        // Popular Course Quick Chips
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            popularCourses.forEach { code ->
                                val isSelected = dlCourseCode.equals(code, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) DeadlinePrimary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, DeadlinePrimary) else null,
                                    modifier = Modifier.clickable {
                                        dlCourseCode = code
                                        if (code == "CS 225") dlCourseName = "Data Structures"
                                        if (code == "ECE 120") dlCourseName = "Digital Logic"
                                        if (code == "MATH 241") dlCourseName = "Calculus III"
                                        if (code == "PHYS 211") dlCourseName = "Mechanics"
                                        if (code == "CS 374") dlCourseName = "Algorithms & Models"
                                    }
                                ) {
                                    Text(
                                        text = code,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) DeadlinePrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Deliverable Title
                        OutlinedTextField(
                            value = dlTitle,
                            onValueChange = {
                                dlTitle = it
                                dlTitleError = false
                            },
                            label = { Text("Deliverable Title *") },
                            placeholder = { Text("e.g. MP3: KD-Trees & B-Trees") },
                            isError = dlTitleError,
                            supportingText = if (dlTitleError) { { Text("Title cannot be empty", color = AlertRed) } } else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dl_title_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // Due Date & Due Time Pickers (MANDATORY & ENHANCED)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = DeadlinePrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Due Date & Submission Deadline", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DeadlinePrimary)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Interactive Date & Time Buttons
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Date Picker Trigger
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.5.dp, DeadlinePrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        val cal = Calendar.getInstance().apply { timeInMillis = dlDueDateEpochMs }
                                        DatePickerDialog(
                                            context,
                                            { _, year, month, day ->
                                                cal.set(Calendar.YEAR, year)
                                                cal.set(Calendar.MONTH, month)
                                                cal.set(Calendar.DAY_OF_MONTH, day)
                                                dlDueDateEpochMs = cal.timeInMillis
                                            },
                                            cal.get(Calendar.YEAR),
                                            cal.get(Calendar.MONTH),
                                            cal.get(Calendar.DAY_OF_MONTH)
                                        ).show()
                                    }
                                    .testTag("btn_pick_deadline_date"),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("DUE DATE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = DeadlinePrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = DeadlinePrimary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = formatEpochDate(dlDueDateEpochMs, "EEE, MMM d, yyyy"),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Time Picker Trigger
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.5.dp, DeadlinePrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        val cal = Calendar.getInstance().apply { timeInMillis = dlDueDateEpochMs }
                                        TimePickerDialog(
                                            context,
                                            { _, hour, minute ->
                                                cal.set(Calendar.HOUR_OF_DAY, hour)
                                                cal.set(Calendar.MINUTE, minute)
                                                dlDueDateEpochMs = cal.timeInMillis
                                            },
                                            cal.get(Calendar.HOUR_OF_DAY),
                                            cal.get(Calendar.MINUTE),
                                            false
                                        ).show()
                                    }
                                    .testTag("btn_pick_deadline_time"),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("CUTOFF TIME", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = DeadlinePrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = DeadlinePrimary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = formatEpochTime(dlDueDateEpochMs),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Smart Date Quick Chips
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Quick Date Presets:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                Pair("Today (11:59 PM)", setDateOffsetDays(0, 23, 59)),
                                Pair("Tomorrow (11:59 PM)", setDateOffsetDays(1, 23, 59)),
                                Pair("In 3 Days", setDateOffsetDays(3, 23, 59)),
                                Pair("This Friday", setNextDayOfWeek(Calendar.FRIDAY, 23, 59)),
                                Pair("Next Monday", setNextDayOfWeek(Calendar.MONDAY, 23, 59)),
                                Pair("In 1 Week", setDateOffsetDays(7, 23, 59))
                            ).forEach { (label, epoch) ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable { dlDueDateEpochMs = epoch }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Smart Time Quick Chips
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Quick Cutoff Presets:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                Pair("11:59 PM (Standard)", Pair(23, 59)),
                                Pair("5:00 PM (EOD)", Pair(17, 0)),
                                Pair("12:00 PM (Noon)", Pair(12, 0)),
                                Pair("9:00 AM (Class)", Pair(9, 0))
                            ).forEach { (label, time) ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            val c = Calendar.getInstance().apply {
                                                timeInMillis = dlDueDateEpochMs
                                                set(Calendar.HOUR_OF_DAY, time.first)
                                                set(Calendar.MINUTE, time.second)
                                                set(Calendar.SECOND, 0)
                                            }
                                            dlDueDateEpochMs = c.timeInMillis
                                        }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Platform, Priority & Estimated Hours
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Platform selection
                        Text("Engineering Platform", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            platformOptions.forEach { plat ->
                                val isSelected = dlPlatform.equals(plat, ignoreCase = true)
                                val engPlat = EngineeringPlatform.fromString(plat)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) engPlat.brandColor else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable { dlPlatform = plat }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (isSelected) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = plat,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Priority Level
                        Text("Priority Level", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DeadlinePriority.entries.forEach { p ->
                                val isSelected = dlPriority.equals(p.name, ignoreCase = true)
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { dlPriority = p.name },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                                ) {
                                    Text(
                                        text = p.label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Estimated Workload Hours
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Estimated Effort:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${dlEstimatedHours} hours", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeadlinePrimary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(1.0, 2.0, 4.0, 6.0, 8.0, 12.0).forEach { hours ->
                                val isSel = dlEstimatedHours == hours
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { dlEstimatedHours = hours },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSel) DeadlinePrimary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (isSel) androidx.compose.foundation.BorderStroke(1.dp, DeadlinePrimary) else null
                                ) {
                                    Text(
                                        text = "${hours.toInt()}h",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSel) DeadlinePrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sub-Tasks / Milestones Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FormatListBulleted, contentDescription = null, tint = DeadlinePrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Step-by-Step Milestones", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        dlMilestones.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = DeadlinePrimary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(item, fontSize = 12.sp)
                                }
                                IconButton(
                                    onClick = { dlMilestones = dlMilestones.toMutableList().also { it.removeAt(idx) } },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newMilestoneInput,
                                onValueChange = { newMilestoneInput = it },
                                placeholder = { Text("Add sub-task milestone...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (newMilestoneInput.isNotBlank()) {
                                        dlMilestones = dlMilestones + newMilestoneInput.trim()
                                        newMilestoneInput = ""
                                    }
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add")
                            }
                        }
                    }
                }
            }

            // Notes / Submission Requirements
            item {
                OutlinedTextField(
                    value = dlNotes,
                    onValueChange = { dlNotes = it },
                    label = { Text("Notes & Submission Requirements") },
                    placeholder = { Text("e.g. Partner: Alex, must compile with clang++ -std=c++14, autograder limit 5 submissions/day") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2
                )
            }

            // Deadline Action Buttons
            item {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (dlTitle.isBlank()) {
                                dlTitleError = true
                                Toast.makeText(context, "Please enter a deliverable title", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val newDeadline = DeadlineEntity(
                                id = UUID.randomUUID().toString(),
                                title = dlTitle.trim(),
                                courseCode = dlCourseCode.trim(),
                                courseName = dlCourseName.trim(),
                                dueDateEpochMs = dlDueDateEpochMs,
                                priority = dlPriority,
                                status = DeadlineStatus.PENDING.name,
                                type = dlType,
                                estimatedHours = dlEstimatedHours,
                                notes = dlNotes.trim(),
                                checklistItems = dlMilestones.joinToString("\n"),
                                submissionPlatform = dlPlatform
                            )
                            onSaveDeadline(newDeadline, false)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_save_deadline"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeadlinePrimary)
                    ) {
                        Icon(Icons.Default.Done, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save & View Deadlines", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            if (dlTitle.isBlank()) {
                                dlTitleError = true
                                Toast.makeText(context, "Please enter a deliverable title", Toast.LENGTH_SHORT).show()
                                return@OutlinedButton
                            }
                            val newDeadline = DeadlineEntity(
                                id = UUID.randomUUID().toString(),
                                title = dlTitle.trim(),
                                courseCode = dlCourseCode.trim(),
                                courseName = dlCourseName.trim(),
                                dueDateEpochMs = dlDueDateEpochMs,
                                priority = dlPriority,
                                status = DeadlineStatus.PENDING.name,
                                type = dlType,
                                estimatedHours = dlEstimatedHours,
                                notes = dlNotes.trim(),
                                checklistItems = dlMilestones.joinToString("\n"),
                                submissionPlatform = dlPlatform
                            )
                            onSaveDeadline(newDeadline, true)
                            dlTitle = ""
                            dlNotes = ""
                            dlDueDateEpochMs = setDateOffsetDays(3, 23, 59)
                            Toast.makeText(context, "Deadline saved! Ready for next.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("btn_save_deadline_add_another"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save & Add Another Assignment")
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // =========================================================================
        // MODE 2: NEW JOB SHIFT FORM
        // =========================================================================
        if (currentMode == AddEntryMode.SHIFT) {
            val wage = shiftHourlyWageStr.toDoubleOrNull() ?: defaultHourlyWage
            val netPaidHours = (shiftDurationHours - (shiftUnpaidBreakMins / 60.0)).coerceAtLeast(0.0)
            val expectedGrossPay = netPaidHours * wage

            // Live Preview Card for Shift
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ShiftPrimary.copy(alpha = 0.08f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ShiftPrimary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ShiftPrimary
                                ) {
                                    Text(
                                        text = shiftWorkplace.ifBlank { "WORKPLACE" },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(shiftRole, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = String.format("$%.2f", expectedGrossPay),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF059669)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${formatEpochDate(shiftDateEpochMs, "EEEE, MMMM d")} ($shiftStartTimeStr - $shiftEndTimeStr)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = ShiftPrimary, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(shiftLocation.ifBlank { "Campus Location" }, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Workplace & Role
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Workplace & Job Role", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ShiftPrimary)
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = shiftWorkplace,
                            onValueChange = {
                                shiftWorkplace = it
                                shiftWorkplaceError = false
                            },
                            label = { Text("Workplace / Department *") },
                            placeholder = { Text("e.g. Science Library, Dining Hall, IT Helpdesk") },
                            isError = shiftWorkplaceError,
                            supportingText = if (shiftWorkplaceError) { { Text("Workplace cannot be empty", color = AlertRed) } } else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shift_workplace_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            popularWorkplaces.forEach { place ->
                                val isSelected = shiftWorkplace.equals(place, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) ShiftPrimary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, ShiftPrimary) else null,
                                    modifier = Modifier.clickable {
                                        shiftWorkplace = place
                                        if (place == "Campus Library") {
                                            shiftRole = "Circulation Assistant"
                                            shiftLocation = "Main Library 1st Floor"
                                        } else if (place == "IT Helpdesk") {
                                            shiftRole = "Support Specialist"
                                            shiftLocation = "Tech Center Room 204"
                                        } else if (place == "STEM Tutoring") {
                                            shiftRole = "Peer Tutor"
                                            shiftLocation = "Grainger Hall 4th Floor"
                                        }
                                    }
                                ) {
                                    Text(
                                        text = place,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) ShiftPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = shiftRole,
                                onValueChange = { shiftRole = it },
                                label = { Text("Job Role") },
                                placeholder = { Text("Desk Attendant") },
                                singleLine = true,
                                modifier = Modifier.weight(0.5f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = shiftLocation,
                                onValueChange = { shiftLocation = it },
                                label = { Text("Location") },
                                placeholder = { Text("Room 102") },
                                singleLine = true,
                                modifier = Modifier.weight(0.5f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            // Shift Date & Clock-In / Clock-Out Time Pickers (MANDATORY & ENHANCED)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = ShiftPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Shift Date & Hours Schedule", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ShiftPrimary)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Interactive Shift Date Picker
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.5.dp, ShiftPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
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
                                .testTag("btn_pick_shift_date"),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("SHIFT DATE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ShiftPrimary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = ShiftPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = formatEpochDate(shiftDateEpochMs, "EEEE, MMMM d, yyyy"),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Shift Quick Date Chips
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                Pair("Today", setDateOffsetDays(0)),
                                Pair("Tomorrow", setDateOffsetDays(1)),
                                Pair("This Sat", setNextDayOfWeek(Calendar.SATURDAY)),
                                Pair("This Sun", setNextDayOfWeek(Calendar.SUNDAY))
                            ).forEach { (label, epoch) ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { shiftDateEpochMs = epoch }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(vertical = 4.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Clock-In (Start Time) & Clock-Out (End Time) Pickers
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Start Time Picker
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.5.dp, ShiftPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        TimePickerDialog(
                                            context,
                                            { _, hour, minute ->
                                                val ampm = if (hour >= 12) "PM" else "AM"
                                                val h12 = if (hour % 12 == 0) 12 else hour % 12
                                                shiftStartTimeStr = String.format("%02d:%02d %s", h12, minute, ampm)
                                            },
                                            13,
                                            0,
                                            false
                                        ).show()
                                    }
                                    .testTag("btn_pick_shift_start_time"),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("CLOCK IN (START)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ShiftPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = ShiftPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(shiftStartTimeStr, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // End Time Picker
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.5.dp, ShiftPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        TimePickerDialog(
                                            context,
                                            { _, hour, minute ->
                                                val ampm = if (hour >= 12) "PM" else "AM"
                                                val h12 = if (hour % 12 == 0) 12 else hour % 12
                                                shiftEndTimeStr = String.format("%02d:%02d %s", h12, minute, ampm)
                                            },
                                            17,
                                            0,
                                            false
                                        ).show()
                                    }
                                    .testTag("btn_pick_shift_end_time"),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("CLOCK OUT (END)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ShiftPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = ShiftPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(shiftEndTimeStr, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Shift Window Quick Presets
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Popular Shift Windows:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                Triple("8am-12pm (4h)", "08:00 AM", "12:00 PM"),
                                Triple("1pm-5pm (4h)", "01:00 PM", "05:00 PM"),
                                Triple("5pm-9pm (4h)", "05:00 PM", "09:00 PM"),
                                Triple("9am-5pm (8h)", "09:00 AM", "05:00 PM")
                            ).forEach { (label, sTime, eTime) ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            shiftStartTimeStr = sTime
                                            shiftEndTimeStr = eTime
                                            shiftDurationHours = if (label.contains("8h")) 8.0 else 4.0
                                        }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Wage, Duration, Unpaid Break & Gross Pay Calculator
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Compensation & Duration Calculator", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ShiftPrimary)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = shiftDurationHours.toString(),
                                onValueChange = { shiftDurationHours = it.toDoubleOrNull() ?: 4.0 },
                                label = { Text("Total Hours *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(0.5f)
                                    .testTag("shift_hours_input"),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = shiftHourlyWageStr,
                                onValueChange = { shiftHourlyWageStr = it },
                                label = { Text("Hourly Pay ($/hr) *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(0.5f)
                                    .testTag("shift_wage_input"),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Unpaid Break Selector
                        Text("Unpaid Break Time:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(0, 15, 30, 45, 60).forEach { mins ->
                                val isSel = shiftUnpaidBreakMins == mins
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { shiftUnpaidBreakMins = mins },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSel) ShiftPrimary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (isSel) androidx.compose.foundation.BorderStroke(1.dp, ShiftPrimary) else null
                                ) {
                                    Text(
                                        text = "${mins}m",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSel) ShiftPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }

                        // Pay summary banner
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF059669).copy(alpha = 0.1f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF059669).copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Net Paid Hours: ${String.format("%.1f", netPaidHours)} hrs", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Estimated Shift Earnings:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF059669))
                                }
                                Text(
                                    text = String.format("$%.2f", expectedGrossPay),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF059669)
                                )
                            }
                        }
                    }
                }
            }

            // Supervisor & Notes
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = shiftSupervisor,
                            onValueChange = { shiftSupervisor = it },
                            label = { Text("Supervisor / On-Duty Lead Contact") },
                            placeholder = { Text("e.g. Jane Doe (Ext 4123)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = shiftNotes,
                            onValueChange = { shiftNotes = it },
                            label = { Text("Shift Notes / Special Instructions") },
                            placeholder = { Text("e.g. Front desk keys in locker 4, wear staff badge") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            minLines = 2
                        )
                    }
                }
            }

            // Shift Action Buttons
            item {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (shiftWorkplace.isBlank()) {
                                shiftWorkplaceError = true
                                Toast.makeText(context, "Please enter a workplace name", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val newShift = JobShiftEntity(
                                id = UUID.randomUUID().toString(),
                                workplaceName = shiftWorkplace.trim(),
                                roleTitle = shiftRole.trim(),
                                shiftDateEpochMs = shiftDateEpochMs,
                                startTime = shiftStartTimeStr,
                                endTime = shiftEndTimeStr,
                                durationHours = shiftDurationHours,
                                hourlyWage = shiftHourlyWageStr.toDoubleOrNull() ?: defaultHourlyWage,
                                unpaidBreakMinutes = shiftUnpaidBreakMins,
                                status = ShiftStatus.SCHEDULED.name,
                                location = shiftLocation.trim(),
                                supervisorOrContact = shiftSupervisor.trim(),
                                notes = shiftNotes.trim()
                            )
                            onSaveShift(newShift, false)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_save_shift"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ShiftPrimary)
                    ) {
                        Icon(Icons.Default.Done, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save & View Shifts", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            if (shiftWorkplace.isBlank()) {
                                shiftWorkplaceError = true
                                Toast.makeText(context, "Please enter a workplace name", Toast.LENGTH_SHORT).show()
                                return@OutlinedButton
                            }
                            val newShift = JobShiftEntity(
                                id = UUID.randomUUID().toString(),
                                workplaceName = shiftWorkplace.trim(),
                                roleTitle = shiftRole.trim(),
                                shiftDateEpochMs = shiftDateEpochMs,
                                startTime = shiftStartTimeStr,
                                endTime = shiftEndTimeStr,
                                durationHours = shiftDurationHours,
                                hourlyWage = shiftHourlyWageStr.toDoubleOrNull() ?: defaultHourlyWage,
                                unpaidBreakMinutes = shiftUnpaidBreakMins,
                                status = ShiftStatus.SCHEDULED.name,
                                location = shiftLocation.trim(),
                                supervisorOrContact = shiftSupervisor.trim(),
                                notes = shiftNotes.trim()
                            )
                            onSaveShift(newShift, true)
                            // Advance to next day
                            shiftDateEpochMs = setDateOffsetDays(2)
                            shiftNotes = ""
                            Toast.makeText(context, "Shift saved! Ready for next.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("btn_save_shift_add_another"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save & Add Another Shift")
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // =========================================================================
        // MODE 3: NEW EXAM FORM
        // =========================================================================
        if (currentMode == AddEntryMode.EXAM) {
            // Live Preview Card for Exam
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ExamPrimary.copy(alpha = 0.08f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ExamPrimary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ExamPrimary
                            ) {
                                Text(
                                    text = exCourseCode.ifBlank { "COURSE" },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "Weight: $exWeightage%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ExamPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = exTitle.ifBlank { "Untitled Exam" },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${formatEpochDate(exDateEpochMs, "EEE, MMM d, yyyy")} ($exStartTimeStr - $exEndTimeStr, ${exDurationMins}m)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "📍 $exLocation (${exSeatNumber})",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Exam Info
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Course & Exam Details", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ExamPrimary)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = exCourseCode,
                                onValueChange = { exCourseCode = it.uppercase() },
                                label = { Text("Course Code *") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(0.45f)
                                    .testTag("ex_course_code_input"),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = exCourseName,
                                onValueChange = { exCourseName = it },
                                label = { Text("Course Name") },
                                singleLine = true,
                                modifier = Modifier.weight(0.55f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = exTitle,
                            onValueChange = {
                                exTitle = it
                                exTitleError = false
                            },
                            label = { Text("Exam Title *") },
                            placeholder = { Text("e.g. Midterm 2, Final Exam") },
                            isError = exTitleError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ex_title_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // Exam Date & Time Pickers
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = ExamPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Exam Date, Time & Duration", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ExamPrimary)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Date Picker
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.5.dp, ExamPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        val cal = Calendar.getInstance().apply { timeInMillis = exDateEpochMs }
                                        DatePickerDialog(
                                            context,
                                            { _, year, month, day ->
                                                cal.set(Calendar.YEAR, year)
                                                cal.set(Calendar.MONTH, month)
                                                cal.set(Calendar.DAY_OF_MONTH, day)
                                                exDateEpochMs = cal.timeInMillis
                                            },
                                            cal.get(Calendar.YEAR),
                                            cal.get(Calendar.MONTH),
                                            cal.get(Calendar.DAY_OF_MONTH)
                                        ).show()
                                    }
                                    .testTag("btn_pick_exam_date"),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("EXAM DATE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ExamPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(formatEpochDate(exDateEpochMs, "EEE, MMM d, yyyy"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Time Picker
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.5.dp, ExamPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        TimePickerDialog(
                                            context,
                                            { _, hour, minute ->
                                                val ampm = if (hour >= 12) "PM" else "AM"
                                                val h12 = if (hour % 12 == 0) 12 else hour % 12
                                                exStartTimeStr = String.format("%02d:%02d %s", h12, minute, ampm)
                                            },
                                            9,
                                            0,
                                            false
                                        ).show()
                                    }
                                    .testTag("btn_pick_exam_time"),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("START TIME", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ExamPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(exStartTimeStr, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Duration Chips
                        Text("Exam Duration:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(50, 80, 110, 120, 180).forEach { mins ->
                                val isSel = exDurationMins == mins
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { exDurationMins = mins },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSel) ExamPrimary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (isSel) androidx.compose.foundation.BorderStroke(1.dp, ExamPrimary) else null
                                ) {
                                    Text(
                                        text = "${mins}m",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSel) ExamPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Location, Seat, Weight %
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = exLocation,
                                onValueChange = { exLocation = it },
                                label = { Text("Location / Hall") },
                                placeholder = { Text("Hall A - Room 101") },
                                modifier = Modifier.weight(0.6f),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = exSeatNumber,
                                onValueChange = { exSeatNumber = it },
                                label = { Text("Seat Number") },
                                placeholder = { Text("Seat 24") },
                                modifier = Modifier.weight(0.4f),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = exWeightage.toString(),
                                onValueChange = { exWeightage = it.toIntOrNull() ?: 20 },
                                label = { Text("Weightage (% of Grade)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.5f),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = exTargetGrade,
                                onValueChange = { exTargetGrade = it },
                                label = { Text("Target Grade") },
                                placeholder = { Text("A") },
                                modifier = Modifier.weight(0.5f),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = exNotes,
                            onValueChange = { exNotes = it },
                            label = { Text("Syllabus & Coverage Topics") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            minLines = 2
                        )
                    }
                }
            }

            // Exam Actions
            item {
                Button(
                    onClick = {
                        if (exTitle.isBlank()) {
                            exTitleError = true
                            Toast.makeText(context, "Please enter an exam title", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val newExam = ExamEntity(
                            id = UUID.randomUUID().toString(),
                            courseCode = exCourseCode.trim(),
                            courseName = exCourseName.trim(),
                            title = exTitle.trim(),
                            examType = exType,
                            examDateEpochMs = exDateEpochMs,
                            startTimeString = exStartTimeStr,
                            endTimeString = exEndTimeStr,
                            durationMinutes = exDurationMins,
                            location = exLocation.trim(),
                            seatNumber = exSeatNumber.trim(),
                            weightagePercent = exWeightage,
                            syllabusTopics = exNotes.trim(),
                            studyStatus = StudyStatus.NOT_STARTED.name,
                            targetScore = exTargetGrade.trim(),
                            notes = exNotes.trim()
                        )
                        onSaveExam(newExam, false)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_save_exam"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ExamPrimary)
                ) {
                    Icon(Icons.Default.Done, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save & View Exams", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

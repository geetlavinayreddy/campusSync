package com.example.ui.dialogs

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.*
import com.example.ui.components.formatEpochDate
import com.example.ui.components.formatEpochTime
import com.example.ui.theme.*
import java.util.Calendar
import java.util.UUID

enum class QuickAddTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    DEADLINE("Deadline", Icons.Default.Assignment),
    SHIFT("Work Shift", Icons.Default.Work)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickAddModalDialog(
    initialTab: String = "DEADLINE",
    defaultHourlyWage: Double = 17.50,
    onDismiss: () -> Unit,
    onSaveDeadline: (DeadlineEntity) -> Unit,
    onSaveShift: (JobShiftEntity) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember {
        mutableStateOf(
            if (initialTab.equals("SHIFT", ignoreCase = true)) QuickAddTab.SHIFT else QuickAddTab.DEADLINE
        )
    }

    // --- Deadline Form State ---
    var deadlineTitle by remember { mutableStateOf("") }
    var deadlineCourseCode by remember { mutableStateOf("CS 301") }
    var deadlineCourseName by remember { mutableStateOf("Operating Systems") }
    var deadlinePriority by remember { mutableStateOf(DeadlinePriority.HIGH.name) }
    var deadlineType by remember { mutableStateOf(AssignmentType.ASSIGNMENT.name) }
    var deadlineEstimatedHours by remember { mutableStateOf("3.0") }
    var deadlinePlatform by remember { mutableStateOf("Canvas / Portal") }
    var deadlineDueDateEpochMs by remember {
        mutableStateOf(run {
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, 2)
            c.set(Calendar.HOUR_OF_DAY, 23)
            c.set(Calendar.MINUTE, 59)
            c.set(Calendar.SECOND, 0)
            c.timeInMillis
        })
    }

    // --- Shift Form State ---
    var shiftWorkplace by remember { mutableStateOf("Campus Library") }
    var shiftRole by remember { mutableStateOf("Student Assistant") }
    var shiftLocation by remember { mutableStateOf("Science Library 1st Floor") }
    var shiftDateEpochMs by remember {
        mutableStateOf(run {
            val c = Calendar.getInstance()
            c.set(Calendar.HOUR_OF_DAY, 14)
            c.set(Calendar.MINUTE, 0)
            c.set(Calendar.SECOND, 0)
            c.timeInMillis
        })
    }
    var shiftStartTime by remember { mutableStateOf("02:00 PM") }
    var shiftEndTime by remember { mutableStateOf("06:00 PM") }
    var shiftDurationHours by remember { mutableStateOf("4.0") }
    var shiftHourlyWage by remember { mutableStateOf(String.format("%.2f", defaultHourlyWage)) }
    var shiftStatus by remember { mutableStateOf(ShiftStatus.SCHEDULED.name) }

    val popularCourses = listOf(
        "CS 301" to "Operating Systems",
        "MATH 220" to "Linear Algebra",
        "PHYS 150" to "University Physics",
        "EE 210" to "Circuits & Systems",
        "ENG 101" to "Technical Writing",
        "ECON 102" to "Microeconomics"
    )

    val popularJobs = listOf(
        "Campus Library" to "Library Assistant",
        "STEM Tutoring Lab" to "Peer Tutor",
        "Dining Services" to "Service Staff",
        "IT Help Desk" to "Tech Support Specialist",
        "Research Lab" to "Research Assistant",
        "Athletics Desk" to "Operations Attendant"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 720.dp)
                .testTag("dialog_quick_add"),
            shape = RoundedCornerShape(28.dp),
            color = DarkSecondary,
            tonalElevation = 12.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PrimaryOrange.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FlashOn,
                                contentDescription = null,
                                tint = PrimaryOrange,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Quick Entry",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Quickly log new deadlines & shifts",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextDim
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_quick_add_close")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextDim
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Segmented Tab Switcher
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickAddTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSelected) {
                                            if (tab == QuickAddTab.DEADLINE) PrimaryOrange else SuccessGreen
                                        } else Color.Transparent
                                    )
                                    .clickable { selectedTab = tab }
                                    .testTag("tab_quick_add_${tab.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else TextDim,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tab.label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else TextDim,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Form Content (Scrollable)
                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "QuickAddTabContent"
                    ) { tab ->
                        when (tab) {
                            QuickAddTab.DEADLINE -> {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // Title Input
                                    OutlinedTextField(
                                        value = deadlineTitle,
                                        onValueChange = { deadlineTitle = it },
                                        label = { Text("Task / Deadline Title *") },
                                        placeholder = { Text("e.g. Operating Systems Lab 3") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Sentences
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("input_quick_deadline_title"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PrimaryOrange,
                                            unfocusedBorderColor = GlassBorder,
                                            focusedLabelColor = PrimaryOrange
                                        ),
                                        trailingIcon = {
                                            if (deadlineTitle.isNotBlank()) {
                                                IconButton(onClick = { deadlineTitle = "" }) {
                                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                                }
                                            }
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Course Selection
                                    Text(
                                        text = "Course / Subject",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextDim,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        popularCourses.forEach { (code, name) ->
                                            val isSelected = deadlineCourseCode == code
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = {
                                                    deadlineCourseCode = code
                                                    deadlineCourseName = name
                                                },
                                                label = { Text(code, fontSize = 12.sp) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = PrimaryOrange.copy(alpha = 0.25f),
                                                    selectedLabelColor = PrimaryOrange
                                                )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Priority Selection
                                    Text(
                                        text = "Priority Level",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextDim,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        DeadlinePriority.entries.forEach { prio ->
                                            val isSelected = deadlinePriority == prio.name
                                            val prioColor = when (prio) {
                                                DeadlinePriority.URGENT -> DangerRed
                                                DeadlinePriority.HIGH -> PrimaryOrange
                                                DeadlinePriority.MEDIUM -> AccentGold
                                                DeadlinePriority.LOW -> SuccessGreen
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isSelected) prioColor.copy(alpha = 0.25f) else DarkBackground,
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp,
                                                    if (isSelected) prioColor else GlassBorder
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(38.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { deadlinePriority = prio.name }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = prio.label,
                                                        fontSize = 12.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (isSelected) prioColor else TextDim
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Due Date & Time Pickers
                                    Text(
                                        text = "Due Date & Time",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextDim,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Date Picker Button
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = DarkBackground,
                                            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
                                            modifier = Modifier
                                                .weight(1.2f)
                                                .height(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    val c = Calendar.getInstance().apply { timeInMillis = deadlineDueDateEpochMs }
                                                    DatePickerDialog(
                                                        context,
                                                        { _, year, month, day ->
                                                            c.set(Calendar.YEAR, year)
                                                            c.set(Calendar.MONTH, month)
                                                            c.set(Calendar.DAY_OF_MONTH, day)
                                                            deadlineDueDateEpochMs = c.timeInMillis
                                                        },
                                                        c.get(Calendar.YEAR),
                                                        c.get(Calendar.MONTH),
                                                        c.get(Calendar.DAY_OF_MONTH)
                                                    ).show()
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(formatEpochDate(deadlineDueDateEpochMs, "MMM d, yyyy"), fontSize = 12.sp, color = TextPrimary, maxLines = 1)
                                            }
                                        }

                                        // Time Picker Button
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = DarkBackground,
                                            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
                                            modifier = Modifier
                                                .weight(0.9f)
                                                .height(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    val c = Calendar.getInstance().apply { timeInMillis = deadlineDueDateEpochMs }
                                                    TimePickerDialog(
                                                        context,
                                                        { _, hour, minute ->
                                                            c.set(Calendar.HOUR_OF_DAY, hour)
                                                            c.set(Calendar.MINUTE, minute)
                                                            deadlineDueDateEpochMs = c.timeInMillis
                                                        },
                                                        c.get(Calendar.HOUR_OF_DAY),
                                                        c.get(Calendar.MINUTE),
                                                        false
                                                    ).show()
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.AccessTime, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(formatEpochTime(deadlineDueDateEpochMs), fontSize = 12.sp, color = TextPrimary, maxLines = 1)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Quick Date Presets Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(
                                            "Tonight" to 0,
                                            "Tomorrow" to 1,
                                            "+3 Days" to 3,
                                            "+1 Week" to 7
                                        ).forEach { (label, days) ->
                                            SuggestionChip(
                                                onClick = {
                                                    val c = Calendar.getInstance()
                                                    c.add(Calendar.DAY_OF_YEAR, days)
                                                    c.set(Calendar.HOUR_OF_DAY, 23)
                                                    c.set(Calendar.MINUTE, 59)
                                                    deadlineDueDateEpochMs = c.timeInMillis
                                                },
                                                label = { Text(label, fontSize = 11.sp) }
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Assignment Type & Estimated Hours
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = deadlineEstimatedHours,
                                            onValueChange = { deadlineEstimatedHours = it },
                                            label = { Text("Est. Hours") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = PrimaryOrange,
                                                unfocusedBorderColor = GlassBorder
                                            )
                                        )

                                        OutlinedTextField(
                                            value = deadlinePlatform,
                                            onValueChange = { deadlinePlatform = it },
                                            label = { Text("Portal / Platform") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1.2f),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = PrimaryOrange,
                                                unfocusedBorderColor = GlassBorder
                                            )
                                        )
                                    }
                                }
                            }

                            QuickAddTab.SHIFT -> {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // Workplace Chips & Input
                                    Text(
                                        text = "Workplace / Employer *",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextDim,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        popularJobs.forEach { (job, role) ->
                                            val isSelected = shiftWorkplace == job
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = {
                                                    shiftWorkplace = job
                                                    shiftRole = role
                                                },
                                                label = { Text(job, fontSize = 12.sp) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = SuccessGreen.copy(alpha = 0.25f),
                                                    selectedLabelColor = SuccessGreen
                                                )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    OutlinedTextField(
                                        value = shiftWorkplace,
                                        onValueChange = { shiftWorkplace = it },
                                        label = { Text("Workplace Name") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("input_quick_shift_workplace"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SuccessGreen,
                                            unfocusedBorderColor = GlassBorder,
                                            focusedLabelColor = SuccessGreen
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = shiftRole,
                                            onValueChange = { shiftRole = it },
                                            label = { Text("Role Title") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = SuccessGreen,
                                                unfocusedBorderColor = GlassBorder
                                            )
                                        )

                                        OutlinedTextField(
                                            value = shiftHourlyWage,
                                            onValueChange = { shiftHourlyWage = it },
                                            label = { Text("Rate ($/hr)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier.weight(0.9f),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = SuccessGreen,
                                                unfocusedBorderColor = GlassBorder
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Shift Date
                                    Text(
                                        text = "Shift Date",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextDim,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = DarkBackground,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                val c = Calendar.getInstance().apply { timeInMillis = shiftDateEpochMs }
                                                DatePickerDialog(
                                                    context,
                                                    { _, year, month, day ->
                                                        c.set(Calendar.YEAR, year)
                                                        c.set(Calendar.MONTH, month)
                                                        c.set(Calendar.DAY_OF_MONTH, day)
                                                        shiftDateEpochMs = c.timeInMillis
                                                    },
                                                    c.get(Calendar.YEAR),
                                                    c.get(Calendar.MONTH),
                                                    c.get(Calendar.DAY_OF_MONTH)
                                                ).show()
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(formatEpochDate(shiftDateEpochMs, "EEEE, MMM d, yyyy"), fontSize = 13.sp, color = TextPrimary)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Hours & Duration
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = shiftStartTime,
                                            onValueChange = { shiftStartTime = it },
                                            label = { Text("Start Time") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = SuccessGreen,
                                                unfocusedBorderColor = GlassBorder
                                            )
                                        )

                                        OutlinedTextField(
                                            value = shiftEndTime,
                                            onValueChange = { shiftEndTime = it },
                                            label = { Text("End Time") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = SuccessGreen,
                                                unfocusedBorderColor = GlassBorder
                                            )
                                        )

                                        OutlinedTextField(
                                            value = shiftDurationHours,
                                            onValueChange = { shiftDurationHours = it },
                                            label = { Text("Hours") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier.weight(0.8f),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = SuccessGreen,
                                                unfocusedBorderColor = GlassBorder
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Estimated Earnings Preview
                                    val hoursVal = shiftDurationHours.toDoubleOrNull() ?: 0.0
                                    val wageVal = shiftHourlyWage.toDoubleOrNull() ?: 0.0
                                    val earningsVal = hoursVal * wageVal

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = SuccessGreen.copy(alpha = 0.1f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.AttachMoney, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Projected Shift Pay:", fontSize = 12.sp, color = TextDim)
                                            }
                                            Text(
                                                String.format("$%.2f", earningsVal),
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = SuccessGreen
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_quick_add_cancel")
                    ) {
                        Text("Cancel", color = TextDim, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    if (selectedTab == QuickAddTab.DEADLINE) {
                        val isDeadlineValid = deadlineTitle.isNotBlank()
                        Button(
                            onClick = {
                                if (isDeadlineValid) {
                                    val entity = DeadlineEntity(
                                        id = UUID.randomUUID().toString(),
                                        title = deadlineTitle.trim(),
                                        courseCode = deadlineCourseCode.trim(),
                                        courseName = deadlineCourseName.trim(),
                                        dueDateEpochMs = deadlineDueDateEpochMs,
                                        priority = deadlinePriority,
                                        status = DeadlineStatus.PENDING.name,
                                        type = deadlineType,
                                        estimatedHours = deadlineEstimatedHours.toDoubleOrNull() ?: 2.0,
                                        submissionPlatform = deadlinePlatform.trim()
                                    )
                                    onSaveDeadline(entity)
                                }
                            },
                            enabled = isDeadlineValid,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryOrange,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(46.dp)
                                .testTag("btn_save_quick_deadline")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Deadline", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        val isShiftValid = shiftWorkplace.isNotBlank()
                        Button(
                            onClick = {
                                if (isShiftValid) {
                                    val entity = JobShiftEntity(
                                        id = UUID.randomUUID().toString(),
                                        workplaceName = shiftWorkplace.trim(),
                                        roleTitle = shiftRole.trim(),
                                        shiftDateEpochMs = shiftDateEpochMs,
                                        startTime = shiftStartTime.trim(),
                                        endTime = shiftEndTime.trim(),
                                        durationHours = shiftDurationHours.toDoubleOrNull() ?: 4.0,
                                        hourlyWage = shiftHourlyWage.toDoubleOrNull() ?: defaultHourlyWage,
                                        location = shiftLocation.trim(),
                                        status = shiftStatus
                                    )
                                    onSaveShift(entity)
                                }
                            },
                            enabled = isShiftValid,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SuccessGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(46.dp)
                                .testTag("btn_save_quick_shift")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Shift", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

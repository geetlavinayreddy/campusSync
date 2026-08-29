package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.ExamEntity
import com.example.data.model.JobShiftEntity
import com.example.data.repository.ScheduleConflict
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PlatformBadge
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.formatEpochDate
import com.example.ui.components.formatEpochTime
import com.example.ui.theme.WarningYellow
import com.example.ui.theme.DangerRed
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed class TimelineEvent(val epochMs: Long) {
    data class DeadlineEvent(val deadline: DeadlineEntity) : TimelineEvent(deadline.dueDateEpochMs)
    data class ExamEvent(val exam: ExamEntity) : TimelineEvent(exam.examDateEpochMs)
    data class ShiftEvent(val shift: JobShiftEntity) : TimelineEvent(shift.shiftDateEpochMs)
}

data class DayTimelineGroup(
    val dateString: String,
    val isToday: Boolean,
    val events: List<TimelineEvent>
)

@Composable
fun TimelineScreen(
    deadlines: List<DeadlineEntity>,
    exams: List<ExamEntity>,
    shifts: List<JobShiftEntity>,
    conflicts: List<ScheduleConflict>,
    onEditDeadline: (DeadlineEntity) -> Unit,
    onEditExam: (ExamEntity) -> Unit,
    onEditShift: (JobShiftEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var viewMode by remember { mutableStateOf(0) } // 0 = Chronological Feed, 1 = 7-Day Weekly Grid
    var weekOffset by remember { mutableStateOf(0) } // 0 = this week, +1 next week, etc.

    val allEvents = mutableListOf<TimelineEvent>()
    deadlines.forEach { allEvents.add(TimelineEvent.DeadlineEvent(it)) }
    exams.forEach { allEvents.add(TimelineEvent.ExamEvent(it)) }
    shifts.forEach { allEvents.add(TimelineEvent.ShiftEvent(it)) }

    allEvents.sortBy { it.epochMs }

    // Group by Day
    val todayCal = Calendar.getInstance()
    val todayYear = todayCal.get(Calendar.YEAR)
    val todayDay = todayCal.get(Calendar.DAY_OF_YEAR)

    val grouped = allEvents.groupBy { event ->
        val cal = Calendar.getInstance().apply { timeInMillis = event.epochMs }
        val y = cal.get(Calendar.YEAR)
        val d = cal.get(Calendar.DAY_OF_YEAR)
        Pair(y, d)
    }.map { (pair, events) ->
        val firstEpoch = events.first().epochMs
        val isToday = pair.first == todayYear && pair.second == todayDay
        DayTimelineGroup(
            dateString = if (isToday) "Today, " + formatEpochDate(firstEpoch, "EEEE, MMM d") else formatEpochDate(firstEpoch, "EEEE, MMMM d, yyyy"),
            isToday = isToday,
            events = events
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Mode Switcher Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (viewMode == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewMode = 0 }
                    .testTag("tab_feed_view")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.ViewAgenda,
                        contentDescription = null,
                        tint = if (viewMode == 0) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Daily Feed",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (viewMode == 0) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (viewMode == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewMode = 1 }
                    .testTag("tab_grid_view")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = if (viewMode == 1) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "7-Day Weekly Grid",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (viewMode == 1) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (viewMode == 0) {
            // MODE 0: CHRONOLOGICAL FEED
            if (grouped.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.DateRange,
                    title = "Timeline is Clear",
                    subtitle = "No upcoming deadlines, exams, or shifts scheduled yet."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(grouped) { dayGroup ->
                        DayGroupCard(
                            dayGroup = dayGroup,
                            conflicts = conflicts,
                            onEditDeadline = onEditDeadline,
                            onEditExam = onEditExam,
                            onEditShift = onEditShift
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
            }
        } else {
            // MODE 1: 7-DAY WEEKLY GRID
            WeeklyGridContent(
                weekOffset = weekOffset,
                onPrevWeek = { weekOffset -= 1 },
                onNextWeek = { weekOffset += 1 },
                onResetWeek = { weekOffset = 0 },
                deadlines = deadlines,
                exams = exams,
                shifts = shifts,
                conflicts = conflicts,
                onEditDeadline = onEditDeadline,
                onEditExam = onEditExam,
                onEditShift = onEditShift
            )
        }
    }
}

@Composable
fun WeeklyGridContent(
    weekOffset: Int,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onResetWeek: () -> Unit,
    deadlines: List<DeadlineEntity>,
    exams: List<ExamEntity>,
    shifts: List<JobShiftEntity>,
    conflicts: List<ScheduleConflict>,
    onEditDeadline: (DeadlineEntity) -> Unit,
    onEditExam: (ExamEntity) -> Unit,
    onEditShift: (JobShiftEntity) -> Unit
) {
    val cal = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.WEEK_OF_YEAR, weekOffset)
    }

    val daysOfWeek = (0..6).map { dayIndex ->
        val dayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, dayIndex) }
        val dayStart = dayCal.timeInMillis
        val dayEnd = dayStart + 86_400_000L - 1L

        val dayShifts = shifts.filter { it.shiftDateEpochMs in dayStart..dayEnd }
        val dayExams = exams.filter { it.examDateEpochMs in dayStart..dayEnd }
        val dayDeadlines = deadlines.filter { it.dueDateEpochMs in dayStart..dayEnd }

        val todayCal = Calendar.getInstance()
        val isToday = dayCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                dayCal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)

        val dayConflicts = conflicts.filter { c ->
            c.shift.shiftDateEpochMs in dayStart..dayEnd
        }

        DayScheduleData(
            dayName = SimpleDateFormat("EEE", Locale.getDefault()).format(dayCal.time),
            dateFormatted = SimpleDateFormat("MMM d", Locale.getDefault()).format(dayCal.time),
            isToday = isToday,
            shifts = dayShifts,
            exams = dayExams,
            deadlines = dayDeadlines,
            conflicts = dayConflicts
        )
    }

    val weekTitle = if (weekOffset == 0) "This Week" else if (weekOffset == 1) "Next Week" else if (weekOffset == -1) "Last Week" else "Week of ${daysOfWeek.first().dateFormatted}"

    Column(modifier = Modifier.fillMaxSize()) {
        // Week Navigator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevWeek) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Week")
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(weekTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    text = "${daysOfWeek.first().dateFormatted} - ${daysOfWeek.last().dateFormatted}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onNextWeek) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next Week")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 7 Days List with Color-Coded Schedule Blocks
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(daysOfWeek) { day ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (day.isToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        if (day.isToday) 1.5.dp else 1.dp,
                        if (day.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (day.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = day.dayName.uppercase(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (day.isToday) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = day.dateFormatted,
                                    fontSize = 13.sp,
                                    fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium
                                )
                            }

                            if (day.conflicts.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = DangerRed.copy(alpha = 0.15f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.Warning, contentDescription = null, tint = DangerRed, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("Collision Alert", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DangerRed)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val totalEvents = day.shifts.size + day.exams.size + day.deadlines.size
                        if (totalEvents == 0) {
                            Text(
                                text = "Free day • Ideal study block window",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                // Shifts
                                day.shifts.forEach { shift ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SuccessGreen.copy(alpha = 0.12f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onEditShift(shift) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Work, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(shift.workplaceName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                                            }
                                            Text("${shift.startTime} - ${shift.endTime}", fontSize = 11.sp, color = SuccessGreen)
                                        }
                                    }
                                }

                                // Exams
                                day.exams.forEach { exam ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = PrimaryOrange.copy(alpha = 0.12f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.4f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onEditExam(exam) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.School, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("${exam.courseCode}: ${exam.title}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                                            }
                                            Text(exam.startTimeString, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                                        }
                                    }
                                }

                                // Deadlines
                                day.deadlines.forEach { deadline ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SecondaryBlue.copy(alpha = 0.08f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, SecondaryBlue.copy(alpha = 0.3f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onEditDeadline(deadline) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Assignment, contentDescription = null, tint = SecondaryBlue, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("${deadline.courseCode}: ${deadline.title}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                                            }
                                            PlatformBadge(platformName = deadline.submissionPlatform)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(30.dp)) }
        }
    }
}

data class DayScheduleData(
    val dayName: String,
    val dateFormatted: String,
    val isToday: Boolean,
    val shifts: List<JobShiftEntity>,
    val exams: List<ExamEntity>,
    val deadlines: List<DeadlineEntity>,
    val conflicts: List<ScheduleConflict>
)

@Composable
fun DayGroupCard(
    dayGroup: DayTimelineGroup,
    conflicts: List<ScheduleConflict>,
    onEditDeadline: (DeadlineEntity) -> Unit,
    onEditExam: (ExamEntity) -> Unit,
    onEditShift: (JobShiftEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (dayGroup.isToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (dayGroup.isToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dayGroup.dateString,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (dayGroup.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${dayGroup.events.size} items",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                dayGroup.events.forEach { event ->
                    when (event) {
                        is TimelineEvent.DeadlineEvent -> TimelineDeadlineCard(
                            deadline = event.deadline,
                            onClick = { onEditDeadline(event.deadline) }
                        )
                        is TimelineEvent.ExamEvent -> TimelineExamCard(
                            exam = event.exam,
                            onClick = { onEditExam(event.exam) }
                        )
                        is TimelineEvent.ShiftEvent -> TimelineShiftCard(
                            shift = event.shift,
                            onClick = { onEditShift(event.shift) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineDeadlineCard(deadline: DeadlineEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("timeline_deadline_${deadline.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SecondaryBlue.copy(alpha = 0.05f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, SecondaryBlue.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(SecondaryBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Assignment, contentDescription = null, tint = SecondaryBlue, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(deadline.courseCode, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
                    Spacer(modifier = Modifier.width(6.dp))
                    PlatformBadge(platformName = deadline.submissionPlatform)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(deadline.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(formatEpochTime(deadline.dueDateEpochMs), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TimelineExamCard(exam: ExamEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("timeline_exam_${exam.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryOrange.copy(alpha = 0.05f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(PrimaryOrange.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.School, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("${exam.courseCode} • EXAM", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                Spacer(modifier = Modifier.height(2.dp))
                Text(exam.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                if (exam.location.isNotBlank()) {
                    Text(exam.location, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(exam.startTimeString, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
        }
    }
}

@Composable
fun TimelineShiftCard(shift: JobShiftEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("timeline_shift_${shift.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.05f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(SuccessGreen.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Work, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(shift.workplaceName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                Spacer(modifier = Modifier.height(2.dp))
                Text("${shift.startTime} - ${shift.endTime} (${shift.durationHours}h)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("+$${String.format("%.2f", shift.totalEarnings)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
        }
    }
}

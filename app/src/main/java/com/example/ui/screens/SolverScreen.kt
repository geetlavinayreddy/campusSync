package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DeadlineEntity
import com.example.data.model.DeadlineStatus
import com.example.data.model.ExamEntity
import com.example.data.model.JobShiftEntity
import com.example.data.model.ShiftStatus
import com.example.data.model.UserProfileEntity
import com.example.data.repository.ConflictSeverity
import com.example.data.repository.ScheduleConflict
import com.example.ui.components.EngineeringPlatform
import com.example.ui.components.PlatformBadge
import com.example.ui.components.formatEpochDate
import com.example.ui.theme.WarningYellow
import com.example.ui.theme.DangerRed
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SuccessGreen

@Composable
fun SolverScreen(
    deadlines: List<DeadlineEntity>,
    exams: List<ExamEntity>,
    shifts: List<JobShiftEntity>,
    conflicts: List<ScheduleConflict>,
    userProfile: UserProfileEntity?,
    onOpenSyncDialog: () -> Unit,
    onApplyMilestones: (String, List<String>) -> Unit = { _, _ -> },
    onGenerateMilestones: (String, String, String) -> List<String> = { _, _, _ -> emptyList() },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // AI Milestone Generator State
    var selectedDeadlineForAi by remember { mutableStateOf<DeadlineEntity?>(deadlines.firstOrNull()) }
    var customTopicInput by remember { mutableStateOf("") }
    var generatedMilestones by remember { mutableStateOf<List<String>>(emptyList()) }
    var isGeneratingAi by remember { mutableStateOf(false) }

    // Engineering platform breakdown
    val activeDeadlines = deadlines.filter { it.status != DeadlineStatus.COMPLETED.name }
    val platformGroups = activeDeadlines.groupBy { it.submissionPlatform }

    // Workload calculation
    val totalEstStudyHours = activeDeadlines.sumOf { it.estimatedHours }
    val activeShifts = shifts.filter { it.status != ShiftStatus.CANCELLED.name }
    val totalWorkHours = activeShifts.sumOf { it.durationHours }
    val totalCombinedHours = totalEstStudyHours + totalWorkHours

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Engineering, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Engineering Student Workload Solver",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Solves multi-platform sprawl, exam clashes & shift burnout",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Section 1: Multi-Platform Portal Diagnostic & Aggregator
        item {
            Text(
                text = "1. Multi-Portal Submission Hub",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Solves assignment fragmentation across disparate university portals:",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (platformGroups.isEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("No pending submissions on any online platform!", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    } else {
                        platformGroups.forEach { (platform, items) ->
                            val engPlat = EngineeringPlatform.fromString(platform)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    PlatformBadge(platformName = platform)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${items.size} deliverable(s)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text(
                                    text = items.joinToString { it.courseCode },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = "💡 ${engPlat.sampleTip}",
                                fontSize = 11.sp,
                                color = engPlat.brandColor,
                                modifier = Modifier.padding(start = 6.dp, bottom = 4.dp)
                            )
                            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                }
            }
        }

        // Section 2: Workload & Burnout Balance Meter
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "2. Academic vs. Shift Burnout Balance",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Est. Study Hours", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${String.format("%.1f", totalEstStudyHours)}h", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
                        }
                        Column {
                            Text("Job Shift Hours", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${String.format("%.1f", totalWorkHours)}h", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Load", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "${String.format("%.1f", totalCombinedHours)}h",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (totalCombinedHours > 45.0) DangerRed else MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val maxCapacity = 50.0
                    val loadRatio = (totalCombinedHours / maxCapacity).toFloat().coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = loadRatio,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (totalCombinedHours > 45.0) DangerRed else if (totalCombinedHours > 35.0) WarningYellow else SuccessGreen,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (totalCombinedHours > 45.0) {
                            "⚠️ High Burnout Risk: Total workload is exceeding 45 hours. Consider requesting a shift swap or staggering lab deliverables."
                        } else {
                            " Healthy Workload Distribution: Study schedule and job shifts are well balanced."
                        },
                        fontSize = 12.sp,
                        color = if (totalCombinedHours > 45.0) DangerRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Section 3: Conflict Solving Actions
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "3. Active Schedule Conflict Resolutions",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (conflicts.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFD1FAE5),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "0 schedule conflicts detected! All part-time shifts and exam windows are clear.",
                            fontSize = 13.sp,
                            color = Color(0xFF064E3B),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    conflicts.forEach { conflict ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = if (conflict.severity == ConflictSeverity.HIGH) Color(0xFFFEF2F2) else Color(0xFFFFFBEB)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (conflict.severity == ConflictSeverity.HIGH) DangerRed.copy(alpha = 0.4f) else WarningYellow.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = if (conflict.severity == ConflictSeverity.HIGH) DangerRed else WarningYellow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (conflict.severity == ConflictSeverity.HIGH) "EXAM COLLISION" else "DEADLINE OVERLOAD",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (conflict.severity == ConflictSeverity.HIGH) DangerRed else WarningYellow
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(conflict.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        val text = "Hi, I have a major academic conflict (${conflict.message}) during my shift on ${formatEpochDate(conflict.shift.shiftDateEpochMs, "EEE, MMM d")} at ${conflict.shift.workplaceName}. Could someone please swap or cover?"
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("Shift Swap Message", text)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "Shift swap request message copied!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy Swap Request Message", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 4: AI Academic Milestone & Study Assistant
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "4. AI Engineering Milestone Assistant",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Decompose complex coding MPs, lab problem sets, and exam reviews into verifiable milestones:",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Smart Milestone Breakdown", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (deadlines.isNotEmpty()) {
                        Text("Select Target Deliverable:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val cur = selectedDeadlineForAi ?: deadlines.first()
                            Text("${cur.courseCode}: ${cur.title}", fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            val target = selectedDeadlineForAi ?: deadlines.firstOrNull()
                            if (target != null) {
                                generatedMilestones = onGenerateMilestones(target.courseCode, target.title, target.submissionPlatform)
                            } else {
                                generatedMilestones = onGenerateMilestones("ENG 101", "Comprehensive Project", "GitHub")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_generate_ai_milestones"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate Step-by-Step Milestones", fontSize = 12.sp)
                    }

                    if (generatedMilestones.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Generated Action Checklist:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(6.dp))
                                generatedMilestones.forEach { step ->
                                    Row(
                                        modifier = Modifier.padding(vertical = 3.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(step, fontSize = 11.sp, lineHeight = 15.sp)
                                    }
                                }

                                val target = selectedDeadlineForAi ?: deadlines.firstOrNull()
                                if (target != null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedButton(
                                        onClick = {
                                            onApplyMilestones(target.id, generatedMilestones)
                                            Toast.makeText(context, "Milestones applied to ${target.courseCode}!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Apply Checklist to ${target.courseCode}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 5: Multi-Device Sync Hub
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "5. Multi-Device Synchronization",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Sync, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Instant Cross-Device Syncing", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your Workspace Sync Key: ${userProfile?.syncKey ?: "CAMPUS-SYNC"}. Enter this key on any phone, tablet, or PC to synchronize all schedules in real-time.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onOpenSyncDialog,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("solver_open_sync_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Multi-Device Sync Manager", fontSize = 12.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

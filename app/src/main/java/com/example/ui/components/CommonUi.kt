package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DeadlinePriority
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.AlertAmberContainer
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.DeadlinePrimary
import com.example.ui.theme.ExamPrimary
import com.example.ui.theme.PriorityHigh
import com.example.ui.theme.PriorityLow
import com.example.ui.theme.PriorityMedium
import com.example.ui.theme.ShiftPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PriorityBadge(priority: String, modifier: Modifier = Modifier) {
    val (color, bgColor, text) = when (priority.uppercase()) {
        "URGENT" -> Triple(AlertRed, AlertRedContainer, "URGENT")
        "HIGH" -> Triple(PriorityHigh, Color(0xFFFEE2E2), "HIGH")
        "MEDIUM" -> Triple(PriorityMedium, Color(0xFFFEF3C7), "MEDIUM")
        else -> Triple(PriorityLow, Color(0xFFD1FAE5), "LOW")
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun StatusPill(status: String, modifier: Modifier = Modifier) {
    val (color, text) = when (status.uppercase()) {
        "COMPLETED" -> Pair(ShiftPrimary, "Completed")
        "IN_PROGRESS" -> Pair(DeadlinePrimary, "In Progress")
        "SCHEDULED" -> Pair(DeadlinePrimary, "Scheduled")
        "SWAP_OFFERED" -> Pair(AlertAmber, "Swap Requested")
        "CANCELLED" -> Pair(Color(0xFF64748B), "Cancelled")
        else -> Pair(Color(0xFF64748B), "Pending")
    }

    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = text,
                color = color,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun UrgencyBadge(dueDateEpochMs: Long, modifier: Modifier = Modifier) {
    val now = System.currentTimeMillis()
    val diffMs = dueDateEpochMs - now
    val diffHours = diffMs / (1000 * 60 * 60)
    val diffDays = diffMs / (1000 * 60 * 60 * 24)

    val (text, color, bgColor) = when {
        diffMs < 0 -> Triple("OVERDUE", AlertRed, AlertRedContainer)
        diffHours <= 12 -> Triple("Due in ${diffHours.coerceAtLeast(1)}h", AlertRed, AlertRedContainer)
        diffDays == 0L -> Triple("Due Today", AlertAmber, AlertAmberContainer)
        diffDays == 1L -> Triple("Due Tomorrow", AlertAmber, AlertAmberContainer)
        diffDays < 7 -> Triple("Due in ${diffDays}d", DeadlinePrimary, Color(0xFFEEF2FF))
        else -> Triple("In ${diffDays}d", Color(0xFF64748B), Color(0xFFF1F5F9))
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (diffMs < 0) Icons.Default.ErrorOutline else Icons.Default.Schedule,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .clickable(onClick = onAction)
                        .testTag("empty_state_action")
                ) {
                    Text(
                        text = actionLabel,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardDeadlineItem(
    deadline: com.example.data.model.DeadlineEntity,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = deadline.status == com.example.data.model.DeadlineStatus.COMPLETED.name

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("dashboard_deadline_item_${deadline.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.IconButton(
                onClick = onToggleComplete,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else androidx.compose.material.icons.Icons.Default.Schedule,
                    contentDescription = null,
                    tint = if (isCompleted) Color(0xFF059669) else DeadlinePrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = deadline.courseCode,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeadlinePrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    PlatformBadge(platformName = deadline.submissionPlatform)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = deadline.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            UrgencyBadge(dueDateEpochMs = deadline.dueDateEpochMs)
        }
    }
}

fun formatEpochDate(epochMs: Long, pattern: String = "EEE, MMM d, yyyy"): String {
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(epochMs))
}

fun formatEpochTime(epochMs: Long): String {
    return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(epochMs))
}

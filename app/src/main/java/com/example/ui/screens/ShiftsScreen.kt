package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.JobShiftEntity
import com.example.data.model.ShiftStatus
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatEpochDate
import com.example.ui.theme.AlertAmber
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ShiftPrimary
import java.util.Calendar

@Composable
fun ShiftsScreen(
    shifts: List<JobShiftEntity>,
    onAddShift: () -> Unit,
    onEditShift: (JobShiftEntity) -> Unit,
    onDeleteShift: (String) -> Unit,
    onUpdateShiftStatus: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sortedShifts = shifts.sortedBy { it.shiftDateEpochMs }

    // Calculate weekly metrics
    val cal = Calendar.getInstance()
    cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    val startOfWeek = cal.timeInMillis
    cal.add(Calendar.DAY_OF_WEEK, 7)
    val endOfWeek = cal.timeInMillis

    val thisWeekShifts = sortedShifts.filter {
        it.shiftDateEpochMs in startOfWeek..endOfWeek && it.status != ShiftStatus.CANCELLED.name
    }
    val totalHoursThisWeek = thisWeekShifts.sumOf { it.durationHours }
    val totalEarningsThisWeek = thisWeekShifts.sumOf { it.totalEarnings }
    val isNearCap = totalHoursThisWeek >= 18.0

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddShift,
                containerColor = ShiftPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("fab_add_shift")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Log Shift")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Weekly Summary Earnings & Workload Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ShiftPrimary.copy(alpha = 0.08f),
                border = androidx.compose.foundation.BorderStroke(1.dp, ShiftPrimary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Weekly Work-Study Hours",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ShiftPrimary
                            )
                            Text(
                                text = "${String.format("%.1f", totalHoursThisWeek)} hrs / 20.0h max limit",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Projected Pay",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$${String.format("%.2f", totalEarningsThisWeek)}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = ShiftPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val progress = (totalHoursThisWeek / 20.0).toFloat().coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (isNearCap) AlertRed else ShiftPrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    if (isNearCap) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = AlertRed, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Approaching student visa / campus 20h weekly threshold",
                                fontSize = 11.sp,
                                color = AlertRed,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (sortedShifts.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.Work,
                    title = "No Part-Time Shifts",
                    subtitle = "Log your on-campus and part-time shifts to calculate earnings and avoid exam overlaps.",
                    actionLabel = "+ Log Job Shift",
                    onAction = onAddShift
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sortedShifts, key = { it.id }) { shift ->
                        ShiftItemCard(
                            shift = shift,
                            onEdit = { onEditShift(shift) },
                            onDelete = { onDeleteShift(shift.id) },
                            onUpdateStatus = { newStatus -> onUpdateShiftStatus(shift.id, newStatus) },
                            onCopySwapRequest = {
                                val text = "Hi! Could anyone cover or swap my shift on ${formatEpochDate(shift.shiftDateEpochMs, "EEE, MMM d")} (${shift.startTime} - ${shift.endTime}) at ${shift.workplaceName}? I have an engineering midterm/deadline crunch. Thank you!"
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Shift Swap Request", text)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Shift swap request message copied!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(70.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ShiftItemCard(
    shift: JobShiftEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onUpdateStatus: (String) -> Unit,
    onCopySwapRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
            .testTag("shift_card_${shift.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(ShiftPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Work, contentDescription = null, tint = ShiftPrimary, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = shift.workplaceName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = shift.roleTitle,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                StatusPill(status = shift.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Time & Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${formatEpochDate(shift.shiftDateEpochMs, "EEE, MMM d")} • ${shift.startTime} - ${shift.endTime}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = "${shift.durationHours} hrs",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ShiftPrimary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Wage calculation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$${String.format("%.2f", shift.hourlyWage)}/hr",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "+$${String.format("%.2f", shift.totalEarnings)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ShiftPrimary
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(10.dp))

                    if (shift.location.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(shift.location, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if (shift.supervisorOrContact.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Contact: ${shift.supervisorOrContact}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if (shift.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Notes: ${shift.notes}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Swap message button
                    OutlinedButton(
                        onClick = onCopySwapRequest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("copy_swap_btn_${shift.id}"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Swap Request Message", fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Status and Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (shift.status == ShiftStatus.COMPLETED.name) ShiftPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { onUpdateStatus(ShiftStatus.COMPLETED.name) }
                            ) {
                                Text(
                                    text = "Completed",
                                    fontSize = 11.sp,
                                    color = if (shift.status == ShiftStatus.COMPLETED.name) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (shift.status == ShiftStatus.SWAP_OFFERED.name) AlertAmber else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { onUpdateStatus(ShiftStatus.SWAP_OFFERED.name) }
                            ) {
                                Text(
                                    text = "Swap Needed",
                                    fontSize = 11.sp,
                                    color = if (shift.status == ShiftStatus.SWAP_OFFERED.name) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row {
                            IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_shift_${shift.id}")) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                            IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_shift_${shift.id}")) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

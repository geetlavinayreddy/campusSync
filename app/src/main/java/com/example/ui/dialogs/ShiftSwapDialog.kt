package com.example.ui.dialogs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PublishedWithChanges
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.JobShiftEntity
import com.example.data.model.ShiftStatus
import com.example.data.repository.ScheduleConflict
import com.example.ui.components.formatEpochDate
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer

@Composable
fun ShiftSwapDialog(
    conflict: ScheduleConflict,
    onDismiss: () -> Unit,
    onConfirmSwapOffer: (JobShiftEntity, String) -> Unit
) {
    val context = LocalContext.current
    val shift = conflict.shift
    val exam = conflict.conflictingExam
    var coworkerName by remember { mutableStateOf("") }
    var copiedToClipboard by remember { mutableStateOf(false) }

    val formattedDate = formatEpochDate(shift.shiftDateEpochMs, "EEEE, MMM d")
    val defaultMessage = if (exam != null) {
        "Hey! Is anyone able to cover/swap my shift at ${shift.workplaceName} on $formattedDate (${shift.startTime} - ${shift.endTime})? I have a major ${exam.title} exam that day. Happy to trade shifts later this week! Thanks!"
    } else {
        "Hey! Is anyone able to cover/swap my shift at ${shift.workplaceName} on $formattedDate (${shift.startTime} - ${shift.endTime})? I have heavy project milestones due that evening. Happy to trade shifts!"
    }

    var messageText by remember { mutableStateOf(defaultMessage) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("shift_swap_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(AlertRedContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PublishedWithChanges, contentDescription = null, tint = AlertRed)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Resolve Schedule Clash", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Request Shift Cover / Trade", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Conflict summary
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AlertRedContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = conflict.message,
                            fontSize = 13.sp,
                            color = Color(0xFF991B1B),
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Coworker Name (optional)
                OutlinedTextField(
                    value = coworkerName,
                    onValueChange = { coworkerName = it },
                    label = { Text("Swap Offered To (Coworker Name)") },
                    placeholder = { Text("e.g. Jordan Miller / Team Chat") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Auto-drafted message
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    label = { Text("Prepared Message for Coworker / Group Chat") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Shift Swap Request", messageText)
                        clipboard.setPrimaryClip(clip)
                        copiedToClipboard = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (copiedToClipboard) "Copied Message to Clipboard!" else "Copy Message to Clipboard")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val notesWithSwap = if (coworkerName.isNotBlank()) {
                                "Swap requested with: ${coworkerName.trim()}. ${shift.notes}"
                            } else {
                                shift.notes
                            }
                            val updatedShift = shift.copy(
                                status = ShiftStatus.SWAP_OFFERED.name,
                                notes = notesWithSwap
                            )
                            onConfirmSwapOffer(updatedShift, coworkerName.trim())
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Mark as Swap Offered")
                    }
                }
            }
        }
    }
}

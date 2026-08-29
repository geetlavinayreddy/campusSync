package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DeadlineEntity
import com.example.data.model.DeadlineStatus
import com.example.ui.theme.*

@Composable
fun FeedPostCard(
    deadline: DeadlineEntity,
    onCompleteToggle: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = deadline.status == DeadlineStatus.COMPLETED.name
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .border(0.5.dp, GlassBorder, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkSecondary.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SecondaryBlue.copy(alpha = 0.2f))
                        .border(1.dp, SecondaryBlue.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (deadline.courseCode.length >= 2) deadline.courseCode.take(2).uppercase() else "AC",
                        fontWeight = FontWeight.Bold,
                        color = SecondaryBlue,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = deadline.courseCode,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Due: ${formatEpochDate(deadline.dueDateEpochMs)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextDim
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.MoreHoriz, "Options", tint = TextDim)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkTertiary.copy(alpha = 0.3f))
                    .clickable { onEdit() }
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Assignment,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = PrimaryOrange
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = deadline.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                if (deadline.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = deadline.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextDim,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCompleteToggle) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Complete",
                            tint = if (isCompleted) Color.Red else TextDim,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(onClick = { /* Comment */ }) {
                        Icon(Icons.Default.ModeComment, "Comment", tint = TextDim, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = { /* Share */ }) {
                        Icon(Icons.Default.Share, "Share", tint = TextDim, modifier = Modifier.size(20.dp))
                    }
                }
                
                Surface(
                    color = if (isCompleted) SuccessGreen.copy(alpha = 0.15f) else WarningYellow.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isCompleted) "Completed" else "Pending",
                        color = if (isCompleted) SuccessGreen else WarningYellow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class EngineeringPlatform(
    val displayName: String,
    val brandColor: Color,
    val icon: ImageVector,
    val sampleTip: String
) {
    GRADESCOPE("Gradescope", Color(0xFF007A87), Icons.Default.Description, "PDF autograding & page-matching"),
    GITHUB_CLASSROOM("GitHub Classroom", Color(0xFF24292E), Icons.Default.Terminal, "Git push to repo with automated CI test runs"),
    CANVAS("Canvas LMS", Color(0xFFE63946), Icons.Default.School, "Online portal file upload & rubric assessment"),
    BLACKBOARD("Blackboard", Color(0xFF333333), Icons.Default.MenuBook, "Course portal & SafeAssign checker"),
    PRAIRIE_LEARN("PrairieLearn", Color(0xFF2B6CB0), Icons.Default.Code, "Online interactive engineering problem sets"),
    ZYBOOKS("zyBooks", Color(0xFFE65100), Icons.Default.Code, "Interactive coding participation & challenge activities"),
    LEETCODE("LeetCode / HackerRank", Color(0xFFF59E0B), Icons.Default.Code, "Algorithms lab & weekly contest submissions"),
    OTHER_PORTAL("University Portal", Color(0xFF6366F1), Icons.Default.Language, "Campus LMS or departmental submission server");

    companion object {
        fun fromString(name: String): EngineeringPlatform {
            val clean = name.trim().lowercase()
            return when {
                clean.contains("gradescope") -> GRADESCOPE
                clean.contains("github") || clean.contains("git") -> GITHUB_CLASSROOM
                clean.contains("canvas") -> CANVAS
                clean.contains("blackboard") -> BLACKBOARD
                clean.contains("prairie") -> PRAIRIE_LEARN
                clean.contains("zybook") -> ZYBOOKS
                clean.contains("leetcode") || clean.contains("hacker") -> LEETCODE
                else -> OTHER_PORTAL
            }
        }
    }
}

@Composable
fun PlatformBadge(platformName: String, modifier: Modifier = Modifier) {
    val platform = EngineeringPlatform.fromString(platformName)
    val color = platform.brandColor

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = platform.icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = platform.displayName,
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

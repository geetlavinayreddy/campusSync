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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.WarningYellow
import com.example.ui.theme.DangerRed
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.CourseGpaItem

@Composable
fun GpaCalculatorScreen(
    courses: List<CourseGpaItem>,
    onAddCourse: (CourseGpaItem) -> Unit,
    onUpdateCourse: (CourseGpaItem) -> Unit,
    onDeleteCourse: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCalculatorTab by remember { mutableStateOf(0) } // 0 = Final Exam Solver, 1 = Cumulative GPA
    var showAddCourseDialog by remember { mutableStateOf(false) }

    // Final Exam Solver State
    var courseNameInput by remember { mutableStateOf("ECE 391: Computer Systems") }
    var currentGradePercent by remember { mutableStateOf(84.0f) }
    var finalExamWeightPercent by remember { mutableStateOf(35.0f) }
    var targetGradePercent by remember { mutableStateOf(90.0f) } // Default A- (90%)

    // Final Exam Needed Calculation Formula:
    // (Target - (Current * (1 - Weight))) / Weight
    val currentFraction = currentGradePercent / 100f
    val weightFraction = finalExamWeightPercent / 100f
    val targetFraction = targetGradePercent / 100f

    val neededScorePercent = if (weightFraction > 0) {
        val nonFinalContribution = currentFraction * (1f - weightFraction)
        ((targetFraction - nonFinalContribution) / weightFraction) * 100f
    } else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Top Switcher Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selectedCalculatorTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .clickable { selectedCalculatorTab = 0 }
                    .testTag("tab_final_exam_solver")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Calculate,
                        contentDescription = null,
                        tint = if (selectedCalculatorTab == 0) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Final Exam Solver",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedCalculatorTab == 0) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selectedCalculatorTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .clickable { selectedCalculatorTab = 1 }
                    .testTag("tab_gpa_simulator")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Grade,
                        contentDescription = null,
                        tint = if (selectedCalculatorTab == 1) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Semester GPA",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedCalculatorTab == 1) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedCalculatorTab == 0) {
            // TAB 1: FINAL EXAM SCORE NEEDED CALCULATOR
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Calculation Result Card
                item {
                    val (statusColor, statusTitle, statusDesc) = when {
                        neededScorePercent <= 70f -> Triple(SuccessGreen, "Safe & Very Achievable", "You're in great standing. Standard preparation will secure your target grade.")
                        neededScorePercent <= 88f -> Triple(SecondaryBlue, "Achievable with Solid Prep", "Realistic target with focused problem set practice and formula review.")
                        neededScorePercent <= 98f -> Triple(WarningYellow, "High Push Required", "Requires near-flawless exam execution and deep syllabus mastery.")
                        else -> Triple(DangerRed, "Extra Credit / Curve Needed", "Mathematical score exceeds 100%. Check for class curves, dropped quiz policies, or extra credit.")
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.08f)),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, statusColor.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "REQUIRED FINAL EXAM SCORE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = String.format("%.1f%%", neededScorePercent),
                                fontSize = 42.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = statusColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (neededScorePercent <= 88f) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = statusTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = statusDesc,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                // Interactive Sliders & Inputs
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Course Details & Grade Breakdown", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = courseNameInput,
                                onValueChange = { courseNameInput = it },
                                label = { Text("Course Name / Code") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Current Grade Slider
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Current Class Standing:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("${currentGradePercent.toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
                            }
                            Slider(
                                value = currentGradePercent,
                                onValueChange = { currentGradePercent = it },
                                valueRange = 40f..100f,
                                steps = 59,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Final Exam Weight Slider
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Final Exam Weight:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("${finalExamWeightPercent.toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                            }
                            Slider(
                                value = finalExamWeightPercent,
                                onValueChange = { finalExamWeightPercent = it },
                                valueRange = 10f..60f,
                                steps = 49,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Target Grade Selector
                            Text("Target Final Course Grade:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(6.dp))

                            val gradePresets = listOf(
                                "A (93%)" to 93f,
                                "A- (90%)" to 90f,
                                "B+ (87%)" to 87f,
                                "B (83%)" to 83f,
                                "C (70%)" to 70f
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                gradePresets.forEach { (label, value) ->
                                    val isSelected = targetGradePercent.toInt() == value.toInt()
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { targetGradePercent = value }
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(vertical = 6.dp),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        } else {
            // TAB 2: CUMULATIVE & SEMESTER GPA SIMULATOR
            val gradeToPoints = mapOf(
                "A+" to 4.0, "A" to 4.0, "A-" to 3.67,
                "B+" to 3.33, "B" to 3.0, "B-" to 2.67,
                "C+" to 2.33, "C" to 2.0, "C-" to 1.67,
                "D" to 1.0, "F" to 0.0
            )

            val totalCredits = courses.sumOf { it.credits }
            val totalQualityPoints = courses.sumOf { course ->
                val pts = gradeToPoints[course.letterGrade] ?: 3.0
                pts * course.credits
            }
            val calculatedGpa = if (totalCredits > 0) totalQualityPoints / totalCredits else 4.0

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // GPA Summary Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("SEMESTER PROJECTED GPA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = String.format("%.2f", calculatedGpa),
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text("Scale: 4.00 Max", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SuccessGreen.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "$totalCredits Credits Enrolled",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { showAddCourseDialog = true },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("btn_add_gpa_course")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Course", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Course List
                items(courses, key = { it.id }) { course ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(course.courseCode, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SecondaryBlue)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text("${course.credits} Credits", fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(course.courseName, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Letter Grade Selector Chips
                                val grades = listOf("A", "A-", "B+", "B", "C+")
                                grades.forEach { gr ->
                                    val isSelected = course.letterGrade == gr
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        modifier = Modifier
                                            .clickable {
                                                onUpdateCourse(course.copy(letterGrade = gr))
                                            }
                                            .padding(horizontal = 2.dp)
                                    ) {
                                        Text(
                                            text = gr,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onDeleteCourse(course.id) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Course", tint = DangerRed, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }

    // Add Course Dialog
    if (showAddCourseDialog) {
        var code by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var credits by remember { mutableStateOf("3") }
        var grade by remember { mutableStateOf("A") }

        Dialog(onDismissRequest = { showAddCourseDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Add Course to GPA Simulator", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("Course Code (e.g. CS 374)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Course Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = credits,
                        onValueChange = { credits = it },
                        label = { Text("Credit Hours (1-5)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddCourseDialog = false }) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (code.isNotBlank()) {
                                    val parsedCredits = credits.toIntOrNull() ?: 3
                                    onAddCourse(
                                        CourseGpaItem(
                                            courseCode = code.trim(),
                                            courseName = name.ifBlank { "Engineering Elective" }.trim(),
                                            credits = parsedCredits,
                                            letterGrade = grade
                                        )
                                    )
                                    showAddCourseDialog = false
                                }
                            }
                        ) {
                            Text("Add Course")
                        }
                    }
                }
            }
        }
    }
}

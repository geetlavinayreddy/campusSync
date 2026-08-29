package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppNavTab
import com.example.data.remote.SyncState
import com.example.data.repository.ScheduleConflict

data class CategoryOption(val id: String, val label: String)

val TASK_CATEGORY_OPTIONS = listOf(
    CategoryOption("ALL", "All"),
    CategoryOption("ASSIGNMENT", "Assignments"),
    CategoryOption("QUIZ", "Quizzes"),
    CategoryOption("PROJECT", "Projects"),
    CategoryOption("EXAM", "Exams"),
    CategoryOption("SHIFT", "Job Shifts")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchableTopAppBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    isSearchActive: Boolean,
    onSearchActiveChange: (Boolean) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAddEntry: () -> Unit,
    onOpenGpaCalc: () -> Unit,
    onOpenSync: () -> Unit,
    onSwitchEcosystem: () -> Unit = {},
    syncState: SyncState,
    conflicts: List<ScheduleConflict>,
    selectedTab: AppNavTab,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DarkBackground.copy(alpha = 0.9f),
        modifier = modifier.fillMaxWidth(),
        tonalElevation = 0.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            "Ideate",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryOrange
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onOpenProfile) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(DarkTertiary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, null, tint = TextPrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = onSwitchEcosystem) {
                            Icon(Icons.Default.Public, "Social", tint = PrimaryOrange)
                        }
                        IconButton(onClick = { onSearchActiveChange(!isSearchActive) }) {
                            Icon(Icons.Default.Search, "Search", tint = TextPrimary)
                        }
                        IconButton(onClick = onOpenSync) {
                            BadgedBox(badge = {
                                if (syncState is SyncState.Syncing) Badge(containerColor = PrimaryOrange)
                                else if (conflicts.isNotEmpty()) Badge(containerColor = DangerRed)
                            }) {
                                Icon(if (syncState is SyncState.Syncing) Icons.Default.Sync else Icons.Default.CloudDone, "Sync", tint = TextPrimary)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            }
            
            AnimatedVisibility(
                visible = isSearchActive || selectedCategory != "ALL" || searchQuery.isNotEmpty(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search tasks...", color = TextDim) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = TextDim) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Close, null, tint = TextDim)
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryOrange,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = DarkSecondary.copy(alpha = 0.5f),
                            unfocusedContainerColor = DarkSecondary.copy(alpha = 0.5f)
                        ),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TASK_CATEGORY_OPTIONS.forEach { category ->
                            val selected = selectedCategory == category.id
                            FilterChip(
                                selected = selected,
                                onClick = { onCategoryChange(category.id) },
                                label = { Text(category.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryOrange,
                                    selectedLabelColor = Color.White,
                                    labelColor = TextDim,
                                    containerColor = DarkTertiary.copy(alpha = 0.5f)
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = GlassBorder)
        }
    }
}

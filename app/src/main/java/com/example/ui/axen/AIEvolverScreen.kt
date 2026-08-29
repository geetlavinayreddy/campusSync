package com.example.ui.axen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.theme.*

enum class AIPersonality { ARCHITECT, EVOLVER }

data class AIMessage(val id: Int, val text: String, val isUser: Boolean, val personality: AIPersonality? = null)

enum class AICoreMode { CONSOLE, REELS }

@Composable
fun AIEvolverScreen(
    viewModel: AIEvolverViewModel = viewModel(),
    reelsViewModel: AIReelsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var inputText by remember { mutableStateOf("") }
    var currentMode by remember { mutableStateOf(AICoreMode.CONSOLE) }
    
    val personality = uiState.personality
    val messages = uiState.messages

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Mode Switcher Header: AI CONSOLE vs AI REELS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(DarkSecondary)
                        .padding(3.dp)
                ) {
                    ModeTabItem(
                        title = "AI Console",
                        icon = Icons.Default.Terminal,
                        isSelected = currentMode == AICoreMode.CONSOLE,
                        selectedColor = if (personality == AIPersonality.ARCHITECT) SecondaryBlue else PrimaryOrange,
                        onClick = { currentMode = AICoreMode.CONSOLE }
                    )
                    ModeTabItem(
                        title = "AI Reels",
                        icon = Icons.Default.Movie,
                        isSelected = currentMode == AICoreMode.REELS,
                        selectedColor = PrimaryOrange,
                        onClick = { currentMode = AICoreMode.REELS }
                    )
                }

                if (currentMode == AICoreMode.CONSOLE) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSecondary)
                            .padding(4.dp)
                    ) {
                        PersonalityTab(
                            selected = personality == AIPersonality.ARCHITECT,
                            icon = Icons.Default.Architecture,
                            onClick = { viewModel.setPersonality(AIPersonality.ARCHITECT) },
                            color = SecondaryBlue
                        )
                        PersonalityTab(
                            selected = personality == AIPersonality.EVOLVER,
                            icon = Icons.Default.AutoFixHigh,
                            onClick = { viewModel.setPersonality(AIPersonality.EVOLVER) },
                            color = PrimaryOrange
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = currentMode,
                transitionSpec = {
                    fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(250))
                },
                label = "AICoreModeSwitch",
                modifier = Modifier.weight(1f)
            ) { mode ->
                when (mode) {
                    AICoreMode.CONSOLE -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                        ) {
                            // Sub-header info
                            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                Text(
                                    text = if (personality == AIPersonality.ARCHITECT) "THE ARCHITECT" else "THE EVOLVER",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (personality == AIPersonality.ARCHITECT) SecondaryBlue else PrimaryOrange
                                )
                                Text(
                                    text = if (personality == AIPersonality.ARCHITECT) "Analytical • Grounded Logic • Synthesis" else "Generative • Creative Growth • Multi-Modal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextDim
                                )
                            }

                            // Chat area
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(messages) { msg ->
                                    ChatBubble(msg)
                                }
                            }

                            // Multimedia Actions
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ActionChip(icon = Icons.Default.Mic, label = "Voice", color = SecondaryBlue) {
                                    viewModel.sendMessage("Analyze audio input and extract key action items.")
                                }
                                ActionChip(icon = Icons.Default.MusicNote, label = "Synth Wave", color = AccentGold) {
                                    viewModel.sendMessage("Generate dynamic synth wave audio score for startup demo.")
                                }
                                ActionChip(icon = Icons.Default.Movie, label = "AI Reels", color = PrimaryOrange) {
                                    currentMode = AICoreMode.REELS
                                }
                            }

                            // Input Area
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(DarkSecondary.copy(alpha = 0.8f))
                                    .border(0.5.dp, GlassBorder, RoundedCornerShape(24.dp))
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextField(
                                    value = inputText,
                                    onValueChange = { inputText = it },
                                    placeholder = { Text("Command Ideate Core...", color = TextDim, fontSize = 14.sp) },
                                    modifier = Modifier.weight(1f),
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    singleLine = true
                                )
                                IconButton(
                                    onClick = {
                                        if (inputText.isNotBlank()) {
                                            viewModel.sendMessage(inputText)
                                            inputText = ""
                                        }
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (personality == AIPersonality.ARCHITECT) SecondaryBlue else PrimaryOrange),
                                    enabled = !uiState.isProcessing
                                ) {
                                    if (uiState.isProcessing) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Default.Send, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                    AICoreMode.REELS -> {
                        AIReelsScreen(
                            viewModel = reelsViewModel,
                            onRemixInChat = { prompt ->
                                currentMode = AICoreMode.CONSOLE
                                viewModel.sendMessage("Remix & Evolve Reel concept: $prompt")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModeTabItem(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) selectedColor.copy(alpha = 0.2f) else Color.Transparent,
        border = if (isSelected) BorderStroke(1.dp, selectedColor.copy(alpha = 0.5f)) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) selectedColor else TextDim,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                color = if (isSelected) Color.White else TextDim,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun PersonalityTab(selected: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, color: Color) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) color.copy(alpha = 0.2f) else Color.Transparent)
    ) {
        Icon(icon, null, tint = if (selected) color else TextDim, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun ActionChip(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun ChatBubble(msg: AIMessage) {
    val alignment = if (msg.isUser) Alignment.End else Alignment.Start
    val color = if (msg.isUser) DarkTertiary else {
        if (msg.personality == AIPersonality.ARCHITECT) SecondaryBlue.copy(alpha = 0.15f)
        else PrimaryOrange.copy(alpha = 0.15f)
    }
    val borderColor = if (msg.isUser) GlassBorder else {
        if (msg.personality == AIPersonality.ARCHITECT) SecondaryBlue.copy(alpha = 0.3f)
        else PrimaryOrange.copy(alpha = 0.3f)
    }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Row(verticalAlignment = Alignment.Bottom) {
            if (!msg.isUser) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (msg.personality == AIPersonality.ARCHITECT) SecondaryBlue else PrimaryOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (msg.personality == AIPersonality.ARCHITECT) Icons.Default.Architecture else Icons.Default.AutoFixHigh,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }
            
            Surface(
                color = color,
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (msg.isUser) 20.dp else 4.dp,
                    bottomEnd = if (msg.isUser) 4.dp else 20.dp
                ),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, borderColor)
            ) {
                Text(
                    text = msg.text,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

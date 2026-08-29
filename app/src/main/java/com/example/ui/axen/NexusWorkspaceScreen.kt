package com.example.ui.axen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class NexusIntegration(
    val name: String,
    val description: String,
    val icon: ImageVector,
    val url: String,
    val color: Color
)

val NexusIntegrations = listOf(
    NexusIntegration("GitHub", "Code Repository & Version Control", Icons.Default.Code, "https://github.com", Color(0xFF24292E)),
    NexusIntegration("Snapchat", "Stories & Visual Socials", Icons.Default.CameraAlt, "https://snapchat.com", Color(0xFFFFFC00)),
    NexusIntegration("Instagram", "Immersive Feed & Media", Icons.Default.PhotoCamera, "https://instagram.com", Color(0xFFE4405F)),
    NexusIntegration("AI Studio", "Advanced Build & Deploy", Icons.Default.Build, "https://ai.studio", Color(0xFF4285F4)),
    NexusIntegration("Git", "Distributed Version Control", Icons.Default.Terminal, "https://git-scm.com", Color(0xFFF05032)),
    NexusIntegration("Google", "Search & Ecosystem", Icons.Default.Search, "https://google.com", Color(0xFFDB4437))
)

@Composable
fun NexusWorkspaceScreen() {
    val uriHandler = LocalUriHandler.current

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "NEXUS WORKSPACE",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = PrimaryOrange
        )
        Text(
            text = "Unified Workspace & Platforms",
            style = MaterialTheme.typography.bodyMedium,
            color = TextDim
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(NexusIntegrations) { integration ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clickable { uriHandler.openUri(integration.url) }
                        .border(0.5.dp, GlassBorder, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkSecondary.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(integration.color.copy(alpha = 0.15f))
                                .border(1.dp, integration.color.copy(alpha = 0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(integration.icon, null, tint = integration.color, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = integration.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = integration.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextDim,
                            maxLines = 1,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
            
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clickable { /* Add new */ }
                        .border(1.dp, PrimaryOrange.copy(alpha = 0.3f), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = PrimaryOrange.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Add, null, tint = PrimaryOrange, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Add Integration", color = PrimaryOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

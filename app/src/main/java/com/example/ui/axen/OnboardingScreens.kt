package com.example.ui.axen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import com.example.ui.components.IdeateButton

@Composable
fun AxenIntroScreen(onFinish: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    
    val titles = listOf(
        "Welcome to Ideate",
        "Evolve Together",
        "The Nexus Core"
    )
    val descs = listOf(
        "A hyper-connected startup ecosystem for the next generation of founders.",
        "Immersive stories, immersive networking, and immersive growth.",
        "Your workspace, your AI, your social life. All in one unified Nexus."
    )

    Box(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        Image(
            painter = painterResource(id = R.drawable.img_onboarding_hero_1787426050060),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.6f
        )
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, DarkBackground.copy(alpha = 0.9f), DarkBackground)))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    fadeIn(animationSpec = tween(500)) + slideInHorizontally() togetherWith
                    fadeOut(animationSpec = tween(500)) + slideOutHorizontally()
                },
                label = "IntroTransition"
            ) { s ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = titles[s],
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryOrange,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = descs[s],
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextDim,
                        textAlign = TextAlign.Center,
                        lineHeight = 26.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                titles.indices.forEach { i ->
                    Box(
                        modifier = Modifier
                            .size(if (i == step) 24.dp else 8.dp, 8.dp)
                            .clip(CircleShape)
                            .background(if (i == step) PrimaryOrange else DarkTertiary)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            IdeateButton(
                text = if (step < titles.size - 1) "Next" else "Get Started",
                onClick = {
                    if (step < titles.size - 1) step++ else onFinish()
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onFinish) {
                Text("Skip", color = TextDim)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AxenLoginScreen(
    onLoginSuccess: (String, String) -> Unit,
    onQuickEnter: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onSwitchEcosystem: () -> Unit = {},
    isLoading: Boolean = false,
    error: String? = null
) {
    var email by remember { mutableStateOf("geetlavinayreddy123@gmail.com") }
    var password by remember { mutableStateOf("ideatefounder2026") }

    Box(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(PrimaryOrange.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_app_icon_1787426036055),
                    contentDescription = "Logo",
                    modifier = Modifier.size(72.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            Text("Ideate Founder Nexus", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = TextPrimary, textAlign = TextAlign.Center)
            Text("Social-First Startup Ecosystem", color = AccentGold, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            
            Spacer(modifier = Modifier.height(28.dp))
            
            if (error != null) {
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Quick 1-Tap Access for Instant Onboarding
            Button(
                onClick = onQuickEnter,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FlashOn, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enter as Founder (Vinay Reddy)", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = GlassBorder)
                Text("  OR SIGN IN  ", color = TextDim, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                HorizontalDivider(modifier = Modifier.weight(1f), color = GlassBorder)
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Founder Email") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryOrange,
                    unfocusedBorderColor = GlassBorder,
                    focusedLabelColor = PrimaryOrange,
                    unfocusedLabelColor = TextDim
                )
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryOrange,
                    unfocusedBorderColor = GlassBorder,
                    focusedLabelColor = PrimaryOrange,
                    unfocusedLabelColor = TextDim
                )
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            if (isLoading) {
                CircularProgressIndicator(color = PrimaryOrange)
            } else {
                IdeateButton(
                    text = "Sign In to Ideate",
                    onClick = { onLoginSuccess(email, password) }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Google Sign In Button
                Button(
                    onClick = onGoogleSignIn,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Continue with Google", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedButton(
                onClick = onSwitchEcosystem,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentGold)
            ) {
                Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Switch to CampusSync Academic Hub", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

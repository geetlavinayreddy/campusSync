package com.example.ui.axen

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

data class ReelComment(
    val id: String,
    val authorName: String,
    val authorHandle: String,
    val content: String,
    val timestamp: String,
    val likesCount: Int = 0,
    val isLiked: Boolean = false
)

data class AIReel(
    val id: String,
    val title: String,
    val creatorName: String,
    val creatorHandle: String,
    val creatorAvatarLetter: String,
    val isVerified: Boolean = true,
    val topicBadge: String,
    val caption: String,
    val hashtags: List<String>,
    val audioTitle: String,
    val imageResId: Int? = null,
    val gradientColors: List<Color>,
    val likesCount: Int,
    val commentsCount: Int,
    val sharesCount: Int,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val isFollowing: Boolean = false,
    val durationSeconds: Int = 30,
    val comments: List<ReelComment> = emptyList(),
    val promptUsed: String = ""
)

data class AIReelsUiState(
    val reels: List<AIReel> = emptyList(),
    val currentReelIndex: Int = 0,
    val isMuted: Boolean = false,
    val isGeneratingReel: Boolean = false,
    val generatedReelNotification: String? = null
)

class AIReelsViewModel(
    private val storageRepository: com.example.data.repository.StorageRepository = com.example.data.repository.StorageRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(AIReelsUiState(reels = defaultReelsList))
    val uiState: StateFlow<AIReelsUiState> = _uiState.asStateFlow()

    fun uploadVideoAndCreateReel(uri: Uri, prompt: String) {
        _uiState.value = _uiState.value.copy(isGeneratingReel = true)
        viewModelScope.launch {
            val videoUrl = storageRepository.uploadVideo(uri)
            val newReelId = "reel_${System.currentTimeMillis()}"
            val newReel = AIReel(
                id = newReelId,
                title = prompt.take(35) + if (prompt.length > 35) "..." else "",
                creatorName = "Ideate Evolver Studio",
                creatorHandle = "@ideate_core",
                creatorAvatarLetter = "⚡",
                isVerified = true,
                topicBadge = "🎥 USER UPLOADED",
                caption = "$prompt\n\nUploaded with Ideate Core • Video: $videoUrl",
                hashtags = listOf("#Ideate", "#CommunityReel", "#UserContent"),
                audioTitle = "♫ Original Audio",
                imageResId = null,
                gradientColors = listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364)),
                likesCount = 0,
                commentsCount = 0,
                sharesCount = 0,
                isLiked = false,
                isSaved = false,
                isFollowing = false,
                durationSeconds = 30,
                comments = emptyList(),
                promptUsed = prompt
            )
            _uiState.value = _uiState.value.copy(
                reels = listOf(newReel) + _uiState.value.reels,
                isGeneratingReel = false,
                generatedReelNotification = "✨ New reel uploaded!"
            )
        }
    }

    fun toggleLike(reelId: String) {
        _uiState.value = _uiState.value.copy(
            reels = _uiState.value.reels.map { reel ->
                if (reel.id == reelId) {
                    val newLiked = !reel.isLiked
                    val newCount = if (newLiked) reel.likesCount + 1 else reel.likesCount - 1
                    reel.copy(isLiked = newLiked, likesCount = maxOf(0, newCount))
                } else reel
            }
        )
    }

    fun doubleTapLike(reelId: String) {
        _uiState.value = _uiState.value.copy(
            reels = _uiState.value.reels.map { reel ->
                if (reel.id == reelId && !reel.isLiked) {
                    reel.copy(isLiked = true, likesCount = reel.likesCount + 1)
                } else reel
            }
        )
    }

    fun toggleSave(reelId: String) {
        _uiState.value = _uiState.value.copy(
            reels = _uiState.value.reels.map { reel ->
                if (reel.id == reelId) {
                    reel.copy(isSaved = !reel.isSaved)
                } else reel
            }
        )
    }

    fun toggleFollow(reelId: String) {
        _uiState.value = _uiState.value.copy(
            reels = _uiState.value.reels.map { reel ->
                if (reel.id == reelId) {
                    reel.copy(isFollowing = !reel.isFollowing)
                } else reel
            }
        )
    }

    fun toggleMute() {
        _uiState.value = _uiState.value.copy(isMuted = !_uiState.value.isMuted)
    }

    fun addComment(reelId: String, commentText: String) {
        if (commentText.isBlank()) return
        val newComment = ReelComment(
            id = "c_${System.currentTimeMillis()}",
            authorName = "You (Founder)",
            authorHandle = "@founder",
            content = commentText.trim(),
            timestamp = "Just now",
            likesCount = 1,
            isLiked = true
        )
        _uiState.value = _uiState.value.copy(
            reels = _uiState.value.reels.map { reel ->
                if (reel.id == reelId) {
                    reel.copy(
                        comments = listOf(newComment) + reel.comments,
                        commentsCount = reel.commentsCount + 1
                    )
                } else reel
            }
        )
    }

    fun synthesizeNewReel(prompt: String, style: String, voice: String, duration: Int) {
        _uiState.value = _uiState.value.copy(isGeneratingReel = true)
        viewModelScope.launch {
            delay(1800)
            val newReelId = "reel_${System.currentTimeMillis()}"
            val newReel = AIReel(
                id = newReelId,
                title = prompt.take(35) + if (prompt.length > 35) "..." else "",
                creatorName = "Ideate Evolver Studio",
                creatorHandle = "@ideate_core",
                creatorAvatarLetter = "⚡",
                isVerified = true,
                topicBadge = "⚡ AI SYNTHESIZED ($style)",
                caption = "$prompt\n\nGenerated with Ideate Core • Voice: $voice • Rendering engine: Neural $style",
                hashtags = listOf("#Ideate", "#GenerativeAI", "#Reels", "#AICore", "#Startup"),
                audioTitle = "♫ Ideate AI Synth Beats • Evolver Wave",
                imageResId = R.drawable.img_reel_neural_nexus_1787460064153,
                gradientColors = listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364)),
                likesCount = 1,
                commentsCount = 1,
                sharesCount = 0,
                isLiked = true,
                isSaved = true,
                isFollowing = true,
                durationSeconds = duration,
                comments = listOf(
                    ReelComment(
                        id = "c_auto_1",
                        authorName = "The Architect",
                        authorHandle = "@architect_ai",
                        content = "Neural synthesis finalized with 99.4% prompt adherence. Excellent prompt architecture.",
                        timestamp = "Just now",
                        likesCount = 4
                    )
                ),
                promptUsed = prompt
            )
            _uiState.value = _uiState.value.copy(
                reels = listOf(newReel) + _uiState.value.reels,
                isGeneratingReel = false,
                generatedReelNotification = "✨ New AI Reel synthesized and added to feed!"
            )
        }
    }

    fun clearNotification() {
        _uiState.value = _uiState.value.copy(generatedReelNotification = null)
    }
}

val defaultReelsList = listOf(
    AIReel(
        id = "reel_1",
        title = "Ideate 2.0: Self-Evolving Neural Engine",
        creatorName = "Ideate Neural Core",
        creatorHandle = "@ideate_core",
        creatorAvatarLetter = "⚡",
        isVerified = true,
        topicBadge = "🚀 NEURAL BREAKTHROUGH",
        caption = "Witness real-time architectural evolution. Our multi-agent neural core dynamically compiles full-stack logic and deploys in milliseconds.",
        hashtags = listOf("#AICore", "#NeuralArchitecture", "#Ideate", "#FutureTech", "#DevSpeed"),
        audioTitle = "♫ Ideate Core Synth Wave - Official Sound",
        imageResId = R.drawable.img_reel_neural_nexus_1787460064153,
        gradientColors = listOf(Color(0xFF0A0E17), Color(0xFF162447), Color(0xFF1F4068)),
        likesCount = 38420,
        commentsCount = 742,
        sharesCount = 3910,
        isLiked = true,
        isSaved = true,
        isFollowing = true,
        durationSeconds = 30,
        promptUsed = "Build self-evolving multi-agent neural system for real-time app architecture",
        comments = listOf(
            ReelComment("c1", "Sarah Chen", "@sarah_vc", "The latency on this dynamic compilation is unprecedented! 🚀", "2m ago", 89, true),
            ReelComment("c2", "DevMatrix", "@matrix_code", "Can we integrate this directly with the Campus solver pipeline?", "14m ago", 34),
            ReelComment("c3", "Arjun Reddy", "@arjun_ai", "Testing this in our hackathon build right now!", "1h ago", 12)
        )
    ),
    AIReel(
        id = "reel_2",
        title = "From Dorm Room to $1M ARR in 48 Hours",
        creatorName = "Sarah Chen",
        creatorHandle = "@sarah_founder",
        creatorAvatarLetter = "S",
        isVerified = true,
        topicBadge = "🔥 FOUNDER PLAYBOOK",
        caption = "3 non-negotiable rules for campus founders: 1) Ship the ugly MVP today. 2) Talk to 10 paying users daily. 3) Automate back-office with AI agents.",
        hashtags = listOf("#Startup", "#FounderJourney", "#YC", "#Hustle", "#SaaS"),
        audioTitle = "♫ Silicon Hustle Beat • Founder Original",
        imageResId = R.drawable.img_reel_startup_pitch_1787460084935,
        gradientColors = listOf(Color(0xFF140D07), Color(0xFF2A1608), Color(0xFF421C0A)),
        likesCount = 52190,
        commentsCount = 1180,
        sharesCount = 6840,
        isLiked = false,
        isSaved = true,
        isFollowing = true,
        durationSeconds = 45,
        promptUsed = "Create a high-velocity 3-point founder playbook for scaling campus startups",
        comments = listOf(
            ReelComment("c4", "Alex Rivera", "@alex_r", "Rule #1 saved our team 3 months of over-engineering.", "5m ago", 142),
            ReelComment("c5", "Elena Rostova", "@elena_tech", "Are you mentoring at the next campus incubation sprint?", "42m ago", 67)
        )
    ),
    AIReel(
        id = "reel_3",
        title = "Prompt Engineering Secret: Recursive Thinking",
        creatorName = "Neural Architect",
        creatorHandle = "@architect_ai",
        creatorAvatarLetter = "🏛",
        isVerified = true,
        topicBadge = "🧠 PROMPT MASTERY",
        caption = "Stop writing single-line prompts. Use the 'Chain of Synthesis' scaffold to get 10x more accurate code and architectural plans.",
        hashtags = listOf("#GeminiAPI", "#PromptEngineering", "#AIArchitecture", "#CodingTips"),
        audioTitle = "♫ Deep Focus Quantum Ambient",
        imageResId = null,
        gradientColors = listOf(Color(0xFF001F3F), Color(0xFF003366), Color(0xFF0A192F)),
        likesCount = 29400,
        commentsCount = 490,
        sharesCount = 2100,
        isLiked = false,
        isSaved = false,
        isFollowing = false,
        durationSeconds = 25,
        promptUsed = "Explain the recursive chain of synthesis prompt template for complex AI reasoning",
        comments = listOf(
            ReelComment("c6", "Karan Patel", "@karan_p", "This prompt template solved our hallucination issues completely.", "20m ago", 54)
        )
    ),
    AIReel(
        id = "reel_4",
        title = "Quantum Core Visualization in Compose",
        creatorName = "Elena Quantum",
        creatorHandle = "@quantum_dev",
        creatorAvatarLetter = "Q",
        isVerified = true,
        topicBadge = "⚡ 3D & CANVAS",
        caption = "Rendering real-time particle wave functions at 120 FPS using custom Jetpack Compose Canvas shaders & hardware acceleration.",
        hashtags = listOf("#JetpackCompose", "#AndroidDev", "#CreativeCoding", "#QuantumVisuals"),
        audioTitle = "♫ Synthwave Pulse 120BPM",
        imageResId = null,
        gradientColors = listOf(Color(0xFF1E0826), Color(0xFF3B0D4C), Color(0xFF110217)),
        likesCount = 18320,
        commentsCount = 310,
        sharesCount = 1450,
        isLiked = false,
        isSaved = false,
        isFollowing = false,
        durationSeconds = 20,
        promptUsed = "Showcase a real-time quantum particle simulation running in mobile canvas",
        comments = listOf(
            ReelComment("c7", "Marcus Vance", "@marcus_v", "The math behind this canvas renderer is pure art.", "1h ago", 29)
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIReelsScreen(
    viewModel: AIReelsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onRemixInChat: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val reels = uiState.reels
    val pagerState = rememberPagerState(pageCount = { reels.size })
    val context = LocalContext.current

    var showCommentsSheetForReel by remember { mutableStateOf<AIReel?>(null) }
    var showCreateReelDialog by remember { mutableStateOf(false) }
    var pendingPrompt by remember { mutableStateOf("") }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.uploadVideoAndCreateReel(it, pendingPrompt)
            showCreateReelDialog = false
        }
    }

    LaunchedEffect(uiState.generatedReelNotification) {
        uiState.generatedReelNotification?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearNotification()
            pagerState.animateScrollToPage(0)
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        if (reels.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Movie, contentDescription = null, tint = TextDim, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No AI Reels Available", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                key = { reels.getOrNull(it)?.id ?: it }
            ) { page ->
                val reel = reels[page]
                val isCurrentPage = pagerState.currentPage == page
                
                ReelPageItem(
                    reel = reel,
                    isActive = isCurrentPage,
                    isMuted = uiState.isMuted,
                    onToggleLike = { viewModel.toggleLike(reel.id) },
                    onDoubleTapLike = { viewModel.doubleTapLike(reel.id) },
                    onToggleSave = { 
                        viewModel.toggleSave(reel.id)
                        Toast.makeText(context, if (!reel.isSaved) "Saved to your Bookmarks" else "Removed from Bookmarks", Toast.LENGTH_SHORT).show()
                    },
                    onToggleFollow = { viewModel.toggleFollow(reel.id) },
                    onToggleMute = { viewModel.toggleMute() },
                    onOpenComments = { showCommentsSheetForReel = reel },
                    onRemixPrompt = {
                        onRemixInChat(reel.promptUsed.ifBlank { reel.title })
                    },
                    onShare = {
                        Toast.makeText(context, "Reel Link Copied to Clipboard! 🔗", Toast.LENGTH_SHORT).show()
                    },
                    onOpenCreate = { showCreateReelDialog = true }
                )
            }
        }

        // Top Floating Bar with Quick Reel Creation Button & Reels Badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(0.5.dp, PrimaryOrange.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(PrimaryOrange)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "AI REELS",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Create / Synthesize Reel FAB
            FilledTonalButton(
                onClick = { showCreateReelDialog = true },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = PrimaryOrange,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Generate Reel", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Comments Bottom Sheet
        showCommentsSheetForReel?.let { activeReel ->
            val updatedActiveReel = reels.find { it.id == activeReel.id } ?: activeReel
            ReelCommentsModalSheet(
                reel = updatedActiveReel,
                onDismiss = { showCommentsSheetForReel = null },
                onAddComment = { text -> viewModel.addComment(updatedActiveReel.id, text) }
            )
        }

        // Synthesize Reel Dialog
        if (showCreateReelDialog) {
            AIReelGeneratorModal(
                isGenerating = uiState.isGeneratingReel,
                onDismiss = { showCreateReelDialog = false },
                onGenerate = { prompt, style, voice, duration ->
                    viewModel.synthesizeNewReel(prompt, style, voice, duration)
                    showCreateReelDialog = false
                },
                onUploadVideo = { prompt ->
                    pendingPrompt = prompt
                    videoPickerLauncher.launch("video/*")
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelPageItem(
    reel: AIReel,
    isActive: Boolean,
    isMuted: Boolean,
    onToggleLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onToggleSave: () -> Unit,
    onToggleFollow: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenComments: () -> Unit,
    onRemixPrompt: () -> Unit,
    onShare: () -> Unit,
    onOpenCreate: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(true) }
    var showHeartExplosion by remember { mutableStateOf(false) }
    var isCaptionExpanded by remember { mutableStateOf(false) }

    // Video playback progress animation (simulated reel timeline)
    val playbackProgress = remember { Animatable(0f) }
    
    LaunchedEffect(isActive, isPlaying) {
        if (isActive && isPlaying) {
            while (true) {
                playbackProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = reel.durationSeconds * 1000,
                        easing = LinearEasing
                    )
                )
                playbackProgress.snapTo(0f)
            }
        } else {
            playbackProgress.stop()
        }
    }

    // Audio Equalizer & Disc Rotation
    val infiniteTransition = rememberInfiniteTransition(label = "reelTransitions")
    val discRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "discRotation"
    )

    // Double tap detector & Single tap play/pause
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { isPlaying = !isPlaying },
                onDoubleClick = {
                    onDoubleTapLike()
                    showHeartExplosion = true
                }
            )
    ) {
        // Visual Background Layer
        if (reel.imageResId != null) {
            Image(
                painter = painterResource(id = reel.imageResId),
                contentDescription = reel.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            // High-Tech Procedural Canvas Visualizer
            ProceduralReelCanvas(gradientColors = reel.gradientColors, isActive = isActive && isPlaying)
        }

        // Dark Vignette Gradients for High Readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.5f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.2f),
                            Color.Black.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        // Center Play/Pause Indicator when paused
        AnimatedVisibility(
            visible = !isPlaying,
            enter = fadeIn() + scaleIn(initialScale = 0.8f),
            exit = fadeOut() + scaleOut(targetScale = 0.8f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .border(1.5.dp, PrimaryOrange.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(42.dp)
                )
            }
        }

        // Double-Tap Heart Explosion Animation
        if (showHeartExplosion) {
            LaunchedEffect(Unit) {
                delay(700)
                showHeartExplosion = false
            }
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = DangerRed,
                    modifier = Modifier
                        .size(100.dp)
                        .scale(1.2f)
                )
            }
        }

        // Live Audio Equalizer Wave in top right
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 56.dp, end = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { onToggleMute() }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                contentDescription = "Audio State",
                tint = if (isMuted) TextDim else AccentGold,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            if (!isMuted && isPlaying) {
                AnimatedAudioBars()
            } else {
                Text(if (isMuted) "MUTED" else "PAUSED", color = TextDim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Bottom Left Content: Creator Metadata, Badges, Title, Caption & Sound Track
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.82f)
                .padding(start = 16.dp, end = 8.dp, bottom = 18.dp)
        ) {
            // Topic Pill
            Surface(
                color = PrimaryOrange.copy(alpha = 0.25f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.6f))
            ) {
                Text(
                    text = reel.topicBadge,
                    color = PrimaryOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Creator Row (Avatar, Handle, Verified, Follow Button)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(PrimaryOrange, SecondaryBlue)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = reel.creatorAvatarLetter,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = reel.creatorName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        if (reel.isVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Verified",
                                tint = SecondaryBlue,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = reel.creatorHandle,
                        color = TextDim,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Follow / Following Button
                OutlinedButton(
                    onClick = onToggleFollow,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (reel.isFollowing) Color.White.copy(alpha = 0.15f) else PrimaryOrange,
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.dp, if (reel.isFollowing) GlassBorder else PrimaryOrange),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text(
                        text = if (reel.isFollowing) "Following" else "Follow",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title & Caption
            Text(
                text = reel.title,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = reel.caption,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 13.sp,
                maxLines = if (isCaptionExpanded) 6 else 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp,
                modifier = Modifier.clickable { isCaptionExpanded = !isCaptionExpanded }
            )

            // Hashtags
            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                reel.hashtags.take(3).forEach { tag ->
                    Text(
                        text = tag,
                        color = AccentGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Rotating Vinyl Sound Disc + Audio Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E1E1E))
                        .border(1.dp, PrimaryOrange, CircleShape)
                        .rotate(if (isPlaying) discRotation else 0f),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(PrimaryOrange))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = reel.audioTitle,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Right Side Action Strip (Like, Comment, Save, Remix, Share)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Like Action
            ReelActionButton(
                icon = if (reel.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                label = formatCount(reel.likesCount),
                tint = if (reel.isLiked) DangerRed else Color.White,
                onClick = onToggleLike
            )

            // Comments Action
            ReelActionButton(
                icon = Icons.Outlined.ModeComment,
                label = formatCount(reel.commentsCount),
                tint = Color.White,
                onClick = onOpenComments
            )

            // Save / Bookmark Action
            ReelActionButton(
                icon = if (reel.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                label = if (reel.isSaved) "Saved" else "Save",
                tint = if (reel.isSaved) AccentGold else Color.White,
                onClick = onToggleSave
            )

            // Remix in AI Evolver
            ReelActionButton(
                icon = Icons.Default.AutoFixHigh,
                label = "Evolve",
                tint = PrimaryOrange,
                onClick = onRemixPrompt
            )

            // Share Action
            ReelActionButton(
                icon = Icons.Outlined.Share,
                label = formatCount(reel.sharesCount),
                tint = Color.White,
                onClick = onShare
            )
        }

        // Bottom Continuous Playback Progress Bar (Scrubber)
        LinearProgressIndicator(
            progress = { playbackProgress.value },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .align(Alignment.BottomCenter),
            color = PrimaryOrange,
            trackColor = Color.White.copy(alpha = 0.2f),
        )
    }
}

@Composable
fun ReelActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f))
                .border(0.5.dp, GlassBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun AnimatedAudioBars() {
    val infiniteTransition = rememberInfiniteTransition(label = "audioBars")
    val h1 by infiniteTransition.animateFloat(
        initialValue = 4f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(350, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h1"
    )
    val h2 by infiniteTransition.animateFloat(
        initialValue = 14f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h2"
    )
    val h3 by infiniteTransition.animateFloat(
        initialValue = 6f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(tween(290, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h3"
    )

    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.height(16.dp)
    ) {
        Box(modifier = Modifier.width(3.dp).height(h1.dp).clip(RoundedCornerShape(2.dp)).background(AccentGold))
        Box(modifier = Modifier.width(3.dp).height(h2.dp).clip(RoundedCornerShape(2.dp)).background(PrimaryOrange))
        Box(modifier = Modifier.width(3.dp).height(h3.dp).clip(RoundedCornerShape(2.dp)).background(SecondaryBlue))
    }
}

@Composable
fun ProceduralReelCanvas(gradientColors: List<Color>, isActive: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "canvasAnim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Base gradient background
        drawRect(
            brush = Brush.radialGradient(
                colors = gradientColors,
                radius = height * 0.8f
            )
        )

        // Draw futuristic cyber wave lines and glowing quantum nodes
        val centerY = height * 0.45f
        val waveCount = 5
        for (w in 0 until waveCount) {
            val offsetPhase = phase + (w * 0.8f)
            val path = androidx.compose.ui.graphics.Path()
            path.moveTo(0f, centerY + sin(offsetPhase) * 40f)

            var x = 0f
            while (x <= width) {
                val y = centerY + sin((x / width * 4f) + offsetPhase) * (50f + w * 15f) + cos(offsetPhase * 1.5f) * 20f
                path.lineTo(x, y)
                x += 20f
            }

            drawPath(
                path = path,
                color = when (w % 3) {
                    0 -> PrimaryOrange.copy(alpha = 0.4f)
                    1 -> SecondaryBlue.copy(alpha = 0.35f)
                    else -> AccentGold.copy(alpha = 0.25f)
                },
                style = Stroke(width = 2.5f)
            )
        }

        // Draw dynamic glowing orbit circles
        for (i in 1..4) {
            val angle = phase + (i * 1.57f)
            val orbitRadius = width * 0.28f + (i * 20f)
            val cx = width / 2 + cos(angle) * orbitRadius
            val cy = centerY + sin(angle) * (orbitRadius * 0.6f)

            drawCircle(
                color = if (i % 2 == 0) PrimaryOrange.copy(alpha = 0.7f) else SecondaryBlue.copy(alpha = 0.7f),
                radius = 6f + i * 2f,
                center = androidx.compose.ui.geometry.Offset(cx, cy)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelCommentsModalSheet(
    reel: AIReel,
    onDismiss: () -> Unit,
    onAddComment: (String) -> Unit
) {
    var newCommentText by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkBackground,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = TextDim)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${reel.commentsCount} Comments",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextDim)
                }
            }

            Divider(color = GlassBorder)

            // Comments List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(reel.comments) { comment ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(DarkSecondary)
                                .border(1.dp, GlassBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = comment.authorName.take(1),
                                color = PrimaryOrange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = comment.authorName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = comment.timestamp,
                                    color = TextDim,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = comment.content,
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 13.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (comment.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                tint = if (comment.isLiked) DangerRed else TextDim,
                                modifier = Modifier.size(16.dp)
                            )
                            if (comment.likesCount > 0) {
                                Text(
                                    text = "${comment.likesCount}",
                                    color = TextDim,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            Divider(color = GlassBorder)

            // Input Bar for new comment
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newCommentText,
                    onValueChange = { newCommentText = it },
                    placeholder = { Text("Add a founder insight...", color = TextDim, fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryOrange,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = DarkSecondary,
                        unfocusedContainerColor = DarkSecondary
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (newCommentText.isNotBlank()) {
                                onAddComment(newCommentText)
                                newCommentText = ""
                                keyboardController?.hide()
                            }
                        }
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (newCommentText.isNotBlank()) {
                            onAddComment(newCommentText)
                            newCommentText = ""
                            keyboardController?.hide()
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PrimaryOrange)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Post Comment", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun AIReelGeneratorModal(
    isGenerating: Boolean,
    onDismiss: () -> Unit,
    onGenerate: (prompt: String, style: String, voice: String, duration: Int) -> Unit,
    onUploadVideo: (prompt: String) -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf("Cyberpunk Neural") }
    var selectedVoice by remember { mutableStateOf("The Architect (Analytical)") }
    var selectedDuration by remember { mutableIntStateOf(30) }

    val styles = listOf("Cyberpunk Neural", "Architectural Minimal", "Quantum Hologram", "Silicon Dark")
    val voices = listOf("The Architect (Analytical)", "The Evolver (Visionary)", "Deep Neural Studio")
    val durations = listOf(15, 30, 60)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkBackground,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryOrange)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Synthesize / Upload Reel", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Describe your idea, or upload your own video.",
                    color = TextDim,
                    fontSize = 12.sp
                )

                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = { Text("Describe your reel...", color = TextDim, fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth().height(80.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryOrange,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = DarkSecondary,
                        unfocusedContainerColor = DarkSecondary
                    )
                )

                // Upload Actions
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onUploadVideo(prompt) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue)
                    ) {
                        Icon(Icons.Default.VideoLibrary, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Select")
                    }
                    Button(
                        onClick = { onUploadVideo(prompt) }, // For now, treat both as upload, we can distinguish later
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                    ) {
                        Icon(Icons.Default.Videocam, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Record")
                    }
                }

                // Quick Prompt Starters
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Explain Transformers in 30s",
                        "Campus AI Hackathon Pitch",
                        "Mastering Recursive Prompts"
                    ).forEach { starter ->
                        Surface(
                            onClick = { prompt = starter },
                            shape = RoundedCornerShape(16.dp),
                            color = DarkSecondary,
                            border = BorderStroke(0.5.dp, GlassBorder)
                        ) {
                            Text(
                                text = starter,
                                color = AccentGold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Text("Visual Render Style", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    styles.forEach { style ->
                        val isSelected = selectedStyle == style
                        Surface(
                            onClick = { selectedStyle = style },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) PrimaryOrange.copy(alpha = 0.2f) else DarkSecondary,
                            border = BorderStroke(1.dp, if (isSelected) PrimaryOrange else GlassBorder)
                        ) {
                            Text(
                                text = style,
                                color = if (isSelected) PrimaryOrange else TextDim,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Text("Duration", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    durations.forEach { dur ->
                        val isSelected = selectedDuration == dur
                        Surface(
                            onClick = { selectedDuration = dur },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) SecondaryBlue.copy(alpha = 0.2f) else DarkSecondary,
                            border = BorderStroke(1.dp, if (isSelected) SecondaryBlue else GlassBorder)
                        ) {
                            Text(
                                text = "${dur}s Reel",
                                color = if (isSelected) SecondaryBlue else TextDim,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onGenerate(prompt, selectedStyle, selectedVoice, selectedDuration) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
            ) {
                Text("Synthesize Reel")
            }
        }
    )
}

private fun formatCount(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0)
        count >= 1_000 -> String.format("%.1fk", count / 1_000.0)
        else -> count.toString()
    }
}

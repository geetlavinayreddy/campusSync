package com.example.ui.axen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.components.*

import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.*

// --- Mock Data Models ---
data class IdeateUser(val name: String, val role: String, val xp: Int, val followers: Int, val ideas: Int)
data class IdeateStory(val id: Int, val author: String, val viewed: Boolean)
data class IdeatePost(val id: Int, val author: String, val role: String, val title: String, val desc: String, val category: String, val funding: String, val likes: Int, val comments: Int, val timeAgo: String)
data class IdeateNotification(val id: Int, val title: String, val timeAgo: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
data class IdeateCategory(val name: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val url: String)
data class IdeateChat(val id: Int, val name: String, val lastMessage: String, val unread: Int)

val CurrentUser = IdeateUser("Vinay Reddy", "Founder", 9840, 1240, 5)
val MockStories = listOf(
    IdeateStory(1, "You", false),
    IdeateStory(2, "Sarah", false),
    IdeateStory(3, "Ravi", true),
    IdeateStory(4, "Alex", true),
    IdeateStory(5, "Priya", true),
)
val MockPosts = listOf(
    IdeatePost(1, "Vinay Reddy", "Founder", "Ideate - Founder Network", "A social-first startup ecosystem platform that combines Stories, Feed, Engagement with Professional Networking.", "💻 Tech Startups", "₹50L", 284, 42, "2h ago"),
    IdeatePost(2, "Sarah Chen", "Investor", "AI Writing Assistant", "An AI tool that helps founders write better pitch decks and investor updates.", "🤖 AI & ML", "₹10L", 156, 28, "5h ago"),
    IdeatePost(3, "Ravi Kumar", "Engineer", "Sustainable Energy Grid", "Decentralized energy management for smart cities using blockchain.", "⚡ CleanTech", "₹1.2Cr", 412, 89, "8h ago")
)
val MockCategories = listOf(
    IdeateCategory("Tech Startups", Icons.Default.Computer, "https://techcrunch.com"),
    IdeateCategory("E-Commerce", Icons.Default.ShoppingCart, "https://amazon.com"),
    IdeateCategory("AgriTech", Icons.Default.Agriculture, "https://agfunder.com"),
    IdeateCategory("EdTech", Icons.Default.School, "https://coursera.org"),
    IdeateCategory("HealthTech", Icons.Default.Favorite, "https://who.int"),
    IdeateCategory("CleanTech", Icons.Default.Recycling, "https://climatetech.org"),
    IdeateCategory("Gaming", Icons.Default.SportsEsports, "https://twitch.tv"),
    IdeateCategory("AI & ML", Icons.Default.SmartToy, "https://openai.com")
)
val MockNotifications = listOf(
    IdeateNotification(1, "Sarah Chen liked your idea", "10m ago", Icons.Default.Favorite),
    IdeateNotification(2, "Ravi Kumar commented on Ideate", "1h ago", Icons.Default.Comment),
    IdeateNotification(3, "New investment interest!", "2h ago", Icons.Default.MonetizationOn)
)
val MockChats = listOf(
    IdeateChat(1, "Sarah Chen", "Let's discuss the Ideate funding...", 2),
    IdeateChat(2, "Ravi Kumar", "Great progress on the MVP!", 0)
)

enum class IdeateTab { HOME, EXPLORE, NEXUS, AI_CORE, CHAT, NOTIFICATIONS, PROFILE, INTRO, LOGIN }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeateMainApp(
    onSwitchEcosystem: () -> Unit = {},
    authViewModel: AuthViewModel = viewModel(),
    chatViewModel: ChatViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsState()
    val user = authState.user
    val context = LocalContext.current

    var currentTab by remember { mutableStateOf(IdeateTab.HOME) }
    var onboardingComplete by remember { mutableStateOf(false) }
    
    // Track selected room for messaging
    var selectedRoomId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(user) {
        if (user != null) {
            chatViewModel.loadRooms(user.uid)
        }
    }

    if (!onboardingComplete) {
        AxenIntroScreen(onFinish = { onboardingComplete = true })
    } else if (user == null) {
        AxenLoginScreen(
            onLoginSuccess = { email, pass -> authViewModel.signInWithEmail(email, pass) },
            onQuickEnter = { authViewModel.signInAsFounder() },
            onGoogleSignIn = { authViewModel.signInWithGoogle(context) },
            onSwitchEcosystem = onSwitchEcosystem,
            isLoading = authState.isLoading,
            error = authState.error
        )
    } else {
        Scaffold(
            topBar = {
                if (selectedRoomId == null) {
                    IdeateProTopBar(
                        title = "Ideate",
                        onSwitchEcosystem = onSwitchEcosystem,
                        onNotificationsClick = { currentTab = IdeateTab.NOTIFICATIONS },
                        onSearchClick = { /* Search */ }
                    )
                }
            },
            bottomBar = {
                if (selectedRoomId == null) {
                    NavigationBar(
                        containerColor = DarkBackground.copy(alpha = 0.9f),
                        tonalElevation = 0.dp,
                        modifier = Modifier.border(0.5.dp, GlassBorder, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    ) {
                        val tabs = listOf(
                            Triple(IdeateTab.HOME, Icons.Filled.Home, Icons.Outlined.Home),
                            Triple(IdeateTab.EXPLORE, Icons.Filled.Explore, Icons.Outlined.Explore),
                            Triple(IdeateTab.NEXUS, Icons.Filled.Hub, Icons.Outlined.Hub),
                            Triple(IdeateTab.AI_CORE, Icons.Filled.AutoFixHigh, Icons.Outlined.AutoFixHigh),
                            Triple(IdeateTab.CHAT, Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline),
                            Triple(IdeateTab.PROFILE, Icons.Filled.Person, Icons.Outlined.PersonOutline)
                        )
                        
                        tabs.forEach { (tab, filledIcon, outlinedIcon) ->
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(if (currentTab == tab) filledIcon else outlinedIcon, null) },
                                label = { Text(tab.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PrimaryOrange,
                                    selectedTextColor = PrimaryOrange,
                                    unselectedIconColor = TextDim,
                                    unselectedTextColor = TextDim,
                                    indicatorColor = PrimaryOrange.copy(alpha = 0.1f)
                                )
                            )
                        }
                    }
                }
            },
            containerColor = DarkBackground
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                if (selectedRoomId != null) {
                    val room = chatViewModel.rooms.collectAsState().value.find { it.id == selectedRoomId }
                    if (room != null) {
                        MessageListScreen(
                            room = room,
                            currentUserId = user.uid,
                            currentUserName = user.displayName ?: "User",
                            chatViewModel = chatViewModel,
                            onBack = { selectedRoomId = null }
                        )
                    }
                } else {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                        },
                        label = "IdeateTabTransition"
                    ) { tab ->
                        when (tab) {
                            IdeateTab.HOME -> HomeScreen(onOpenReels = { currentTab = IdeateTab.AI_CORE })
                            IdeateTab.EXPLORE -> ExploreScreen()
                            IdeateTab.NEXUS -> NexusWorkspaceScreen()
                            IdeateTab.AI_CORE -> AIEvolverScreen()
                            IdeateTab.CHAT -> ChatScreen(
                                chatViewModel = chatViewModel,
                                onRoomClick = { roomId -> 
                                    selectedRoomId = roomId
                                    chatViewModel.selectRoom(roomId)
                                },
                                currentUserId = user.uid,
                                currentUserName = user.displayName ?: "User"
                            )
                            IdeateTab.NOTIFICATIONS -> NotificationsScreen()
                            IdeateTab.PROFILE -> ProfileScreen(
                                userName = user.displayName ?: user.email ?: "Founder",
                                onSignOut = { authViewModel.signOut() }
                            )
                            else -> HomeScreen(onOpenReels = { currentTab = IdeateTab.AI_CORE })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(onOpenReels: () -> Unit = {}) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item { StoryBar(onOpenReels = onOpenReels) }
        
        // AI Reels Quick Access Spotlight Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clickable { onOpenReels() }
                    .border(1.dp, PrimaryOrange.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkSecondary),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(PrimaryOrange, SecondaryBlue))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Movie, contentDescription = "AI Reels", tint = Color.White, modifier = Modifier.size(24.dp))
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("AI Reels Studio", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = PrimaryOrange.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("NEW", color = PrimaryOrange, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                            }
                        }
                        Text("Watch & synthesize AI founder pitches & neural reels", color = TextDim, fontSize = 11.sp)
                    }

                    Icon(Icons.Default.PlayCircleFilled, contentDescription = "Watch", tint = PrimaryOrange, modifier = Modifier.size(28.dp))
                }
            }
        }

        items(MockPosts) { post ->
            PostCard(post)
        }
    }
}

@Composable
fun StoryBar(onOpenReels: () -> Unit = {}) {
    LazyRow(
        modifier = Modifier.padding(vertical = 16.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Reels Story Starter
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onOpenReels() }
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(PrimaryOrange, SecondaryBlue, AccentGold)),
                            shape = CircleShape
                        )
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(PrimaryOrange.copy(alpha = 0.4f), Color.Black))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI Reels", tint = Color.White, modifier = Modifier.size(26.dp))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("AI Reels", color = PrimaryOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        items(MockStories) { story ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onOpenReels() }
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .border(
                            width = 2.dp,
                            brush = if (!story.viewed) Brush.linearGradient(listOf(PrimaryOrange, AccentGold)) else Brush.linearGradient(listOf(TextDim, TextDim)),
                            shape = CircleShape
                        )
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(DarkSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(story.author.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(story.author, color = TextPrimary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun PostCard(post: IdeatePost) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(0.5.dp, GlassBorder, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkSecondary.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(SecondaryBlue), contentAlignment = Alignment.Center) {
                    Text(post.author.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(post.author, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(post.role, color = AccentGold, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(post.timeAgo, color = TextDim, fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Text(post.title, color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(post.desc, color = TextDim, fontSize = 14.sp, lineHeight = 20.sp)
            
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(color = DarkTertiary.copy(alpha = 0.5f), shape = RoundedCornerShape(12.dp)) {
                    Text(post.category, color = TextPrimary, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
                Surface(color = SuccessGreen.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp)) {
                    Text("Funding: ${post.funding}", color = SuccessGreen, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    InteractionIcon(Icons.Outlined.FavoriteBorder, post.likes.toString())
                    InteractionIcon(Icons.Outlined.ChatBubbleOutline, post.comments.toString())
                    Icon(Icons.Outlined.Share, null, tint = TextDim, modifier = Modifier.size(20.dp))
                }
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text("Invest", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun InteractionIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, count: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = TextDim, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(count, color = TextDim, fontSize = 13.sp)
    }
}

@Composable
fun ExploreScreen() {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Categories", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(20.dp))
        
        MockCategories.chunked(2).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                rowItems.forEach { category ->
                    Card(
                        modifier = Modifier.weight(1f).aspectRatio(1.2f).clickable {
                            uriHandler.openUri(category.url)
                        },
                        colors = CardDefaults.cardColors(containerColor = DarkSecondary),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(PrimaryOrange.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                                Icon(category.icon, null, tint = PrimaryOrange, modifier = Modifier.size(28.dp))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(category.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ChatScreen(
    chatViewModel: ChatViewModel,
    onRoomClick: (String) -> Unit,
    currentUserId: String,
    currentUserName: String
) {
    val rooms by chatViewModel.rooms.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text("Messages", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, modifier = Modifier.padding(16.dp))
            
            if (rooms.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No conversations yet", color = TextDim)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                chatViewModel.startNewChat(
                                    listOf(currentUserId, "architect_bot"),
                                    listOf(currentUserName, "The Architect"),
                                    onRoomClick
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                        ) {
                            Text("Start Evolution with AI Architect")
                        }
                    }
                }
            } else {
                LazyColumn {
                    items(rooms) { room ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onRoomClick(room.id) }.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(SecondaryBlue), contentAlignment = Alignment.Center) {
                                Text(room.participantNames.firstOrNull { it != currentUserName }?.take(1) ?: "?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(room.participantNames.filter { it != currentUserName }.joinToString(", "), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(room.lastMessage, color = TextDim, fontSize = 14.sp, maxLines = 1)
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = GlassBorder)
                    }
                }
            }
        }
        
        FloatingActionButton(
            onClick = {
                // For demo: Start a chat with a random new user
                val randomId = "founder_${(100..999).random()}"
                chatViewModel.startNewChat(
                    listOf(currentUserId, randomId),
                    listOf(currentUserName, "Founder $randomId"),
                    onRoomClick
                )
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = PrimaryOrange,
            contentColor = Color.White
        ) {
            Icon(Icons.Default.Add, contentDescription = "New Message")
        }
    }
}

@Composable
fun MessageListScreen(
    room: com.example.data.model.ChatRoom,
    currentUserId: String,
    currentUserName: String,
    chatViewModel: ChatViewModel,
    onBack: () -> Unit
) {
    val messages by chatViewModel.messages.collectAsState()
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let {
            chatViewModel.uploadAndSendImage(room.id, currentUserId, currentUserName, it)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = TextPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(room.participantNames.filter { it != currentUserName }.joinToString(", "), style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
        }

        // Messages
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val isMe = msg.senderId == currentUserId
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        color = if (isMe) PrimaryOrange else DarkSecondary,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column {
                            if (msg.imageUrl != null) {
                                AsyncImage(
                                    model = msg.imageUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .heightIn(max = 240.dp)
                                        .clip(RoundedCornerShape(16.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            if (msg.text.isNotBlank()) {
                                Text(
                                    text = msg.text,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    color = if (isMe) Color.White else TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Input
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(24.dp)).background(DarkSecondary).padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { launcher.launch("image/*") }) {
                Icon(Icons.Default.PhotoCamera, contentDescription = "Camera", tint = TextDim)
            }
            
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Type a message...", color = TextDim) },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )
            IconButton(onClick = {
                chatViewModel.sendMessage(room.id, currentUserId, currentUserName, inputText)
                inputText = ""
            }) {
                Icon(Icons.Default.Send, contentDescription = null, tint = PrimaryOrange)
            }
        }
    }
}

@Composable
fun NotificationsScreen() {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("Updates", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, modifier = Modifier.padding(16.dp))
        LazyColumn {
            items(MockNotifications) { notif ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(DarkTertiary), contentAlignment = Alignment.Center) {
                        Icon(notif.icon, null, tint = PrimaryOrange, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(notif.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text(notif.timeAgo, color = TextDim, fontSize = 12.sp)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = GlassBorder)
            }
        }
    }
}

@Composable
fun ProfileScreen(
    userName: String,
    onSignOut: () -> Unit
) {
    val scrollState = rememberScrollState()
    Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(110.dp).border(4.dp, Brush.linearGradient(listOf(PrimaryOrange, AccentGold)), CircleShape).padding(6.dp).clip(CircleShape).background(DarkSecondary),
                contentAlignment = Alignment.Center
            ) {
                Text(userName.take(1), color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(userName, style = MaterialTheme.typography.headlineSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
            Text(CurrentUser.role, color = AccentGold, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {},
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkTertiary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Edit Profile", color = TextPrimary)
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(DarkTertiary)
                ) {
                    Icon(Icons.Default.ExitToApp, null, tint = TextPrimary)
                }
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(24.dp)).background(DarkSecondary.copy(alpha = 0.5f)).padding(24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ProfileStat("Ideas", CurrentUser.ideas)
            VerticalDivider(modifier = Modifier.height(40.dp), color = GlassBorder)
            ProfileStat("Followers", CurrentUser.followers)
            VerticalDivider(modifier = Modifier.height(40.dp), color = GlassBorder)
            ProfileStat("XP Points", CurrentUser.xp)
        }
        
        Text("Active Ventures", color = TextPrimary, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
        PostCard(MockPosts[0])
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun ProfileStat(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("${if (value > 1000) (value/1000).toString()+"K+" else value}", color = TextPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Text(label, color = TextDim, fontSize = 12.sp)
    }
}

package com.ecofacts.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ecofacts.app.agents.OrchestratorAgent
import com.ecofacts.app.data.model.Transaction
import com.ecofacts.app.data.model.User
import com.ecofacts.app.ui.components.BottomNavBar
import com.ecofacts.app.ui.components.StatCard
import kotlinx.coroutines.launch
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.layout.ContentScale
import android.util.Log

/**
 * User profile screen with stats, history, and settings.
 * @author Irtiza Aziz
 */

// user profile screen
// added photo picker and share button

@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: OrchestratorAgent = hiltViewModel()
) {
    // get user state
    val user by viewModel.userState.collectAsState()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    // println("profile loaded")
    
    val currUser = user ?: User(name = "Guest", points = 0, streak = 0, level = 1, xp = 0, maxXp = 1000)
    
    // Derived UI State - use lostStreak for rescue cost
    val reviveCost = viewModel.getReviveCost(currUser.lostStreak)
    val canAfford = viewModel.canAffordRevive(currUser)
    var isDrawerOpen by remember { mutableStateOf(false) }

    // Photo Picker Logic
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { viewModel.updateProfilePicture(it.toString()) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
             photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } else {
            Toast.makeText(ctx, "Gallery permission is required to update avatar", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchPhotoPicker() {
        val permissionCheck = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(ctx, permissionCheck) == PackageManager.PERMISSION_GRANTED) {
             photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } else {
            permissionLauncher.launch(permissionCheck)
        }
    }



    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            // Scrollable Content Container
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = padding.calculateBottomPadding())
                    .verticalScroll(rememberScrollState())
            ) {
                // Header & Overlapping Avatar Section
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    // 1. Header (Background)
                    ProfileHeader(
                        user = currUser,
                        onMenuClick = { isDrawerOpen = true },
                        onShareClick = {
                            val shareText = "I'm a Level ${currUser.level} Eco-Warrior on Eco-Facts! 🌿\nI have ${currUser.points} points and a ${currUser.streak} day streak. Join me!"
                            val sendIntent = android.content.Intent().apply {
                                action = android.content.Intent.ACTION_SEND
                                putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }
                            val shareIntent = android.content.Intent.createChooser(sendIntent, null)
                            ctx.startActivity(shareIntent)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 2. Summary/Avatar (Foreground, offset to overlap)
                    ProfileSummary(
                        user = currUser,
                        onEditClick = { launchPhotoPicker() },
                        modifier = Modifier
                            .padding(top = 220.dp) // Starts overlapping the header
                            .padding(horizontal = 20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    LevelProgressCard(user = currUser)

                    Spacer(modifier = Modifier.height(16.dp))

                    StreakRescueButton(
                        user = currUser, 
                        cost = reviveCost, 
                        onRescue = {
                            scope.launch {
                                val success = viewModel.reviveStreak()
                                if (success) {
                                    Toast.makeText(ctx, "Streak Rescued! 🔥", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(ctx, "Need ${reviveCost - currUser.points} more points!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    HistoryList(history = currUser.history)

                    Spacer(modifier = Modifier.height(100.dp)) // Bottom clearance
                }
            }
        }
        
        // Custom Animated Bottom Bar
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            com.ecofacts.app.ui.components.BottomNavBar(
                currentRoute = "profile",
                onNavigate = { id -> 
                    if (id == "home") navController.navigate(com.ecofacts.app.navigation.Screen.Home.route)
                },
                onScanClick = {
                    navController.navigate(com.ecofacts.app.navigation.Screen.Scan.route)
                }
            )
        }

        // Side Menu Drawer
        val isDarkMode by viewModel.isDarkMode.collectAsState()
        
        com.ecofacts.app.ui.components.MenuDrawer(
            isOpen = isDrawerOpen,
            onClose = { isDrawerOpen = false },
            isDarkMode = isDarkMode,
            onToggleTheme = { viewModel.toggleTheme() },
            onScanClick = {
                isDrawerOpen = false
                navController.navigate(com.ecofacts.app.navigation.Screen.Scan.route)
            },
            onLogout = {
                isDrawerOpen = false
                viewModel.logout()
                navController.navigate(com.ecofacts.app.navigation.Screen.Login.route) {
                    popUpTo(0) // Clear backstack
                }
            }
        )
    }
}

// TODO: add badges section
// TODO: add achievements screen

// --- COMPONENTS ---

@Composable
fun ProfileHeader(
    user: User?,
    onMenuClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F766E), // Teal-700
                        Color(0xFF1E3A8A)  // Blue-900 (Ocean Depth)
                    )
                )
            )
    ) {
        // Decorative Circles
        Box(
            modifier = Modifier
                .size(200.dp)
                .offset(x = (-50).dp, y = 100.dp)
                .alpha(0.1f)
                .background(Color.White, CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(150.dp)
                .offset(x = 50.dp, y = (-20).dp)
                .alpha(0.1f)
                .background(Color.White, CircleShape)
        )

        // Top Toolbar Content
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp), // Increased padding
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Icon(Icons.Rounded.Menu, contentDescription = "Menu", tint = Color.White)
            }
            
            Text(
                "PROFILE",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            
            IconButton(
                onClick = onShareClick,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Icon(Icons.Rounded.Share, contentDescription = "Share Profile", tint = Color.White)
            }
        }
    }
}

@Composable
fun ProfileSummary(
    user: User,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar with Edit Button
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E7FF))
                    .border(4.dp, Color(0xFF1E1B4B), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (user.profilePictureUri.isNotEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(user.profilePictureUri)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Profile Picture",
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = Color(0xFF4F46E5)
                    )
                }
            }
            
            // Edit Badge (Clickable)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Color(0xFF10B981), CircleShape)
                    .border(2.dp, Color.White, CircleShape)
                    .clickable { onEditClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Edit, null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Name & Badge
        Text(
            text = user.name.ifBlank { "Eco Warrior" },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = CircleShape,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(8.dp).background(Color.Green, CircleShape))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Eco-Warrior Lv. ${user.level}", 
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 3-Column Stats Row
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                icon = Icons.Rounded.Savings, 
                value = user.points.toString(), 
                label = "Points", 
                color = Color(0xFF2563EB), 
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = Icons.Rounded.LocalFireDepartment, 
                value = user.streak.toString(), 
                label = "Streak", 
                color = Color(0xFFF97316), 
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = Icons.Rounded.MilitaryTech, 
                value = "Top 5%", 
                label = "Global", 
                color = Color(0xFF10B981), 
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun LevelProgressCard(user: User) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            val xpToNext = if (user.maxXp > user.xp) user.maxXp - user.xp else 0
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Level Progress", fontWeight = FontWeight.Bold)
                Text("$xpToNext XP to next level", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { if (user.maxXp > 0) user.xp.toFloat() / user.maxXp.toFloat() else 0f },
                modifier = Modifier.fillMaxWidth().height(12.dp).clip(CircleShape),
                color = Color(0xFF818CF8),
                trackColor = Color.LightGray.copy(alpha = 0.3f),
            )
        }
    }
}

@Composable
fun StreakRescueButton(
    user: User,
    cost: Int,
    onRescue: () -> Unit
) {
    val needsRescue = user.lostStreak > 0
    val canAfford = user.points >= cost
    val gradient = if (needsRescue) {
        Brush.horizontalGradient(listOf(Color(0xFFFB923C), Color(0xFFEF4444)))
    } else {
         Brush.horizontalGradient(listOf(Color(0xFF34D399), Color(0xFF10B981)))
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clickable(enabled = needsRescue && canAfford, onClick = onRescue),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().background(gradient)
        ) {
            // Content with padding
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp) // Apply padding here instead of parent
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(48.dp).background(Color.White.copy(alpha=0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val icon = if (needsRescue) Icons.Rounded.Restore else Icons.Rounded.ThumbUp
                        Icon(icon, null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(if (needsRescue) "Streak Broke!" else "Streak Safe", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(
                            if(!needsRescue) "Keep it up!" else if(canAfford) "Rescue for $cost Pts" else "Need $cost Pts", 
                            color = Color.White.copy(alpha = 0.8f), 
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                if (needsRescue) {
                     Icon(Icons.Rounded.ArrowForward, null, tint = Color.White)
                }
            }

            // Overlay for disabled state (After content to dim it, and no padding so it fills card)
            if (needsRescue && !canAfford) {
                Box(modifier = Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.4f)))
            }
        }
    }
}

@Composable
fun HistoryList(history: List<Transaction>) {
    if (history.isEmpty()) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.History, null, tint = Color.Gray, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("No recent activity yet. Start exploring!", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }
    } else {
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
            Text(
                "Recent Activity", 
                style = MaterialTheme.typography.titleMedium, 
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(20.dp))
            
            history.forEachIndexed { index, tx ->
                HistoryItem(tx, index)
            }
        }
    }
}

@Composable
fun HistoryItem(tx: Transaction, index: Int) {
    // Staggered Animation
    val visibleState = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(index * 100L) // Stagger by 100ms
        visibleState.value = true
    }

    androidx.compose.animation.AnimatedVisibility(
        visible = visibleState.value,
        enter = androidx.compose.animation.slideInHorizontally(initialOffsetX = { 100 }) + androidx.compose.animation.fadeIn()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Timeline Line
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            if (tx.isNegative == true) Color(0xFFEF4444) else Color(0xFF10B981),
                            CircleShape
                        )
                        .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(Color.LightGray.copy(alpha = 0.3f))
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Content Card
            Column(modifier = Modifier.padding(bottom = 24.dp).weight(1f)) {
                // Glass Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                        .border(1.dp, Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                         // Icon
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (tx.isNegative == true) Color(0xFFFEE2E2) else Color(0xFFDCFCE7),
                                    RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            val iconVector = when(tx.icon) {
                                "quiz" -> Icons.Rounded.Quiz
                                "recycling" -> Icons.Rounded.Recycling
                                "redeem" -> Icons.Rounded.Redeem
                                "share" -> Icons.Rounded.Share
                                "event" -> Icons.Rounded.Event
                                "local_fire_department" -> Icons.Rounded.LocalFireDepartment
                                "military_tech" -> Icons.Rounded.MilitaryTech
                                "qr_code_scanner" -> Icons.Rounded.QrCodeScanner
                                else -> Icons.Rounded.Star
                            }
                            
                            Icon(
                                imageVector = iconVector,
                                contentDescription = null,
                                tint = if (tx.isNegative == true) Color(0xFFEF4444) else Color(0xFF059669),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tx.title, 
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                tx.date, 
                                style = MaterialTheme.typography.labelSmall, 
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                        
                        Text(
                            tx.amount, 
                            fontWeight = FontWeight.Bold,
                            color = if (tx.isNegative == true) Color(0xFFEF4444) else Color(0xFF059669)
                        )
                    }
                }
            }
        }
    }
}

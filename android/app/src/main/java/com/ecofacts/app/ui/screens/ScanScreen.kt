package com.ecofacts.app.ui.screens

import android.graphics.Bitmap
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.ViewGroup
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavController
import com.ecofacts.app.agents.AgentResult
import com.ecofacts.app.agents.OrchestratorAgent
import com.ecofacts.app.data.model.WasteAnalysisResult
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * Scan screen with camera preview and AI analysis.
 * @author Irtiza Aziz
 * @author Irtiza Aziz
 */

// ========================
// THEME COLORS
// ========================
private val EcoGreen = Color(0xFF2E7D32)
private val OceanBlue = Color(0xFF0288D1)
private val Amber = Color(0xFFFBC02D)
private val LandfillGray = Color(0xFF6B7280)

@Composable
fun ScanScreen(
    navController: NavController,
    viewModel: OrchestratorAgent = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current
    val imageCapture = remember { ImageCapture.Builder().build() }
    
    var isTorchOn by remember { mutableStateOf(false) }
    var scanState by remember { mutableStateOf<ScanState>(ScanState.Idle) }

    // Permission State
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) 
            == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(android.Manifest.permission.CAMERA)
        }
    }
    
    // Real Data from ViewModel
    val realScanResult by viewModel.scanResult.collectAsState()
    
    LaunchedEffect(realScanResult) {
        when (realScanResult) {
            is AgentResult.Success -> {
                scanState = ScanState.ResultFound((realScanResult as AgentResult.Success).data)
                isTorchOn = false
                // Haptic Feedback
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            }
            is AgentResult.Error -> {
                val errorMsg = (realScanResult as AgentResult.Error).message
                scanState = ScanState.Error(errorMsg)
                android.widget.Toast.makeText(context, errorMsg, android.widget.Toast.LENGTH_LONG).show()
                // Reset to idle after delay if needed, or let user close
            }
            null -> { /* No action */ }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (hasCameraPermission) {
            // ========== LAYER A: CAMERA PREVIEW ==========
            CameraPreviewLayer(lifecycleOwner, imageCapture, isTorchOn)
            
            // Vignette Overlays
            VignetteOverlay()

            // ========== LAYER B: HUD ==========
            HudLayer(
                scanState = scanState,
                isTorchOn = isTorchOn,
                onClose = { navController.navigateUp() },
                onToggleTorch = { isTorchOn = !isTorchOn },
                onCapture = {
                    if (scanState == ScanState.Idle) {
                        scanState = ScanState.Analyzing
                        imageCapture.takePicture(
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(image: ImageProxy) {
                                    val bitmap = image.toBitmap()
                                    viewModel.processScan(bitmap)
                                    image.close()
                                }
                                override fun onError(exception: ImageCaptureException) {
                                    scanState = ScanState.Error("Capture failed")
                                }
                            }
                        )
                    }
                }
            )
            
            // ========== LAYER C: INTELLIGENCE SHEET ==========
            AnimatedVisibility(
                visible = scanState is ScanState.ResultFound,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                val result = (scanState as? ScanState.ResultFound)?.result
                    ?: WasteAnalysisResult(
                        itemName = "Unknown",
                        category = "Unknown",
                        description = "Could not analyze",
                        tips = emptyList()
                    )
                    
                IntelligenceSheet(
                    result = result,
                    onDismiss = { scanState = ScanState.Idle }
                )
            }
        } else {
            // Permission Denied View
            PermissionDeniedView(onRequestPermission = { launcher.launch(android.Manifest.permission.CAMERA) })
        }
    }
}

// ========================
// LAYER A: CAMERA
// ========================
@Composable
fun CameraPreviewLayer(
    lifecycleOwner: LifecycleOwner,
    imageCapture: ImageCapture,
    isTorchOn: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val previewView = remember { PreviewView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    } }
    
    var camera by remember { mutableStateOf<Camera?>(null) }

    LaunchedEffect(lifecycleOwner) {
        val cameraProvider = suspendCoroutine<ProcessCameraProvider> { continuation ->
            ProcessCameraProvider.getInstance(context).also { future ->
                future.addListener({
                    continuation.resume(future.get())
                }, context.mainExecutor)
            }
        }
        val preview = Preview.Builder().build()
        preview.setSurfaceProvider(previewView.surfaceProvider)
        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
        try {
            cameraProvider.unbindAll()
            camera = cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageCapture)
        } catch (e: Exception) {
            Log.e("CameraPreview", "Binding failed", e)
        }
    }
    
    LaunchedEffect(isTorchOn, camera) {
        try { camera?.cameraControl?.enableTorch(isTorchOn) } catch (_: Exception) {}
    }
    
    AndroidView({ previewView }, modifier = modifier.fillMaxSize())
}

@Composable
fun VignetteOverlay() {
    // Top Vignette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)))
    )
    // Bottom Vignette
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.4f)), startY = 800f))
    )
}

// ========================
// LAYER B: HUD
// ========================
@Composable
fun HudLayer(
    scanState: ScanState,
    isTorchOn: Boolean,
    onClose: () -> Unit,
    onToggleTorch: () -> Unit,
    onCapture: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Close Button
            GlassButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, null, tint = Color.White)
            }

            // Status Pill
            StatusPill(scanState = scanState)

            // Torch Toggle
            GlassButton(onClick = onToggleTorch, isActive = isTorchOn) {
                Icon(if (isTorchOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff, null, tint = Color.White)
            }
        }

        // ===== VIEWFINDER FRAME (Center) =====
        ViewfinderFrame(
            isDetected = scanState is ScanState.ResultFound,
            modifier = Modifier.align(Alignment.Center)
        )
        
        // Prompt Text (visible only when idle)
        if (scanState == ScanState.Idle) {
            Text(
                text = "Point at an item",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 180.dp) // Below viewfinder
            )
        }

        // ===== CAPTURE BUTTON (Bottom) =====
        if (scanState !is ScanState.ResultFound) {
            CaptureButton(
                isAnalyzing = scanState is ScanState.Analyzing,
                onClick = onCapture,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 60.dp)
            )
        }
    }
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    isActive: Boolean = false,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = if (isActive) 0.4f else 0.15f))
            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun StatusPill(scanState: ScanState) {
    val (text, icon, color) = when (scanState) {
        is ScanState.Idle -> Triple("Searching...", Icons.Rounded.Radar, Color.White)
        is ScanState.Analyzing -> Triple("Analyzing...", Icons.Rounded.AutoAwesome, Amber)
        is ScanState.ResultFound -> Triple("Object Detected", Icons.Rounded.CheckCircle, EcoGreen)
        is ScanState.Error -> Triple("Error", Icons.Rounded.ErrorOutline, Color.Red)
    }
    
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "alpha"
    )

    Surface(
        color = Color.Black.copy(alpha = 0.4f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon, null, 
                tint = color.copy(alpha = if (scanState is ScanState.Idle) alpha else 1f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text, color = color, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ViewfinderFrame(isDetected: Boolean, modifier: Modifier = Modifier) {
    val borderColor by animateColorAsState(
        targetValue = if (isDetected) EcoGreen else Color.White.copy(alpha = 0.5f),
        animationSpec = tween(300),
        label = "border"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (isDetected) 0.4f else 0f, 
        animationSpec = tween(300), 
        label = "glow"
    )

    Box(
        modifier = modifier
            .width(280.dp)
            .height(360.dp) // ~3:4 aspect
            .drawBehind {
                // Glow effect
                if (glowAlpha > 0f) {
                    drawRoundRect(
                        color = EcoGreen.copy(alpha = glowAlpha),
                        cornerRadius = CornerRadius(32.dp.toPx()),
                        style = Stroke(width = 12.dp.toPx())
                    )
                }
                // Main border
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = CornerRadius(32.dp.toPx()),
                    style = Stroke(width = 3.dp.toPx())
                )
            }
    )
}

@Composable
fun CaptureButton(isAnalyzing: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(80.dp)
            .border(BorderStroke(4.dp, Color.White.copy(alpha = 0.6f)), CircleShape)
            .padding(6.dp)
            .background(Color.White, CircleShape)
            .clickable(enabled = !isAnalyzing) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isAnalyzing) {
            CircularProgressIndicator(
                modifier = Modifier.size(40.dp),
                color = EcoGreen,
                strokeWidth = 3.dp
            )
        } else {
            Icon(Icons.Rounded.CameraAlt, null, tint = Color.Black, modifier = Modifier.size(32.dp))
        }
    }
}

// ========================
// LAYER C: INTELLIGENCE SHEET
// ========================
@Composable
fun IntelligenceSheet(result: WasteAnalysisResult, onDismiss: () -> Unit) {
    val (actionColor, actionIcon, actionText, actionSubtext) = when (result.category.lowercase()) {
        "recyclable" -> listOf(EcoGreen, Icons.Rounded.Recycling, "RECYCLABLE", "Rinse & place in blue bin")
        "compost" -> listOf(Amber, Icons.Rounded.Eco, "COMPOSTABLE", "Remove stickers first")
        "landfill" -> listOf(LandfillGray, Icons.Rounded.DeleteOutline, "GENERAL WASTE", "Do not recycle")
        "hazardous" -> listOf(Color(0xFFEF4444), Icons.Rounded.Warning, "HAZARDOUS", "Special disposal required")
        else -> listOf(Amber, Icons.Rounded.HelpOutline, result.category.uppercase(), "Check local rules")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(16.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            // Drag Handle
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .background(Color.LightGray, RoundedCornerShape(50))
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Top Row: Info + Thumbnail
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    // Material Tag
                    if (result.materialCode.isNotEmpty()) {
                        Text(
                            text = result.materialCode.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    // Object Name
                    Text(
                        text = result.itemName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = Color.Black
                    )
                }

                // Thumbnail Placeholder
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF3F4F6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(actionIcon as androidx.compose.ui.graphics.vector.ImageVector, null, tint = Color.Gray, modifier = Modifier.size(36.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Chip (Large)
            Surface(
                color = (actionColor as Color),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(actionIcon as androidx.compose.ui.graphics.vector.ImageVector, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(actionText as String, color = Color.White, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                        Text(actionSubtext as String, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer: Eco Points + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bolt, null, tint = Amber, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+${result.ecoPoints} Eco Points", fontWeight = FontWeight.Bold, color = Color.Black)
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3F4F6)),
                    shape = CircleShape
                ) {
                    Text("Done", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ========================
// PERMISSION VIEW
// ========================
@Composable
fun PermissionDeniedView(onRequestPermission: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.CameraAlt, null, tint = Color.White, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Camera Permission Required",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRequestPermission) {
                Text("Grant Permission")
            }
        }
    }
}

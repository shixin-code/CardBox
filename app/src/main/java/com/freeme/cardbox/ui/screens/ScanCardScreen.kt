package com.freeme.cardbox.ui.screens

import android.Manifest
import android.util.Log
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.freeme.cardbox.R
import java.util.concurrent.Executors
import kotlin.math.roundToInt

@Composable
fun ScanCardScreen(
    onBackClick: () -> Unit,
    onManualInputClick: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    // Camera State
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }
    
    var camera by remember { mutableStateOf<Camera?>(null) }
    var isFlashOn by remember { mutableStateOf(false) }
    
    // Permission Launcher
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
            if (!granted) {
                Toast.makeText(context, context.getString(R.string.scan_permission_denied), Toast.LENGTH_LONG).show()
                onBackClick() // Exit if denied
            }
        }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (hasCameraPermission) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        this.scaleType = PreviewView.ScaleType.FILL_CENTER
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                modifier = Modifier.fillMaxSize(),
                update = { previewView ->
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                    val executor = ContextCompat.getMainExecutor(context)
                    
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        
                        // TODO: Add ImageAnalysis for OCR
                        
                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                        
                        try {
                            cameraProvider.unbindAll()
                            camera = cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview
                            )
                        } catch (e: Exception) {
                            Log.e("ScanCardScreen", "Use case binding failed", e)
                        }
                    }, executor)
                }
            )
        }
        
        // Scan UI Overlay
        ScanOverlay(
            onBackClick = onBackClick,
            isFlashOn = isFlashOn,
            onToggleFlash = {
                val cam = camera
                if (cam != null && cam.cameraInfo.hasFlashUnit()) {
                    isFlashOn = !isFlashOn
                    cam.cameraControl.enableTorch(isFlashOn)
                } else {
                    Toast.makeText(context, context.getString(R.string.scan_flash_not_supported), Toast.LENGTH_SHORT).show()
                }
            }
        )
        
        // Bottom Sheet
        ScanBottomSheet(
            modifier = Modifier.align(Alignment.BottomCenter),
            onManualInputClick = onManualInputClick
        )
    }
}

@Composable
fun ScanOverlay(
    onBackClick: () -> Unit,
    isFlashOn: Boolean,
    onToggleFlash: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Top Gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)
                    )
                )
        )
        
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            IconButton(onClick = onToggleFlash) {
                Icon(
                    painter = painterResource(if (isFlashOn) R.drawable.ic_flash_on else R.drawable.ic_flash_off),
                    contentDescription = stringResource(R.string.cd_flash),
                    tint = Color.White
                )
            }
        }
        
        // Scan Frame
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val scanFrameWidth = maxWidth * 0.85f
            val scanFrameHeight = scanFrameWidth / 1.586f // Card aspect ratio
            
            // Frame Container
            Box(
                modifier = Modifier
                    .size(scanFrameWidth, scanFrameHeight)
                    .offset(y = (-50).dp) // Move up slightly
            ) {
                 // Corners (Visuals only, could be drawn or images)
                 // For simplicity, using simple colored borders or images if available
                 // Using Image composables for corners from resources
                 CornerImage(R.drawable.bg_scan_corner_tl, Alignment.TopStart)
                 CornerImage(R.drawable.bg_scan_corner_tr, Alignment.TopEnd)
                 CornerImage(R.drawable.bg_scan_corner_bl, Alignment.BottomStart)
                 CornerImage(R.drawable.bg_scan_corner_br, Alignment.BottomEnd)
                 
                 // Scan Animation
                 ScanLine(height = scanFrameHeight)
            }
            
            Text(
                text = stringResource(R.string.scan_instruction),
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = scanFrameHeight / 2 + 0.dp) // Below frame
            )
        }
    }
}

@Composable
fun BoxScope.CornerImage(resId: Int, alignment: Alignment) {
    // Assuming 40dp corners
    androidx.compose.foundation.Image(
        painter = painterResource(resId),
        contentDescription = null,
        modifier = Modifier
            .size(40.dp)
            .align(alignment)
    )
}

@Composable
fun ScanLine(height: androidx.compose.ui.unit.Dp) {
    val infiniteTransition = rememberInfiniteTransition()
    val yOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    val currentY = height * yOffset
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
            .offset { IntOffset(0, currentY.roundToPx()) }
            .padding(horizontal = 8.dp)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent, 
                        Color(0xFF00E5FF), // Cyan/Blue
                        Color.Transparent
                    )
                )
            )
    )
}

@Composable
fun ScanBottomSheet(
    modifier: Modifier = Modifier,
    onManualInputClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Color.White, 
                RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            )
            .padding(24.dp)
    ) {
        ScanOptionItem(
            iconResId = R.drawable.ic_keyboard,
            title = stringResource(R.string.scan_manual_input_title),
            subtitle = stringResource(R.string.scan_manual_input_subtitle),
            onClick = onManualInputClick
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        val context = LocalContext.current
        ScanOptionItem(
            iconResId = R.drawable.ic_photo_library,
            title = stringResource(R.string.scan_gallery_title),
            subtitle = stringResource(R.string.scan_gallery_subtitle),
            onClick = { Toast.makeText(context, context.getString(R.string.msg_gallery_coming_soon), Toast.LENGTH_SHORT).show() }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun ScanOptionItem(
    iconResId: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Color(0xFFE0F7FA), CircleShape), // Light Cyan
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconResId),
                contentDescription = null,
                tint = Color(0xFF00BCD4), // Cyan
                modifier = Modifier.size(24.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.Black
            )
            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
        
        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.Gray
        )
    }
}

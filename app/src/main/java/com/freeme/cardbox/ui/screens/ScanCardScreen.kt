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
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.roundToInt


@Composable
fun ScanCardScreen(
    onBackClick: () -> Unit,
    onManualInputClick: () -> Unit,
    onCardScanned: (String) -> Unit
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
    val imageCapture = remember { ImageCapture.Builder().build() }
    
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
                        try {
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }
                            
                            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                            
                            if (cameraProvider.hasCamera(cameraSelector)) {
                                cameraProvider.unbindAll()
                                camera = cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    imageCapture
                                )
                            } else {
                                Toast.makeText(context, "Device has no back camera", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Log.e("ScanCardScreen", "Camera initialization failed", e)
                            Toast.makeText(context, "Camera init failed", Toast.LENGTH_SHORT).show()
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
            },
            onCaptureClick = {
                val photoFile = java.io.File(
                    context.cacheDir,
                    "scan_${System.currentTimeMillis()}.jpg"
                )
                
                val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                
                Toast.makeText(context, "Capturing...", Toast.LENGTH_SHORT).show()
                
                imageCapture.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            val savedUri = android.net.Uri.fromFile(photoFile)
                            Log.d("Scan", "Image saved to: $savedUri")
                            onCardScanned(savedUri.toString())
                        }

                        override fun onError(exception: androidx.camera.core.ImageCaptureException) {
                            Log.e("Scan", "Capture failed: ${exception.message}", exception)
                            Toast.makeText(context, "Capture failed", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            },
            onGalleryClick = {
                 Toast.makeText(context, context.getString(R.string.msg_gallery_coming_soon), Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun ScanOverlay(
    onBackClick: () -> Unit,
    isFlashOn: Boolean,
    onToggleFlash: () -> Unit,
    onCaptureClick: () -> Unit,
    onGalleryClick: () -> Unit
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
                .statusBarsPadding()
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
                    .offset(y = scanFrameHeight / 2 + 16.dp) // Below frame with more spacing
            )
        }
        
        // Bottom Controls
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp) // Slightly higher
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Center, // Change to Center and use weights or spacers
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left slot for balance
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                // Future use (e.g., flash toggle if moved here)
            }
            
            // Capture Button
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)) // Subdued outer ring
                    .clickable { onCaptureClick() }
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, Color.Gray.copy(alpha = 0.3f), CircleShape)
                )
            }
            
            // Gallery Button Slot
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onGalleryClick() }
                        .padding(8.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_photo_library),
                        contentDescription = stringResource(R.string.scan_gallery_title),
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.scan_gallery_title),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun BoxScope.CornerImage(resId: Int, alignment: Alignment) {
    // Manually draw corners to avoid "Only VectorDrawables..." crash with shape XMLs
    val primaryColor = MaterialTheme.colorScheme.primary
    val strokeWidth = 4.dp
    val cornerradius = 12.dp
    val size = 40.dp
    
    androidx.compose.foundation.Canvas(
        modifier = Modifier
            .size(size)
            .align(alignment)
    ) {
        val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        val w = size.toPx()
        val h = size.toPx()
        val r = cornerradius.toPx()
        
        when (alignment) {
            Alignment.TopStart -> {
                drawPath(
                    path = Path().apply {
                        moveTo(0f, r + 10f) // start slightly down
                        lineTo(0f, r)
                        quadraticBezierTo(0f, 0f, r, 0f)
                        lineTo(r + 10f, 0f)
                    },
                    color = primaryColor,
                    style = stroke
                )
            }
            Alignment.TopEnd -> {
                drawPath(
                    path = Path().apply {
                        moveTo(w - (r + 10f), 0f)
                        lineTo(w - r, 0f)
                        quadraticBezierTo(w, 0f, w, r)
                        lineTo(w, r + 10f)
                    },
                    color = primaryColor,
                    style = stroke
                )
            }
            Alignment.BottomStart -> {
                drawPath(
                    path = Path().apply {
                        moveTo(0f, h - (r + 10f))
                        lineTo(0f, h - r)
                        quadraticBezierTo(0f, h, r, h)
                        lineTo(r + 10f, h)
                    },
                    color = primaryColor,
                    style = stroke
                )
            }
            Alignment.BottomEnd -> {
                drawPath(
                    path = Path().apply {
                        moveTo(w - (r + 10f), h)
                        lineTo(w - r, h)
                        quadraticBezierTo(w, h, w, h - r)
                        lineTo(w, h - (r + 10f))
                    },
                    color = primaryColor,
                    style = stroke
                )
            }
        }
    }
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



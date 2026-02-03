package com.freeme.cardbox.ui.scan

import android.Manifest
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.freeme.cardbox.R
import com.freeme.cardbox.databinding.FragmentScanCardBinding
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * 扫描卡片页面
 */
class ScanCardFragment : Fragment() {
    
    private var _binding: FragmentScanCardBinding? = null
    private val binding get() = _binding!!
    
    private var cardId: Long? = null
    private var isFlashOn = false
    private var processCameraProvider: ProcessCameraProvider? = null
    private var camera: Camera? = null
    private lateinit var cameraExecutor: ExecutorService
    private var scanAnimator: ObjectAnimator? = null
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startCamera()
        } else {
            Toast.makeText(requireContext(), "需要相机权限才能扫描卡片", Toast.LENGTH_LONG).show()
            findNavController().navigateUp()
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScanCardBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        cardId = arguments?.getLong("cardId")?.takeIf { it > 0 }
        
        cameraExecutor = Executors.newSingleThreadExecutor()
        
        setupClickListeners()
        startScanAnimation()
        
        // 检查相机权限
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
    
    private fun setupClickListeners() {
        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }
        
        binding.flashButton.setOnClickListener {
            toggleFlash()
        }
        
        binding.manualInputOption.setOnClickListener {
            // 返回到添加卡片页面
            findNavController().navigateUp()
        }
        
        binding.galleryOption.setOnClickListener {
            Toast.makeText(requireContext(), "相册选择功能开发中", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        
        cameraProviderFuture.addListener({
            processCameraProvider = cameraProviderFuture.get()
            
            // 预览用例
            val preview = Preview.Builder().build()
            // 使用显式方式设置 surfaceProvider，避免类型推断错误
            preview.setSurfaceProvider(binding.cameraPreview.surfaceProvider)
            
            // 图像分析用例（用于 OCR）
            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            
            imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                // TODO: 实现 ML Kit 文字识别
                // 识别卡号并自动填充
                imageProxy.close()
            }
            
            // 选择后置摄像头
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            
            try {
                // 解绑之前的用例
                processCameraProvider?.unbindAll()
                
                // 绑定用例到相机，并保存 camera 引用以控制闪光灯
                camera = processCameraProvider?.bindToLifecycle(
                    viewLifecycleOwner,
                    cameraSelector,
                    preview,
                    imageAnalysis
                )
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "相机初始化失败", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }
    
    private fun toggleFlash() {
        val cam = camera ?: return
        if (cam.cameraInfo.hasFlashUnit()) {
            isFlashOn = !isFlashOn
            cam.cameraControl.enableTorch(isFlashOn)
            
            binding.flashButton.setImageResource(
                if (isFlashOn) R.drawable.ic_flash_on else R.drawable.ic_flash_off
            )
        } else {
            Toast.makeText(requireContext(), "设备不支持闪光灯", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun startScanAnimation() {
        // 扫描线动画
        binding.scanLine.post {
            val scanFrameHeight = binding.scanFrame.height
            if (binding.scanLine.height > 0 && scanFrameHeight > 0) {
                scanAnimator = ObjectAnimator.ofFloat(
                    binding.scanLine,
                    "translationY",
                    0f,
                    (scanFrameHeight - binding.scanLine.height).toFloat()
                ).apply {
                    duration = 2000
                    repeatMode = ValueAnimator.REVERSE
                    repeatCount = ValueAnimator.INFINITE
                    start()
                }
            }
        }
    }
    
    private fun stopScanAnimation() {
        scanAnimator?.cancel()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        stopScanAnimation()
        cameraExecutor.shutdown()
        _binding = null
    }
}

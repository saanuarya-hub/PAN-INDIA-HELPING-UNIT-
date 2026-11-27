package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.localization.AppLanguage
import com.example.localization.t
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

private const val QR_SCANNER_TAG = "QrScannerView"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScannerScreen(
    lang: AppLanguage,
    onQrDetected: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequested by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var manualIdInput by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionRequested = true
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission && !permissionRequested) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    BackHandler(onBack = onClose)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("qr_scanner_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = lang.t("Close QR scanner", "स्कैनर बंद करें")
                        )
                    }
                },
                title = {
                    Text(
                        text = lang.t("Scan Member QR Code", "सदस्य QR कोड स्कैन करें"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    if (hasCameraPermission && boundCamera?.cameraInfo?.hasFlashUnit() == true) {
                        IconButton(
                            onClick = {
                                val next = !torchEnabled
                                torchEnabled = next
                                boundCamera?.cameraControl?.enableTorch(next)
                            },
                            modifier = Modifier.testTag("qr_scanner_torch_button")
                        ) {
                            Icon(
                                imageVector = if (torchEnabled) Icons.Default.FlashlightOff else Icons.Default.FlashlightOn,
                                contentDescription = lang.t("Toggle Flashlight", "फ़्लैशलाइट चालू/बंद")
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission) {
                    CameraQrPreview(
                        onCameraBound = { cam -> boundCamera = cam },
                        onCameraError = { err -> cameraError = err },
                        onQrDecoded = onQrDetected
                    )
                    ScannerReticleOverlay(
                        accentPrimary = MaterialTheme.colorScheme.primary,
                        accentSecondary = MaterialTheme.colorScheme.secondary
                    )
                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = cameraError ?: lang.t(
                                "Align the Member ID Card QR code inside the frame",
                                "सदस्य कार्ड का QR कोड फ्रेम के भीतर रखें"
                            ),
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = lang.t("Camera Permission Required", "कैमरा अनुमति आवश्यक है"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = lang.t(
                                    "Allow camera access to scan the QR code printed on a PIHU Digital Member ID Card, or enter the Document/Member ID manually below.",
                                    "PIHU डिजिटल सदस्य कार्ड पर छपा QR कोड स्कैन करने के लिए कैमरा अनुमति दें, या नीचे दस्तावेज़/सदस्य आईडी दर्ज करें।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                modifier = Modifier.testTag("grant_camera_permission_button")
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(lang.t("Enable Camera", "कैमरा चालू करें"))
                            }
                        }
                    }
                }
            }

            // Manual Document ID / Member ID lookup fallback
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = manualIdInput,
                        onValueChange = { manualIdInput = it },
                        label = {
                            Text(lang.t("Or enter Document / Member ID", "या दस्तावेज़ / सदस्य आईडी लिखें"))
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("manual_qr_lookup_input")
                    )
                    Button(
                        onClick = {
                            if (manualIdInput.isNotBlank()) {
                                onQrDetected(manualIdInput.trim())
                            }
                        },
                        enabled = manualIdInput.isNotBlank(),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("manual_qr_lookup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = lang.t("Lookup member", "सदस्य खोजें")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraQrPreview(
    onCameraBound: (Camera) -> Unit,
    onCameraError: (String) -> Unit,
    onQrDecoded: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val detectedLock = remember { AtomicBoolean(false) }

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var cameraProvider: ProcessCameraProvider? = null

        val listener = Runnable {
            try {
                val provider = cameraProviderFuture.get()
                cameraProvider = provider

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }

                val analyzer = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { imageAnalysis ->
                        imageAnalysis.setAnalyzer(
                            analysisExecutor,
                            QrImageAnalyzer { rawQr ->
                                if (detectedLock.compareAndSet(false, true)) {
                                    mainExecutor.execute {
                                        onQrDecoded(rawQr)
                                    }
                                }
                            }
                        )
                    }

                val selector = if (provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                    CameraSelector.DEFAULT_BACK_CAMERA
                } else {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                }

                provider.unbindAll()
                val cam = provider.bindToLifecycle(lifecycleOwner, selector, preview, analyzer)
                onCameraBound(cam)
            } catch (e: Exception) {
                Log.e(QR_SCANNER_TAG, "Failed to bind CameraX preview", e)
                onCameraError(e.localizedMessage ?: "Camera unavailable on this device")
            }
        }

        cameraProviderFuture.addListener(listener, mainExecutor)

        onDispose {
            runCatching { cameraProvider?.unbindAll() }
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}

private class QrImageAnalyzer(
    private val onQrCodeFound: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private val reader = QRCodeReader()
    private val hints = mapOf(
        DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
        DecodeHintType.TRY_HARDER to true
    )

    override fun analyze(imageProxy: ImageProxy) {
        try {
            val plane = imageProxy.planes.firstOrNull() ?: return
            val width = imageProxy.width
            val height = imageProxy.height
            val rowStride = plane.rowStride
            val pixelStride = plane.pixelStride
            val buffer = plane.buffer
            buffer.rewind()

            val yBytes = ByteArray(width * height)
            if (rowStride == width && pixelStride == 1) {
                buffer.get(yBytes)
            } else {
                val rowBuffer = ByteArray(rowStride)
                for (row in 0 until height) {
                    val remaining = buffer.remaining()
                    val bytesToRead = minOf(rowStride, remaining)
                    if (bytesToRead <= 0) break
                    buffer.get(rowBuffer, 0, bytesToRead)
                    if (pixelStride == 1) {
                        System.arraycopy(rowBuffer, 0, yBytes, row * width, minOf(width, bytesToRead))
                    } else {
                        for (col in 0 until width) {
                            val srcIdx = col * pixelStride
                            if (srcIdx < bytesToRead) {
                                yBytes[row * width + col] = rowBuffer[srcIdx]
                            }
                        }
                    }
                }
            }

            val source = PlanarYUVLuminanceSource(
                yBytes,
                width,
                height,
                0,
                0,
                width,
                height,
                false
            )
            val bitmap = BinaryBitmap(HybridBinarizer(source))
            val result = reader.decode(bitmap, hints)
            if (!result.text.isNullOrBlank()) {
                onQrCodeFound(result.text)
            }
        } catch (_: Exception) {
            // Normal when frame does not contain a valid QR code
        } finally {
            reader.reset()
            imageProxy.close()
        }
    }
}

@Composable
private fun ScannerReticleOverlay(
    accentPrimary: Color,
    accentSecondary: Color
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    ) {
        val frameSize = minOf(size.width, size.height) * 0.62f
        val left = (size.width - frameSize) / 2f
        val top = (size.height - frameSize) / 2f

        drawRect(color = Color.Black.copy(alpha = 0.45f))
        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset(left, top),
            size = Size(frameSize, frameSize),
            cornerRadius = CornerRadius(24f, 24f),
            blendMode = BlendMode.Clear
        )

        val strokeWidth = 8f
        val cornerLen = frameSize * 0.16f

        // Top-left & bottom-right Saffron brackets; top-right & bottom-left Green brackets
        drawLine(accentPrimary, Offset(left, top + cornerLen), Offset(left, top), strokeWidth, StrokeCap.Round)
        drawLine(accentPrimary, Offset(left, top), Offset(left + cornerLen, top), strokeWidth, StrokeCap.Round)

        drawLine(accentSecondary, Offset(left + frameSize - cornerLen, top), Offset(left + frameSize, top), strokeWidth, StrokeCap.Round)
        drawLine(accentSecondary, Offset(left + frameSize, top), Offset(left + frameSize, top + cornerLen), strokeWidth, StrokeCap.Round)

        drawLine(accentSecondary, Offset(left, top + frameSize - cornerLen), Offset(left, top + frameSize), strokeWidth, StrokeCap.Round)
        drawLine(accentSecondary, Offset(left, top + frameSize), Offset(left + cornerLen, top + frameSize), strokeWidth, StrokeCap.Round)

        drawLine(accentPrimary, Offset(left + frameSize - cornerLen, top + frameSize), Offset(left + frameSize, top + frameSize), strokeWidth, StrokeCap.Round)
        drawLine(accentPrimary, Offset(left + frameSize, top + frameSize - cornerLen), Offset(left + frameSize, top + frameSize), strokeWidth, StrokeCap.Round)

        drawRoundRect(
            color = Color.White.copy(alpha = 0.35f),
            topLeft = Offset(left, top),
            size = Size(frameSize, frameSize),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = 2f)
        )
    }
}

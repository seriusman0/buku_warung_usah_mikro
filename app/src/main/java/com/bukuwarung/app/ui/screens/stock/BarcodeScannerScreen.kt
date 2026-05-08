package com.bukuwarung.app.ui.screens.stock

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning

/**
 * posMode = true  → setiap scan langsung panggil [onPosBarcodeDetected], ada cooldown 1.5s per barcode
 * posMode = false → kumpulkan barcode unik, tombol "Selesai Scan" return list
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeScannerScreen(
    initialBarcodes: List<String> = emptyList(),
    onDone: (List<String>) -> Unit,
    onClose: () -> Unit,
    posMode: Boolean = false,
    onPosBarcodeDetected: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    if (!hasCameraPermission) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Izin kamera diperlukan untuk scan barcode.",
                textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(24.dp))
            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                Text("Izinkan Kamera")
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onClose) { Text("Batal") }
        }
        return
    }

    // Product management mode: unique barcodes list
    val scannedBarcodes = remember {
        mutableStateListOf<String>().also { it.addAll(initialBarcodes) }
    }
    // POS mode: recent scans feed + cooldown tracker
    val recentPosScans = remember { mutableStateListOf<String>() }
    val lastScanTimeMap = remember { mutableMapOf<String, Long>() }
    val posCooldwonMs = 1500L

    var lastScanned by remember { mutableStateOf("") }

    val toneGen = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 80) }.getOrNull()
    }
    val cameraController = remember { LifecycleCameraController(context) }

    DisposableEffect(lifecycleOwner) {
        val executor = ContextCompat.getMainExecutor(context)
        val barcodeScanner = BarcodeScanning.getClient()

        cameraController.cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
        cameraController.setImageAnalysisAnalyzer(
            executor,
            MlKitAnalyzer(
                listOf(barcodeScanner),
                CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
                executor
            ) { result ->
                val barcodes = result.getValue(barcodeScanner) ?: return@MlKitAnalyzer
                val now = System.currentTimeMillis()
                for (barcode in barcodes) {
                    val raw = barcode.rawValue ?: continue
                    if (raw.isBlank()) continue

                    if (posMode) {
                        // POS: cooldown per barcode so same barcode needs 1.5s gap to count again
                        val last = lastScanTimeMap[raw] ?: 0L
                        if (now - last >= posCooldwonMs) {
                            lastScanTimeMap[raw] = now
                            lastScanned = raw
                            recentPosScans.add(0, raw)
                            if (recentPosScans.size > 20) recentPosScans.removeLast()
                            toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
                            onPosBarcodeDetected(raw)
                        }
                    } else {
                        // Product management: unique only
                        if (!scannedBarcodes.contains(raw)) {
                            scannedBarcodes.add(raw)
                            lastScanned = raw
                            toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
                        }
                    }
                }
            }
        )
        cameraController.bindToLifecycle(lifecycleOwner)

        onDispose {
            cameraController.unbind()
            barcodeScanner.close()
            toneGen?.release()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Camera preview — top 60%
        Box(modifier = Modifier.fillMaxWidth().weight(0.6f)) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        controller = cameraController
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.White)
            }
            if (lastScanned.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
                ) {
                    Text(
                        "✓ $lastScanned",
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        color = Color.White, style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Bottom panel — 40%
        Surface(modifier = Modifier.fillMaxWidth().weight(0.4f)) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (posMode) {
                        Text("${recentPosScans.size} scan", style = MaterialTheme.typography.titleMedium)
                        Button(onClick = { onDone(emptyList()) }) { Text("Selesai") }
                    } else {
                        Text("${scannedBarcodes.size} barcode", style = MaterialTheme.typography.titleMedium)
                        Button(onClick = { onDone(scannedBarcodes.toList()) }) { Text("Selesai Scan") }
                    }
                }
                HorizontalDivider()

                val listToShow = if (posMode) recentPosScans.toList() else scannedBarcodes.toList()

                if (listToShow.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            if (posMode) "Scan barcode produk" else "Arahkan kamera ke barcode produk",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        if (!posMode) {
                            items(listToShow, key = { it }) { barcode ->
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        if (value == SwipeToDismissBoxValue.EndToStart) {
                                            scannedBarcodes.remove(barcode); true
                                        } else false
                                    }
                                )
                                SwipeToDismissBox(
                                    state = dismissState,
                                    backgroundContent = {
                                        Box(
                                            Modifier.fillMaxSize()
                                                .background(MaterialTheme.colorScheme.errorContainer),
                                            contentAlignment = Alignment.CenterEnd
                                        ) {
                                            Icon(Icons.Default.Delete, null,
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.padding(end = 16.dp))
                                        }
                                    },
                                    enableDismissFromStartToEnd = false
                                ) {
                                    ListItem(
                                        headlineContent = { Text(barcode) },
                                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                                    )
                                }
                                HorizontalDivider()
                            }
                        } else {
                            items(listToShow) { barcode ->
                                ListItem(headlineContent = { Text(barcode) })
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}

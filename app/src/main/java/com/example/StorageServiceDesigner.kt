package com.example

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random
import androidx.compose.foundation.text.selection.SelectionContainer

// Represents the core Storage feature categories
data class StorageFeature(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val complexity: String,
    val targetSpeed: String,
    val architecture: String
)

// In-Memory Representation of Storage Item
data class StorageItem(
    val name: String,
    val parentFolder: String, // Empty string for root
    val isFolder: Boolean,
    val sizeString: String,
    val type: String, // "image", "video", "doc", "folder"
    val isPublic: Boolean = false,
    val lastModified: String = "Just now"
)

@Composable
fun StorageServiceDesignerScreen(state: InfinityState) {
    var selectedFeatureId by remember { mutableStateOf("upload") }
    val scope = rememberCoroutineScope()

    val features = remember {
        listOf(
            StorageFeature(
                id = "upload",
                title = "Upload Engine",
                description = "High-performance multipart image and video ingest, metadata extraction, and automatic thumbnail transcoding.",
                icon = Icons.Default.CloudUpload,
                complexity = "Medium",
                targetSpeed = "120 MB/s Ingest",
                architecture = "Client -> CDN Edge -> Envoy Route -> Upload Daemon -> Object Storage"
            ),
            StorageFeature(
                id = "resumable",
                title = "Resumable Core",
                description = "Chunked file transfers with parallel uploading, pause-and-resume control, and network retry recovery.",
                icon = Icons.Default.Cached,
                complexity = "Hard",
                targetSpeed = "Multipart parallel",
                architecture = "Client Chunk Stream -> REST Controller -> Part Assembler -> Object Commit"
            ),
            StorageFeature(
                id = "signed_urls",
                title = "Signed URLs",
                description = "Secure short-lived access links using SHA-256 HMAC cryptographic signatures and IP restriction blocks.",
                icon = Icons.Default.Share,
                complexity = "Medium",
                targetSpeed = "Sub-millisecond signing",
                architecture = "Client SDK -> Key Decryptor -> Signature Generator -> Storage Authorization"
            ),
            StorageFeature(
                id = "folders",
                title = "Bucket Explorer",
                description = "Hierarchical path namespace matching object key prefix trees dynamically under virtual buckets.",
                icon = Icons.Default.FolderOpen,
                complexity = "Medium",
                targetSpeed = "Virtual indexing",
                architecture = "Storage API -> Bucket Name Resolution -> Database Prefix B-Tree Node -> File View"
            ),
            StorageFeature(
                id = "permissions",
                title = "IAM & Security",
                description = "Granular Access Control Lists (ACLs), dynamic resource permission evaluation, and public/private states.",
                icon = Icons.Default.Lock,
                complexity = "Hard",
                targetSpeed = "Under 1ms evaluation",
                architecture = "Client Request -> Security Filter -> IAM Verifier -> ACL Bucket Database"
            ),
            StorageFeature(
                id = "cdn",
                title = "CDN Edge Sync",
                description = "Distributed edge sync caching, global transit maps, cache invalidation, and edge-native routing.",
                icon = Icons.Default.Language,
                complexity = "Hard",
                targetSpeed = "15ms Edge Hit",
                architecture = "User Client -> Global Anycast CDN IP -> Local Edge Cache -> Origin Storage"
            ),
            StorageFeature(
                id = "rules",
                title = "Storage Rules",
                description = "Path-based declarative security rules checking file size, mime-type metadata, and authentication context.",
                icon = Icons.Default.AdminPanelSettings,
                complexity = "Critical",
                targetSpeed = "Virtual sandbox eval",
                architecture = "JSON Metadata -> storage.rules VM -> Context Compiler -> Policy Verdict"
            )
        )
    }

    val selectedFeature = features.first { it.id == selectedFeatureId }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .testTag("storage_service_screen"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "ENTERPRISE OBJECT STORAGE DESIGNER",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Subsystem Selector Carousel
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFD0BCFF))
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "SELECT OBJECT STORAGE MODULE",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF21005D),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(features) { feature ->
                            val isSelected = feature.id == selectedFeatureId
                            Button(
                                onClick = { selectedFeatureId = feature.id },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) Color(0xFF6750A4) else Color.White,
                                    contentColor = if (isSelected) Color.White else Color(0xFF49454F)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                border = BorderStroke(1.dp, if (isSelected) Color.Transparent else Color(0xFFCAC4D0)),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = feature.icon,
                                        contentDescription = feature.title,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(text = feature.title, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Architectural Flow
        item {
            InteractiveStorageDiagram(feature = selectedFeature)
        }

        // Subsystem Metrics Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetricCard(
                    title = "INTEGRATION COMPLEXITY",
                    value = selectedFeature.complexity,
                    color = when (selectedFeature.complexity) {
                        "Medium" -> Color(0xFF2E7D32)
                        "Hard" -> Color(0xFFE65100)
                        else -> Color(0xFFC62828)
                    },
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "TARGET TRANSFER SPEED",
                    value = selectedFeature.targetSpeed,
                    color = Color(0xFF6750A4),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Dynamic Interactive Sandbox Playgrounds
        item {
            StorageInteractiveSandbox(feature = selectedFeature, state = state)
        }

        // Configuration specs / REST APIs & storage SDKs
        item {
            StorageServiceStepCode(feature = selectedFeature)
        }
    }
}

@Composable
fun InteractiveStorageDiagram(feature: StorageFeature) {
    val infiniteTransition = rememberInfiniteTransition(label = "storage_pulse")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "storage_diagram_pulse"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = "STORAGE PIPELINE DATAFLOWS & TOPOLOGY MAP",
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = feature.architecture,
                fontSize = 8.sp,
                color = Color(0xFF49454F),
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val yLine = h / 2f

                    val node1X = w * 0.15f
                    val node2X = w * 0.42f
                    val node3X = w * 0.68f
                    val node4X = w * 0.90f

                    val dashPattern = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)

                    // Conduit paths
                    drawLine(
                        color = Color(0xFFCAC4D0),
                        start = Offset(node1X + 25f, yLine),
                        end = Offset(node2X - 25f, yLine),
                        strokeWidth = 2f,
                        pathEffect = dashPattern
                    )

                    drawLine(
                        color = Color(0xFFCAC4D0),
                        start = Offset(node2X + 25f, yLine),
                        end = Offset(node3X - 25f, yLine),
                        strokeWidth = 2f,
                        pathEffect = dashPattern
                    )

                    val destinationY = if (feature.id == "cdn") yLine - 20f else yLine + 20f

                    drawLine(
                        color = Color(0xFFCAC4D0),
                        start = Offset(node3X + 25f, yLine),
                        end = Offset(node4X - 20f, destinationY),
                        strokeWidth = 2f,
                        pathEffect = dashPattern
                    )

                    // Fluid transfer particles
                    val p1 = node1X + 25f + ((node2X - 25f) - (node1X + 25f)) * progress
                    drawCircle(color = Color(0xFF6750A4), radius = 4.dp.toPx(), center = Offset(p1, yLine))

                    val p2 = node2X + 25f + ((node3X - 25f) - (node2X + 25f)) * ((progress + 0.35f) % 1.0f)
                    drawCircle(color = Color(0xFF00796B), radius = 4.dp.toPx(), center = Offset(p2, yLine))

                    val p3 = node3X + 25f + ((node4X - 20f) - (node3X + 25f)) * ((progress + 0.70f) % 1.0f)
                    val pY3 = yLine + ((destinationY) - yLine) * ((progress + 0.70f) % 1.0f)
                    drawCircle(color = Color(0xFFE65100), radius = 4.dp.toPx(), center = Offset(p3, pY3))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NodePill(label = "Uploader SDK", icon = Icons.Default.Phonelink, color = Color(0xFF21005D), containerColor = Color(0xFFEADDFF))
                    NodePill(label = "Gateway Proxy", icon = Icons.Default.AltRoute, color = Color(0xFF1D1B20), containerColor = Color(0xFFE6E1E5))
                    NodePill(label = "Assembler VM", icon = Icons.Default.Verified, color = Color.White, containerColor = Color(0xFF6750A4))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        NodePill(label = "Origin Core", icon = Icons.Default.Backup, color = Color(0xFF00796B), containerColor = Color(0xFFE0F2F1))
                        NodePill(label = "Cloud CDN", icon = Icons.Default.WifiTethering, color = Color(0xFFE65100), containerColor = Color(0xFFFFF3E0))
                    }
                }
            }
        }
    }
}

@Composable
fun StorageInteractiveSandbox(feature: StorageFeature, state: InfinityState) {
    val scope = rememberCoroutineScope()
    val sandboxLogs = remember { mutableStateListOf<String>() }

    // Upload simulator states
    var selectedUploadType by remember { mutableStateOf("image") }
    var uploadProgress by remember { mutableStateOf(0f) }
    var isUploading by remember { mutableStateOf(false) }
    var uploadedFileName by remember { mutableStateOf<String?>(null) }
    var generatedThumbnailId by remember { mutableStateOf<Int?>(null) }
    val presetFiles = remember {
        listOf(
            "dashboard_screenshot.png" to "1.8 MB",
            "production_launch_teaser.mp4" to "14.2 MB",
            "annual_financial_report.pdf" to "8.4 MB"
        )
    }
    var currentPresetIndex by remember { mutableStateOf(0) }

    // Resumable uploader states
    var isResumableActive by remember { mutableStateOf(false) }
    var isResumablePaused by remember { mutableStateOf(false) }
    var resumableProgress by remember { mutableStateOf(0f) }
    var currentChunk by remember { mutableStateOf(0) }
    val totalChunks = 5
    var errorSimulatedAtChunk by remember { mutableStateOf(-1) }

    // Signed URLs states
    var expirationMinutes by remember { mutableStateOf("15") }
    var restrictionIpActive by remember { mutableStateOf(false) }
    var signedUrlResult by remember { mutableStateOf("") }
    var targetSignedFile by remember { mutableStateOf("production_launch_teaser.mp4") }
    var testRequestStatus by remember { mutableStateOf("Ready to Test") }

    // Folders and file explorer states
    val localBucketItems = remember {
        mutableStateListOf(
            StorageItem("images", "", isFolder = true, "---", "folder"),
            StorageItem("videos", "", isFolder = true, "---", "folder"),
            StorageItem("configs", "", isFolder = true, "---", "folder"),
            StorageItem("dashboard_screenshot.png", "images", isFolder = false, "1.8 MB", "image", isPublic = true),
            StorageItem("avatar_admin.jpg", "images", isFolder = false, "420 KB", "image"),
            StorageItem("promo_video.mp4", "videos", isFolder = false, "45.3 MB", "video"),
            StorageItem("production_launch_teaser.mp4", "videos", isFolder = false, "14.2 MB", "video"),
            StorageItem("app_config.json", "configs", isFolder = false, "12 KB", "doc"),
            StorageItem("index.html", "", isFolder = false, "14.5 KB", "doc", isPublic = true)
        )
    }
    var currentFolderPrefix by remember { mutableStateOf("") }
    var newFolderNameInput by remember { mutableStateOf("") }
    var showAddFolderDialog by remember { mutableStateOf(false) }

    // Permissions toggles
    var targetPermissionItemName by remember { mutableStateOf("avatar_admin.jpg") }
    var selectedPermissionType by remember { mutableStateOf("private") }
    var iamServiceAccountInput by remember { mutableStateOf("uploader-sa@infinity.iam.gserviceaccount.com") }

    // Storage Security Rules states
    var selectedRuleFileType by remember { mutableStateOf("image/png") }
    var ruleFileSizeMbInput by remember { mutableStateOf("4.2") }
    var ruleAuthContextActive by remember { mutableStateOf(true) }
    var ruleMatchVerdict by remember { mutableStateOf<Boolean?>(null) }
    var ruleVerdictLogs = remember { mutableStateListOf<String>() }

    // CDN Caching states
    var cacheHitsCount by remember { mutableStateOf(0) }
    var totalCacheFetches by remember { mutableStateOf(0) }
    var cdnFetchLatencyMs by remember { mutableStateOf(0) }
    var latestFetchOriginType by remember { mutableStateOf("") }

    LaunchedEffect(feature.id) {
        sandboxLogs.clear()
        sandboxLogs.add("[STORAGE] Bound subsystem simulator to module: ${feature.title}")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "SANDBOX INTERACTIVE TERMINAL",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Trigger real-time object manipulation, verify security rules, or model network sync.",
                fontSize = 8.sp,
                color = Color(0xFF49454F)
            )

            Spacer(modifier = Modifier.height(10.dp))

            when (feature.id) {
                "upload" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "High-Speed Media Multipart Ingestion",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D)
                            )

                            // Select media type
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(
                                    onClick = { selectedUploadType = "image" },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selectedUploadType == "image") Color(0xFF6750A4) else Color(0xFFF3EDF7),
                                        contentColor = if (selectedUploadType == "image") Color.White else Color(0xFF49454F)
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(24.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Text("Image", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { selectedUploadType = "video" },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selectedUploadType == "video") Color(0xFF6750A4) else Color(0xFFF3EDF7),
                                        contentColor = if (selectedUploadType == "video") Color.White else Color(0xFF49454F)
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(24.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Text("Video", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Presets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val activePreset = presetFiles[currentPresetIndex]
                            Text(
                                text = "Preset file: ${activePreset.first} (${activePreset.second})",
                                fontSize = 8.5.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF00796B),
                                modifier = Modifier.weight(1f)
                            )

                            Button(
                                onClick = {
                                    currentPresetIndex = (currentPresetIndex + 1) % presetFiles.size
                                    uploadedFileName = null
                                    generatedThumbnailId = null
                                    uploadProgress = 0f
                                },
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.height(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF625B71)),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text("CYCLE FILE", fontSize = 8.sp)
                            }
                        }

                        // Progress Indicator
                        if (isUploading) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                LinearProgressIndicator(
                                    progress = { uploadProgress },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                    color = Color(0xFF6750A4),
                                    trackColor = Color(0xFFE6E1E5)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Uploading parts in streams...", fontSize = 7.5.sp, color = Color(0xFF49454F))
                                    Text(text = "${(uploadProgress * 100).toInt()}%", fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else if (uploadedFileName != null) {
                            // Display Result with Thumbnail
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                border = BorderStroke(1.dp, Color(0xFF81C784)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Custom visual representation of a dynamic Thumbnail
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .background(Color.White, shape = RoundedCornerShape(4.dp))
                                            .border(1.dp, Color(0xFFC8E6C9), shape = RoundedCornerShape(4.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (selectedUploadType == "image") Icons.Default.Image else Icons.Default.Movie,
                                            contentDescription = "thumb",
                                            tint = Color(0xFF2E7D32),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = "UPLOAD SUCCESSFUL", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                        Text(
                                            text = uploadedFileName ?: "",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "EXIF Metadata parsed. Thumbnail generated automatically (ID: tx_thumb_${generatedThumbnailId}).",
                                            fontSize = 7.5.sp,
                                            color = Color(0xFF49454F)
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (!isUploading) {
                                    scope.launch {
                                        isUploading = true
                                        uploadedFileName = null
                                        generatedThumbnailId = null
                                        uploadProgress = 0f
                                        sandboxLogs.add("[UPLOAD] Spawning binary multipart writer for preset: ${presetFiles[currentPresetIndex].first}")
                                        
                                        while (uploadProgress < 1.0f) {
                                            delay(150)
                                            uploadProgress += 0.1f
                                        }
                                        
                                        isUploading = false
                                        uploadedFileName = presetFiles[currentPresetIndex].first
                                        generatedThumbnailId = Random.nextInt(1000, 9999)
                                        
                                        // Insert into file browser items
                                        val extension = uploadedFileName!!.substringAfterLast(".")
                                        val category = if (extension in listOf("png", "jpg")) "images" else "videos"
                                        val itemType = if (extension in listOf("png", "jpg")) "image" else "video"
                                        
                                        localBucketItems.add(
                                            StorageItem(
                                                name = uploadedFileName!!,
                                                parentFolder = category,
                                                isFolder = false,
                                                sizeString = presetFiles[currentPresetIndex].second,
                                                type = itemType
                                            )
                                        )

                                        sandboxLogs.add("[UPLOAD] Complete. Key '${category}/${uploadedFileName}' saved to primary namespace block.")
                                        state.addLog("Storage Ingest Complete: ${uploadedFileName}")
                                    }
                                }
                            },
                            enabled = !isUploading,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Text("COMMENCE HIGH-SPEED UPLOAD", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                "resumable" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Resumable Upload & Session State Machine",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D)
                            )
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Checkbox(
                                    checked = errorSimulatedAtChunk >= 0,
                                    onCheckedChange = { checked ->
                                        errorSimulatedAtChunk = if (checked) 2 else -1
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Simulate Error at Chunk 3", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Text(
                            text = "A 250MB large video payload split into 5 dynamic chunks (50MB each). Pause at any interval to test connection survival.",
                            fontSize = 8.sp,
                            color = Color(0xFF49454F)
                        )

                        // Multipart chunk visualization
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            repeat(totalChunks) { index ->
                                val chunkStateColor = when {
                                    currentChunk > index -> Color(0xFF2E7D32) // Complete
                                    currentChunk == index && isResumableActive && !isResumablePaused -> Color(0xFFE65100) // In progress
                                    currentChunk == index && isResumablePaused -> Color(0xFFC62828) // Paused/Error
                                    else -> Color(0xFFE0E0E0) // Pending
                                }
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp),
                                    colors = CardDefaults.cardColors(containerColor = chunkStateColor)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(text = "PART ${index + 1}", fontSize = 7.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = if (currentChunk > index) "DONE" else if (currentChunk == index && isResumableActive) "LOAD" else "WAIT",
                                            fontSize = 7.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        // Resumable progress numeric
                        LinearProgressIndicator(
                            progress = { resumableProgress },
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                            color = Color(0xFF2E7D32),
                            trackColor = Color(0xFFE0E0E0)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Current upload status: " + if (isResumableActive) {
                                    if (isResumablePaused) "PAUSED AT CHUNK ${currentChunk + 1}" else "UPLOADING CHUNK ${currentChunk + 1}..."
                                } else if (resumableProgress >= 1f) "SUCCESSFULLY COMMITTED" else "IDLE",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isResumablePaused) Color.Red else Color(0xFF00796B)
                            )
                            Text(text = "${(resumableProgress * 100).toInt()}%", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        if (!isResumableActive) {
                                            isResumableActive = true
                                            isResumablePaused = false
                                            resumableProgress = 0f
                                            currentChunk = 0
                                            sandboxLogs.add("[RESUMABLE] Initiating resumable session. Handshake ID: hs_ses_${Random.nextInt(1000, 9999)}")
                                        } else {
                                            isResumablePaused = false
                                            sandboxLogs.add("[RESUMABLE] Resumed from part chunk ${currentChunk + 1}")
                                        }

                                        while (isResumableActive && !isResumablePaused && currentChunk < totalChunks) {
                                            // Check error simulation
                                            if (currentChunk == errorSimulatedAtChunk) {
                                                isResumablePaused = true
                                                sandboxLogs.add("[ERROR] Simulated Connection Lost at Chunk ${currentChunk + 1}!")
                                                state.addLog("Upload Error: Connection lost. Session saved.")
                                                errorSimulatedAtChunk = -1 // Clear error trigger
                                                break
                                            }

                                            delay(1000)
                                            if (!isResumablePaused) {
                                                currentChunk++
                                                resumableProgress = (currentChunk.toFloat() / totalChunks.toFloat())
                                                sandboxLogs.add("[RESUMABLE] Chunk ${currentChunk} committed successfully.")
                                            }
                                        }

                                        if (currentChunk >= totalChunks) {
                                            isResumableActive = false
                                            sandboxLogs.add("[RESUMABLE] Combined and committed all parts successfully.")
                                            state.addLog("Resumable Upload Complete: large_video_payload.mp4")
                                        }
                                    }
                                },
                                enabled = !isResumableActive || isResumablePaused,
                                modifier = Modifier.weight(1f).height(32.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(if (isResumablePaused) "RESUME" else "START RESUMABLE", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    isResumablePaused = true
                                    sandboxLogs.add("[PAUSED] Resumable upload halted. Chunk state conserved at part index: $currentChunk")
                                },
                                enabled = isResumableActive && !isResumablePaused,
                                modifier = Modifier.weight(1f).height(32.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("PAUSE", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                "signed_urls" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "HMAC-SHA256 Cryptographic URL Signing Engine",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OutlinedTextField(
                                value = expirationMinutes,
                                onValueChange = { expirationMinutes = it },
                                label = { Text("Expires (min)", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 9.5.sp, fontFamily = FontFamily.Monospace),
                                singleLine = true,
                                modifier = Modifier.weight(1f).height(44.dp)
                            )

                            OutlinedTextField(
                                value = targetSignedFile,
                                onValueChange = { targetSignedFile = it },
                                label = { Text("Target Resource", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 9.5.sp, fontFamily = FontFamily.Monospace),
                                singleLine = true,
                                modifier = Modifier.weight(2f).height(44.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = restrictionIpActive,
                                onCheckedChange = { restrictionIpActive = it },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Restrict to Client IP (192.168.1.1)", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val expVal = expirationMinutes.toIntOrNull() ?: 15
                                val signature = "8f3e82ab2e" + Random.nextInt(100000, 999999) + "f28e21"
                                val ipSuffix = if (restrictionIpActive) "&ip=192.168.1.1" else ""
                                signedUrlResult = "https://storage.infinity.sh/b/bucket-01/o/$targetSignedFile?GoogleAccessId=sa-signer@infinity.iam.gserviceaccount.com&Expires=${expVal * 60}&Signature=$signature$ipSuffix"
                                sandboxLogs.add("[SIGN] Generated signed URL. Access token is set to expire in $expVal minutes.")
                                state.addLog("Signed URL Generated: $targetSignedFile")
                                testRequestStatus = "Ready to Test"
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Text("GENERATE SIGNED URL", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }

                        if (signedUrlResult.isNotEmpty()) {
                            SelectionContainer {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                                    border = BorderStroke(1.dp, Color(0xFFD0BCFF))
                                ) {
                                    Column(modifier = Modifier.padding(6.dp)) {
                                        Text(text = "SIGNED ACCESS URL", fontSize = 7.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                                        Text(
                                            text = signedUrlResult,
                                            fontSize = 7.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            lineHeight = 9.sp,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            // Test Endpoint Call Sandbox
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Row(
                                    modifier = Modifier.padding(6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = "HTTP CLIENT TESTING SANDBOX", fontSize = 7.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF49454F))
                                        Text(text = "Status: $testRequestStatus", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = if (testRequestStatus.contains("200")) Color(0xFF2E7D32) else if (testRequestStatus.contains("403")) Color.Red else Color.Gray)
                                    }

                                    Button(
                                        onClick = {
                                            scope.launch {
                                                testRequestStatus = "FETCHING..."
                                                delay(1200)
                                                testRequestStatus = if (restrictionIpActive) {
                                                    "403 FORBIDDEN - IP verification mismatch"
                                                } else {
                                                    "200 OK - Bytes stream initiated successfully"
                                                }
                                                sandboxLogs.add("[HTTP] GET Request sent to signed URL. Result: $testRequestStatus")
                                            }
                                        },
                                        modifier = Modifier.height(26.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        shape = RoundedCornerShape(4.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B))
                                    ) {
                                        Text("TEST HTTP REQUEST", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                "folders" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Virtual Namespace File Explorer",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D)
                            )

                            Button(
                                onClick = { showAddFolderDialog = true },
                                modifier = Modifier.height(24.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(Icons.Default.CreateNewFolder, contentDescription = "add", modifier = Modifier.size(10.dp))
                                    Text("NEW DIR", fontSize = 8.sp)
                                }
                            }
                        }

                        // Path trace navigation bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF3EDF7))
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "BUCKET: bucket-01 / " + if (currentFolderPrefix.isEmpty()) "" else "$currentFolderPrefix /",
                                fontSize = 8.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D)
                            )

                            if (currentFolderPrefix.isNotEmpty()) {
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = "[UP DIR]",
                                    fontSize = 8.sp,
                                    color = Color(0xFF6750A4),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        currentFolderPrefix = ""
                                    }
                                )
                            }
                        }

                        // Explorations grid
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                            border = BorderStroke(1.dp, Color(0xFFCAC4D0))
                        ) {
                            val filtered = localBucketItems.filter { it.parentFolder == currentFolderPrefix }
                            if (filtered.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("This directory is empty.", fontSize = 8.5.sp, color = Color.Gray)
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.padding(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(filtered) { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    if (item.isFolder) {
                                                        currentFolderPrefix = item.name
                                                    }
                                                }
                                                .padding(vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (item.isFolder) Icons.Default.Folder else if (item.type == "image") Icons.Default.Image else if (item.type == "video") Icons.Default.Movie else Icons.Default.InsertDriveFile,
                                                contentDescription = "type",
                                                tint = if (item.isFolder) Color(0xFF6750A4) else Color(0xFF49454F),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = item.name,
                                                fontSize = 9.sp,
                                                fontWeight = if (item.isFolder) FontWeight.Bold else FontWeight.Normal,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = item.sizeString,
                                                fontSize = 8.sp,
                                                color = Color.Gray,
                                                modifier = Modifier.padding(horizontal = 6.dp)
                                            )
                                            if (!item.isFolder) {
                                                IconButton(
                                                    onClick = {
                                                        localBucketItems.remove(item)
                                                        sandboxLogs.add("[DELETE] Erased object record: ${item.name}")
                                                    },
                                                    modifier = Modifier.size(18.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "del", tint = Color.Red, modifier = Modifier.size(12.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Add Folder Modal Dialog Simulator
                        if (showAddFolderDialog) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFFFF3E0))
                                    .padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                OutlinedTextField(
                                    value = newFolderNameInput,
                                    onValueChange = { newFolderNameInput = it },
                                    label = { Text("New Directory Name", fontSize = 8.sp) },
                                    textStyle = TextStyle(fontSize = 9.sp),
                                    modifier = Modifier.weight(1.2f).height(42.dp)
                                )

                                Button(
                                    onClick = {
                                        if (newFolderNameInput.isNotEmpty()) {
                                            localBucketItems.add(StorageItem(newFolderNameInput, currentFolderPrefix, isFolder = true, "---", "folder"))
                                            sandboxLogs.add("[FS] Created directory hierarchy node: $newFolderNameInput")
                                            newFolderNameInput = ""
                                            showAddFolderDialog = false
                                        }
                                    },
                                    modifier = Modifier.height(30.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Text("CREATE", fontSize = 8.sp)
                                }

                                Button(
                                    onClick = { showAddFolderDialog = false },
                                    modifier = Modifier.height(30.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Text("CANCEL", fontSize = 8.sp)
                                }
                            }
                        }
                    }
                }

                "permissions" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Bucket Policies, IAM Roles & ACL Settings",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Target object:", fontSize = 8.5.sp, modifier = Modifier.weight(1f))
                            
                            // Simple spinner selection for file
                            Box(modifier = Modifier.weight(2f)) {
                                Button(
                                    onClick = {
                                        val idx = Random.nextInt(localBucketItems.size)
                                        targetPermissionItemName = localBucketItems[idx].name
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3EDF7), contentColor = Color(0xFF21005D)),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth().height(28.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = targetPermissionItemName, fontSize = 8.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = "drop", modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }

                        // State selection (Public vs Private)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = selectedPermissionType == "private",
                                    onClick = { selectedPermissionType = "private" },
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("Private (IAM Only)", fontSize = 8.5.sp)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = selectedPermissionType == "public",
                                    onClick = { selectedPermissionType = "public" },
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("Public (Anyone Read)", fontSize = 8.5.sp)
                            }
                        }

                        OutlinedTextField(
                            value = iamServiceAccountInput,
                            onValueChange = { iamServiceAccountInput = it },
                            label = { Text("Bound IAM Service Account Principal", fontSize = 8.sp) },
                            textStyle = TextStyle(fontSize = 9.5.sp, fontFamily = FontFamily.Monospace),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        )

                        Button(
                            onClick = {
                                // Find item and update isPublic field
                                val index = localBucketItems.indexOfFirst { it.name == targetPermissionItemName }
                                if (index >= 0) {
                                    val item = localBucketItems[index]
                                    localBucketItems[index] = item.copy(
                                        isPublic = selectedPermissionType == "public"
                                    )
                                    sandboxLogs.add("[ACL] Re-evaluated policy for '${item.name}'. Assigned principal Role: StorageObjectAdmin to $iamServiceAccountInput. PublicAccess=${selectedPermissionType == "public"}")
                                    state.addLog("ACL Changed: ${item.name} is now ${selectedPermissionType}")
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Text("APPLY PERMISSION BINDINGS", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                "cdn" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Anycast Global CDN Edge Cache Sync Engine",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            MetricCard(
                                title = "CDN CACHE HIT RATIO",
                                value = if (totalCacheFetches > 0) "${(cacheHitsCount * 100 / totalCacheFetches)}%" else "92.4%",
                                color = Color(0xFF00796B),
                                modifier = Modifier.weight(1f)
                            )

                            MetricCard(
                                title = "EDGE LATENCY AVG",
                                value = if (totalCacheFetches > 0) "${cdnFetchLatencyMs} ms" else "12 ms",
                                color = if (cdnFetchLatencyMs > 100) Color.Red else Color(0xFF2E7D32),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Visual Edge nodes map
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .background(Color(0xFFF9F9F9))
                                .border(1.dp, Color(0xFFCAC4D0), shape = RoundedCornerShape(8.dp))
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Computer, contentDescription = "client", tint = Color(0xFF6750A4), modifier = Modifier.size(16.dp))
                                    Text("Client", fontSize = 7.sp)
                                }
                                Icon(Icons.Default.ArrowForward, contentDescription = "con", tint = Color.Gray, modifier = Modifier.size(12.dp))
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.WifiTethering,
                                        contentDescription = "edge",
                                        tint = if (latestFetchOriginType == "CDN Edge Cache Hit") Color(0xFF2E7D32) else Color.Gray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text("CDN Edge", fontSize = 7.sp)
                                }
                                Icon(Icons.Default.ArrowForward, contentDescription = "con", tint = Color.Gray, modifier = Modifier.size(12.dp))
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.CloudQueue,
                                        contentDescription = "origin",
                                        tint = if (latestFetchOriginType == "Origin Pull") Color(0xFFE65100) else Color.Gray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text("Origin Storage", fontSize = 7.sp)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Button(
                                onClick = {
                                    totalCacheFetches++
                                    // 80% Cache Hit
                                    val isHit = Random.nextFloat() < 0.8f
                                    if (isHit) {
                                        cacheHitsCount++
                                        cdnFetchLatencyMs = Random.nextInt(8, 22)
                                        latestFetchOriginType = "CDN Edge Cache Hit"
                                        sandboxLogs.add("[CDN] HIT - Resolved in ${cdnFetchLatencyMs}ms at London Edge Node.")
                                    } else {
                                        cdnFetchLatencyMs = Random.nextInt(280, 420)
                                        latestFetchOriginType = "Origin Pull"
                                        sandboxLogs.add("[CDN] MISS - Forwarded to central us-east1 origin. Latency: ${cdnFetchLatencyMs}ms.")
                                    }
                                },
                                modifier = Modifier.weight(1.2f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                            ) {
                                Text("REQUEST CONTENT", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    cacheHitsCount = 0
                                    totalCacheFetches = 0
                                    cdnFetchLatencyMs = 0
                                    latestFetchOriginType = ""
                                    sandboxLogs.add("[CDN] CDN Cache purged globally across 42 POPs. Next query will force origin-pull sync.")
                                    state.addLog("CDN Cache Cleared")
                                },
                                modifier = Modifier.weight(0.8f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCAC4D0), contentColor = Color(0xFF1D1B20))
                            ) {
                                Text("PURGE CDN", fontSize = 9.sp)
                            }
                        }
                    }
                }

                "rules" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Path-Based Security Storage Rules VM",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )

                        // STORAGE RULES CODE FIELD
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF3EDF7))
                                .padding(6.dp)
                                .clip(RoundedCornerShape(6.dp))
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = Color(0xFF6750A4), fontWeight = FontWeight.Bold)) {
                                        append("service ")
                                    }
                                    append("infinity.storage {\n")
                                    withStyle(SpanStyle(color = Color(0xFF00796B), fontWeight = FontWeight.Bold)) {
                                        append("  match ")
                                    }
                                    append("/b/{bucket}/o {\n")
                                    withStyle(SpanStyle(color = Color(0xFF00796B), fontWeight = FontWeight.Bold)) {
                                        append("    match ")
                                    }
                                    append("/images/{allPaths=**} {\n")
                                    withStyle(SpanStyle(color = Color(0xFFC62828), fontWeight = FontWeight.Bold)) {
                                        append("      allow write: ")
                                    }
                                    append("if request.resource.size < 5 * 1024 * 1024 \n")
                                    append("                   && request.resource.contentType.matches('image/.*');\n")
                                    withStyle(SpanStyle(color = Color(0xFF00796B), fontWeight = FontWeight.Bold)) {
                                        append("    }\n    match ")
                                    }
                                    append("/secure/{allPaths=**} {\n")
                                    withStyle(SpanStyle(color = Color(0xFFC62828), fontWeight = FontWeight.Bold)) {
                                        append("      allow read: ")
                                    }
                                    append("if request.auth != null;\n    }\n  }\n}")
                                },
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 10.sp
                            )
                        }

                        // Sandbox Rule evaluation parameters
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = ruleFileSizeMbInput,
                                onValueChange = { ruleFileSizeMbInput = it },
                                label = { Text("File Size (MB)", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                                singleLine = true,
                                modifier = Modifier.weight(1f).height(42.dp)
                            )

                            // Type Selector
                            Box(modifier = Modifier.weight(1.5f)) {
                                Button(
                                    onClick = {
                                        selectedRuleFileType = if (selectedRuleFileType == "image/png") "video/mp4" else "image/png"
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF1D1B20)),
                                    border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth().height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Text(text = "Mime: $selectedRuleFileType", fontSize = 8.sp)
                                }
                            }

                            Row(
                                modifier = Modifier.weight(1.2f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = ruleAuthContextActive,
                                    onCheckedChange = { ruleAuthContextActive = it },
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Auth Token", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = {
                                ruleVerdictLogs.clear()
                                ruleVerdictLogs.add("[EVAL] Parsing security storage.rules AST schema...")
                                
                                val sizeMb = ruleFileSizeMbInput.toFloatOrNull() ?: 1.0f
                                val sizeBytes = sizeMb * 1024 * 1024
                                val limitBytes = 5 * 1024 * 1024

                                scope.launch {
                                    delay(500)
                                    ruleVerdictLogs.add("[AST] Checking match: /images/{allPaths=**}")
                                    delay(400)
                                    
                                    val isMimeOk = selectedRuleFileType.startsWith("image/")
                                    ruleVerdictLogs.add("[EVAL] ContentType matches 'image/.*': $isMimeOk ($selectedRuleFileType)")
                                    
                                    val isSizeOk = sizeBytes < limitBytes
                                    ruleVerdictLogs.add("[EVAL] Size constraint size < 5MB: $isSizeOk (${sizeMb}MB)")

                                    val allowed = isMimeOk && isSizeOk
                                    ruleMatchVerdict = allowed
                                    
                                    if (allowed) {
                                        ruleVerdictLogs.add("[VERDICT] VERIFICATION PASSED. WRITE ALLOWED.")
                                        state.addLog("Storage rules verification: SUCCESS")
                                    } else {
                                        ruleVerdictLogs.add("[VERDICT] POLICY VIOLATION. WRITE REJECTED.")
                                        state.addLog("Storage rules verification: BLOCKED")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Text("RUN RULES RESOLUTION ENGINE", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }

                        if (ruleVerdictLogs.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(75.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                                border = BorderStroke(1.dp, Color.Black)
                            ) {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    items(ruleVerdictLogs) { log ->
                                        Text(
                                            text = log,
                                            fontSize = 7.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = if (log.contains("ALLOWED")) Color(0xFF4CAF50) else if (log.contains("REJECTED")) Color(0xFFF44336) else Color(0xFFE0E0E0)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Subsystem Simulation Log Output console
            Text(
                text = "SANDBOX EVENT BROADSHEET LOGS",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF49454F)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF21005D)),
                border = BorderStroke(1.dp, Color(0xFFD0BCFF))
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(sandboxLogs.reversed()) { log ->
                        Text(
                            text = log,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFEADDFF)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StorageServiceStepCode(feature: StorageFeature) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PRODUCTION STORAGE CONTROLLER API SPECS",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFBB86FC)
                )
                Text(
                    text = "Go / Proto / REST",
                    fontSize = 7.5.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            SelectionContainer {
                Text(
                    text = getStorageCodeSnippet(feature.id),
                    fontSize = 7.5.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFE0E0E0),
                    lineHeight = 10.sp
                )
            }
        }
    }
}

fun getStorageCodeSnippet(featureId: String): String {
    return when (featureId) {
        "upload" -> """
// Go REST API Controller - Multipart Ingestion handler
package controller

import (
    "github.com/gin-gonic/gin"
    "github.com/infinity/storage/engine"
    "net/http"
)

func HandleMultipartUpload(c *gin.Context) {
    file, header, err := c.Request.FormFile("media_payload")
    if err != nil {
        c.JSON(400, gin.H{"error": "Invalid form field payload"})
        return
    }
    defer file.Close()

    // Stream directly into internal Upload Ingest Service
    meta, err := engine.DefaultUploader.Ingest(c.Request.Context(), file, header.Size)
    if err != nil {
        c.JSON(500, gin.H{"error": "Failed to store media parts: " + err.Error()})
        return
    }

    // Auto-generate thumbnails & EXIF asynchronously
    go engine.DefaultUploader.GeneratePreviews(meta.ID)

    c.JSON(200, gin.H{
        "status": "COMPLETED",
        "object_id": meta.ID,
        "thumbnail_url": meta.ThumbUrl,
    })
}
        """.trimIndent()

        "resumable" -> """
// protobuf API - Resumable Storage Sync Protocol
syntax = "proto3";
package storage.v1;

service ResumableSyncService {
    rpc InitiateResumableSession(InitiateRequest) returns (InitiateResponse);
    rpc StreamUploadPart(stream PartChunkPayload) returns (PartChunkResponse);
    rpc FinalizeUploadSession(FinalizeRequest) returns (FinalizeResponse);
}

message InitiateRequest {
    string bucket_id = 1;
    string file_name = 2;
    int64 total_size_bytes = 3;
    string content_type = 4;
}

message InitiateResponse {
    string upload_session_token = 1;
    int32 chunk_size_limit_bytes = 2;
}

message PartChunkPayload {
    string upload_session_token = 1;
    int32 part_number = 2;
    bytes chunk_binary = 3;
    string hmac_sha256 = 4;
}

message PartChunkResponse {
    int32 last_committed_part = 1;
    bool sync_healthy = 2;
}
        """.trimIndent()

        "signed_urls" -> """
// Go Secure HMAC Key URL Generator
package engine

import (
    "crypto/hmac"
    "crypto/sha256"
    "fmt"
    "time"
)

func GenerateSignedURL(bucket, objectKey string, expires Duration, saKey []byte) string {
    expirationTime := time.Now().Add(expires).Unix()
    signaturePayload := fmt.Sprintf("GET\n%d\n/%s/%s", expirationTime, bucket, objectKey)

    mac := hmac.New(sha256.New, saKey)
    mac.Write([]byte(signaturePayload))
    signature := fmt.Sprintf("%x", mac.Sum(nil))

    return fmt.Sprintf(
        "https://storage.infinity.sh/b/%s/o/%s?Expires=%d&Signature=%s",
        bucket, objectKey, expirationTime, signature,
    )
}
        """.trimIndent()

        "folders" -> """
// Storage Indexing engine - Trie/Prefix directory nodes
package index

type StorageNode struct {
    Name       string
    IsFolder   bool
    Size       int64
    Children   map[string]*StorageNode
}

func (tree *StorageNode) InsertObject(parts []string, size int64) {
    if len(parts) == 0 {
        return
    }
    
    currentPart := parts[0]
    child, exists := tree.Children[currentPart]
    if !exists {
        child = &StorageNode{
            Name:     currentPart,
            IsFolder: len(parts) > 1,
            Children: make(map[string]*StorageNode),
        }
        tree.Children[currentPart] = child
    }

    if len(parts) == 1 {
        child.Size = size
    } else {
        child.InsertObject(parts[1:], size)
    }
}
        """.trimIndent()

        "permissions" -> """
// Storage IAM Filter policy evaluator
package auth

type StoragePolicy struct {
    Bucket      string   `json:"bucket"`
    Principal   string   `json:"principal"`
    Roles       []string `json:"roles"` // e.g. "StorageReader", "StorageWriter"
}

func EvaluateIAM(bucket string, identity Identity, requiredRole string) bool {
    policies := LoadBucketIAM(bucket)
    for _, policy := range policies {
        if policy.Principal == identity.Email || policy.Principal == "*" {
            for _, role := range policy.Roles {
                if role == requiredRole || role == "StorageAdmin" {
                    return true
                }
            }
        }
    }
    return false
}
        """.trimIndent()

        "cdn" -> """
// Cloud CDN caching proxy invalidation pipeline
package cdn

import (
    "context"
    "github.com/infinity/edge"
)

func PurgeCDNCache(ctx context.Context, bucketName string, key string) error {
    edgeClient := edge.NewGlobalPOPManager()
    
    // Broadcast invalidation across global edge locations
    payload := edge.InvalidatePayload{
        Path:   "/b/" + bucketName + "/o/" + key,
        Scope:  "GLOBAL_ANYCAST_POPS",
    }
    
    return edgeClient.BroadcastPurge(ctx, payload)
}
        """.trimIndent()

        "rules" -> """
// Storage rules AST evaluation VM block
package rules

type StorageRuleEvaluator struct {
    RulesText string
}

func (re *StorageRuleEvaluator) Evaluate(ctx RequestContext, fileInfo FileMetadata) bool {
    // 1. Check path matches
    if !re.MatchesPath(ctx.Path) {
        return false
    }
    
    // 2. Validate file type and size constraints
    if ctx.Method == "WRITE" {
        if fileInfo.Size > 5*1024*1024 && re.IsImageFolder(ctx.Path) {
            return false // Violates max 5MB image limit
        }
    }
    
    return true
}
        """.trimIndent()

        else -> ""
    }
}

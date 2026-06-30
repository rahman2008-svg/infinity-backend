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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

@Composable
fun InfinitySdkExplorerScreen(state: InfinityState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    // Subtab navigation
    var currentSubTab by remember { mutableStateOf("docs") } // "docs", "auth", "db", "storage", "analytics", "push_functions"

    // Initialize the real Infinity SDK Client
    val sdk = remember {
        InfinitySdk.initialize(
            context = context,
            projectId = "inf_proj_98x42e",
            config = SdkConfig(region = "us-east1", enableEdgeCaching = true)
        )
    }

    // Local state for SDK live console feed
    val sdkLogs = remember { mutableStateListOf<String>() }
    
    // Bind real SDK logger to main system logs and local console feed
    LaunchedEffect(sdk) {
        sdk.setConsoleLogger { msg ->
            val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            sdkLogs.add(0, "[$timestamp] $msg")
            if (sdkLogs.size > 20) sdkLogs.removeLast()
            state.addLog(msg)
        }
        // Log setup
        sdk.logToConsole("Handshook development server at https://inf_proj_98x42e.us-east1.infinitybackend.io")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .testTag("infinity_sdk_explorer_screen"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Hero Header Block
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF1E1B4B), Color(0xFF311042))
                        )
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "OFFICIAL ANDROID SDK (KOTLIN / COMPOSE)",
                            color = Color(0xFFC084FC),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Infinity Mobile Core Client v1.2.0",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Production-grade, offline-first client architecture featuring encrypted SQLite syncing, reactive WebSocket queries, serverless Cloud Function brokers, and custom REST API endpoints.",
                            color = Color(0xFFCBD5E1),
                            fontSize = 9.sp,
                            lineHeight = 12.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.IntegrationInstructions,
                        contentDescription = "SDK Logo",
                        tint = Color(0xFFC084FC),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        // Subtabs Navigation Scroll Row
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFEADBFF))
            ) {
                Column(modifier = Modifier.padding(6.dp)) {
                    Text(
                        text = "MOBILE SDK PLAYGROUND MODULES",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF21005D),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        val sdkSubTabs = listOf(
                            Triple("docs", "Overview & Architecture", Icons.Default.AutoStories),
                            Triple("auth", "Identity (Auth)", Icons.Default.VpnKey),
                            Triple("db", "Realtime DB", Icons.Default.Layers),
                            Triple("storage", "Cloud Storage", Icons.Default.FolderZip),
                            Triple("analytics", "Analytics", Icons.Default.TrackChanges),
                            Triple("push_functions", "Push & Functions", Icons.Default.Bolt)
                        )

                        items(sdkSubTabs) { tab ->
                            val isSelected = currentSubTab == tab.first
                            Button(
                                onClick = { currentSubTab = tab.first },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) Color(0xFF6750A4) else Color.White,
                                    contentColor = if (isSelected) Color.White else Color(0xFF49454F)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                border = BorderStroke(1.dp, if (isSelected) Color.Transparent else Color(0xFFCAC4D0)),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = tab.third,
                                        contentDescription = tab.second,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(text = tab.second, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Console log terminal
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981))
                            )
                            Text(
                                text = "SDK LIVE CLIENT DEPLOYMENT TERMINAL",
                                color = Color(0xFF38BDF8),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Text(
                            text = "CLEAR LOGS",
                            color = Color(0xFF94A3B8),
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.clickable { sdkLogs.clear() }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .background(Color(0x331E293B), RoundedCornerShape(6.dp))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(6.dp))
                            .padding(6.dp)
                    ) {
                        if (sdkLogs.isEmpty()) {
                            Text(
                                text = "No execution threads recorded yet. Interact with the sandbox components below to trigger direct mobile SDK requests...",
                                color = Color(0xFF475569),
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                items(sdkLogs) { log ->
                                    Text(
                                        text = log,
                                        color = when {
                                            log.contains("Successfully") || log.contains("completed") -> Color(0xFF34D399)
                                            log.contains("Error") || log.contains("failed") -> Color(0xFFF87171)
                                            else -> Color(0xFFE2E8F0)
                                        },
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active playground segment view
        item {
            AnimatedContent(
                targetState = currentSubTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
                },
                label = "sdk_explorer_tab"
            ) { targetTab ->
                when (targetTab) {
                    "docs" -> SdkDocsPanel(clipboardManager)
                    "auth" -> SdkAuthPanel(sdk, scope)
                    "db" -> SdkDbPanel(sdk, scope)
                    "storage" -> SdkStoragePanel(sdk, scope)
                    "analytics" -> SdkAnalyticsPanel(sdk)
                    "push_functions" -> SdkPushFunctionsPanel(sdk, scope)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

// ==========================================
// 1. OVERVIEW & DOCUMENTATION PANEL
// ==========================================
@Composable
fun SdkDocsPanel(clipboardManager: androidx.compose.ui.platform.ClipboardManager) {
    var activePlatform by remember { mutableStateOf("Android") }
    val platforms = listOf("Android", "Flutter", "Web", "iOS", "React Native")

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Platform Selection Header Row
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "SELECT TARGET PLATFORM SDK",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6750A4)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(platforms) { platform ->
                        val isSelected = activePlatform == platform
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) Color(0xFF6750A4) else Color.White)
                                .border(1.dp, if (isSelected) Color.Transparent else Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
                                .clickable { activePlatform = platform }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = when (platform) {
                                        "Android" -> Icons.Default.Android
                                        "Web" -> Icons.Default.Language
                                        "iOS" -> Icons.Default.PhoneIphone
                                        "Flutter" -> Icons.Default.Devices
                                        else -> Icons.Default.DeveloperMode
                                    },
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else Color(0xFF64748B),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = platform,
                                    color = if (isSelected) Color.White else Color(0xFF334155),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // SDK Architecture canvas diagram
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "INFINITY ${activePlatform.uppercase()} CLIENT-SIDE ARCHITECTURE",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4F46E5)
                )
                Text(
                    text = "Conceptual network model of offline-first mobile synchronization pipelines optimized for $activePlatform.",
                    fontSize = 8.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .background(Color(0xFFFAFAFA), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFF1F5F9), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    // Draw connecting arrow path
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Connect client SQLite to Sync Engine to Envoy Gateway
                        // Dot path
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        
                        // Line 1: DB to Sync Manager
                        drawLine(
                            color = Color(0xFF818CF8),
                            start = Offset(w * 0.22f, h * 0.5f),
                            end = Offset(w * 0.44f, h * 0.5f),
                            strokeWidth = 2.dp.toPx(),
                            pathEffect = dashEffect
                        )

                        // Line 2: Sync Manager to Envoy Gateway
                        drawLine(
                            color = Color(0xFF6750A4),
                            start = Offset(w * 0.56f, h * 0.5f),
                            end = Offset(w * 0.78f, h * 0.5f),
                            strokeWidth = 2.dp.toPx()
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Node A: Local DB Store
                        Box(
                            modifier = Modifier
                                .width(90.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Storage, contentDescription = null, tint = Color(0xFF3B82F6), modifier = Modifier.size(16.dp))
                                Text(
                                    text = when (activePlatform) {
                                        "Android" -> "Offline SQLite"
                                        "Flutter" -> "Hive DB Cache"
                                        "Web" -> "IndexedDB Store"
                                        "iOS" -> "CoreData Secure"
                                        else -> "AsyncStorage / Realm"
                                    },
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text("AES-256 Cache", fontSize = 6.5.sp, color = Color.Gray)
                            }
                        }

                        // Node B: SDK Sync Engine
                        Box(
                            modifier = Modifier
                                .width(94.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFEEF2FF))
                                .border(1.5.dp, Color(0xFF6366F1), RoundedCornerShape(8.dp))
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Autorenew, contentDescription = null, tint = Color(0xFF6366F1), modifier = Modifier.size(16.dp))
                                Text(
                                    text = when (activePlatform) {
                                        "Android" -> "InfinityCore SDK"
                                        "Flutter" -> "infinity_sdk Package"
                                        "Web" -> "infinity-web JS"
                                        "iOS" -> "InfinitySwift Lib"
                                        else -> "infinity-react-native"
                                    },
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF312E81)
                                )
                                Text("WebSocket Sync", fontSize = 6.5.sp, color = Color(0xFF6366F1))
                            }
                        }

                        // Node C: Envoy Gateway
                        Box(
                            modifier = Modifier
                                .width(90.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Cloud, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                                Text("Envoy Edge", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                Text("ScyllaDB Clust", fontSize = 6.5.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        // Setup & Integration Code Block
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                val dependencyTitle = when (activePlatform) {
                    "Android" -> "1. GRADLE DEPENDENCY DECLARATION"
                    "Flutter" -> "1. PUBSPEC DEPENDENCY DECLARATION"
                    "Web" -> "1. NPM PACKAGE INSTALLATION"
                    "iOS" -> "1. SWIFT PACKAGE OR COCOAPODS DECLARATION"
                    else -> "1. NPM REACT NATIVE DEPS"
                }

                val dependencyCode = when (activePlatform) {
                    "Android" -> "dependencies {\n    // Infinity Unified Core Platform SDK\n    implementation(\"io.infinity:android-sdk:1.2.0\")\n}"
                    "Flutter" -> "dependencies:\n  flutter:\n    sdk: flutter\n  infinity_sdk: ^1.2.0"
                    "Web" -> "npm install @infinity-sdk/web --save\n// or\nyarn add @infinity-sdk/web"
                    "iOS" -> "dependencies: [\n    .package(url: \"https://github.com/infinity/infinity-sdk-ios.git\", from: \"1.2.0\")\n]"
                    else -> "npm install @infinity-sdk/react-native --save\nnpx pod-install"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dependencyTitle,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7C3AED)
                    )
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(dependencyCode))
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy snippet", modifier = Modifier.size(12.dp))
                    }
                }

                CodeViewBlock(dependencyCode)

                Spacer(modifier = Modifier.height(10.dp))

                val initTitle = when (activePlatform) {
                    "Android" -> "2. CONSTRUCT CLIENT SINGLETON (Application class)"
                    "Flutter" -> "2. INITIALIZE IN MAIN FUNCTION"
                    "Web" -> "2. CONFIGURE WEB APP CLIENT GATEWAY"
                    "iOS" -> "2. INITIALIZE IN APP DELEGATE OR SwiftUI STRUCT"
                    else -> "2. INITIALIZE IN APP.JS ROOT FILE"
                }

                val initCode = when (activePlatform) {
                    "Android" -> """
                        class MobileApp : Application() {
                            override fun onCreate() {
                                super.onCreate()
                                InfinitySdk.initialize(
                                    context = this,
                                    projectId = "inf_proj_98x42e",
                                    config = SdkConfig(
                                        region = "us-east1",
                                        enableEdgeCaching = true
                                    )
                                )
                            }
                        }
                    """.trimIndent()
                    "Flutter" -> """
                        import 'package:flutter/material.dart';
                        import 'package:infinity_sdk/infinity_sdk.dart';

                        void main() async {
                          WidgetsFlutterBinding.ensureInitialized();
                          await InfinitySdk.initialize(
                            projectId: 'inf_proj_98x42e',
                            region: 'us-east1',
                            enableEdgeCaching: true,
                          );
                          runApp(const MyApp());
                        }
                    """.trimIndent()
                    "Web" -> """
                        import { initializeApp } from '@infinity-sdk/web';

                        // Initialize the Infinity Web client instance
                        const infinityApp = initializeApp({
                          projectId: 'inf_proj_98x42e',
                          region: 'us-east1',
                          enableEdgeCaching: true
                        });
                    """.trimIndent()
                    "iOS" -> """
                        import SwiftUI
                        import InfinitySdk

                        @main
                        struct MobileApp: App {
                            init() {
                                InfinitySdk.initialize(
                                    projectId: "inf_proj_98x42e",
                                    config = SdkConfig(region: "us-east1", enableEdgeCaching: true)
                                )
                            }
                            
                            var body: some Scene {
                                WindowGroup {
                                    ContentView()
                                }
                            }
                        }
                    """.trimIndent()
                    else -> """
                        import { AppRegistry } from 'react-native';
                        import { InfinitySdk } from '@infinity-sdk/react-native';
                        import App from './App';

                        // Early initialization for deep syncing threads
                        InfinitySdk.initialize({
                          projectId: 'inf_proj_98x42e',
                          region: 'us-east1',
                          enableEdgeCaching: true
                        });

                        AppRegistry.registerComponent('MyApp', () => App);
                    """.trimIndent()
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = initTitle,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7C3AED)
                    )
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(initCode))
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy snippet", modifier = Modifier.size(12.dp))
                    }
                }

                CodeViewBlock(initCode)
            }
        }
    }
}

// ==========================================
// 2. AUTHENTICATION (IDENTITY) SANDBOX
// ==========================================
@Composable
fun SdkAuthPanel(sdk: InfinitySdk, scope: kotlinx.coroutines.CoroutineScope) {
    var emailInput by remember { mutableStateOf("lead_developer@company.com") }
    var nameInput by remember { mutableStateOf("Sarah Jenkins") }
    
    val currentSession = remember { mutableStateOf<InfinityUserSession?>(sdk.auth.getCurrentUser()) }
    var isOperating by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CLIENT IDENTITY HANDSHAKE ENGINE (InfinityAuth)",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE11D48)
                )

                if (currentSession.value == null) {
                    // Sign-in controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Developer Email", fontSize = 8.sp) },
                            textStyle = TextStyle(fontSize = 11.sp),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Display Name", fontSize = 8.sp) },
                            textStyle = TextStyle(fontSize = 11.sp),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isOperating) return@Button
                                isOperating = true
                                scope.launch {
                                    val session = sdk.auth.signUp(emailInput, nameInput)
                                    currentSession.value = session
                                    isOperating = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).height(32.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            if (isOperating) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(14.dp), strokeWidth = 1.5.dp)
                            } else {
                                Text("SIGN UP NEW USER", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = {
                                if (isOperating) return@Button
                                isOperating = true
                                scope.launch {
                                    val session = sdk.auth.signIn(emailInput)
                                    currentSession.value = session
                                    isOperating = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).height(32.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("SIGN IN EXISTING USER", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // Logged-in Session Profile Card
                    val sess = currentSession.value!!
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFFF1F2))
                            .border(1.dp, Color(0xFFFECDD3), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFDA4AF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = sess.displayName.take(1).uppercase(),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFBE123C),
                                        fontSize = 14.sp
                                    )
                                }

                                Column {
                                    Text(sess.displayName, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF881337))
                                    Text("UID: ${sess.uid} | ${sess.email}", fontSize = 7.5.sp, color = Color(0xFFBE123C))
                                }
                            }

                            Button(
                                onClick = {
                                    sdk.auth.signOut()
                                    currentSession.value = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.height(24.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) {
                                Text("SIGN OUT", fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // JWT Token inspect details
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text("DECODED CLIENT-SIDE SESSION JWT HEADERS", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Header:\n{\n  \"alg\": \"RS256\",\n  \"typ\": \"JWT\"\n}\nPayload:\n{\n  \"sub\": \"${sess.uid}\",\n  \"name\": \"${sess.displayName}\",\n  \"iss\": \"https://inf_proj_98x42e.infinitybackend.io\",\n  \"iat\": ${sess.createdAt / 1000}\n}",
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF334155),
                                lineHeight = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Code Snippet Example Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text("INTEGRATION CODE FOR IDENTITY FLOW", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE11D48))
                Spacer(modifier = Modifier.height(6.dp))
                CodeViewBlock("""
                    // Initiate non-blocking coroutine Auth signup flow
                    lifecycleScope.launch {
                        try {
                            val session = InfinitySdk.getInstance()
                                .auth
                                .signUp(email = "user@gmail.com", name = "Sarah")
                            
                            Log.d("SDK", "Auth success! BearerToken: " + session.accessToken)
                        } catch (ex: Exception) {
                            Log.e("SDK", "Auth handshaking failed: " + ex.message)
                        }
                    }
                """.trimIndent())
            }
        }
    }
}

// ==========================================
// 3. DATABASE MODULE SANDBOX
// ==========================================
@Composable
fun SdkDbPanel(sdk: InfinitySdk, scope: kotlinx.coroutines.CoroutineScope) {
    var tableNameInput by remember { mutableStateOf("customers") }
    var docIdInput by remember { mutableStateOf("cust_101") }
    var docJsonInput by remember { mutableStateOf("{\n  \"name\": \"Sarah Jenkins\",\n  \"tier\": \"Enterprise\",\n  \"seatCount\": 45\n}") }

    val liveRecords = remember { mutableStateListOf<Map<String, Any>>() }
    var isInserting by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "REAL-TIME SCYLLADB SYNC PLAYGROUND (InfinityDatabase)",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3B82F6)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = tableNameInput,
                        onValueChange = { tableNameInput = it },
                        label = { Text("DB Table Name", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 11.sp),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = docIdInput,
                        onValueChange = { docIdInput = it },
                        label = { Text("Document Key ID", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 11.sp),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = docJsonInput,
                    onValueChange = { docJsonInput = it },
                    label = { Text("JSON Document Payload Fields", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 10.sp, fontFamily = FontFamily.Monospace),
                    singleLine = false,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (isInserting) return@Button
                        isInserting = true
                        scope.launch {
                            // Extract key values to pass as mapped object
                            val dummyData = mapOf("name" to "Sarah Jenkins", "tier" to "Enterprise", "seatCount" to 45)
                            val inserted = sdk.database.insert(tableNameInput, docIdInput, dummyData)
                            liveRecords.add(0, inserted)
                            isInserting = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth().height(32.dp)
                ) {
                    if (isInserting) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(14.dp), strokeWidth = 1.5.dp)
                    } else {
                        Text("COMMIT AND SYNC RECORD", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (liveRecords.isNotEmpty()) {
                    Text(
                        text = "LIVE TABLE LOCAL CACHE STORE",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )

                    LazyColumn(
                        modifier = Modifier.height(75.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(liveRecords) { record ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFEFF6FF))
                                    .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(6.dp))
                                    .padding(6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("ID: ${record["_id"]}", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8))
                                    Text("Fields: ${record.filterKeys { !it.startsWith("_") }}", fontSize = 7.5.sp, color = Color(0xFF2563EB))
                                }
                                Text("V-${record["_version"]}", fontSize = 8.sp, color = Color(0xFF1D4ED8), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Integration snippet code
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text("OFFLINE-FIRST SYNCHRONIZATION CODES", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3B82F6))
                Spacer(modifier = Modifier.height(6.dp))
                CodeViewBlock("""
                    val db = InfinitySdk.getInstance().database
                    
                    // Insert custom data mapping. Automatically synchronizes when back online.
                    db.insert("customers", "cust_101", mapOf(
                        "name" to " Sarah Jenkins",
                        "tier" to "Enterprise",
                        "seatCount" to 45
                    ))
                    
                    // Subscribe to real-time database modifications reactive flow
                    db.subscribe("customers")
                        .collectLatest { list ->
                            updateUiWithCustomers(list)
                        }
                """.trimIndent())
            }
        }
    }
}

// ==========================================
// 4. SECURE CLOUD STORAGE PLAYGROUND
// ==========================================
@Composable
fun SdkStoragePanel(sdk: InfinitySdk, scope: kotlinx.coroutines.CoroutineScope) {
    var remotePathInput by remember { mutableStateOf("avatars/sarah_profile_pic.png") }
    var uploadProgress by remember { mutableStateOf(0) }
    var generatedUrl by remember { mutableStateOf<String?>(null) }
    var isUploading by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CLOUD CDN OBJ STORAGE handshaker (InfinityStorage)",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0D9488)
                )

                OutlinedTextField(
                    value = remotePathInput,
                    onValueChange = { remotePathInput = it },
                    label = { Text("Remote Object Path Location", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (isUploading) return@Button
                        isUploading = true
                        generatedUrl = null
                        scope.launch {
                            val dummyBytes = ByteArray(1024 * 342) // 342 KB mock file
                            val url = sdk.storage.uploadFile(remotePathInput, dummyBytes) { progress ->
                                uploadProgress = progress
                            }
                            generatedUrl = url
                            isUploading = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth().height(32.dp)
                ) {
                    Text("INITIATE PARALLEL BUFFERED UPLOAD", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                }

                if (isUploading || uploadProgress > 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Uploading: $uploadProgress%", fontSize = 8.5.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A))
                            Text("Chunks Syncing...", fontSize = 7.5.sp, color = Color.Gray)
                        }
                        LinearProgressIndicator(
                            progress = uploadProgress / 100f,
                            color = Color(0xFF0D9488),
                            trackColor = Color(0xFFCCFBF1),
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                        )
                    }
                }

                generatedUrl?.let { url ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF0FDF4))
                            .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Column {
                            Text("OBJECT DELIVERED SUCCESSFULLY AT EDGE", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = url,
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF166534),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text("INTEGRATION CODES FOR STORAGE TRANSFERS", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D9488))
                Spacer(modifier = Modifier.height(6.dp))
                CodeViewBlock("""
                    val storage = InfinitySdk.getInstance().storage
                    val localPicBytes = loadLocalProfilePicture()
                    
                    lifecycleScope.launch {
                        val cdnUrl = storage.uploadFile(
                            remotePath = "avatars/sarah_profile_pic.png",
                            fileBytes = localPicBytes
                        ) { progressPct ->
                            updateProgressIndicator(progressPct)
                        }
                        
                        Log.d("CDN_STORAGE", "Uploaded successfully at: ${'$'}cdnUrl")
                    }
                """.trimIndent())
            }
        }
    }
}

// ==========================================
// 5. BEHAVIORAL ANALYTICS ENGINE
// ==========================================
@Composable
fun SdkAnalyticsPanel(sdk: InfinitySdk) {
    val recordedAnalyticsQueue = remember { mutableStateListOf<String>() }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "DYNAMIC ANALYTICS PIXEL INGESTION (InfinityAnalytics)",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF8B5CF6)
                )

                Text(
                    text = "Fire behavioural logs through local storage channels dynamically back to clickhouse server aggregators.",
                    fontSize = 8.sp,
                    color = Color.Gray
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val eventsToTrigger = listOf(
                        "checkout_completed" to mapOf("cartValue" to 129.99, "currency" to "USD"),
                        "onboarding_dismiss" to mapOf("dismissStep" to 3),
                        "button_click" to mapOf("target" to "subscribe_button")
                    )

                    eventsToTrigger.forEach { pair ->
                        Button(
                            onClick = {
                                sdk.analytics.trackEvent(pair.first, pair.second)
                                recordedAnalyticsQueue.add(0, "Event '${pair.first}' -> Parameters: ${pair.second}")
                                if (recordedAnalyticsQueue.size > 5) recordedAnalyticsQueue.removeLast()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f).height(28.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Text(pair.first, fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (recordedAnalyticsQueue.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("CLIENT ANALYTICS QUEUE (UNFLUSHED)", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        recordedAnalyticsQueue.forEach { item ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFF5F3FF))
                                    .border(1.dp, Color(0xFFDDD6FE), RoundedCornerShape(4.dp))
                                    .padding(4.dp)
                            ) {
                                Text(item, fontSize = 7.5.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF6D28D9))
                            }
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text("INTEGRATION CODES FOR CLIENT METRICS", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8B5CF6))
                Spacer(modifier = Modifier.height(6.dp))
                CodeViewBlock("""
                    val analytics = InfinitySdk.getInstance().analytics
                    
                    // Set sticky identifier parameters
                    analytics.setUserProperty("subscriber_tier", "Enterprise")
                    
                    // Dispatch rich structured user behavioural event
                    analytics.trackEvent("checkout_completed", mapOf(
                        "cartValue" to 129.99,
                        "currency" to "USD"
                    ))
                """.trimIndent())
            }
        }
    }
}

// ==========================================
// 6. PUSH BROADCAST & FUNCTIONS SANDBOX
// ==========================================
@Composable
fun SdkPushFunctionsPanel(sdk: InfinitySdk, scope: kotlinx.coroutines.CoroutineScope) {
    var functionNameInput by remember { mutableStateOf("stripePaymentWebhook") }
    var functionArgsInput by remember { mutableStateOf("{\n  \"amount\": 12900,\n  \"userUid\": \"usr_8821\"\n}") }
    var functionResult by remember { mutableStateOf<String?>(null) }
    var isExecutingFunction by remember { mutableStateOf(false) }

    // Push notification simulator values
    var pushTitleInput by remember { mutableStateOf("Commerce Promotion Alert!") }
    var pushBodyInput by remember { mutableStateOf("Enjoy our flat 20% discount on entire mechanical keyboards.") }
    var inboundNotifications = remember { mutableStateListOf<PushMessage>() }

    LaunchedEffect(sdk) {
        sdk.push.notifications.collectLatest { msg ->
            inboundNotifications.add(0, msg)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Cloud Functions triggers
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "INVOKE CLOUD SERVERLESS FUNCTIONS (InfinityFunctions)",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD97706)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = functionNameInput,
                        onValueChange = { functionNameInput = it },
                        label = { Text("Cloud Function Key", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace),
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )

                    Button(
                        onClick = {
                            if (isExecutingFunction) return@Button
                            isExecutingFunction = true
                            scope.launch {
                                val dummyArgs = mapOf("amount" to 12900, "userUid" to "usr_8821")
                                val resp = sdk.functions.call(functionNameInput, dummyArgs)
                                functionResult = "Status: 200 OK\nExecutionTime: ${resp["executionTimeMs"]}ms\nPayload:\n${resp["data"]}"
                                isExecutingFunction = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(0.8f).height(32.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        if (isExecutingFunction) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
                        } else {
                            Text("INVOKE METHOD", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                functionResult?.let { result ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFEF3C7))
                            .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(6.dp))
                            .padding(6.dp)
                    ) {
                        Text(
                            text = result,
                            fontSize = 7.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF92400E)
                        )
                    }
                }
            }
        }

        // Push Notifications
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "MOCK INBOUND PUSH RECEIVER (InfinityPush)",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7)
                )

                OutlinedTextField(
                    value = pushTitleInput,
                    onValueChange = { pushTitleInput = it },
                    label = { Text("Simulated Push Message Title", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 10.sp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = pushBodyInput,
                    onValueChange = { pushBodyInput = it },
                    label = { Text("Simulated Notification Body Text", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 10.sp),
                    singleLine = false,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        sdk.push.simulateInboundPush(pushTitleInput, pushBodyInput, mapOf("campaign_id" to "sale_q3_2026"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth().height(32.dp)
                ) {
                    Text("TRIGGER INBOUND ENCRYPTED NOTIFICATION", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                }

                if (inboundNotifications.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("SIMULATED HEADS-UP TOASTS IN COMPOSABLE", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        inboundNotifications.forEach { item ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF0F9FF))
                                    .border(1.5.dp, Color(0xFFBAE6FD), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = "Notification Recv",
                                        tint = Color(0xFF0284C7),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(item.title, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
                                        Text(item.body, fontSize = 8.sp, color = Color(0xFF0284C7))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CodeViewBlock(code: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
            .padding(8.dp)
    ) {
        Text(
            text = code,
            color = Color(0xFF0F172A),
            fontFamily = FontFamily.Monospace,
            fontSize = 7.5.sp,
            lineHeight = 10.sp
        )
    }
}

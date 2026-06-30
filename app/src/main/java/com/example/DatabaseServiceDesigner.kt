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

// Represents the 7 core Firestore Alternative capabilities requested
data class DbFeature(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val complexity: String,
    val throughput: String,
    val architecture: String
)

@Composable
fun DatabaseServiceDesignerScreen(state: InfinityState) {
    var selectedFeatureId by remember { mutableStateOf("collections") }
    val scope = rememberCoroutineScope()

    val features = remember {
        listOf(
            DbFeature(
                id = "collections",
                title = "Document Model",
                description = "BSON/JSON hierarchical collections, auto-id UUID generators, and nested maps.",
                icon = Icons.Default.Folder,
                complexity = "Medium",
                throughput = "150,000 w/s",
                architecture = "Client SDK -> API Gateway -> JSON Validator -> Storage Engine"
            ),
            DbFeature(
                id = "realtime",
                title = "Realtime Sync",
                description = "WebSocket pub/sub pipelines, event log streams, and dynamic snapshot broadcasts.",
                icon = Icons.Default.Sync,
                complexity = "Critical",
                throughput = "850,000 sub/s",
                architecture = "Client Socket -> Rust Sync Engine -> Redis PubSub -> Sharded Cache"
            ),
            DbFeature(
                id = "transactions",
                title = "Transactions",
                description = "Optimistic Concurrency Control (OCC) with multi-version transaction safety.",
                icon = Icons.Default.PublishedWithChanges,
                complexity = "Hard",
                throughput = "12,000 tps",
                architecture = "Client -> OCC Lock Evaluator -> MVCC MV-Log -> Committer -> CockroachDB"
            ),
            DbFeature(
                id = "indexing",
                title = "Dynamic Indexing",
                description = "Automated single-field & composite index builders, optimizing multi-attribute queries.",
                icon = Icons.Default.ViewList,
                complexity = "Hard",
                throughput = "500,000 qps",
                architecture = "Query Analyzer -> Index Lookup -> Composite Key Index B-Tree -> Data Fetcher"
            ),
            DbFeature(
                id = "permissions",
                title = "Security Rules",
                description = "Declarative Firestore-style path filters, evaluating token variables dynamically.",
                icon = Icons.Default.AdminPanelSettings,
                complexity = "Medium",
                throughput = "950,000 evals/s",
                architecture = "Client Query -> Security Rules VM -> Token Claims Evaluator -> Gateway Filter"
            ),
            DbFeature(
                id = "offline",
                title = "Offline Sync",
                description = "SQLite write-buffer cache with reconciliation via last-write-wins (LWW) CRDT sets.",
                icon = Icons.Default.CloudOff,
                complexity = "Hard",
                throughput = "Edge Native",
                architecture = "Client Mutation -> SQLite Log -> Network Monitor -> CRDT Merge Engine"
            ),
            DbFeature(
                id = "api",
                title = "REST / gRPC API",
                description = "High-throughput HTTP/2 and protobuf streams for multi-language microservice SDKs.",
                icon = Icons.Default.Api,
                complexity = "Medium",
                throughput = "2,000,000 rps",
                architecture = "gRPC/HTTP Client -> Envoy Proxy -> Protobuf Service Daemon"
            )
        )
    }

    val selectedFeature = features.first { it.id == selectedFeatureId }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .testTag("database_service_screen"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "ENTERPRISE REALTIME DATABASE DESIGNER",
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
                        text = "SELECT TARGET DATABASE SUBSYSTEM",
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

        // Interactive Architectural Pipeline Map
        item {
            InteractiveDbDiagram(feature = selectedFeature)
        }

        // Subsystem Metrics Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetricCard(
                    title = "ARCHITECTURAL COMPLEXITY",
                    value = selectedFeature.complexity,
                    color = when (selectedFeature.complexity) {
                        "Medium" -> Color(0xFF2E7D32)
                        "Hard" -> Color(0xFFE65100)
                        else -> Color(0xFFC62828)
                    },
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "TARGET THROUGHPUT CAPACITY",
                    value = selectedFeature.throughput,
                    color = Color(0xFF6750A4),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Dynamic Interactive Sandbox Playgrounds
        item {
            DatabaseInteractiveSandbox(feature = selectedFeature, state = state)
        }

        // Professional Go / Rust backend implementations and Protos
        item {
            DatabaseServiceStepCode(feature = selectedFeature)
        }
    }
}

@Composable
fun InteractiveDbDiagram(feature: DbFeature) {
    val infiniteTransition = rememberInfiniteTransition(label = "db_pulse")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "db_diagram_pulse"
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
                text = "DATABASE SERVICE INTERNAL PATHWAYS & FLOW PIPELINES",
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

                    // Connecting conduits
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

                    val targetYNode = if (feature.id in listOf("realtime", "offline")) yLine - 20f else yLine + 20f

                    drawLine(
                        color = Color(0xFFCAC4D0),
                        start = Offset(node3X + 25f, yLine),
                        end = Offset(node4X - 20f, targetYNode),
                        strokeWidth = 2f,
                        pathEffect = dashPattern
                    )

                    // Particles
                    val pX1 = node1X + 25f + ((node2X - 25f) - (node1X + 25f)) * progress
                    drawCircle(
                        color = Color(0xFF6750A4),
                        radius = 4.dp.toPx(),
                        center = Offset(pX1, yLine)
                    )

                    val p2Prog = (progress + 0.33f) % 1.0f
                    val pX2 = node2X + 25f + ((node3X - 25f) - (node2X + 25f)) * p2Prog
                    drawCircle(
                        color = Color(0xFF00796B),
                        radius = 4.dp.toPx(),
                        center = Offset(pX2, yLine)
                    )

                    val p3Prog = (progress + 0.66f) % 1.0f
                    val pX3 = node3X + 25f + ((node4X - 20f) - (node3X + 25f)) * p3Prog
                    val pY3 = yLine + ((targetYNode) - yLine) * p3Prog
                    drawCircle(
                        color = Color(0xFFE65100),
                        radius = 4.dp.toPx(),
                        center = Offset(pX3, pY3)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NodePill(label = "SDK / REST", icon = Icons.Default.Computer, color = Color(0xFF21005D), containerColor = Color(0xFFEADDFF))
                    NodePill(label = "PROXY", icon = Icons.Default.CloudQueue, color = Color(0xFF1D1B20), containerColor = Color(0xFFE6E1E5))
                    NodePill(label = "RULES VM", icon = Icons.Default.VerifiedUser, color = Color.White, containerColor = Color(0xFF6750A4))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        NodePill(label = "COCKROACH", icon = Icons.Default.Storage, color = Color(0xFF00796B), containerColor = Color(0xFFE0F2F1))
                        NodePill(label = "REDIS SYNC", icon = Icons.Default.Loop, color = Color(0xFFE65100), containerColor = Color(0xFFFFF3E0))
                    }
                }
            }
        }
    }
}

@Composable
fun DatabaseInteractiveSandbox(feature: DbFeature, state: InfinityState) {
    val scope = rememberCoroutineScope()
    val sandboxLogs = remember { mutableStateListOf<String>() }

    // State Variables for Collection Explorer
    var currentCollection by remember { mutableStateOf("users") }
    val documentsMap = remember {
        mutableStateMapOf(
            "users/usr_01" to "{\n  \"name\": \"Tahmid Rahman\",\n  \"role\": \"admin\",\n  \"status\": \"online\"\n}",
            "users/usr_02" to "{\n  \"name\": \"Anika Tabassum\",\n  \"role\": \"developer\",\n  \"status\": \"offline\"\n}",
            "projects/proj_abc" to "{\n  \"title\": \"Infinity Cluster\",\n  \"priority\": \"high\",\n  \"active\": true\n}"
        )
    }
    var documentPathInput by remember { mutableStateOf("users/usr_01") }
    var documentBodyInput by remember { mutableStateOf("{\n  \"name\": \"Tahmid Rahman\",\n  \"role\": \"admin\",\n  \"status\": \"online\"\n}") }

    // Realtime Listener States
    var isLiveSubscribed by remember { mutableStateOf(false) }
    val websocketFeed = remember { mutableStateListOf<String>() }

    // Transaction States
    var initialAccountBalance by remember { mutableStateOf(500) }
    var threadAWorking by remember { mutableStateOf(false) }
    var threadBWorking by remember { mutableStateOf(false) }
    var transactionAStatus by remember { mutableStateOf("Idle") }
    var transactionBStatus by remember { mutableStateOf("Idle") }

    // Indexing States
    val indexedFields = remember { mutableStateListOf("id (primary)", "email (single-field)") }
    var newIndexFieldA by remember { mutableStateOf("status") }
    var newIndexFieldB by remember { mutableStateOf("createdAt") }

    // Security Rules States
    var authUserEmail by remember { mutableStateOf("admin@infinity.sh") }
    var authUserRole by remember { mutableStateOf("ADMIN") }
    var targetRulePath by remember { mutableStateOf("secrets/config") }
    var evaluationResult by remember { mutableStateOf<Boolean?>(null) }

    // Offline Sync States
    var isDeviceOnline by remember { mutableStateOf(true) }
    val localWriteQueue = remember { mutableStateListOf<String>() }
    var sqliteRecordCount by remember { mutableStateOf(3) }

    // REST / gRPC API Playground
    var apiMethod by remember { mutableStateOf("GET") }
    var apiEndpoint by remember { mutableStateOf("/v1/collections/users/documents/usr_01") }
    var apiResponseBody by remember { mutableStateOf("") }

    LaunchedEffect(feature.id) {
        sandboxLogs.clear()
        sandboxLogs.add("[DATABASE] Initialized ${feature.title} simulator environment.")
    }

    // Dynamic stream generator for realtime subscription feature
    LaunchedEffect(isLiveSubscribed) {
        if (isLiveSubscribed) {
            websocketFeed.clear()
            websocketFeed.add("[WS] Handshake established. Session UID: " + Random.nextInt(10000, 99999))
            websocketFeed.add("[WS] Streaming updates for collection '$currentCollection'...")
            while (isLiveSubscribed) {
                delay(3000)
                val mutatedDocId = "usr_0" + Random.nextInt(1, 3)
                val statusOpts = listOf("\"online\"", "\"away\"", "\"offline\"")
                val statusText = statusOpts.random()
                
                // Update local document mapping
                val docKey = "$currentCollection/$mutatedDocId"
                if (documentsMap.containsKey(docKey)) {
                    val originalStr = documentsMap[docKey] ?: ""
                    if (originalStr.contains("\"status\"")) {
                        val replaced = originalStr.replace(Regex("\"status\": \".*\""), "\"status\": $statusText")
                        documentsMap[docKey] = replaced
                        websocketFeed.add("[SYNC] Mutated path: $docKey. Field status => $statusText")
                        state.addLog("Realtime snapshot broadcasted: $docKey updated.")
                    }
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "SANDBOX SUBSYSTEM SIMULATOR",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Trigger operations to watch document database attributes evolve in real-time.",
                fontSize = 8.sp,
                color = Color(0xFF49454F)
            )

            Spacer(modifier = Modifier.height(8.dp))

            when (feature.id) {
                "collections" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "BSON / JSON Document Hierarchical Explorer",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = documentPathInput,
                                onValueChange = { documentPathInput = it },
                                label = { Text("Document Path", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 10.sp, fontFamily = FontFamily.Monospace),
                                singleLine = true,
                                modifier = Modifier.weight(1.3f).height(46.dp)
                            )

                            Button(
                                onClick = {
                                    if (documentsMap.containsKey(documentPathInput)) {
                                        documentBodyInput = documentsMap[documentPathInput] ?: "{}"
                                        sandboxLogs.add("[READ] Loaded path: $documentPathInput successfully.")
                                    } else {
                                        sandboxLogs.add("[WARN] Path $documentPathInput not found. Preparing new creation.")
                                    }
                                },
                                modifier = Modifier.weight(0.7f).height(38.dp).align(Alignment.CenterVertically),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF625B71))
                            ) {
                                Text("LOAD", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedTextField(
                            value = documentBodyInput,
                            onValueChange = { documentBodyInput = it },
                            label = { Text("JSON Payload Document Body", fontSize = 8.sp) },
                            textStyle = TextStyle(fontSize = 9.5.sp, fontFamily = FontFamily.Monospace),
                            modifier = Modifier.fillMaxWidth().height(100.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Button(
                                onClick = {
                                    documentsMap[documentPathInput] = documentBodyInput
                                    sandboxLogs.add("[WRITE] Document at '$documentPathInput' committed successfully.")
                                    state.addLog("Database write committed: $documentPathInput")
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                            ) {
                                Text("WRITE DOCUMENT", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    if (documentsMap.containsKey(documentPathInput)) {
                                        documentsMap.remove(documentPathInput)
                                        sandboxLogs.add("[DELETE] Purged document: $documentPathInput.")
                                        state.addLog("Database document deleted: $documentPathInput")
                                    } else {
                                        sandboxLogs.add("[WARN] Path not found.")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                            ) {
                                Text("DELETE", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                "realtime" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Reactive Live Query & Subscriptions",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF21005D)
                                )
                                Text(
                                    text = "Target Collection: $currentCollection/",
                                    fontSize = 8.sp,
                                    color = Color(0xFF49454F)
                                )
                            }

                            Button(
                                onClick = { isLiveSubscribed = !isLiveSubscribed },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isLiveSubscribed) Color(0xFFC62828) else Color(0xFF2E7D32)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isLiveSubscribed) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = "play_stop",
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = if (isLiveSubscribed) "UNSUBSCRIBE" else "SUBSCRIBE LIVE",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Feed of active ws messages
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                            border = BorderStroke(1.dp, Color(0xFFCAC4D0))
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (websocketFeed.isEmpty()) {
                                    item {
                                        Text(
                                            text = "Listener Idle. Click SUBSCRIBE to establish a high-frequency socket pipe and capture real-time broadcast deltas.",
                                            fontSize = 8.5.sp,
                                            color = Color(0xFF49454F)
                                        )
                                    }
                                } else {
                                    items(websocketFeed.reversed()) { msg ->
                                        Text(
                                            text = msg,
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = if (msg.contains("[SYNC]")) Color(0xFF00796B) else Color(0xFF21005D),
                                            lineHeight = 10.sp
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (isLiveSubscribed) {
                                    // Manually push a write mutation to trigger realtime sync notification
                                    val original = documentsMap["users/usr_01"] ?: ""
                                    val rAge = Random.nextInt(20, 50)
                                    val replaced = if (original.contains("\"age\"")) {
                                        original.replace(Regex("\"age\": \\d+"), "\"age\": $rAge")
                                    } else {
                                        original.trim().removeSuffix("}") + ",\n  \"age\": $rAge\n}"
                                    }
                                    documentsMap["users/usr_01"] = replaced
                                    websocketFeed.add("[SYNC] Mutation: users/usr_01 key 'age' modified to $rAge.")
                                    state.addLog("Websocket broadcast emitted: age => $rAge")
                                } else {
                                    sandboxLogs.add("[WARN] Cannot trigger broadcast. Enable subscription first.")
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF625B71))
                        ) {
                            Text("PUSH LIVE RECORD MUTATION", fontSize = 9.sp)
                        }
                    }
                }

                "transactions" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Optimistic Concurrency Control (OCC) Simulator",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                        Text(
                            text = "Account database record balance: $$initialAccountBalance",
                            fontSize = 9.sp,
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Transaction Branch A
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                border = BorderStroke(1.dp, Color(0xFFCAC4D0))
                            ) {
                                Column(modifier = Modifier.padding(6.dp)) {
                                    Text(text = "CLIENT TX_A (Withdraw $100)", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                                    Text(text = "Status: $transactionAStatus", fontSize = 8.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                threadAWorking = true
                                                transactionAStatus = "Reading Balance..."
                                                delay(1200)
                                                transactionAStatus = "Read value: $$initialAccountBalance (v1)"
                                                delay(1000)
                                                transactionAStatus = "Attempting Commit (v1)..."
                                                delay(800)
                                                // Check version. If account hasn't changed, success
                                                initialAccountBalance -= 100
                                                transactionAStatus = "COMMIT OK"
                                                threadAWorking = false
                                                sandboxLogs.add("[OCC] Transaction A completed with Version Check success.")
                                                state.addLog("OCC TX_A commit SUCCESS: Account balance decremented.")
                                            }
                                        },
                                        enabled = !threadAWorking,
                                        modifier = Modifier.fillMaxWidth().height(26.dp),
                                        contentPadding = PaddingValues(0.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                                    ) {
                                        Text("RUN TX_A", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Transaction Branch B (simulates concurrent write collision)
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                border = BorderStroke(1.dp, Color(0xFFCAC4D0))
                            ) {
                                Column(modifier = Modifier.padding(6.dp)) {
                                    Text(text = "CLIENT TX_B (Withdraw $50)", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                                    Text(text = "Status: $transactionBStatus", fontSize = 8.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                threadBWorking = true
                                                transactionBStatus = "Reading Balance..."
                                                val readVer = initialAccountBalance
                                                delay(1000)
                                                transactionBStatus = "Read value: $$readVer"
                                                delay(1500) // Stalls slightly to simulate race condition
                                                transactionBStatus = "Attempting Commit..."
                                                delay(600)
                                                // If version has drifted, trigger MVCC conflict eviction
                                                if (initialAccountBalance != readVer) {
                                                    transactionBStatus = "CONFLICT DETECTED"
                                                    sandboxLogs.add("[OCC] Transaction B aborted: Write-skew detected. Version mismatch.")
                                                    state.addLog("OCC TX_B ABORTED: Version conflicts with TX_A.")
                                                    delay(1200)
                                                    transactionBStatus = "Retrying OCC..."
                                                    delay(1000)
                                                    val retriedVal = initialAccountBalance
                                                    transactionBStatus = "Read refreshed: $$retriedVal"
                                                    delay(600)
                                                    initialAccountBalance -= 50
                                                    transactionBStatus = "COMMIT OK (RETRY)"
                                                    sandboxLogs.add("[OCC] Transaction B retry succeeded on Version Refresh.")
                                                    state.addLog("OCC TX_B success after dynamic Retry logic.")
                                                } else {
                                                    initialAccountBalance -= 50
                                                    transactionBStatus = "COMMIT OK"
                                                    sandboxLogs.add("[OCC] Transaction B committed immediately.")
                                                }
                                                threadBWorking = false
                                            }
                                        },
                                        enabled = !threadBWorking,
                                        modifier = Modifier.fillMaxWidth().height(26.dp),
                                        contentPadding = PaddingValues(0.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100))
                                    ) {
                                        Text("RUN TX_B (RACE)", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                initialAccountBalance = 500
                                transactionAStatus = "Idle"
                                transactionBStatus = "Idle"
                                sandboxLogs.add("[OCC] Ledger balances reset.")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF625B71)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("RESET BALANCE", fontSize = 9.sp)
                        }
                    }
                }

                "indexing" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Automatic & Composite Indexing",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )

                        Text(
                            text = "Active Database Indexes in B-Tree Cache:",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Index list
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                            border = BorderStroke(1.dp, Color(0xFFCAC4D0))
                        ) {
                            Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                indexedFields.forEach { idx ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "• $idx", fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF00796B))
                                        if (idx != "id (primary)" && idx != "email (single-field)") {
                                            IconButton(
                                                onClick = {
                                                    indexedFields.remove(idx)
                                                    sandboxLogs.add("[INDEX] Removed index: $idx.")
                                                },
                                                modifier = Modifier.size(16.dp)
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "del", tint = Color.Red, modifier = Modifier.size(10.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OutlinedTextField(
                                value = newIndexFieldA,
                                onValueChange = { newIndexFieldA = it },
                                label = { Text("Field A", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 9.5.sp),
                                modifier = Modifier.weight(1f).height(44.dp)
                            )
                            OutlinedTextField(
                                value = newIndexFieldB,
                                onValueChange = { newIndexFieldB = it },
                                label = { Text("Field B", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 9.5.sp),
                                modifier = Modifier.weight(1f).height(44.dp)
                            )
                        }

                        Button(
                            onClick = {
                                if (newIndexFieldA.isNotEmpty() && newIndexFieldB.isNotEmpty()) {
                                    val composite = "$newIndexFieldA ASC, $newIndexFieldB DESC (composite)"
                                    if (!indexedFields.contains(composite)) {
                                        indexedFields.add(composite)
                                        sandboxLogs.add("[INDEX] B-Tree composite table generated: [$composite]")
                                        state.addLog("Created composite index: $newIndexFieldA + $newIndexFieldB")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Text("BUILD COMPOSITE INDEX", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                "permissions" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Declarative Access Rules Evaluation VM",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )

                        // Beautiful mock Firestore rules display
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
                                    append("infinity.db {\n")
                                    withStyle(SpanStyle(color = Color(0xFF00796B), fontWeight = FontWeight.Bold)) {
                                        append("  match ")
                                    }
                                    append("/databases/{db}/documents {\n")
                                    withStyle(SpanStyle(color = Color(0xFF00796B), fontWeight = FontWeight.Bold)) {
                                        append("    match ")
                                    }
                                    append("/secrets/{any=**} {\n")
                                    withStyle(SpanStyle(color = Color(0xFFC62828), fontWeight = FontWeight.Bold)) {
                                        append("      allow read, write: ")
                                    }
                                    append("if request.auth.role == 'ADMIN';\n    }\n  }\n}")
                                },
                                fontSize = 8.5.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 11.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OutlinedTextField(
                                value = targetRulePath,
                                onValueChange = { targetRulePath = it },
                                label = { Text("Target Document Path", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 9.5.sp),
                                modifier = Modifier.weight(1.2f).height(44.dp)
                            )

                            OutlinedTextField(
                                value = authUserRole,
                                onValueChange = { authUserRole = it },
                                label = { Text("Auth Role Token", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 9.5.sp),
                                modifier = Modifier.weight(0.8f).height(44.dp)
                            )
                        }

                        Button(
                            onClick = {
                                if (targetRulePath.startsWith("secrets")) {
                                    evaluationResult = authUserRole == "ADMIN"
                                } else {
                                    evaluationResult = true
                                }
                                sandboxLogs.add("[RULES] Path check initiated on '$targetRulePath'. Token role='$authUserRole'")
                                sandboxLogs.add("[RULES] Evaluation status: " + if (evaluationResult == true) "GRANTED" else "DENIED")
                                state.addLog("Rules Evaluator check: Path=$targetRulePath Role=$authUserRole Approved=$evaluationResult")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Text("EVALUATE RULES SECURITY", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }

                        evaluationResult?.let { res ->
                            val color = if (res) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                            val txtColor = if (res) Color(0xFF2E7D32) else Color(0xFFC62828)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(color)
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (res) "✓ SECURITY CLEARANCE GRANTED" else "✗ 403 ACCESS FORBIDDEN BY RULESET",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = txtColor
                                )
                            }
                        }
                    }
                }

                "offline" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CRDT Delta Offline Client Synchronization",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D)
                            )

                            // Status toggler
                            Button(
                                onClick = {
                                    isDeviceOnline = !isDeviceOnline
                                    if (isDeviceOnline) {
                                        sandboxLogs.add("[CONN] Network restored. Pushing local mutation queue to cloud server.")
                                        state.addLog("Connection online. Initiated CRDT delta merge sync.")
                                        // Process write queue
                                        scope.launch {
                                            while (localWriteQueue.isNotEmpty()) {
                                                delay(600)
                                                val action = localWriteQueue.removeAt(0)
                                                sandboxLogs.add("[SYNC] Reconciled mutation: $action. Merged via LWW.")
                                                sqliteRecordCount++
                                            }
                                        }
                                    } else {
                                        sandboxLogs.add("[CONN] Switched to Offline Cache buffer mode.")
                                        state.addLog("Device offline. Queuing modifications in SQLite local store.")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDeviceOnline) Color(0xFF2E7D32) else Color(0xFFC62828)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(28.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = if (isDeviceOnline) "ONLINE" else "OFFLINE BUFFER",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = "SQLite Local Outbox Queue count: ${localWriteQueue.size} pending",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Button(
                            onClick = {
                                if (!isDeviceOnline) {
                                    val localMutation = "UPDATE doc_03 SET rating = " + Random.nextInt(1, 10) + " (LWW CRDT)"
                                    localWriteQueue.add(localMutation)
                                    sandboxLogs.add("[SQLite] Transaction written locally: $localMutation.")
                                } else {
                                    sandboxLogs.add("[SYNC] Device is online. Mutations go directly to cluster.")
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Text("MUTATE DATABASE RECORD", fontSize = 9.sp)
                        }

                        if (localWriteQueue.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                                border = BorderStroke(1.dp, Color(0xFFFFB74D))
                            ) {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp)
                                ) {
                                    items(localWriteQueue) { mutation ->
                                        Text(text = "• $mutation", fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = Color(0xFFE65100))
                                    }
                                }
                            }
                        }
                    }
                }

                "api" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Unified REST / gRPC API Gateway",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("GET", "POST", "DELETE").forEach { m ->
                                val active = apiMethod == m
                                Button(
                                    onClick = { apiMethod = m },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (active) Color(0xFF6750A4) else Color(0xFFF3EDF7),
                                        contentColor = if (active) Color.White else Color(0xFF21005D)
                                    ),
                                    modifier = Modifier.height(28.dp).weight(1f),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp)
                                ) {
                                    Text(text = m, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = apiEndpoint,
                            onValueChange = { apiEndpoint = it },
                            label = { Text("Route Endpoint", fontSize = 8.sp) },
                            textStyle = TextStyle(fontSize = 10.sp, fontFamily = FontFamily.Monospace),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        )

                        Button(
                            onClick = {
                                sandboxLogs.add("[GATEWAY] Dispatching request: $apiMethod $apiEndpoint")
                                sandboxLogs.add("[PROXY] Token auth checked. Index matches OK.")
                                if (apiMethod == "GET") {
                                    apiResponseBody = "{\n  \"status\": \"success\",\n  \"documentPath\": \"users/usr_01\",\n  \"data\": {\n    \"name\": \"Tahmid Rahman\",\n    \"role\": \"admin\",\n    \"status\": \"online\"\n  }\n}"
                                } else if (apiMethod == "POST") {
                                    apiResponseBody = "{\n  \"status\": \"success\",\n  \"mutated\": true,\n  \"id\": \"usr_gen_${Random.nextInt(100,999)}\",\n  \"latencyMs\": 12\n}"
                                } else {
                                    apiResponseBody = "{\n  \"status\": \"success\",\n  \"purged\": true\n}"
                                }
                                state.addLog("API call processed: $apiMethod $apiEndpoint")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B))
                        ) {
                            Text("DISPATCH PROTO/HTTP CALL", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }

                        if (apiResponseBody.isNotEmpty()) {
                            SelectionContainer {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFE0F2F1))
                                        .padding(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                ) {
                                    Text(
                                        text = "RESPONSE BODY:\n$apiResponseBody",
                                        fontSize = 8.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFF004D40),
                                        lineHeight = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Sandbox Realtime Log console
            Text(
                text = "SANDBOX EVENT CONSOLE LOGGER",
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D1B20)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1D1B20)),
                shape = RoundedCornerShape(8.dp)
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
                            color = if (log.contains("[ERROR]")) Color(0xFFEF5350) else Color(0xFF81C784),
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DatabaseServiceStepCode(feature: DbFeature) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2D3142)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF4F5D75))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ENTERPRISE TARGET SOURCE CODES",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD0BCFF)
                )
                Text(
                    text = "PRODUCTION GRADE",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32),
                    modifier = Modifier
                        .background(Color(0xFFE8F5E9))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            SelectionContainer {
                Text(
                    text = when (feature.id) {
                        "collections" -> """
// Production-grade Document DB Engine - written in Go/gRPC
package engine

import (
	"context"
	"crypto/sha256"
	"encoding/json"
	"errors"
	"sync"
)

type Document struct {
	ID        string                 `json:"id"`
	Fields    map[string]interface{} `json:"fields"`
	Version   int64                  `json:"version"`
	UpdatedAt int64                  `json:"updated_at"`
}

type StorageEngine struct {
	mu        sync.RWMutex
	documents map[string]*Document
}

func NewStorageEngine() *StorageEngine {
	return &StorageEngine{
		documents: make(map[string]*Document),
	}
}

func (s *StorageEngine) WriteDocument(ctx context.Context, path string, payload []byte) (*Document, error) {
	s.mu.Lock()
	defer s.mu.Unlock()

	var fields map[string]interface{}
	if err := json.Unmarshal(payload, &fields); err != nil {
		return nil, errors.New("malformed_json_payload")
	}

	doc, exists := s.documents[path]
	if !exists {
		doc = &Document{
			ID:      path,
			Fields:  fields,
			Version: 1,
		}
	} else {
		doc.Fields = fields
		doc.Version++
	}
	s.documents[path] = doc
	return doc, nil
}
""".trimIndent()

                        "realtime" -> """
// Enterprise Websocket Broadcast Handler in Rust (Hyper-throughput)
use std::collections::HashMap;
use std::sync::{Arc, Mutex};
use tokio::sync::broadcast;

pub type Tx = broadcast::Sender<String>;

pub struct SyncServer {
    pub channels: Arc<Mutex<HashMap<String, Tx>>>,
}

impl SyncServer {
    pub fn new() -> Self {
        Self {
            channels: Arc::new(Mutex::new(HashMap::new())),
        }
    }

    pub fn subscribe(&self, path: &str) -> broadcast::Receiver<String> {
        let mut chans = self.channels.lock().unwrap();
        let tx = chans.entry(path.to_string()).or_insert_with(|| {
            let (tx, _) = broadcast::channel(1024);
            tx
        });
        tx.subscribe()
    }

    pub fn broadcast_delta(&self, path: &str, payload: &str) {
        let chans = self.channels.lock().unwrap();
        if let Some(tx) = chans.get(path) {
            let _ = tx.send(payload.to_string());
        }
    }
}
""".trimIndent()

                        "transactions" -> """
// Optimistic Concurrency Control (OCC) lock manager in Go
package transaction

import (
	"errors"
	"sync"
)

type Record struct {
	ID      string
	Val     interface{}
	Version int64
}

type OCCManager struct {
	mu      sync.Mutex
	records map[string]*Record
}

func (m *OCCManager) Commit(id string, newVal interface{}, expectedVer int64) error {
	m.mu.Lock()
	defer m.mu.Unlock()

	rec, exists := m.records[id]
	if !exists {
		return errors.New("record_not_found")
	}

	// Dynamic check for version drifts
	if rec.Version != expectedVer {
		return errors.New("concurrency_write_skew_detected")
	}

	rec.Val = newVal
	rec.Version++
	return nil
}
""".trimIndent()

                        "indexing" -> """
// B-Tree Compound Composite index builder implementation in Go
package index

import (
	"fmt"
	"strings"
)

type IndexKey struct {
	Fields []string
	Values []interface{}
}

func (k IndexKey) String() string {
	var parts []string
	for i, f := range k.Fields {
		parts = append(parts, fmt.Sprintf("%s:%v", f, k.Values[i]))
	}
	return strings.Join(parts, "|")
}

type BTreeIndex struct {
	Name   string
	Fields []string
	Tree   map[string]string // Key to primary ID mapping
}

func (b *BTreeIndex) Insert(docID string, doc map[string]interface{}) {
	var vals []interface{}
	for _, f := range b.Fields {
		if val, ok := doc[f]; ok {
			vals = append(vals, val)
		}
	}
	if len(vals) == len(b.Fields) {
		key := IndexKey{Fields: b.Fields, Values: vals}.String()
		b.Tree[key] = docID
	}
}
""".trimIndent()

                        "permissions" -> """
// Security Rules Parser and evaluation VM context in Go
package security

import (
	"errors"
	"strings"
)

type AuthContext struct {
	UID  string
	Role string
}

type Request struct {
	Auth AuthContext
	Path string
}

func EvaluateRules(req Request) (bool, error) {
	if strings.HasPrefix(req.Path, "secrets/") {
		if req.Auth.Role != "ADMIN" {
			return false, errors.New("forbidden_administrative_access")
		}
		return true, nil
	}
	return true, nil
}
""".trimIndent()

                        "offline" -> """
// Client Side Sync-buffer manager SQLite sync integration
package sync

import (
	"database/sql"
	"time"
)

type SyncQueueItem struct {
	ID        string
	Path      string
	Payload   string
	Timestamp int64
}

func SyncOutbox(db *sql.DB, cloudClient *CloudDBClient) error {
	rows, err := db.Query("SELECT id, path, payload, timestamp FROM outbox ORDER BY timestamp ASC")
	if err != nil {
		return err
	}
	defer rows.Close()

	for rows.Next() {
		var item SyncQueueItem
		if err := rows.Scan(&item.ID, &item.Path, &item.Payload, &item.Timestamp); err == nil {
			// Trigger cloud write with Last-Write-Wins (LWW) timestamp resolution
			if err := cloudClient.WriteWithLWW(item.Path, item.Payload, item.Timestamp); err == nil {
				_, _ = db.Exec("DELETE FROM outbox WHERE id = ?", item.ID)
			}
		}
	}
	return nil
}
""".trimIndent()

                        else -> """
// Enterprise REST API Endpoint router & gRPC Protos definitions
syntax = "proto3";

package infinity.db.v1;

service DatabaseService {
  rpc GetDocument(GetDocumentRequest) returns (DocumentResponse);
  rpc WriteDocument(WriteDocumentRequest) returns (DocumentResponse);
  rpc WatchCollection(WatchRequest) returns (stream DocumentSnapshot);
}

message GetDocumentRequest {
  string database = 1;
  string path = 2;
}

message WriteDocumentRequest {
  string database = 1;
  string path = 2;
  string json_payload = 3;
}

message DocumentResponse {
  string path = 1;
  string payload = 2;
  int64 version = 3;
}
""".trimIndent()
                    },
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.5.sp,
                    color = Color(0xFFF1F1F1),
                    lineHeight = 11.sp
                )
            }
        }
    }
}

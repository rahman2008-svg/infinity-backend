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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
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

// Represents the core Notification feature categories
data class NotificationFeature(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val complexity: String,
    val capacity: String,
    val architecture: String
)

@Composable
fun PushNotificationDesignerScreen(state: InfinityState) {
    var selectedFeatureId by remember { mutableStateOf("ingest") }
    val scope = rememberCoroutineScope()

    val features = remember {
        listOf(
            NotificationFeature(
                id = "ingest",
                title = "Ingest Engine",
                description = "High-throughput API Gateway for normalizing payloads across Google FCM, Apple APNs, and standard Web Push protocols.",
                icon = Icons.Default.Send,
                complexity = "Medium",
                capacity = "150k rps",
                architecture = "Client SDK -> Envoy Gateway -> Payload Normalizer -> Kafka Buffer"
            ),
            NotificationFeature(
                id = "scheduler",
                title = "Cron & Scheduler",
                description = "Distributed timing system using hierarchical timing wheels and partitioned delay queues for future or recurring alerts.",
                icon = Icons.Default.Schedule,
                complexity = "Hard",
                capacity = "Unlimited Queue",
                architecture = "Scheduler Daemon -> Redis Partitioned Sorted Sets -> Dispatcher Workers"
            ),
            NotificationFeature(
                id = "topics",
                title = "Topics & Fan-out",
                description = "Massive parallel publisher-subscriber router for broadcasting high-volume messages to millions of subscribers within seconds.",
                icon = Icons.Default.Share,
                complexity = "Critical",
                capacity = "4.2M/sec Fan-out",
                architecture = "Topic Service -> Subscriber Registry -> Kafka Topics -> Dispatcher VM Array"
            ),
            NotificationFeature(
                id = "segments",
                title = "Target Segments",
                description = "Dynamic audience cohorts compiled through metadata filters like geography, device attributes, or app behavioral states.",
                icon = Icons.Default.Group,
                complexity = "Medium",
                capacity = "Real-time query",
                architecture = "Client Metadata -> ClickHouse Analytics -> Segmentation VM -> Target IDs"
            ),
            NotificationFeature(
                id = "retries",
                title = "Retry & DLQ Core",
                description = "Exponential backoff with randomized jitter and Dead Letter Queue (DLQ) routing for transient delivery drops.",
                icon = Icons.Default.Refresh,
                complexity = "Hard",
                capacity = "Self-Healing State",
                architecture = "Sender Worker -> Gateway Error Handler -> Backoff Timer -> DLQ Broker"
            ),
            NotificationFeature(
                id = "analytics",
                title = "Analytics & Reports",
                description = "Delivery status tracking, latency histograms, click-through-rate analytics, and hop-by-hop latency tracing pipelines.",
                icon = Icons.Default.Assessment,
                complexity = "Medium",
                capacity = "Sub-second logs",
                architecture = "Gateway Recipient Webhooks -> ClickHouse DB -> Grafana/Realtime Dashboard"
            )
        )
    }

    val selectedFeature = features.first { it.id == selectedFeatureId }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .testTag("push_notification_screen"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "SCALABLE PUSH NOTIFICATION SYSTEM DESIGNER",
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
                        text = "SELECT PUSH PLATFORM MODULE",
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

        // Interactive Architectural Flow Diagram
        item {
            InteractiveNotificationDiagram(feature = selectedFeature)
        }

        // Subsystem Metrics Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NotificationMetricCard(
                    title = "INTEGRATION DIFFICULTY",
                    value = selectedFeature.complexity,
                    color = when (selectedFeature.complexity) {
                        "Medium" -> Color(0xFF2E7D32)
                        "Hard" -> Color(0xFFE65100)
                        else -> Color(0xFFC62828)
                    },
                    modifier = Modifier.weight(1f)
                )
                NotificationMetricCard(
                    title = "SYSTEM throughput / CAPACITY",
                    value = selectedFeature.capacity,
                    color = Color(0xFF6750A4),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Interactive Sandbox Playgrounds
        item {
            NotificationInteractiveSandbox(feature = selectedFeature, state = state)
        }

        // Configuration and SDK Code templates
        item {
            NotificationServiceCode(feature = selectedFeature)
        }
    }
}

@Composable
fun InteractiveNotificationDiagram(feature: NotificationFeature) {
    val infiniteTransition = rememberInfiniteTransition(label = "push_pulse")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "push_diagram_pulse"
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
                text = "PUSH PIPELINE TOPOLOGY & MESSAGE DATAFLOWS",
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

                    val destinationY = if (feature.id == "retries") yLine + 20f else yLine - 10f

                    drawLine(
                        color = Color(0xFFCAC4D0),
                        start = Offset(node3X + 25f, yLine),
                        end = Offset(node4X - 20f, destinationY),
                        strokeWidth = 2f,
                        pathEffect = dashPattern
                    )

                    // Fluid transit particles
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
                    NodePill(label = "API Ingest", icon = Icons.Default.Send, color = Color(0xFF21005D), containerColor = Color(0xFFEADDFF))
                    NodePill(label = "Kafka queue", icon = Icons.Default.ViewStream, color = Color(0xFF1D1B20), containerColor = Color(0xFFE6E1E5))
                    NodePill(label = "Worker Engine", icon = Icons.Default.Bolt, color = Color.White, containerColor = Color(0xFF6750A4))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        NodePill(label = "Provider Edge", icon = Icons.Default.Send, color = Color(0xFF00796B), containerColor = Color(0xFFE0F2F1))
                        NodePill(label = "Dead Letter", icon = Icons.Default.Warning, color = Color(0xFFC62828), containerColor = Color(0xFFFFEBEE))
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationInteractiveSandbox(feature: NotificationFeature, state: InfinityState) {
    val scope = rememberCoroutineScope()
    val sandboxLogs = remember { mutableStateListOf<String>() }

    // Ingest Simulator states
    var pushTitle by remember { mutableStateOf("System Warning") }
    var pushBody by remember { mutableStateOf("Cluster #3 high latency detected on ScyllaDB.") }
    var selectedPlatform by remember { mutableStateOf("android") }
    var selectedPriority by remember { mutableStateOf("HIGH") }
    var dispatchStatus by remember { mutableStateOf("Idle") }
    var simulatedHops = remember { mutableStateListOf<Pair<String, Long>>() }
    var showMockNotificationBanner by remember { mutableStateOf(false) }

    // Scheduler Simulator states
    var scheduledDelaySec by remember { mutableStateOf("5") }
    var isSchedulingTimerActive by remember { mutableStateOf(false) }
    var secondsRemaining by remember { mutableStateOf(0) }
    var scheduleMessageText by remember { mutableStateOf("Server Maintenance Complete") }

    // Topics Broadcaster states
    var customTopicName by remember { mutableStateOf("system_alerts") }
    var fanOutSubscribers by remember { mutableStateOf("125000") }
    var isBroadcasting by remember { mutableStateOf(false) }
    var broadcastProgress by remember { mutableStateOf(0f) }
    var broadcastCount by remember { mutableStateOf(0) }

    // User Segment Estimator states
    var segmentRegionSelection by remember { mutableStateOf("US-East") }
    var segmentOnlySubscribed by remember { mutableStateOf(true) }
    var segmentMinAppVersion by remember { mutableStateOf("2.4") }
    var computedAudienceSize by remember { mutableStateOf(14580) }

    // Retry State Machine / DLQ states
    var isFlakyActive by remember { mutableStateOf(false) }
    var retryCount by remember { mutableStateOf(0) }
    var retryStatusMessage by remember { mutableStateOf("All sender tasks healthy.") }
    var dlqCount by remember { mutableStateOf(0) }

    // Analytics Dashboard local states
    var metricDeliveredPercent by remember { mutableStateOf(98.4f) }
    var metricOpenedPercent by remember { mutableStateOf(34.2f) }
    var metricBouncedPercent by remember { mutableStateOf(1.2f) }

    LaunchedEffect(feature.id) {
        sandboxLogs.clear()
        sandboxLogs.add("[NOTIFICATION] Linked sub-module emulator to screen: ${feature.title}")
    }

    // Effect to auto calculate audience estimate when criteria change
    LaunchedEffect(segmentRegionSelection, segmentOnlySubscribed, segmentMinAppVersion) {
        var base = when (segmentRegionSelection) {
            "US-East" -> 85000
            "EU-West" -> 62000
            "AP-South" -> 110000
            else -> 45000
        }
        if (segmentOnlySubscribed) base = (base * 0.75f).toInt()
        val versionMod = when (segmentMinAppVersion) {
            "1.0" -> 1.0f
            "2.0" -> 0.85f
            "2.4" -> 0.62f
            "3.0" -> 0.25f
            else -> 0.5f
        }
        computedAudienceSize = (base * versionMod).toInt()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "INTERACTIVE SANDBOX PLAYGROUND",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Trigger real-time push dispatches, view hop-by-hop delivery telemetry, and model network retries.",
                fontSize = 8.sp,
                color = Color(0xFF49454F)
            )

            Spacer(modifier = Modifier.height(10.dp))

            when (feature.id) {
                "ingest" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Instant Multi-platform Ingestion Console",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D)
                            )

                            // Platform Row Selector
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("android", "ios", "web").forEach { platform ->
                                    val isPlatformSelected = selectedPlatform == platform
                                    Button(
                                        onClick = { selectedPlatform = platform },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isPlatformSelected) Color(0xFF6750A4) else Color(0xFFF3EDF7),
                                            contentColor = if (isPlatformSelected) Color.White else Color(0xFF49454F)
                                        ),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.height(24.dp),
                                        contentPadding = PaddingValues(horizontal = 6.dp)
                                    ) {
                                        Text(platform.uppercase(), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = pushTitle,
                            onValueChange = { pushTitle = it },
                            label = { Text("Notification Title", fontSize = 8.sp) },
                            textStyle = TextStyle(fontSize = 10.sp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        )

                        OutlinedTextField(
                            value = pushBody,
                            onValueChange = { pushBody = it },
                            label = { Text("Message Body", fontSize = 8.sp) },
                            textStyle = TextStyle(fontSize = 10.sp),
                            modifier = Modifier.fillMaxWidth().height(56.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Priority Level:", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("HIGH", "NORMAL").forEach { prio ->
                                    val isSelected = selectedPriority == prio
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedPriority = prio },
                                        label = { Text(prio, fontSize = 8.sp) },
                                        modifier = Modifier.height(24.dp)
                                    )
                                }
                            }
                        }

                        // Hop Telemetry View
                        if (simulatedHops.isNotEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9FA)),
                                border = BorderStroke(1.dp, Color(0xFFE6E1E5))
                            ) {
                                Column(modifier = Modifier.padding(6.dp)) {
                                    Text(
                                        text = "HOP-BY-HOP DELIVERY TRACING TELEMETRY (REALTIME)",
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF6750A4)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    simulatedHops.forEach { hop ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(text = "• ${hop.first}", fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                                            Text(text = "${hop.second} ms", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (dispatchStatus != "Sending") {
                                    scope.launch {
                                        dispatchStatus = "Sending"
                                        simulatedHops.clear()
                                        sandboxLogs.add("[INGEST] Received dispatch HTTP request. Platform: $selectedPlatform, Priority: $selectedPriority")
                                        
                                        delay(250)
                                        simulatedHops.add("Client Request -> Envoy Router Ingress" to 12)
                                        delay(200)
                                        simulatedHops.add("Envoy Proxy -> Payload Normalizer VM" to 8)
                                        delay(300)
                                        simulatedHops.add("Normalizer -> Kafka Push buffer write" to 4)
                                        delay(250)
                                        val platformName = when (selectedPlatform) {
                                            "android" -> "FCM (Firebase Cloud Messaging)"
                                            "ios" -> "APNs (Apple Push Notification service)"
                                            else -> "Web Push Edge Dispatcher"
                                        }
                                        simulatedHops.add("Kafka consumer -> Platform Broker ($platformName)" to 45)
                                        delay(300)
                                        simulatedHops.add("Broker -> Recipient Device Handshake" to 110)
                                        
                                        dispatchStatus = "Delivered"
                                        sandboxLogs.add("[DELIVERED] Push dispatched successfully across edge gateways.")
                                        state.addLog("Notification Dispatched: '$pushTitle'")
                                        
                                        // Show visual mock notification sliding down
                                        showMockNotificationBanner = true
                                        delay(4000)
                                        showMockNotificationBanner = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Text(if (dispatchStatus == "Sending") "COMPILING TELEMETRY..." else "DISPATCH SCALABLE TEST PUSH", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                "scheduler" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Cron Timing & Partitioned Delay Queues",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                        Text(
                            text = "Schedule alert triggers. The queue uses Redis Sorted Sets where scores represent epoch delivery timestamps.",
                            fontSize = 8.sp,
                            color = Color(0xFF49454F)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = scheduledDelaySec,
                                onValueChange = { scheduledDelaySec = it },
                                label = { Text("Delay (seconds)", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 10.sp, fontFamily = FontFamily.Monospace),
                                singleLine = true,
                                modifier = Modifier.weight(1f).height(48.dp)
                            )

                            OutlinedTextField(
                                value = scheduleMessageText,
                                onValueChange = { scheduleMessageText = it },
                                label = { Text("Scheduled Body", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 10.sp),
                                singleLine = true,
                                modifier = Modifier.weight(2f).height(48.dp)
                            )
                        }

                        if (isSchedulingTimerActive) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                                border = BorderStroke(1.dp, Color(0xFFFFB74D))
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = Color(0xFFE65100)
                                        )
                                        Text(
                                            text = "Awaiting execution trigger in timing wheel... ",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFE65100)
                                        )
                                    }
                                    Text(
                                        text = "${secondsRemaining}s remaining",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFFE65100)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (!isSchedulingTimerActive) {
                                    val sec = scheduledDelaySec.toIntOrNull() ?: 5
                                    scope.launch {
                                        isSchedulingTimerActive = true
                                        secondsRemaining = sec
                                        sandboxLogs.add("[SCHEDULER] Queued alert payload. Key score: ${System.currentTimeMillis() + (sec * 1000)}. Queue: zset:delay_queue:default")
                                        
                                        while (secondsRemaining > 0) {
                                            delay(1000)
                                            secondsRemaining--
                                        }
                                        
                                        isSchedulingTimerActive = false
                                        sandboxLogs.add("[DISPATCH] Delay threshold hit! Timer wheel executed task payload.")
                                        state.addLog("Scheduled Alert Fired: '$scheduleMessageText'")
                                        
                                        // Trigger screen mock notification
                                        pushTitle = "Scheduled Alert"
                                        pushBody = scheduleMessageText
                                        showMockNotificationBanner = true
                                        delay(4000)
                                        showMockNotificationBanner = false
                                    }
                                }
                            },
                            enabled = !isSchedulingTimerActive,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100))
                        ) {
                            Text(if (isSchedulingTimerActive) "TIMER WHEEL SPINNING..." else "QUEUE FUTURE TRIGGER TASK", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                "topics" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Massive Scale Topic Broadcasting Engine",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = customTopicName,
                                onValueChange = { customTopicName = it },
                                label = { Text("Topic Channel String", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 10.sp, fontFamily = FontFamily.Monospace),
                                singleLine = true,
                                modifier = Modifier.weight(1f).height(48.dp)
                            )

                            OutlinedTextField(
                                value = fanOutSubscribers,
                                onValueChange = { fanOutSubscribers = it },
                                label = { Text("Target Subscriber Count", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 10.sp, fontFamily = FontFamily.Monospace),
                                singleLine = true,
                                modifier = Modifier.weight(1f).height(48.dp)
                            )
                        }

                        if (isBroadcasting) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                LinearProgressIndicator(
                                    progress = { broadcastProgress },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                    color = Color(0xFF6750A4),
                                    trackColor = Color(0xFFE6E1E5)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Fanning out across Kafka partitions... ${broadcastCount} dispatched",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF6750A4)
                                    )
                                    Text(text = "${(broadcastProgress * 100).toInt()}%", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (!isBroadcasting) {
                                    val subCount = fanOutSubscribers.toIntOrNull() ?: 125000
                                    scope.launch {
                                        isBroadcasting = true
                                        broadcastProgress = 0f
                                        broadcastCount = 0
                                        sandboxLogs.add("[BROADCAST] Fetched topic registry for subscription channel '$customTopicName'")
                                        sandboxLogs.add("[BROADCAST] Mapping $subCount targets to partitioned parallel Dispatch worker array.")
                                        
                                        while (broadcastProgress < 1f) {
                                            delay(200)
                                            broadcastProgress += 0.2f
                                            broadcastCount = (subCount * broadcastProgress).toInt()
                                            sandboxLogs.add("[BROADCAST] Chunk partition dispatch stream: ${broadcastCount} packets pushed.")
                                        }
                                        
                                        isBroadcasting = false
                                        sandboxLogs.add("[COMPLETE] Broadcast complete. Total fan-out volume: $subCount notifications in 1.4 seconds.")
                                        state.addLog("Topic Broadcast Delivered: '$customTopicName' ($subCount targets)")
                                    }
                                }
                            },
                            enabled = !isBroadcasting,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Text("COMMENCE PARALLEL BROADCAST", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                "segments" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Audience Cohort Compiler & Demographics",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Region Filter:", fontSize = 8.5.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("US-East", "EU-West", "AP-South").forEach { reg ->
                                    val isSelected = segmentRegionSelection == reg
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { segmentRegionSelection = reg },
                                        label = { Text(reg, fontSize = 8.sp) },
                                        modifier = Modifier.height(24.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Min App Version Required:", fontSize = 8.5.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("1.0", "2.0", "2.4", "3.0").forEach { ver ->
                                    val isSelected = segmentMinAppVersion == ver
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { segmentMinAppVersion = ver },
                                        label = { Text("v$ver", fontSize = 8.sp) },
                                        modifier = Modifier.height(24.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = segmentOnlySubscribed,
                                onCheckedChange = { segmentOnlySubscribed = it },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Only users with push settings OPT-IN active", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                        }

                        // Audience Estimate Card with custom canvas graph representation
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                            border = BorderStroke(1.dp, Color(0xFF9CCC65))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Canvas(modifier = Modifier.size(42.dp)) {
                                    val percent = (computedAudienceSize.toFloat() / 110000f).coerceIn(0.05f, 1f)
                                    drawArc(
                                        color = Color(0xFFE0E0E0),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 4.dp.toPx())
                                    )
                                    drawArc(
                                        color = Color(0xFF4CAF50),
                                        startAngle = -90f,
                                        sweepAngle = percent * 360f,
                                        useCenter = false,
                                        style = Stroke(width = 4.dp.toPx())
                                    )
                                }

                                Column {
                                    Text(
                                        text = "ESTIMATED TARGET AUDIENCE COHORT SIZE",
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )
                                    Text(
                                        text = "${String.format("%,d", computedAudienceSize)} Active Device IDs",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B5E20)
                                    )
                                    Text(
                                        text = "Query generated in 1.2ms. Index hits: ClickHouse cohort_metadata partitioned table.",
                                        fontSize = 7.sp,
                                        color = Color(0xFF49454F)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                sandboxLogs.add("[SEGMENT] Generated dynamic static cohort ID: coh_grp_${Random.nextInt(1000, 9999)}")
                                sandboxLogs.add("[SEGMENT] Compiled ClickHouse filter query. Total target nodes cached in Redis cache: $computedAudienceSize")
                                state.addLog("Compiled Audience Cohort: $computedAudienceSize users")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                        ) {
                            Text("SAVE SEGMENT COHORT", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                "retries" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Transient Error Handler, Backoffs & DLQ State",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                        Text(
                            text = "Model a flaky downstream APNs/FCM network drop. The platform automatically triggers 3 retries (exponential backoff with jitter) before routing to the DLQ.",
                            fontSize = 8.sp,
                            color = Color(0xFF49454F)
                        )

                        // State box
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isFlakyActive) Color(0xFFFFF3E0) else Color(0xFFFFEBEE)
                            ),
                            border = BorderStroke(1.dp, if (isFlakyActive) Color(0xFFFFE0B2) else Color(0xFFFFCDD2))
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = "MONITOR: ACTIVE SYSTEM RETRY SEQUENCE",
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFlakyActive) Color(0xFFE65100) else Color(0xFFC62828)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = retryStatusMessage,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isFlakyActive) Color(0xFFE65100) else Color(0xFFC62828)
                                    )
                                    Text(
                                        text = "Retry Count: $retryCount/3",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (isFlakyActive) Color(0xFFE65100) else Color(0xFFC62828)
                                    )
                                }
                            }
                        }

                        // DLQ Status representation
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                            border = BorderStroke(1.dp, Color(0xFFE0E0E0))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "dlq",
                                        tint = if (dlqCount > 0) Color(0xFFC62828) else Color.Gray,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Column {
                                        Text(text = "DEAD LETTER QUEUE (DLQ) EXHAUSTED SINK", fontSize = 7.5.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                        Text(text = "$dlqCount failed messages stored", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (dlqCount > 0) Color(0xFFC62828) else Color.Black)
                                    }
                                }

                                if (dlqCount > 0) {
                                    Button(
                                        onClick = {
                                            dlqCount = 0
                                            retryStatusMessage = "All sender tasks healthy."
                                            sandboxLogs.add("[DLQ] Manually reprocessed and flushed DLQ items.")
                                            state.addLog("Flushed Dead-Letter Queue items.")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF625B71)),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.height(28.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp)
                                    ) {
                                        Text("REPROCESS DLQ", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (!isFlakyActive) {
                                    scope.launch {
                                        isFlakyActive = true
                                        retryCount = 0
                                        retryStatusMessage = "DISPATCHING PACKET..."
                                        sandboxLogs.add("[SEND] Dispatching message. Simulating downstream TCP connection loss.")
                                        
                                        // Attempt 1
                                        delay(800)
                                        retryCount = 1
                                        retryStatusMessage = "ATTEMPT 1 FAILED - Timeout 500ms. Backing off 1 sec..."
                                        sandboxLogs.add("[RETRY 1] Connection reset. Calculating next offset: 1000ms + Jitter.")
                                        
                                        // Attempt 2
                                        delay(1200)
                                        retryCount = 2
                                        retryStatusMessage = "ATTEMPT 2 FAILED - 502 Bad Gateway. Backing off 2 sec..."
                                        sandboxLogs.add("[RETRY 2] Gateway drop. Calculating next offset: 2000ms + Jitter.")
                                        
                                        // Attempt 3
                                        delay(2200)
                                        retryCount = 3
                                        retryStatusMessage = "ATTEMPT 3 FAILED - 504 Gateway Timeout. Escalating to DLQ..."
                                        sandboxLogs.add("[RETRY 3] Maximum retry threshold reached. Extracting context to DLQ packet.")
                                        
                                        delay(800)
                                        isFlakyActive = false
                                        dlqCount++
                                        retryStatusMessage = "ESCALATED TO DLQ SUCCESSFUL"
                                        sandboxLogs.add("[DLQ] Appended payload to 'dead_letter_queue:apns_fcm_errors'. Error: Connection reset.")
                                        state.addLog("Push Retry Exhausted. Sent to DLQ.")
                                    }
                                }
                            },
                            enabled = !isFlakyActive,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                        ) {
                            Text(if (isFlakyActive) "RETRYING PACKETS..." else "SIMULATE NETWORK FLAKE & TEST EXH", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                "analytics" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Realtime Delivery Funnel & Latency",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                        Text(
                            text = "Track the conversion rates (Dispatched -> Delivered -> Opened -> Bounced) across all edge push pipelines.",
                            fontSize = 8.sp,
                            color = Color(0xFF49454F)
                        )

                        // Slider controls to manipulate telemetry data
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Delivered: ${(metricDeliveredPercent).toInt()}%", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Slider(
                                    value = metricDeliveredPercent,
                                    onValueChange = { metricDeliveredPercent = it },
                                    valueRange = 85f..100f,
                                    modifier = Modifier.height(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Opened: ${(metricOpenedPercent).toInt()}%", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Slider(
                                    value = metricOpenedPercent,
                                    onValueChange = { metricOpenedPercent = it },
                                    valueRange = 10f..60f,
                                    modifier = Modifier.height(20.dp)
                                )
                            }
                        }

                        // Visualization Bar Graph
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFCAC4D0))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = "LIVE DELIVERY CONVERSION FUNNEL", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF49454F))
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    val funnelBars = listOf(
                                        Triple("Sent", 100f, Color(0xFF6750A4)),
                                        Triple("Delivered", metricDeliveredPercent, Color(0xFF2E7D32)),
                                        Triple("Opened", metricOpenedPercent, Color(0xFF0288D1)),
                                        Triple("Bounced", metricBouncedPercent * 10f, Color(0xFFC62828)) // Scale up bounced slightly for visibility
                                    )

                                    funnelBars.forEach { bar ->
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = if (bar.first == "Bounced") "${metricBouncedPercent}%" else "${bar.second.toInt()}%",
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height((bar.second * 0.6f).dp)
                                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                    .background(bar.third)
                                            )
                                            Text(
                                                text = bar.first,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF49454F)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                sandboxLogs.add("[ANALYTICS] Dispatched background fetch query.")
                                sandboxLogs.add("[ANALYTICS] Loaded 12M telemetry records in 15ms from ClickHouse db cluster.")
                                state.addLog("Refreshed Delivery Analytics")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Text("REFRESH ANALYTICS DATA", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dynamic Mock Phone Notification Slide-down Banner
            AnimatedVisibility(
                visible = showMockNotificationBanner,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF322F37)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(0xFF6750A4), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "push",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = pushTitle,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "now",
                                    fontSize = 7.5.sp,
                                    color = Color(0xFFCAC4D0)
                                )
                            }
                            Text(
                                text = pushBody,
                                fontSize = 8.5.sp,
                                color = Color(0xFFE6E1E5),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sandbox Logs Output
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(95.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1D1B20)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "CONSOLE REALTIME TRANSACTION TELEMETRY",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD0BCFF),
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        Column {
                            sandboxLogs.forEach { log ->
                                Text(
                                    text = log,
                                    fontSize = 7.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (log.contains("[ERROR]") || log.contains("[FAIL]")) Color(0xFFF2B8B5) else Color(0xFFE6E1E5),
                                    lineHeight = 9.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationServiceCode(feature: NotificationFeature) {
    val codeContent = when (feature.id) {
        "ingest" -> """
// gRPC Payload Normalization Service Protobuf
syntax = "proto3";
package com.example.push;

service PushIngestService {
  rpc DispatchPush(PushRequest) returns (PushResponse);
}

message PushRequest {
  string title = 1;
  string body = 2;
  repeated string device_tokens = 3;
  enum Platform {
    ANDROID = 0;
    IOS = 1;
    WEB_PUSH = 2;
  }
  Platform platform = 4;
  map<string, string> custom_data = 5;
  int32 time_to_live_sec = 6;
  string priority = 7;
}

message PushResponse {
  string correlation_id = 1;
  int32 target_count = 2;
  bool success = 3;
}
        """.trimIndent()

        "scheduler" -> """
// Timing Wheel Delayed Job Broker (Redis ZSet-based scheduler)
class DistributedScheduler(val redisClient: RedisClusterClient) {
    
    fun scheduleAlert(jobId: String, payload: String, delaySec: Long) {
        val triggerEpoch = System.currentTimeMillis() + (delaySec * 1000)
        // Add alert to sorted set with score as trigger timestamp
        redisClient.zadd("delay_queue:default", triggerEpoch.toDouble(), jobId)
        redisClient.hset("delay_payloads", jobId, payload)
    }

    fun pollDueJobs() {
        val now = System.currentTimeMillis().toDouble()
        // Fetch and remove jobs past their trigger timestamp
        val dueJobs = redisClient.zrangeByScoreWithScores("delay_queue:default", 0.0, now)
        for (job in dueJobs) {
            val success = redisClient.zrem("delay_queue:default", job.value)
            if (success > 0) {
                val payload = redisClient.hget("delay_payloads", job.value)
                dispatchToKafka(job.value, payload)
            }
        }
    }
}
        """.trimIndent()

        "topics" -> """
// Pub/Sub Broadcast Fan-out Orchestration (High Throughput Kafka Engine)
class TopicPublisher(val kafkaProducer: KafkaProducer<String, String>) {
    
    fun broadcastToTopic(topicName: String, alertPayload: String) {
        // Fetch active subscriber device tokens mapped to topic partitions
        val subscribers = database.query("SELECT device_token, platform FROM subscriptions WHERE topic = ?", topicName)
        
        // Chunk and dispatch to Kafka partition pools dynamically
        val messages = subscribers.map { sub ->
            val partitionKey = sub.device_token.hashCode().absoluteValue % 32
            ProducerRecord(
                "push-delivery-stream-v1",
                partitionKey,
                sub.platform,
                JSON.stringify(mapOf("token" to sub.device_token, "payload" to alertPayload))
            )
        }
        
        kafkaProducer.sendBatch(messages)
    }
}
        """.trimIndent()

        "segments" -> """
// ClickHouse Target Segment Database Cohort Compilation
SELECT 
    device_token, 
    os_name, 
    app_version, 
    ip_country
FROM user_metadata_cohorts
WHERE 
    ip_country = 'US'
    AND os_name = 'Android'
    AND app_version >= '2.4'
    AND last_active_epoch >= (now() - INTERVAL 7 DAY)
    AND push_opt_in = 1
FORMAT TabSeparatedWithNames;
        """.trimIndent()

        "retries" -> """
// Exponential Backoff retry engine with full Jitter (AWS Full Jitter Algorithm)
class RetryWorker {
    fun executeSendWithRetry(payload: PushPayload, maxRetries: Int = 3) {
        var attempt = 0
        var success = false
        val baseDelayMs = 1000L
        val maxDelayMs = 30000L

        while (!success && attempt < maxRetries) {
            try {
                gatewayProvider.deliver(payload)
                success = true
            } catch (e: TransientConnectionException) {
                attempt++
                if (attempt >= maxRetries) {
                    escalateToDeadLetterQueue(payload, e.message)
                    throw e
                }
                // Exponential backoff with full randomized Jitter
                val expFactor = 2.0.pow(attempt).toLong()
                val tempBackoff = (baseDelayMs * expFactor).coerceAtMost(maxDelayMs)
                val finalJitteredBackoff = Random.nextLong(0, tempBackoff)
                
                Thread.sleep(finalJitteredBackoff)
            }
        }
    }
}
        """.trimIndent()

        else -> """
// Delivery Report Webhook API Endpoint
@RestController
@RequestMapping("/v1/webhooks")
class DeliveryReportController(val analyticsLogger: ClickHouseLogger) {

    @PostMapping("/delivery-status")
    fun receiveDeliveryReport(@RequestBody report: DeliveryStatusReport): ResponseEntity<Void> {
        analyticsLogger.logHopLatency(
            messageId = report.messageId,
            hop = report.hopName,
            latencyMs = report.latencyMs,
            status = report.status,
            platform = report.devicePlatform
        )
        return ResponseEntity.ok().build()
    }
}
        """.trimIndent()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PRODUCTION SPECIFICATIONS & CODE SCHEMA",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF21005D)
                )
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = "Code",
                    tint = Color(0xFF21005D),
                    modifier = Modifier.size(14.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            SelectionContainer {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, shape = RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFE6E1E5), shape = RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = codeContent,
                        fontSize = 7.5.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF1D1B20),
                        lineHeight = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationMetricCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

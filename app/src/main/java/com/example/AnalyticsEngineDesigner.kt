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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import androidx.compose.ui.graphics.StrokeCap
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

// Models for our Interactive Analytics Engine
data class AnalyticsEvent(
    val id: String,
    val name: String,
    val timestamp: String,
    val platform: String,
    val params: Map<String, String>,
    val sessionId: String
)

data class UserSession(
    val id: String,
    val userIp: String,
    val durationSec: Int,
    val country: String,
    val device: String,
    val clicks: List<String>,
    val isActive: Boolean
)

data class CrashRecord(
    val exceptionType: String,
    val threadName: String,
    val message: String,
    val timestamp: String,
    val stackTrace: String,
    val isFatal: Boolean
)

data class CohortRetention(
    val startWeek: String,
    val size: Int,
    val week1: Float,
    val week2: Float,
    val week3: Float,
    val week4: Float
)

@Composable
fun AnalyticsEngineDesignerScreen(state: InfinityState) {
    var activeSubTab by remember { mutableStateOf("dashboard") }
    val scope = rememberCoroutineScope()
    
    // Core Engine Simulated States
    val liveEvents = remember { mutableStateListOf<AnalyticsEvent>() }
    val activeSessions = remember { mutableStateListOf<UserSession>() }
    val crashLog = remember { mutableStateListOf<CrashRecord>() }
    
    // Counters for Live Metrics
    var totalEventsCount by remember { mutableStateOf(142405) }
    var runningDau by remember { mutableStateOf(14850) }
    var runningMau by remember { mutableStateOf(112400) }
    var activeSessionsCount by remember { mutableStateOf(842) }
    var simulatedCrashCount by remember { mutableStateOf(3) }
    
    // Cohorts mock data
    val cohorts = remember {
        listOf(
            CohortRetention("Week of Jun 01", 1250, 0.82f, 0.64f, 0.52f, 0.44f),
            CohortRetention("Week of Jun 08", 1420, 0.79f, 0.58f, 0.48f, 0.39f),
            CohortRetention("Week of Jun 15", 1380, 0.85f, 0.67f, 0.55f, 0.47f),
            CohortRetention("Week of Jun 22", 1510, 0.88f, 0.71f, 0.60f, 0.51f),
            CohortRetention("Week of Jun 29", 1150, 0.91f, 0.74f, 0.63f, 0.54f)
        )
    }

    // Initialize with some seed data
    LaunchedEffect(Unit) {
        if (liveEvents.isEmpty()) {
            val df = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            // Seed a few initial historical logs
            liveEvents.add(AnalyticsEvent("evt_1", "app_launch", df.format(Date(System.currentTimeMillis() - 15000)), "Android", mapOf("version" to "1.2.0", "build" to "405"), "sess_a84b"))
            liveEvents.add(AnalyticsEvent("evt_2", "view_home", df.format(Date(System.currentTimeMillis() - 12000)), "Android", mapOf("source" to "notification"), "sess_a84b"))
            liveEvents.add(AnalyticsEvent("evt_3", "click_banner", df.format(Date(System.currentTimeMillis() - 9000)), "iOS", mapOf("banner_id" to "promo_q3"), "sess_bc31"))
            liveEvents.add(AnalyticsEvent("evt_4", "add_to_cart", df.format(Date(System.currentTimeMillis() - 6000)), "Web", mapOf("item_id" to "prod_98a", "price" to "49.99"), "sess_d32f"))
        }
        
        if (activeSessions.isEmpty()) {
            activeSessions.add(UserSession("sess_a84b", "104.22.4.98", 124, "United States", "Pixel 8 Pro", listOf("app_launch", "view_home", "click_search"), true))
            activeSessions.add(UserSession("sess_bc31", "182.16.89.5", 345, "Germany", "iPhone 15", listOf("app_launch", "view_home", "click_banner", "add_to_cart"), true))
            activeSessions.add(UserSession("sess_d32f", "95.201.2.14", 412, "Canada", "MacBook Pro M3", listOf("view_home", "click_search", "apply_coupon"), true))
            activeSessions.add(UserSession("sess_ef72", "201.12.54.3", 56, "Brazil", "Samsung Galaxy S24", listOf("app_launch", "register_start"), true))
        }

        if (crashLog.isEmpty()) {
            crashLog.add(CrashRecord(
                "java.lang.NullPointerException",
                "main",
                "Attempt to invoke virtual method 'java.lang.String com.example.model.User.getName()' on a null object reference",
                "2026-06-30 08:14:22",
                "at com.example.analytics.DashboardFragment.updateUI(DashboardFragment.kt:42)\nat com.example.analytics.DashboardFragment.onViewCreated(DashboardFragment.kt:28)\nat androidx.fragment.app.Fragment.performViewCreated(Fragment.java:3111)",
                true
            ))
            crashLog.add(CrashRecord(
                "java.lang.IndexOutOfBoundsException",
                "pool-3-thread-2",
                "Index 4 out of bounds for length 4",
                "2026-06-30 09:02:11",
                "at java.util.ArrayList.get(ArrayList.java:435)\nat com.example.analytics.QueueManager.processBatch(QueueManager.kt:114)\nat java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1149)",
                false
            ))
        }
    }

    // Dynamic Traffic Simulation loop
    LaunchedEffect(state.trafficLoad) {
        while (true) {
            delay(2000 + Random.nextLong(2000))
            // Increase counts relative to traffic load
            val multiplier = (1 + (state.trafficLoad * 5)).toInt()
            totalEventsCount += multiplier
            if (Random.nextFloat() > 0.65f) {
                // Generate simulated live events
                val df = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                val eventNames = listOf("view_item", "click_button", "purchase_completed", "app_background", "api_handshake", "payment_failed")
                val selectedName = eventNames.random()
                val platforms = listOf("Android", "iOS", "Web")
                val params = when (selectedName) {
                    "view_item" -> mapOf("item_id" to "prod_${Random.nextInt(100, 999)}", "category" to "electronics")
                    "click_button" -> mapOf("element" to "checkout_now", "screen" to "cart_view")
                    "purchase_completed" -> mapOf("amount_usd" to "${Random.nextInt(10, 250)}.00", "gateway" to "stripe")
                    "payment_failed" -> mapOf("error_code" to "insufficient_funds", "amount" to "145.00")
                    else -> mapOf("latency_ms" to "${Random.nextInt(20, 150)}")
                }
                val randomSession = activeSessions.randomOrNull()?.id ?: "sess_${Random.nextInt(1000, 9999)}"
                val newEvt = AnalyticsEvent(
                    id = "evt_${System.currentTimeMillis()}",
                    name = selectedName,
                    timestamp = df.format(Date()),
                    platform = platforms.random(),
                    params = params,
                    sessionId = randomSession
                )
                
                liveEvents.add(0, newEvt)
                if (liveEvents.size > 20) {
                    liveEvents.removeLast()
                }

                // Randomly append parameters and logs to system log
                if (Random.nextFloat() > 0.85f) {
                    state.addLog("[ANALYTICS] Pipeline processed event: '$selectedName' for session $randomSession")
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .testTag("analytics_engine_screen"),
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
                            colors = listOf(Color(0xFF1E1B4B), Color(0xFF312E81))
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
                            text = "INFINITY ANALYTICS ENGINE",
                            color = Color(0xFF818CF8),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Real-time Multi-platform Telemetry Hub",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ClickHouse OLAP storage connected with Kafka Event Streaming Buffers.",
                            color = Color(0xFFC7D2FE),
                            fontSize = 9.sp,
                            lineHeight = 12.sp
                        )
                    }
                    
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = "Analytics Icon",
                        tint = Color(0xFF818CF8),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        // Subtabs Navigation Row
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFD0BCFF))
            ) {
                Column(modifier = Modifier.padding(6.dp)) {
                    Text(
                        text = "ANALYTICS MODULES",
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
                        val subTabsList = listOf(
                            Triple("dashboard", "Dashboard", Icons.Default.GridView),
                            Triple("events", "Events & Crashes", Icons.Default.PostAdd),
                            Triple("funnel", "Funnels", Icons.Default.FilterAlt),
                            Triple("retention", "Retention Table", Icons.Default.CalendarMonth),
                            Triple("sessions", "User Sessions", Icons.Default.DirectionsRun),
                            Triple("exports", "Data Exporter", Icons.Default.ImportExport)
                        )
                        
                        items(subTabsList) { tab ->
                            val isSelected = activeSubTab == tab.first
                            Button(
                                onClick = { activeSubTab = tab.first },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) Color(0xFF6750A4) else Color.White,
                                    contentColor = if (isSelected) Color.White else Color(0xFF49454F)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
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

        // Subtab Display Container
        item {
            AnimatedContent(
                targetState = activeSubTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
                },
                label = "analytics_panels"
            ) { targetTab ->
                when (targetTab) {
                    "dashboard" -> DashboardPanel(
                        totalEvents = totalEventsCount,
                        dau = runningDau,
                        mau = runningMau,
                        activeSessions = activeSessionsCount,
                        crashCount = simulatedCrashCount,
                        liveEventsList = liveEvents,
                        state = state
                    )
                    "events" -> EventsPanel(
                        liveEventsList = liveEvents,
                        crashesList = crashLog,
                        onAddEvent = { name, platform, category, amount ->
                            val df = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                            val pMap = mutableMapOf<String, String>()
                            if (category.isNotEmpty()) pMap["category"] = category
                            if (amount.isNotEmpty()) pMap["amount_usd"] = amount
                            val newEvt = AnalyticsEvent(
                                id = "evt_${System.currentTimeMillis()}",
                                name = name,
                                timestamp = df.format(Date()),
                                platform = platform,
                                params = pMap,
                                sessionId = activeSessions.randomOrNull()?.id ?: "sess_direct"
                            )
                            liveEvents.add(0, newEvt)
                            totalEventsCount++
                            state.addLog("[INGESTION] Triggered custom event: $name")
                        },
                        onSimulateCrash = { excName, excMsg, isFatal ->
                            val df = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                            val currentStamp = df.format(Date())
                            val customTrace = """
                                at com.example.analytics.AppEngine.executeTask(AppEngine.kt:${Random.nextInt(15, 300)})
                                at com.example.analytics.BackgroundWorker.run(BackgroundWorker.kt:88)
                                at java.lang.Thread.run(Thread.java:1012)
                            """.trimIndent()
                            val newCrash = CrashRecord(excName, "analytics-scheduler-thread", excMsg, currentStamp, customTrace, isFatal)
                            crashLog.add(0, newCrash)
                            simulatedCrashCount++
                            state.addLog("[CRASH] Logged simulation of Exception: $excName")
                        }
                    )
                    "funnel" -> FunnelPanel()
                    "retention" -> RetentionPanel(cohorts = cohorts)
                    "sessions" -> SessionsPanel(activeSessionsList = activeSessions)
                    "exports" -> ExportsPanel(
                        totalEvents = totalEventsCount,
                        liveEventsList = liveEvents,
                        crashesList = crashLog,
                        state = state
                    )
                }
            }
        }
        
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

// 1. DASHBOARD COMPONENT PANEL
@Composable
fun DashboardPanel(
    totalEvents: Int,
    dau: Int,
    mau: Int,
    activeSessions: Int,
    crashCount: Int,
    liveEventsList: List<AnalyticsEvent>,
    state: InfinityState
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // High-level KPI Stats Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AnalyticsMetricCard(
                title = "TOTAL EVENTS INGESTED",
                value = String.format("%,d", totalEvents),
                icon = Icons.Default.Storage,
                color = Color(0xFF6750A4),
                modifier = Modifier.weight(1f)
            )
            AnalyticsMetricCard(
                title = "ACTIVE USER STICKINESS",
                value = String.format("%.1f%%", (dau.toFloat() / mau.toFloat()) * 100f),
                subtitle = "DAU/MAU Ratio",
                icon = Icons.Default.TrendingUp,
                color = Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AnalyticsMetricCard(
                title = "DAILY ACTIVE USERS (DAU)",
                value = String.format("%,d", dau),
                subtitle = "MAU: ${String.format("%,d", mau)}",
                icon = Icons.Default.PeopleOutline,
                color = Color(0xFF2563EB),
                modifier = Modifier.weight(1f)
            )
            AnalyticsMetricCard(
                title = "SESSION CRASH RATE",
                value = String.format("%.2f%%", (crashCount.toFloat() / activeSessions.toFloat()) * 100f),
                subtitle = "$crashCount total incidents",
                icon = Icons.Default.BugReport,
                color = if (crashCount > 4) Color(0xFFEF4444) else Color(0xFFF59E0B),
                modifier = Modifier.weight(1f)
            )
        }

        // Live Active Users Trend Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE6E1E5)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "HOURLY TRAFFIC TREND (EVENTS/MIN)",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Peak ingestion: 12,400 e/m • Dynamic Load: ${(state.trafficLoad * 100).toInt()}%",
                            fontSize = 8.sp,
                            color = Color(0xFF49454F)
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFFFEBEE))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "LIVE FEED",
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Render dynamic beautiful graph on Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val progressTransition = rememberInfiniteTransition("graph_pulse")
                    val shiftProgress by progressTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(4000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "shift"
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        
                        // Draw grid lines
                        val gridPaint = Color(0xFFF3F4F6)
                        for (i in 1..3) {
                            val y = height * (i / 4f)
                            drawLine(
                                color = gridPaint,
                                start = Offset(0f, y),
                                end = Offset(width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Coordinates for points
                        val basePoints = listOf(0.1f, 0.25f, 0.18f, 0.45f, 0.35f, 0.65f, 0.52f, 0.88f, 0.72f, 0.95f)
                        val points = basePoints.map { it * (0.6f + state.trafficLoad * 0.4f) }
                        val stepX = width / (points.size - 1)
                        val path = androidx.compose.ui.graphics.Path()

                        // Build smooth bezier curves
                        for (i in points.indices) {
                            val currentX = i * stepX
                            // Adjust height for graph bounds
                            val currentY = height - (points[i] * height * 0.8f) - (height * 0.1f)
                            
                            if (i == 0) {
                                path.moveTo(currentX, currentY)
                            } else {
                                val prevX = (i - 1) * stepX
                                val prevY = height - (points[i - 1] * height * 0.8f) - (height * 0.1f)
                                val controlX = (prevX + currentX) / 2f
                                path.quadraticBezierTo(controlX, prevY, controlX, currentY)
                                path.lineTo(currentX, currentY)
                            }
                        }

                        // Gradient stroke drawing
                        drawPath(
                            path = path,
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF3F51B5), Color(0xFF00BCD4), Color(0xFF4CAF50))
                            ),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        )

                        // Draw area under graph
                        val fillPath = androidx.compose.ui.graphics.Path().apply {
                            addPath(path)
                            lineTo(width, height)
                            lineTo(0f, height)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x333F51B5), Color(0x003F51B5))
                            )
                        )

                        // Draw blinking indicator on the final coordinate
                        val lastIndex = points.size - 1
                        val lastX = lastIndex * stepX
                        val lastY = height - (points[lastIndex] * height * 0.8f) - (height * 0.1f)
                        drawCircle(
                            color = Color(0xFFC62828),
                            radius = (4f + 2f * Math.sin(shiftProgress.toDouble() * 2 * Math.PI).toFloat()).dp.toPx(),
                            center = Offset(lastX, lastY)
                        )
                    }
                }
            }
        }

        // Live Event Feed Streams
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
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
                                .background(Color(0xFF4CAF50))
                        )
                        Text(
                            text = "INGESTION PIPELINE: LIVE EVENT STREAM",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF818CF8),
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = "Protobuf over Kafka",
                        fontSize = 7.5.sp,
                        color = Color.LightGray,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (liveEventsList.isEmpty()) {
                        Text(
                            text = "Listening for inbound payloads on topic 'analytics_events_v1'...",
                            fontSize = 8.sp,
                            color = Color.Gray,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        liveEventsList.take(4).forEach { event ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0x22FFFFFF))
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "[${event.timestamp}]",
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Gray
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                when (event.platform) {
                                                    "Android" -> Color(0xFF3DDC84)
                                                    "iOS" -> Color(0xFF000000)
                                                    else -> Color(0xFF0284C7)
                                                }
                                            )
                                            .padding(horizontal = 3.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = event.platform.uppercase(),
                                            fontSize = 6.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = event.name,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = event.params.toString(),
                                    fontSize = 7.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFFA5B4FC),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(130.dp),
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 2. EVENTS & CRASH SIMULATOR PANEL
@Composable
fun EventsPanel(
    liveEventsList: List<AnalyticsEvent>,
    crashesList: List<CrashRecord>,
    onAddEvent: (String, String, String, String) -> Unit,
    onSimulateCrash: (String, String, Boolean) -> Unit
) {
    var eventNameInput by remember { mutableStateOf("checkout_started") }
    var eventPlatformInput by remember { mutableStateOf("Android") }
    var eventCategoryInput by remember { mutableStateOf("e-commerce") }
    var eventAmountInput by remember { mutableStateOf("120.00") }
    
    var crashTypeInput by remember { mutableStateOf("java.lang.NullPointerException") }
    var crashMessageInput by remember { mutableStateOf("Attempt to read field 'id' on a null object") }
    var isFatalInput by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Event Fire Panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "EMULATE CUSTOM APPLICATION EVENT",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Trigger real-time telemetry events to populate OLAP query analytics instantly.",
                    fontSize = 8.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = eventNameInput,
                        onValueChange = { eventNameInput = it },
                        label = { Text("Event Name", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 9.5.sp),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp)
                    )
                    OutlinedTextField(
                        value = eventCategoryInput,
                        onValueChange = { eventCategoryInput = it },
                        label = { Text("Category", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 9.5.sp),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = eventAmountInput,
                        onValueChange = { eventAmountInput = it },
                        label = { Text("Amount USD (Optional)", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 9.5.sp),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                    )
                    
                    // Platform row choice
                    Row(
                        modifier = Modifier.weight(1.8f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Android", "iOS", "Web").forEach { plat ->
                            val isSelected = eventPlatformInput == plat
                            Button(
                                onClick = { eventPlatformInput = plat },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) Color(0xFF6750A4) else Color(0xFFF3EDF7),
                                    contentColor = if (isSelected) Color.White else Color(0xFF49454F)
                                ),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .height(26.dp)
                                    .weight(1f)
                            ) {
                                Text(plat, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        if (eventNameInput.isNotEmpty()) {
                            onAddEvent(eventNameInput, eventPlatformInput, eventCategoryInput, eventAmountInput)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("EMIT EVENT TO PIPELINE", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Crash Simulator Panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEF4444)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EMULATE CLIENT APP CRASH INCIDENT",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFDC2626)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Checkbox(
                            checked = isFatalInput,
                            onCheckedChange = { isFatalInput = it },
                            modifier = Modifier.size(16.dp)
                        )
                        Text("Fatal Crash", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                    }
                }
                
                Text(
                    text = "Forces the telemetry collector to ingest a simulated exception trace report.",
                    fontSize = 8.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = crashTypeInput,
                        onValueChange = { crashTypeInput = it },
                        label = { Text("Exception Class", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 9.5.sp, fontFamily = FontFamily.Monospace),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp)
                    )
                    OutlinedTextField(
                        value = crashMessageInput,
                        onValueChange = { crashMessageInput = it },
                        label = { Text("Error Message", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 9.5.sp),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        onSimulateCrash(crashTypeInput, crashMessageInput, isFatalInput)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("TRIGGER CLIENT CRASH REPORT", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Live Crash Logs Terminals
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "CRASH RECORD STACK TRACES (CLOUDWATCH / RETROFIT INGEST)",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFEF4444),
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(6.dp))

                SelectionContainer {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        crashesList.take(2).forEach { crash ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0x11FFFFFF))
                                    .padding(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${crash.exceptionType} (${if (crash.isFatal) "FATAL" else "NON-FATAL"})",
                                        color = Color(0xFFFCA5A5),
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = crash.timestamp,
                                        color = Color.LightGray,
                                        fontSize = 7.5.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Text(
                                    text = "Message: ${crash.message}",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                                Text(
                                    text = crash.stackTrace,
                                    color = Color.Gray,
                                    fontSize = 7.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. FUNNELS ANALYSIS PANEL
@Composable
fun FunnelPanel() {
    var step1Name by remember { mutableStateOf("app_open") }
    var step2Name by remember { mutableStateOf("view_product") }
    var step3Name by remember { mutableStateOf("add_to_cart") }
    var step4Name by remember { mutableStateOf("purchase_done") }

    // Drop-off factors
    var conversionRate1 by remember { mutableStateOf(100) } // Step 1 is always 100%
    var conversionRate2 by remember { mutableStateOf(68) }
    var conversionRate3 by remember { mutableStateOf(24) }
    var conversionRate4 by remember { mutableStateOf(8) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "CONVERSION FUNNEL ANALYTICS DESIGNER",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Track progression and friction points across multi-step user flows.",
                    fontSize = 8.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Input fields to customize funnel stages
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OutlinedTextField(
                        value = step1Name,
                        onValueChange = { step1Name = it },
                        label = { Text("Stage 1", fontSize = 7.5.sp) },
                        textStyle = TextStyle(fontSize = 9.sp),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    )
                    OutlinedTextField(
                        value = step2Name,
                        onValueChange = { step2Name = it },
                        label = { Text("Stage 2", fontSize = 7.5.sp) },
                        textStyle = TextStyle(fontSize = 9.sp),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    )
                    OutlinedTextField(
                        value = step3Name,
                        onValueChange = { step3Name = it },
                        label = { Text("Stage 3", fontSize = 7.5.sp) },
                        textStyle = TextStyle(fontSize = 9.sp),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    )
                    OutlinedTextField(
                        value = step4Name,
                        onValueChange = { step4Name = it },
                        label = { Text("Stage 4", fontSize = 7.5.sp) },
                        textStyle = TextStyle(fontSize = 9.sp),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Interactive sliders to adjust conversion
                Text(
                    text = "SIMULATED STAGE DROPOFF (CONVERSION RATE %)",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )
                
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(text = "Stage 2 conversion: $conversionRate2%", fontSize = 8.sp)
                    Slider(
                        value = conversionRate2.toFloat(),
                        onValueChange = { 
                            conversionRate2 = it.toInt().coerceIn(conversionRate3, 100)
                        },
                        valueRange = 0f..100f,
                        modifier = Modifier.height(24.dp)
                    )

                    Text(text = "Stage 3 conversion: $conversionRate3%", fontSize = 8.sp)
                    Slider(
                        value = conversionRate3.toFloat(),
                        onValueChange = { 
                            conversionRate3 = it.toInt().coerceIn(conversionRate4, conversionRate2)
                        },
                        valueRange = 0f..100f,
                        modifier = Modifier.height(24.dp)
                    )

                    Text(text = "Stage 4 conversion: $conversionRate4%", fontSize = 8.sp)
                    Slider(
                        value = conversionRate4.toFloat(),
                        onValueChange = { 
                            conversionRate4 = it.toInt().coerceIn(0, conversionRate3)
                        },
                        valueRange = 0f..100f,
                        modifier = Modifier.height(24.dp)
                    )
                }
            }
        }

        // Funnel Visualization Graph
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE6E1E5)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "FUNNEL PROGRESSION & FRICTION ANALYSIS",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val stages = listOf(
                        Pair(step1Name, conversionRate1),
                        Pair(step2Name, conversionRate2),
                        Pair(step3Name, conversionRate3),
                        Pair(step4Name, conversionRate4)
                    )

                    stages.forEachIndexed { idx, stage ->
                        val percent = stage.second / 100f
                        Column {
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
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEADDFF)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "${idx + 1}", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF21005D))
                                    }
                                    Text(
                                        text = stage.first,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1C1B1F)
                                    )
                                }
                                
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "${stage.second}%",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF6750A4)
                                    )
                                    if (idx > 0) {
                                        val drop = stages[idx-1].second - stage.second
                                        Text(
                                            text = "(-$drop% drop)",
                                            fontSize = 8.5.sp,
                                            color = Color(0xFFC62828)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Funnel Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(18.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFF3EDF7))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(percent)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(Color(0xFF818CF8), Color(0xFF6750A4))
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 4. RETENTION PANEL (COHORT HEAT MAP)
@Composable
fun RetentionPanel(cohorts: List<CohortRetention>) {
    var cohortMetricChoice by remember { mutableStateOf("retention") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "WEEKLY COHORT RETENTION HEATMAP",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Monitor repeat app interactions based on original signup week.",
                            fontSize = 8.sp,
                            color = Color.Gray
                        )
                    }

                    // Selector for retention rate vs active count
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("percentage", "count").forEach { choice ->
                            val isSelected = cohortMetricChoice == choice
                            Button(
                                onClick = { cohortMetricChoice = choice },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) Color(0xFF6750A4) else Color(0xFFF3EDF7),
                                    contentColor = if (isSelected) Color.White else Color(0xFF49454F)
                                ),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.height(24.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) {
                                Text(choice.uppercase(), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Table Layout Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF3EDF7))
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "COHORT", fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(90.dp))
                    Text(text = "SIZE", fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(42.dp))
                    Text(text = "W1", fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
                    Text(text = "W2", fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
                    Text(text = "W3", fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
                    Text(text = "W4", fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
                }

                // Table Cohort Rows
                cohorts.forEach { cohort ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(BorderStroke(0.5.dp, Color(0xFFE6E1E5)))
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = cohort.startWeek,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(90.dp)
                        )
                        Text(
                            text = String.format("%,d", cohort.size),
                            fontSize = 8.5.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.width(42.dp)
                        )

                        // Week cells colored by heat
                        CohortCell(value = cohort.week1, size = cohort.size, showCount = (cohortMetricChoice == "count"), modifier = Modifier.width(36.dp))
                        CohortCell(value = cohort.week2, size = cohort.size, showCount = (cohortMetricChoice == "count"), modifier = Modifier.width(36.dp))
                        CohortCell(value = cohort.week3, size = cohort.size, showCount = (cohortMetricChoice == "count"), modifier = Modifier.width(36.dp))
                        CohortCell(value = cohort.week4, size = cohort.size, showCount = (cohortMetricChoice == "count"), modifier = Modifier.width(36.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CohortCell(value: Float, size: Int, showCount: Boolean, modifier: Modifier) {
    // Generate color intensity based on retention percentage
    val alpha = value.coerceIn(0f, 1f)
    val color = Color(0xFF6750A4).copy(alpha = alpha)
    
    Box(
        modifier = modifier
            .height(24.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        val textStr = if (showCount) {
            String.format("%,d", (size * value).toInt())
        } else {
            String.format("%.0f%%", value * 100f)
        }
        
        Text(
            text = textStr,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = if (alpha > 0.5f) Color.White else Color.Black
        )
    }
}

// 5. USER SESSIONS PANEL
@Composable
fun SessionsPanel(activeSessionsList: List<UserSession>) {
    var expandedSessionId by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "ACTIVE CONCURRENT SESSIONS TRACKER",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Observe clickstream pathing vectors and real-time handshakes on our active edge routers.",
                    fontSize = 8.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    activeSessionsList.forEach { session ->
                        val isExpanded = expandedSessionId == session.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedSessionId = if (isExpanded) null else session.id },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isExpanded) Color(0xFFF3EDF7) else Color(0xFFF9F9FA)
                            ),
                            border = BorderStroke(1.dp, Color(0xFFE6E1E5))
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
                                                .background(if (session.isActive) Color(0xFF4CAF50) else Color.Gray)
                                        )
                                        Text(
                                            text = session.id,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                    
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFFE8F5E9))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = session.country, fontSize = 7.5.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                        }
                                        Text(text = "${session.durationSec}s active", fontSize = 8.sp, color = Color.Gray)
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Device: ${session.device} • IP: ${session.userIp}", fontSize = 8.sp, color = Color.Gray)
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = "Expand clickstream",
                                        modifier = Modifier.size(12.dp)
                                    )
                                }

                                // Clickstream Flow Expanded View
                                if (isExpanded) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    HorizontalDivider(color = Color(0xFFE6E1E5))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "CLICKSTREAM EVENT PATHWAY:",
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF6750A4)
                                    )
                                    
                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        session.clicks.forEachIndexed { idx, action ->
                                            if (idx > 0) {
                                                Icon(
                                                    imageVector = Icons.Default.ArrowForward,
                                                    contentDescription = "to",
                                                    tint = Color.Gray,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color.White)
                                                    .border(BorderStroke(0.5.dp, Color(0xFFCAC4D0)))
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = action,
                                                    fontSize = 7.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = Color(0xFF49454F)
                                                )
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
    }
}

// 6. DATA EXPORTS PANEL
@Composable
fun ExportsPanel(
    totalEvents: Int,
    liveEventsList: List<AnalyticsEvent>,
    crashesList: List<CrashRecord>,
    state: InfinityState
) {
    val scope = rememberCoroutineScope()
    var exportFormat by remember { mutableStateOf("CSV") }
    var exportTarget by remember { mutableStateOf("S3 Bucket") }
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableStateOf(0f) }
    var exportedPreviewContent by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "COLD ARCHIVE EXPORT SYSTEM",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Compile ClickHouse tabular records and serialize payload metrics for cold storage or Snowflake/Redshift data lakes.",
                    fontSize = 8.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Export Format Serialization:", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("CSV", "JSON", "Parquet").forEach { format ->
                            val isSelected = exportFormat == format
                            Button(
                                onClick = { exportFormat = format },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) Color(0xFF6750A4) else Color(0xFFF3EDF7),
                                    contentColor = if (isSelected) Color.White else Color(0xFF49454F)
                                ),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.height(24.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) {
                                Text(format, fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Target Warehouse Lake Destination:", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("S3 Bucket", "Snowflake", "GCS Store").forEach { target ->
                            val isSelected = exportTarget == target
                            Button(
                                onClick = { exportTarget = target },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) Color(0xFF6750A4) else Color(0xFFF3EDF7),
                                    contentColor = if (isSelected) Color.White else Color(0xFF49454F)
                                ),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.height(24.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) {
                                Text(target, fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (isExporting) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        LinearProgressIndicator(
                            progress = { exportProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(0xFF6750A4),
                            trackColor = Color(0xFFE6E1E5)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Compressing partitions and streaming bytes...",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6750A4)
                            )
                            Text(text = "${(exportProgress * 100).toInt()}%", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        if (!isExporting) {
                            scope.launch {
                                isExporting = true
                                exportProgress = 0f
                                delay(200)
                                exportProgress = 0.35f
                                delay(300)
                                exportProgress = 0.72f
                                delay(250)
                                exportProgress = 1.0f
                                delay(100)
                                
                                val sb = StringBuilder()
                                if (exportFormat == "CSV") {
                                    sb.append("id,event_name,timestamp,platform,session_id,amount_usd\n")
                                    liveEventsList.take(6).forEach { ev ->
                                        sb.append("${ev.id},${ev.name},${ev.timestamp},${ev.platform},${ev.sessionId},${ev.params["amount_usd"] ?: "NULL"}\n")
                                    }
                                    if (liveEventsList.isEmpty()) {
                                        sb.append("evt_10425,view_home,09:41:02,Android,sess_abc31,NULL\n")
                                        sb.append("evt_10426,add_to_cart,09:41:14,iOS,sess_ef72,49.99\n")
                                    }
                                } else if (exportFormat == "JSON") {
                                    sb.append("[\n")
                                    val evs = liveEventsList.take(4)
                                    if (evs.isEmpty()) {
                                        sb.append("  {\n    \"id\": \"evt_10425\",\n    \"event\": \"view_home\",\n    \"platform\": \"Android\"\n  }\n")
                                    } else {
                                        evs.forEachIndexed { i, ev ->
                                            sb.append("  {\n")
                                            sb.append("    \"id\": \"${ev.id}\",\n")
                                            sb.append("    \"event\": \"${ev.name}\",\n")
                                            sb.append("    \"platform\": \"${ev.platform}\",\n")
                                            sb.append("    \"session\": \"${ev.sessionId}\"\n")
                                            sb.append("  }${if (i < evs.size - 1) "," else ""}\n")
                                        }
                                    }
                                    sb.append("]")
                                } else {
                                    sb.append("/* Apache Parquet Binary Encoded Stream Block */\n")
                                    sb.append("PAR1_HEADER_BLOCK_SIGNATURE_OK\n")
                                    sb.append("Schema: [id: BYTE_ARRAY, name: UTF8, ts: INT64]\n")
                                    sb.append("Row Group #1: Metadata pointers flushed.\n")
                                    sb.append("Binary Payload Base64: UEFSMSAQABgAMgA...")
                                }
                                
                                exportedPreviewContent = sb.toString()
                                isExporting = false
                                state.addLog("[EXPORTER] Flushed data chunk export of $exportFormat format to destination: $exportTarget")
                            }
                        }
                    },
                    enabled = !isExporting,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("COMPILE & EXPORT STREAM CHUNK", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Export Live Preview Block
        if (exportedPreviewContent.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PREVIEW GENERATED FILE: EXPORT_CHUNK_${exportFormat.uppercase()}",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF818CF8),
                            fontFamily = FontFamily.Monospace
                        )
                        IconButton(
                            onClick = { exportedPreviewContent = "" },
                            modifier = Modifier.size(14.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close preview", tint = Color.LightGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    SelectionContainer {
                        Text(
                            text = exportedPreviewContent,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.White,
                            lineHeight = 11.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0x11FFFFFF))
                                .padding(8.dp)
                                .horizontalScroll(rememberScrollState())
                        )
                    }
                }
            }
        }
    }
}

// PRIVATE REUSABLE ACCESSIBLE COMPONENTS FOR DESIGN COHESION
@Composable
private fun AnalyticsMetricCard(
    title: String,
    value: String,
    subtitle: String? = null,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(64.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE6E1E5)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = title,
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1C1B1F)
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 7.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

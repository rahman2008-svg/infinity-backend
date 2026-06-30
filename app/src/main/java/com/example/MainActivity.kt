package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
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
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                InfinityBackendApp()
            }
        }
    }
}

// Interactive application states managed cleanly
class InfinityState(val context: Context) {
    var selectedTab by mutableStateOf(0)
    var trafficLoad by mutableStateOf(0.4f)
    var activeComponentDetail by mutableStateOf<String?>(null)
    
    // Auth Flow Step
    var authStep by mutableStateOf(0)
    
    // Storage Flow Step
    var storageStep by mutableStateOf(0)
    
    // Analytics Pipeline Step
    var analyticsStep by mutableStateOf(0)

    // Active Availability Zones (12 zones)
    val activeZones = mutableStateListOf<Boolean>().apply {
        repeat(12) { add(true) }
    }

    // Interactive system logs
    val systemLogs = mutableStateListOf<String>().apply {
        add("[SYSTEM] Infinity Cloud Orchestrator v1.2.0 active.")
        add("[GATEWAY] Multi-region Envoy routing optimal across 12 clusters.")
        add("[PERSISTENCE] ScyllaDB wide-column write buffer: HEALTHY.")
    }

    // Milestones for Q3/Q4 Roadmap
    val milestones = mutableStateListOf(
        Milestone("Phase 1: Core Runtime", "Envoy Gateway Proxy Routing", true),
        Milestone("Phase 1: Core Runtime", "gRPC Service-to-Service TLS", true),
        Milestone("Phase 1: Core Runtime", "Edge JWT Session Filter", true),
        Milestone("Phase 1: Core Runtime", "Redis Sentinel Failover Cluster", false),
        Milestone("Phase 2: Realtime Sync", "Rust WebSocket Core Engine", true),
        Milestone("Phase 2: Realtime Sync", "PubSub Event Router Integration", false),
        Milestone("Phase 2: Realtime Sync", "CRDT High-Throughput Document Merger", false),
        Milestone("Phase 2: Realtime Sync", "Delta Cache Offline Synchronization", false),
        Milestone("Phase 3: AI Edge Deploy", "Edge-based Gemini Query Router", false),
        Milestone("Phase 3: AI Edge Deploy", "Vector Shard DB Connector", false),
        Milestone("Phase 3: AI Edge Deploy", "Prompt Caching & Middleware", false)
    )

    fun addLog(message: String) {
        systemLogs.add(0, "[LOG ${System.currentTimeMillis() % 100000}] $message")
        if (systemLogs.size > 25) {
            systemLogs.removeLast()
        }
    }
}

data class Milestone(val category: String, val task: String, var completed: Boolean)

@Composable
fun rememberInfinityState(): InfinityState {
    val context = LocalContext.current
    val state = remember { InfinityState(context) }
    
    // Dynamic noise loop to simulate user traffic fluctuations
    var count by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1500)
            count++
            if (state.selectedTab == 0 || state.selectedTab == 7 || state.selectedTab == 8 || state.selectedTab == 9 || state.selectedTab == 10 || state.selectedTab == 11 || state.selectedTab == 12) {
                // Occasionally add a logging event
                if (Random.nextFloat() > 0.7f) {
                    val r = Random.nextFloat()
                    val loadStr = if (state.trafficLoad > 0.7f) "HIGH" else "NORMAL"
                    when {
                        r < 0.33f -> state.addLog("[TRAFFIC] Rate limiting check. Peak requests $loadStr.")
                        r < 0.66f -> state.addLog("[METRICS] Clickhouse column flush completed in 4.2ms.")
                        else -> state.addLog("[CACHING] Redis hot-key cache hit ratio: ${(94 + Random.nextInt(5))}%")
                    }
                }
            }
        }
    }
    return state
}

@Composable
fun InfinityBackendApp() {
    val state = rememberInfinityState()
    
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_scaffold"),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNavigationBar(
                selectedTab = state.selectedTab,
                onTabSelected = { 
                    state.selectedTab = it 
                    state.activeComponentDetail = null
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header Area
            HeaderBar()
            
            // Sub-nav or Tab content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (state.selectedTab) {
                    0 -> WebAdminDashboardScreen(state)
                    1 -> ServicesScreen(state)
                    2 -> FlowsScreen(state)
                    3 -> AuthServiceDesignerScreen(state)
                    4 -> DatabaseServiceDesignerScreen(state)
                    5 -> StorageServiceDesignerScreen(state)
                    6 -> PushNotificationDesignerScreen(state)
                    7 -> ClusteringScreen(state)
                    8 -> AnalyticsEngineDesignerScreen(state)
                    9 -> CloudFunctionsDesignerScreen(state)
                    10 -> ApiServiceDesignerScreen(state)
                    11 -> InfinitySdkExplorerScreen(state)
                    12 -> SystemTopologyScreen(state)
                }
            }
        }
    }
}

@Composable
fun HeaderBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .statusBarsPadding(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "SYSTEM ARCHITECT",
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AllInclusive,
                    contentDescription = "Infinity Logo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Infinity Backend",
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
        }
        
        // Architect Node Icon
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.tertiary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AccountTree,
                contentDescription = "Node Tree",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun BottomNavigationBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    // Custom bottom navigation tailored perfectly to the High Density styling instructions
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = Color(0xFFF3EDF7),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
             val tabs = listOf(
                NavigationItem("Dashboard", Icons.Default.Dashboard, 0),
                NavigationItem("Services", Icons.Default.Terminal, 1),
                NavigationItem("Flows", Icons.Default.Schema, 2),
                NavigationItem("Auth", Icons.Default.Security, 3),
                NavigationItem("Database", Icons.Default.Storage, 4),
                NavigationItem("Storage", Icons.Default.CloudQueue, 5),
                NavigationItem("Push", Icons.Default.Notifications, 6),
                NavigationItem("Clusters", Icons.Default.Settings, 7),
                NavigationItem("Analytics", Icons.Default.Analytics, 8),
                NavigationItem("Functions", Icons.Default.Bolt, 9),
                NavigationItem("API Builder", Icons.Default.Http, 10),
                NavigationItem("Android SDK", Icons.Default.Code, 11),
                NavigationItem("System Topology", Icons.Default.Hub, 12)
            )

            tabs.forEach { tab ->
                val isSelected = selectedTab == tab.index
                Column(
                    modifier = Modifier
                        .testTag("nav_tab_${tab.index}")
                        .clickable { onTabSelected(tab.index) }
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) Color(0xFFEADDFF) else Color.Transparent)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.title,
                            tint = if (isSelected) Color(0xFF21005D) else Color(0xFF49454F),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.title,
                        fontSize = 8.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color(0xFF21005D) else Color(0xFF49454F)
                    )
                }
            }
        }
    }
}

data class NavigationItem(val title: String, val icon: ImageVector, val index: Int)

// ==========================================
// SCREEN 1: SYSTEM TOPOLOGY & BLUEPRINTS
// ==========================================
@Composable
fun SystemTopologyScreen(state: InfinityState) {
    // Oscillating active users simulator
    var activeUsersOffset by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            activeUsersOffset = Random.nextInt(-350, 350)
        }
    }

    val simulatedLatency = (14 + (state.trafficLoad * 24).toInt() + if (state.activeZones.count { !it } > 0) 11 else 0)
    val simulatedActiveUsers = 2415840 + activeUsersOffset + (state.trafficLoad * 850000).toInt()
    val totalActiveZones = state.activeZones.count { it }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Hero Topology Visualization Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("topology_hero_card"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                border = BorderStroke(1.dp, Color(0xFFD0BCFF)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    // Header inside card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Hub,
                                contentDescription = "Hub",
                                tint = Color(0xFF49454F),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "SYSTEM TOPOLOGY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF49454F),
                                letterSpacing = 0.5.sp
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF6750A4))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "SCALABLE",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Simulated Animated Diagram on custom Canvas
                    AnimatedTopologyDiagram(trafficLoad = state.trafficLoad)

                    Spacer(modifier = Modifier.height(10.dp))

                    // Text Summary
                    Text(
                        text = "Geo-replicated Kubernetes clusters with automated sharding enabled across $totalActiveZones active zones. Dynamic load balancing with JWT token-validation proxy at edge nodes.",
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        color = Color(0xFF49454F),
                        style = TextStyle(fontFamily = FontFamily.SansSerif)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = Color(0xFFD0BCFF).copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(6.dp))

                    // Mini metrics readout row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricLabelValue("ACTIVE SESSIONS", String.format("%,d", simulatedActiveUsers))
                        MetricLabelValue("GLOBAL LATENCY", "${simulatedLatency}ms")
                        MetricLabelValue("EDGE CLUSTERS", "$totalActiveZones/12 OK")
                    }
                }
            }
        }

        // Live Load Controller Slider Card (Highly interactive)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TRAFFIC WORKLOAD SIMULATION",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (state.trafficLoad > 0.7f) "PEAK SPIKE" else "STANDARD LOAD",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.trafficLoad > 0.7f) Color.Red else Color(0xFF00796B)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = "Load",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Slider(
                            value = state.trafficLoad,
                            onValueChange = { state.trafficLoad = it },
                            modifier = Modifier.weight(1f).testTag("load_slider"),
                            valueRange = 0.1f..1.0f
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${(state.trafficLoad * 100).toInt()}% cap",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Section title
        item {
            Text(
                text = "COMPONENTS COMPOSITION",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
            )
        }

        // Service Components Grid (Exactly matches the 6 boxes in HTML style)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val gridData = listOf(
                    GridItemData("Auth Flow", "OAuth2 + JWT Edge", Icons.Default.Lock, "auth"),
                    GridItemData("Database", "Global Key-Value", Icons.Default.Storage, "db"),
                    GridItemData("Storage", "S3 + CDN Proxy", Icons.Default.Cloud, "storage"),
                    GridItemData("Analytics", "Clickhouse Sink", Icons.Default.Timeline, "analytics"),
                    GridItemData("Notify", "GCM/APNS Bus", Icons.Default.Notifications, "notify"),
                    GridItemData("Structure", "Monorepo /src", Icons.Default.Folder, "structure")
                )
                
                // Represent a neat high-density grid by stacking rows
                for (i in 0 until gridData.size step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GridCard(
                            data = gridData[i],
                            modifier = Modifier.weight(1f),
                            onClick = { state.activeComponentDetail = gridData[i].slug }
                        )
                        if (i + 1 < gridData.size) {
                            GridCard(
                                data = gridData[i + 1],
                                modifier = Modifier.weight(1f),
                                onClick = { state.activeComponentDetail = gridData[i + 1].slug }
                            )
                        }
                    }
                }
            }
        }

        // Custom bottom detail slide-out drawer based on component clicks
        item {
            AnimatedVisibility(
                visible = state.activeComponentDetail != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                state.activeComponentDetail?.let { slug ->
                    ComponentDetailBox(slug = slug, state = state, onClose = { state.activeComponentDetail = null })
                }
            }
        }

        // Timeline Roadmap Card (Exactly matching the HTML design specs)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEADDFF)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = "Map",
                                tint = Color(0xFF21005D),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Q3/Q4 SYSTEM ROADMAP",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D)
                            )
                        }
                        
                        Text(
                            text = "INTERACTIVE",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D),
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White.copy(alpha = 0.5f))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Progress calculations
                    val phase1Total = state.milestones.filter { it.category == "Phase 1: Core Runtime" }
                    val phase1Comp = phase1Total.filter { it.completed }
                    val phase1Pct = if (phase1Total.isEmpty()) 0f else (phase1Comp.size.toFloat() / phase1Total.size)
                    
                    val phase2Total = state.milestones.filter { it.category == "Phase 2: Realtime Sync" }
                    val phase2Comp = phase2Total.filter { it.completed }
                    val phase2Pct = if (phase2Total.isEmpty()) 0f else (phase2Comp.size.toFloat() / phase2Total.size)

                    // Phase 1 Display
                    RoadmapPhaseBlock(
                        title = "PHASE 1: CORE RUNTIME",
                        percent = (phase1Pct * 100).toInt(),
                        itemsList = phase1Total,
                        onToggle = { item -> item.completed = !item.completed }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Phase 2 Display
                    RoadmapPhaseBlock(
                        title = "PHASE 2: REALTIME SYNC",
                        percent = (phase2Pct * 100).toInt(),
                        itemsList = phase2Total,
                        onToggle = { item -> item.completed = !item.completed }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Phase 3 Display (Unlocks later)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF49454F))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "PHASE 3: AI EDGE DEPLOY (QUEUED)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D).copy(alpha = 0.6f)
                            )
                            Text(
                                text = "Edge-based Gemini query-routers and vectorized prompt caching middleware.",
                                fontSize = 9.sp,
                                color = Color(0xFF21005D).copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricLabelValue(label: String, value: String) {
    Column {
        Text(
            text = label,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF49454F).copy(alpha = 0.7f)
        )
        Text(
            text = value,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF21005D)
        )
    }
}

@Composable
fun AnimatedTopologyDiagram(trafficLoad: Float) {
    // Canvas-based real-time line circuit with glowing pulses moving across states
    val infiniteTransition = rememberInfiniteTransition(label = "topology_pulses")
    
    // Pulse speed is dynamically calculated from the user-controlled trafficLoad slider!
    val duration = (3000 / (0.5f + trafficLoad)).toInt()
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = duration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        // Overlay a custom canvas to draw connecting circuitry with active pulses
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasW = size.width
            val canvasH = size.height
            
            val yCenter = canvasH / 2f
            
            val nodeX1 = canvasW * 0.18f
            val nodeX2 = canvasW * 0.5f
            val nodeX3 = canvasW * 0.82f
            
            val dashPattern = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            
            // Draw circuit line 1: Gateway -> Microservices
            drawLine(
                color = Color(0xFFCAC4D0),
                start = Offset(nodeX1 + 30f, yCenter),
                end = Offset(nodeX2 - 40f, yCenter),
                strokeWidth = 2.5f,
                pathEffect = dashPattern
            )

            // Draw circuit line 2: Microservices -> DB
            drawLine(
                color = Color(0xFFCAC4D0),
                start = Offset(nodeX2 + 40f, yCenter),
                end = Offset(nodeX3 - 30f, yCenter),
                strokeWidth = 2.5f,
                pathEffect = dashPattern
            )

            // Draw glowing data particles moving dynamically along paths
            val particleColor = Color(0xFF6750A4)
            
            // Particle 1 (Gateway -> Compute)
            val p1X = nodeX1 + 30f + ((nodeX2 - 40f) - (nodeX1 + 30f)) * pulseProgress
            drawCircle(
                color = particleColor,
                radius = 5.dp.toPx(),
                center = Offset(p1X, yCenter)
            )
            drawCircle(
                color = particleColor.copy(alpha = 0.3f),
                radius = 9.dp.toPx(),
                center = Offset(p1X, yCenter)
            )

            // Particle 2 (Compute -> Distributed DB)
            // Staggered starting position
            val p2Progress = (pulseProgress + 0.5f) % 1.0f
            val p2X = nodeX2 + 40f + ((nodeX3 - 30f) - (nodeX2 + 40f)) * p2Progress
            drawCircle(
                color = particleColor,
                radius = 5.dp.toPx(),
                center = Offset(p2X, yCenter)
            )
            drawCircle(
                color = particleColor.copy(alpha = 0.3f),
                radius = 9.dp.toPx(),
                center = Offset(p2X, yCenter)
            )
        }

        // Layout node card items exactly above coordinates
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Node 1: API Gateway
            NodeBox(
                title = "Gateway",
                icon = Icons.Default.Lan,
                containerColor = Color.White,
                tint = Color(0xFF1D1B20),
                modifier = Modifier.padding(start = 12.dp)
            )

            // Node 2: Microservices
            NodeBox(
                title = "Microservices",
                icon = Icons.Default.Layers,
                containerColor = Color(0xFFEADDFF),
                tint = Color(0xFF21005D),
                modifier = Modifier
            )

            // Node 3: Distributed DB
            NodeBox(
                title = "Distributed DB",
                icon = Icons.Default.Storage,
                containerColor = Color.White,
                tint = Color(0xFF1D1B20),
                modifier = Modifier.padding(end = 12.dp)
            )
        }
    }
}

@Composable
fun NodeBox(title: String, icon: ImageVector, containerColor: Color, tint: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .width(90.dp)
            .shadow(2.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                color = tint,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

data class GridItemData(val title: String, val desc: String, val icon: ImageVector, val slug: String)

@Composable
fun GridCard(data: GridItemData, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier
            .testTag("grid_card_${data.slug}")
            .clickable { onClick() }
            .height(58.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFEADDFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = data.icon,
                    contentDescription = data.title,
                    tint = Color(0xFF6750A4),
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = data.title,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D1B20),
                    maxLines = 1
                )
                Text(
                    text = data.desc,
                    fontSize = 8.sp,
                    color = Color(0xFF49454F),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun RoadmapPhaseBlock(title: String, percent: Int, itemsList: List<Milestone>, onToggle: (Milestone) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.5f))
            .clickable { expanded = !expanded }
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF21005D)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Progress: $percent%",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF6750A4)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (expanded) "• Hide details" else "• Tap to expand checklist",
                        fontSize = 8.sp,
                        color = Color(0xFF49454F)
                    )
                }
            }
            Text(
                text = "$percent%",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6750A4)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(Color(0xFFCAC4D0))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = percent.toFloat() / 100f)
                    .clip(CircleShape)
                    .background(Color(0xFF6750A4))
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Divider(color = Color(0xFFCAC4D0).copy(alpha = 0.3f))
                itemsList.forEach { milestone ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { 
                                onToggle(milestone)
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = milestone.completed,
                            onCheckedChange = { 
                                onToggle(milestone)
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color(0xFF6750A4),
                                uncheckedColor = Color(0xFF49454F)
                            ),
                            modifier = Modifier
                                .size(20.dp)
                                .padding(end = 4.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = milestone.task,
                            fontSize = 9.5.sp,
                            fontWeight = if (milestone.completed) FontWeight.Normal else FontWeight.Medium,
                            color = if (milestone.completed) Color(0xFF49454F) else Color(0xFF1D1B20),
                            modifier = Modifier.weight(1f)
                        )
                        if (milestone.completed) {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "Done",
                                tint = Color(0xFF00796B),
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Expandable drawer detailing architecture, folder layout, and design codes
@Composable
fun ComponentDetailBox(slug: String, state: InfinityState, onClose: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("component_detail_${slug}")
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
        border = BorderStroke(1.dp, Color(0xFFD0BCFF)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = slug.uppercase() + " SUB-SYSTEM SCHEMATIC",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF21005D)
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color(0xFF49454F),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            when (slug) {
                "auth" -> {
                    Text(
                        text = "Edge JWT Validation & Provider Session Cache",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20)
                    )
                    Text(
                        text = "Auth-Service verifies OAuth2 keys from identity providers (Google/GitHub), signs asymmetric JWT with rotating ECDSA-256 private keys, and populates session caches globally in clustered Redis instances. Rate limits (100 req/min/IP) are enforced at the Envoy API Gateway layer.",
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        color = Color(0xFF49454F)
                    )
                }
                "db" -> {
                    Text(
                        text = "Sharded CockroachDB (Meta) + ScyllaDB (Documents)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20)
                    )
                    Text(
                        text = "We enforce a hybrid strategy to process millions of operations: user account metadata is saved in strict SQL ACID-compliant CockroachDB clusters. Heavy documents/JSON payloads go into ScyllaDB (C++ Cassandra rewrite) to sustain extreme write volumes with sub-millisecond latencies.",
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        color = Color(0xFF49454F)
                    )
                }
                "storage" -> {
                    Text(
                        text = "Asynchronous Direct-to-S3 Upload Ticket Protocol",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20)
                    )
                    Text(
                        text = "Client never uploads binary payloads directly through server memory. Instead, Client requests a secured, restricted single-use pre-signed URL from our Storage Broker service (TTL 5 mins). Binary uploaded directly to S3 bucket, which triggers a webhook notifying our background worker queue.",
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        color = Color(0xFF49454F)
                    )
                }
                "analytics" -> {
                    Text(
                        text = "Columnar clickstream data ingester",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20)
                    )
                    Text(
                        text = "Clients post tracking events. The Gateway immediately forwards logs to a local high-speed FluentBit engine. Logs are consolidated and pumped to Apache Kafka event buses, where a Clickhouse Kafka engine ingests logs asynchronously into columnar tables for instant analytical querying.",
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        color = Color(0xFF49454F)
                    )
                }
                "notify" -> {
                    Text(
                        text = "Decoupled distributed worker push queue",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20)
                    )
                    Text(
                        text = "Broadcast payloads are pushed to dedicated Redis queues. Go notification workers scale based on queue depth, parsing endpoints, and transmitting messages directly to GCM/FCM, APNS, and WebPush APIs using automatic exponential backoff retry algorithms.",
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        color = Color(0xFF49454F)
                    )
                }
                "structure" -> {
                    Text(
                        text = "Unified Monorepo `/src` Layout",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20)
                    )
                    Text(
                        text = "We adopt a modern microservice monorepo structure. Core services are separated inside /services, shared protocol-buffers /protos are placed centrally to compile unified client-stubs, and Helm/Terraform scripts are bundled in /infrastructure.",
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        color = Color(0xFF49454F)
                    )
                }
            }
        }
    }
}


// ==========================================
// SCREEN 2: CORE MICROSERVICES DETAILS & MONOREPO
// ==========================================
@Composable
fun ServicesScreen(state: InfinityState) {
    // Oscillating CPU/Memory values to make the microservices list fully dynamic
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1200)
            tick++
        }
    }

    val baseLoad = state.trafficLoad

    val microservices = listOf(
        ServiceConfig(
            name = "Auth Service (Go/gRPC)",
            desc = "Asymmetric signature, JWT issuer, OAuth sync.",
            path = "services/auth-service/",
            cpu = (3 + (baseLoad * 14) + (tick % 3)).toInt(),
            ram = (96 + (baseLoad * 24)).toInt(),
            tech = "Go 1.22, gRPC Protobuf, Redis, ECDSA-256",
            files = listOf(
                "main.go (App entrypoint & gRPC server)",
                "jwt.go (ECDSA key validation & token generation)",
                "oauth_provider.go (Google/GitHub oauth endpoints)",
                "session_store.go (Redis cluster reader & session mapping)"
            )
        ),
        ServiceConfig(
            name = "Realtime Sync Engine (Rust)",
            desc = "WebSocket gateway, CRDT merger, pub/sub.",
            path = "services/sync-service/",
            cpu = (5 + (baseLoad * 28) + (tick % 5)).toInt(),
            ram = (64 + (baseLoad * 48)).toInt(),
            tech = "Rust 1.78, Tokyo WebSockets, Redis Streams",
            files = listOf(
                "src/main.rs (WebSocket loop & connection multiplexer)",
                "src/crdt_doc.rs (Conflict-free delta merger)",
                "src/pubsub_handler.rs (Redis Stream subscriber client)",
                "src/client_session.rs (Active presence & heartbeat tracking)"
            )
        ),
        ServiceConfig(
            name = "Database Proxy (Go/gRPC)",
            desc = "SQL routing, caching, query auto-sharding.",
            path = "services/db-proxy/",
            cpu = (2 + (baseLoad * 18) + (tick % 2)).toInt(),
            ram = (128 + (baseLoad * 32)).toInt(),
            tech = "Go 1.22, CockroachDB Driver, Redis sentinel",
            files = listOf(
                "main.go (Proxy router daemon & query interceptor)",
                "sharder.go (Primary key routing & hash calculator)",
                "cache_layer.go (Redis caching invalidation daemon)",
                "read_repair.go (Out-of-sync replica automatic restorer)"
            )
        ),
        ServiceConfig(
            name = "Asset Storage Broker (Rust)",
            desc = "Presigned ticket issuer, bucket hook dispatcher.",
            path = "services/storage-broker/",
            cpu = (1 + (baseLoad * 10) + (tick % 2)).toInt(),
            ram = (48 + (baseLoad * 16)).toInt(),
            tech = "Rust 1.78, AWS S3 SDK, MinIO, gRPC TLS",
            files = listOf(
                "src/main.rs (Storage broker server)",
                "src/ticket_dispenser.rs (S3 presigned url generation)",
                "src/webhook_handler.rs (S3 ObjectCreated callback listener)"
            )
        ),
        ServiceConfig(
            name = "Clickhouse Data Ingester (Java)",
            desc = "High-speed Kafka logs consumer and sink.",
            path = "services/analytics-sink/",
            cpu = (8 + (baseLoad * 45) + (tick % 4)).toInt(),
            ram = (384 + (baseLoad * 128)).toInt(),
            tech = "Java 21, Apache Kafka, Clickhouse JDBC, Jackson",
            files = listOf(
                "src/main/java/IngestDaemon.java (Kafka poll consumer)",
                "src/main/java/ClickhouseSink.java (JDBC columnar batch flusher)",
                "src/main/java/MaterializedViewCreator.java (Schema auto-builder)"
            )
        ),
        ServiceConfig(
            name = "Notification Relay (Go)",
            desc = "Multi-device push dispatcher, retry broker.",
            path = "services/notify-relay/",
            cpu = (2 + (baseLoad * 12) + (tick % 3)).toInt(),
            ram = (80 + (baseLoad * 18)).toInt(),
            tech = "Go 1.22, FCM API, APNS HTTP2, Redis Queue",
            files = listOf(
                "main.go (Queue listener & worker pool initiator)",
                "fcm_client.go (Google Firebase Cloud Messaging pusher)",
                "apns_client.go (Apple push service HTTP2 client)",
                "retry_backoff.go (Exponential decay queue manager)"
            )
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "ACTIVE MICROSERVICES (6)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(microservices) { service ->
            ServiceBlockCard(service = service)
        }

        // Display Monorepo visual tree overview
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                border = BorderStroke(1.dp, Color(0xFFD0BCFF)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MONOREPO TREE STRUCTURE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = "Folder",
                            tint = Color(0xFF6750A4),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    Text(
                        text = buildAnnotatedString {
                            withStyle(style = SpanStyle(color = Color(0xFF6750A4), fontWeight = FontWeight.Bold)) {
                                append("/infinity-monorepo\n")
                            }
                            append("├── api-gateway/         # Custom Envoy Routing Configurations\n")
                            append("├── services/            # Main Scalable Microservices\n")
                            append("│   ├── auth-service/    # Go OAuth & JWT Cryptography\n")
                            append("│   ├── sync-service/    # Rust Realtime PubSub WebSockets\n")
                            append("│   ├── db-proxy/        # Go Sharding Database Interceptor\n")
                            append("│   ├── storage-broker/  # Rust Presigned URL Ticket Dispenser\n")
                            append("│   ├── notify-relay/    # Go distributed Push Worker broker\n")
                            append("│   └── analytics-sink/  # Java/Kafka Clickhouse Streams\n")
                            append("├── protos/              # Unified Protocol Buffer Schemas\n")
                            append("└── infrastructure/      # Multi-region Terraform & Helm charts")
                        },
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.5.sp,
                            lineHeight = 11.sp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}

data class ServiceConfig(
    val name: String,
    val desc: String,
    val path: String,
    val cpu: Int,
    val ram: Int,
    val tech: String,
    val files: List<String>
)

@Composable
fun ServiceBlockCard(service: ServiceConfig) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("service_card_${service.name.replace(" ", "_")}")
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = service.name,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = service.desc,
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Oscillating Metrics pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (service.cpu > 35) Color(0xFFFFEBEE) else Color(0xFFE8F5E9))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${service.cpu}% CPU",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (service.cpu > 35) Color.Red else Color(0xFF2E7D32)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFEADDFF))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${service.ram} MB",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                    }
                }
            }

            // Expanded details showing folder layout and tech stacks
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Divider(color = Color(0xFFCAC4D0).copy(alpha = 0.5f))
                    
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "TECH STACK: ",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = service.tech,
                            fontSize = 8.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "MONOREPO PATH: ",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = service.path,
                            fontSize = 8.5.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "CORE CODE FILES STRUCTURE:",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF21005D)
                    )
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF3EDF7))
                            .padding(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    ) {
                        service.files.forEach { file ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.InsertDriveFile,
                                    contentDescription = "file",
                                    tint = Color(0xFF6750A4),
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = file,
                                    fontSize = 8.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF1D1B20)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// SCREEN 3: INTERACTIVE FLOWS & API SCHEMAS
// ==========================================
@Composable
fun FlowsScreen(state: InfinityState) {
    var selectedFlow by remember { mutableStateOf(0) } // 0 = Auth, 1 = Storage, 2 = Analytics

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "INTERACTIVE SYSTEM FLOWS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Flow selector tabs
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowButton(
                        title = "OAuth + JWT",
                        isSelected = selectedFlow == 0,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedFlow = 0 }
                    )
                    FlowButton(
                        title = "Pre-signed S3",
                        isSelected = selectedFlow == 1,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedFlow = 1 }
                    )
                    FlowButton(
                        title = "Kafka + Clickhouse",
                        isSelected = selectedFlow == 2,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedFlow = 2 }
                    )
                }
            }
        }

        // Interactive visual pipeline rendering based on selection
        item {
            when (selectedFlow) {
                0 -> AuthenticationFlowVisualizer(state = state)
                1 -> StorageFlowVisualizer(state = state)
                2 -> AnalyticsFlowVisualizer(state = state)
            }
        }

        // Payload/Code representation Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "UNDERLYING PROTOCOL PROTOBUF / SPEC",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    val codeText = when (selectedFlow) {
                        0 -> """
syntax = "proto3";
package infinity.auth;

service AuthService {
  rpc IssueToken (TokenRequest) returns (TokenResponse);
  rpc VerifySession (SessionRequest) returns (SessionResponse);
}

message TokenRequest {
  string provider = 1; // google, github
  string auth_code = 2;
}

message TokenResponse {
  string access_token = 1; // Signed JWT (ECDSA-256)
  int64 expires_in = 2;
  string refresh_token = 3;
}
                        """.trimIndent()
                        1 -> """
syntax = "proto3";
package infinity.storage;

service StorageBroker {
  rpc GetUploadTicket (TicketRequest) returns (TicketResponse);
}

message TicketRequest {
  string filename = 1;
  int64 size_bytes = 2;
  string mime_type = 3;
}

message TicketResponse {
  string upload_url = 1; // Presigned secure S3 URL
  string file_id = 2;
  string credential_ttl = 3; // 300s expiration
}
                        """.trimIndent()
                        else -> """
// columnar analytical query
SELECT 
  event_name,
  count() AS volume,
  toStartOfHour(timestamp) AS hour
FROM infinity_analytics.client_events_raw
WHERE timestamp > now() - INTERVAL 24 HOUR
GROUP BY event_name, hour
ORDER BY volume DESC
LIMIT 50;
                        """.trimIndent()
                    }

                    Text(
                        text = codeText,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.5.sp,
                            lineHeight = 11.sp,
                            color = Color(0xFF1D1B20)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF3EDF7))
                            .padding(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun FlowButton(title: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) Color(0xFFEADDFF) else Color.Transparent,
            contentColor = if (isSelected) Color(0xFF21005D) else Color(0xFF49454F)
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
        modifier = modifier.height(32.dp)
    ) {
        Text(text = title, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
fun AuthenticationFlowVisualizer(state: InfinityState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF7FF)),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "OAUTH & ASYMMETRIC JWT ISSUANCE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF21005D)
                )
                Text(
                    text = "Step ${state.authStep + 1}/4",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6750A4)
                )
            }
            
            Spacer(modifier = Modifier.height(10.dp))

            // Step-by-Step visualization cards
            val stepDetails = listOf(
                "Client triggers OAuth redirect with Client ID to Identity Provider (Google/Github).",
                "IdP issues temp Auth Code to client callback; Client hands code to Envoy Gateway.",
                "Envoy forwards code to Auth-Service; Auth-Service requests IdP profile & stores session in Redis.",
                "Auth-Service signs asymmetric JWT with ECDSA-256 keys, and serves token securely to Client."
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(4) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx <= state.authStep) Color(0xFF6750A4) else Color(
                                    0xFFCAC4D0
                                )
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stepDetails[state.authStep],
                fontSize = 10.sp,
                lineHeight = 13.sp,
                color = Color(0xFF49454F),
                modifier = Modifier.height(40.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { state.authStep = 0 },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3EDF7), contentColor = Color(0xFF21005D)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text("Restart", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { state.authStep = (state.authStep + 1) % 4 },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (state.authStep == 3) "Start Over" else "Step Forward",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun StorageFlowVisualizer(state: InfinityState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF7FF)),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DIRECT-TO-S3 ASYNC TICKET FLOW",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF21005D)
                )
                Text(
                    text = "Step ${state.storageStep + 1}/4",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6750A4)
                )
            }
            
            Spacer(modifier = Modifier.height(10.dp))

            val stepDetails = listOf(
                "Client requests a new upload ticket with filename and size limit via Storage Broker.",
                "Storage Broker returns restricted, short-TTL S3 pre-signed upload URL.",
                "Client performs direct binary upload to S3 bucket without loading the backend memory.",
                "S3 triggers Webhook to Storage Broker; Broker stores asset ID and informs indexers."
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(4) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx <= state.storageStep) Color(0xFF6750A4) else Color(
                                    0xFFCAC4D0
                                )
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stepDetails[state.storageStep],
                fontSize = 10.sp,
                lineHeight = 13.sp,
                color = Color(0xFF49454F),
                modifier = Modifier.height(40.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { state.storageStep = 0 },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3EDF7), contentColor = Color(0xFF21005D)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text("Restart", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { state.storageStep = (state.storageStep + 1) % 4 },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (state.storageStep == 3) "Start Over" else "Step Forward",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AnalyticsFlowVisualizer(state: InfinityState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF7FF)),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "KAFKA EVENT LOG SINK PIPELINE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF21005D)
                )
                Text(
                    text = "Step ${state.analyticsStep + 1}/4",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6750A4)
                )
            }
            
            Spacer(modifier = Modifier.height(10.dp))

            val stepDetails = listOf(
                "Client emits telemetry raw JSON event payload which is received by Envoy API Gateway.",
                "Envoy logs are immediately drained by high-speed local FluentBit instances asynchronously.",
                "FluentBit aggregates and pumps event chunks into high-throughput Apache Kafka topic brokers.",
                "Clickhouse consumers poll Kafka brokers, flushing data directly into columnar tables."
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(4) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx <= state.analyticsStep) Color(0xFF6750A4) else Color(
                                    0xFFCAC4D0
                                )
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stepDetails[state.analyticsStep],
                fontSize = 10.sp,
                lineHeight = 13.sp,
                color = Color(0xFF49454F),
                modifier = Modifier.height(40.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { state.analyticsStep = 0 },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3EDF7), contentColor = Color(0xFF21005D)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text("Restart", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { state.analyticsStep = (state.analyticsStep + 1) % 4 },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (state.analyticsStep == 3) "Start Over" else "Step Forward",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}


// ==========================================
// SCREEN 4: GLOBAL DB STRATEGY & SHARDING CONTROL
// ==========================================
@Composable
fun ClusteringScreen(state: InfinityState) {
    val coroutineScope = rememberCoroutineScope()

    val regions = listOf(
        "US-East-1", "US-East-2", "US-West-1", "US-West-2",
        "EU-West-1", "EU-West-2", "EU-Central-1", "AP-South-1",
        "AP-Southeast-1", "AP-Northeast-1", "SA-East-1", "AF-South-1"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "GLOBAL CLUSTERS & DATABASE STRATEGY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // 12 Availability Zones simulated grid (Highly interactive sharding controller)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                border = BorderStroke(1.dp, Color(0xFFD0BCFF)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "MULTI-REGION AVAILABILITY SHARDS",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D)
                            )
                            Text(
                                text = "Tap any node to trigger outage failover routing",
                                fontSize = 8.sp,
                                color = Color(0xFF49454F)
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (state.activeZones.count { !it } > 0) Color(0xFFFFD54F) else Color(0xFFE8F5E9))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (state.activeZones.count { !it } > 0) "HA FAILOVER ACTIVED" else "ALL OK",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (state.activeZones.count { !it } > 0) Color(0xFF5D4037) else Color(0xFF2E7D32)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 12 AZ Chips layout
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 0 until 12 step 3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                repeat(3) { idx ->
                                    val absoluteIndex = i + idx
                                    val regionName = regions[absoluteIndex]
                                    val isActive = state.activeZones[absoluteIndex]
                                    
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("az_node_${regionName}")
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isActive) Color.White else Color(0xFFFFEBEE))
                                            .border(
                                                1.dp, 
                                                if (isActive) Color(0xFFCAC4D0) else Color(0xFFEF9A9A),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable {
                                                state.activeZones[absoluteIndex] = !isActive
                                                if (!isActive) {
                                                    state.addLog("[HA_PROXY] Restored availability shard at $regionName.")
                                                    state.addLog("[ROUTER] Re-sharding and re-balancing data nodes complete.")
                                                } else {
                                                    state.addLog("[WARN] Connection timed out for region $regionName.")
                                                    state.addLog("[FAILOVER] Draining traffic. CockroachDB redistributing replicas...")
                                                }
                                            }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isActive) Color(0xFF2E7D32) else Color.Red)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = regionName,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isActive) Color(0xFF1D1B20) else Color.Red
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

        // Live Log console card (highly satisfying to see log outputs reacting to actions!)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1D1B20)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GLOBAL ORCHESTRATOR LIVE LOGS",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEADDFF)
                        )
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Clear",
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier
                                .size(14.dp)
                                .clickable {
                                    state.systemLogs.clear()
                                    state.addLog("Logs cleared. Listening for orchestrator signals...")
                                }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        state.systemLogs.forEach { log ->
                            Text(
                                text = log,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.sp,
                                    lineHeight = 11.sp,
                                    color = if (log.contains("WARN") || log.contains("FAILOVER")) Color(0xFFFFD54F) else Color(0xFF81C784)
                                )
                            )
                        }
                    }
                }
            }
        }

        // Architectural Details Strategy Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "HYBRID STRATEGIC DATABASE SCHEMA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    StrategyBullet(
                        title = "Consistent Master Log (CockroachDB)",
                        desc = "Handles all billing transactions, client organization metadata, user access records, and subscription billing. Multi-region master consensus ensures strict Serializability."
                    )
                    StrategyBullet(
                        title = "High Volume Storage Shards (ScyllaDB)",
                        desc = "Houses document collections, live chat histories, user telemetry data, and custom metadata tables. Wide-column format scales to billions of operations globally."
                    )
                    StrategyBullet(
                        title = "Edge State & Rate Limiting Cache (Redis Cluster)",
                        desc = "Enforces API usage throttling policies, maps active WebSocket connections, handles pub/sub events routing streams, and holds hot session keys."
                    )
                }
            }
        }
    }
}

@Composable
fun StrategyBullet(title: String, desc: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = desc,
            fontSize = 9.sp,
            lineHeight = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 11.dp)
        )
    }
}

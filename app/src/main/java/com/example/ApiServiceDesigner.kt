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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.scale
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

// Visual API Builder Data Models
data class ApiEndpoint(
    val id: String,
    val method: String, // "GET", "POST", "PUT", "DELETE", "PATCH"
    var path: String,
    var description: String,
    var status: String, // "Active", "Draft", "Paused"
    var integrationType: String, // "Mock JSON", "Database Auto-CRUD", "Cloud Function", "External Proxy"
    var integrationTarget: String, // DB Table name, Cloud function id, proxy URL, or custom JSON string
    var requireAuth: Boolean,
    var rateLimitReqPerMin: Int,
    var responseCode: Int = 200,
    var responseLatencyMs: Int = 15,
    var queryParams: List<QueryParam> = emptyList(),
    var headers: List<ApiHeader> = emptyList()
)

data class QueryParam(
    val key: String,
    val type: String, // "String", "Number", "Boolean"
    val required: Boolean,
    val description: String
)

data class ApiHeader(
    val key: String,
    val value: String,
    val required: Boolean
)

data class SchemaModel(
    val id: String,
    val name: String,
    val fields: List<SchemaField>
)

data class SchemaField(
    val name: String,
    val type: String, // "String", "Number", "Boolean", "Array", "Object"
    val isRequired: Boolean
)

@Composable
fun ApiServiceDesignerScreen(state: InfinityState) {
    var activeSubTab by remember { mutableStateOf("dashboard") }
    val scope = rememberCoroutineScope()

    // Core state management for endpoints
    val endpoints = remember {
        mutableStateListOf(
            ApiEndpoint(
                id = "api_get_products",
                method = "GET",
                path = "/api/v1/products",
                description = "Fetch paginated catalog list from database with cached edge delivery.",
                status = "Active",
                integrationType = "Database Auto-CRUD",
                integrationTarget = "products_catalog",
                requireAuth = false,
                rateLimitReqPerMin = 120,
                responseCode = 200,
                responseLatencyMs = 12,
                queryParams = listOf(
                    QueryParam("limit", "Number", false, "Max results to return"),
                    QueryParam("category", "String", false, "Filter catalog by category name")
                ),
                headers = listOf(
                    ApiHeader("Cache-Control", "public, max-age=300", false)
                )
            ),
            ApiEndpoint(
                id = "api_post_checkout",
                method = "POST",
                path = "/api/v1/orders/checkout",
                description = "Secure commerce checkout forwarding details directly to serverless Stripe billing router.",
                status = "Active",
                integrationType = "Cloud Function",
                integrationTarget = "stripePaymentWebhook",
                requireAuth = true,
                rateLimitReqPerMin = 30,
                responseCode = 201,
                responseLatencyMs = 95,
                headers = listOf(
                    ApiHeader("Content-Type", "application/json", true)
                )
            ),
            ApiEndpoint(
                id = "api_get_profile",
                method = "GET",
                path = "/api/v1/user/profile",
                description = "Retrieve personal identity and profile values of authenticated token subject.",
                status = "Active",
                integrationType = "Database Auto-CRUD",
                integrationTarget = "users_profile",
                requireAuth = true,
                rateLimitReqPerMin = 100,
                responseCode = 200,
                responseLatencyMs = 8
            ),
            ApiEndpoint(
                id = "api_delete_session",
                method = "DELETE",
                path = "/api/v1/sessions/{id}",
                description = "Revoke user authentication session and invalidate token cache immediately.",
                status = "Draft",
                integrationType = "Mock JSON",
                integrationTarget = "{\n  \"success\": true,\n  \"session_revoked\": true,\n  \"invalidated_at\": \"\${CURRENT_TIME}\"\n}",
                requireAuth = true,
                rateLimitReqPerMin = 20,
                responseCode = 200,
                responseLatencyMs = 15
            ),
            ApiEndpoint(
                id = "api_get_weather",
                method = "GET",
                path = "/api/v1/weather/current",
                description = "Proxy endpoint requesting real-time conditions from downstream openweather service.",
                status = "Paused",
                integrationType = "External Proxy",
                integrationTarget = "https://api.openweathermap.org/data/2.5/weather",
                requireAuth = false,
                rateLimitReqPerMin = 60,
                responseCode = 200,
                responseLatencyMs = 345,
                queryParams = listOf(
                    QueryParam("lat", "Number", true, "Latitude coordinate"),
                    QueryParam("lon", "Number", true, "Longitude coordinate")
                )
            )
        )
    }

    // Custom models state
    val schemaModels = remember {
        mutableStateListOf(
            SchemaModel(
                id = "model_user",
                name = "User",
                fields = listOf(
                    SchemaField("id", "String", true),
                    SchemaField("displayName", "String", true),
                    SchemaField("email", "String", true),
                    SchemaField("avatarUrl", "String", false),
                    SchemaField("isActive", "Boolean", true)
                )
            ),
            SchemaModel(
                id = "model_product",
                name = "Product",
                fields = listOf(
                    SchemaField("id", "String", true),
                    SchemaField("name", "String", true),
                    SchemaField("price", "Number", true),
                    SchemaField("inStock", "Boolean", true),
                    SchemaField("tags", "Array", false)
                )
            )
        )
    }

    var selectedEndpointId by remember { mutableStateOf(endpoints.first().id) }
    val selectedEndpoint = endpoints.find { it.id == selectedEndpointId } ?: endpoints.first()

    // Analytics counters
    var gatewayRequestsCount by remember { mutableStateOf(425890) }
    var gatewayLatencyAverage by remember { mutableStateOf(48) }
    var securityFailsCount by remember { mutableStateOf(1045) }
    var routingAccuracyPct by remember { mutableStateOf(99.98f) }

    // Simulation loop to generate real-time metrics & traffic
    LaunchedEffect(state.trafficLoad) {
        while (true) {
            delay(1200 + Random.nextLong(1000))
            val multiplier = (1 + (state.trafficLoad * 12)).toInt()
            gatewayRequestsCount += multiplier

            if (Random.nextFloat() > 0.3f) {
                val randEp = endpoints[Random.nextInt(endpoints.size)]
                // Simulate occasional mock requests for gateway logs
                if (randEp.status == "Active") {
                    val latVariation = randEp.responseLatencyMs + Random.nextInt(-3, 6)
                    val latencyVal = if (latVariation < 2) 2 else latVariation
                    
                    if (Random.nextFloat() > 0.98f) {
                        securityFailsCount++
                        state.addLog("[GATEWAY] 401 Unauthorized blocked at route: ${randEp.method} ${randEp.path} - Expired token signature.")
                    } else {
                        if (Random.nextFloat() > 0.92f) {
                            state.addLog("[GATEWAY] MATCHED: ${randEp.method} ${randEp.path} -> Forwarded to ${randEp.integrationType} (${latencyVal}ms) 200 OK")
                        }
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .testTag("api_service_designer_screen"),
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
                            colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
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
                            text = "INFINITY API GATEWAY",
                            color = Color(0xFFA855F7),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Visual API Builder & Router",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Orchestrate, secure, and mock fully-featured RESTful APIs instantly. Design edge routing paths, assign database mappings or serverless triggers with zero backend programming.",
                            color = Color(0xFF94A3B8),
                            fontSize = 9.sp,
                            lineHeight = 12.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.AllInclusive,
                        contentDescription = "API Builder Logo",
                        tint = Color(0xFFA855F7),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        // Subtabs Navigation
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFEADBFF))
            ) {
                Column(modifier = Modifier.padding(6.dp)) {
                    Text(
                        text = "API DESIGNER DEPARTMENTS",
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
                        val apiSubTabs = listOf(
                            Triple("dashboard", "Gateway Telemetry", Icons.Default.Assessment),
                            Triple("designer", "Visual Flow Designer", Icons.Default.Hub),
                            Triple("sandbox", "Live Sandbox Client", Icons.Default.PlayCircle),
                            Triple("models", "Schema & JSON Models", Icons.Default.DataObject)
                        )

                        items(apiSubTabs) { tab ->
                            val isSelected = activeSubTab == tab.first
                            Button(
                                onClick = { activeSubTab = tab.first },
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

        // Active Panel View Injection
        item {
            AnimatedContent(
                targetState = activeSubTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
                },
                label = "api_subtab_anim"
            ) { targetTab ->
                when (targetTab) {
                    "dashboard" -> ApiGatewayDashboardPanel(
                        requestsCount = gatewayRequestsCount,
                        avgLatency = gatewayLatencyAverage,
                        securityFails = securityFailsCount,
                        accuracy = routingAccuracyPct,
                        endpoints = endpoints,
                        onSelectEndpoint = { selectedEndpointId = it; activeSubTab = "designer" },
                        trafficLoad = state.trafficLoad,
                        state = state
                    )
                    "designer" -> ApiVisualDesignerPanel(
                        endpoints = endpoints,
                        selectedEndpoint = selectedEndpoint,
                        onSelectEndpointId = { selectedEndpointId = it },
                        onUpdateEndpoint = { updated ->
                            val index = endpoints.indexOfFirst { it.id == updated.id }
                            if (index != -1) {
                                endpoints[index] = updated
                                state.addLog("[GATEWAY] Endpoint design updated for path: ${updated.method} ${updated.path}")
                            }
                        },
                        onCreateEndpoint = { newEp ->
                            endpoints.add(newEp)
                            selectedEndpointId = newEp.id
                            state.addLog("[GATEWAY] Created new routing rule: ${newEp.method} ${newEp.path}")
                        },
                        onDeleteEndpoint = { idToDelete ->
                            endpoints.removeIf { it.id == idToDelete }
                            if (selectedEndpointId == idToDelete && endpoints.isNotEmpty()) {
                                selectedEndpointId = endpoints.first().id
                            }
                            state.addLog("[GATEWAY] Deleted routing rule for path.")
                        }
                    )
                    "sandbox" -> ApiSandboxTestingPanel(
                        endpoints = endpoints,
                        selectedEndpoint = selectedEndpoint,
                        onSelectEndpointId = { selectedEndpointId = it },
                        state = state
                    )
                    "models" -> ApiSchemaModelsPanel(
                        schemaModels = schemaModels,
                        state = state
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

// ==========================================
// 1. GATEWAY TELEMETRY DASHBOARD PANEL
// ==========================================
@Composable
fun ApiGatewayDashboardPanel(
    requestsCount: Int,
    avgLatency: Int,
    securityFails: Int,
    accuracy: Float,
    endpoints: List<ApiEndpoint>,
    onSelectEndpoint: (String) -> Unit,
    trafficLoad: Float,
    state: InfinityState
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Core metrics row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ApiDashboardMetricCard(
                title = "GATEWAY INGESTION",
                value = String.format("%,d", requestsCount),
                subtitle = "Total inbound edge requests",
                icon = Icons.Default.SwapHoriz,
                color = Color(0xFFA855F7),
                modifier = Modifier.weight(1f)
            )
            ApiDashboardMetricCard(
                title = "ROUTING LATENCY",
                value = "$avgLatency ms",
                subtitle = "Gateway overhead: <0.8ms",
                icon = Icons.Default.Speed,
                color = Color(0xFF06B6D4),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ApiDashboardMetricCard(
                title = "JWT / AUTH BLOCKED",
                value = String.format("%,d", securityFails),
                subtitle = "Rejected unauthorized clients",
                icon = Icons.Default.Shield,
                color = Color(0xFFEF4444),
                modifier = Modifier.weight(1f)
            )
            ApiDashboardMetricCard(
                title = "ROUTING SLA",
                value = String.format("%.3f%%", accuracy),
                subtitle = "Active Envoy edge nodes: 12",
                icon = Icons.Default.VerifiedUser,
                color = Color(0xFF10B981),
                modifier = Modifier.weight(1f)
            )
        }

        // Visual telemetry canvas plot
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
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
                            text = "ENVOY GATEWAY REAL-TIME INGESTION WAVE",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7C3AED)
                        )
                        Text(
                            text = "Aggregated request packets entering Gateway layer. Live Load: ${(trafficLoad * 100).toInt()}%",
                            fontSize = 8.sp,
                            color = Color.Gray
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFF3E8FF))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "GATEWAY SECURE",
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7C3AED)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                ) {
                    val scaleAnim = rememberInfiniteTransition("wave_pulse")
                    val pulse by scaleAnim.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(2800, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "wave"
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Horizontal guide references
                        for (i in 1..3) {
                            val targetY = h * (i / 4f)
                            drawLine(
                                color = Color(0xFFF1F5F9),
                                start = Offset(0f, targetY),
                                end = Offset(w, targetY),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        val values = listOf(0.2f, 0.45f, 0.3f, 0.8f, 0.55f, 0.9f, 0.4f, 0.75f, 0.6f, 0.98f, 0.5f, 0.85f)
                        val stepX = w / (values.size - 1)
                        val mainPath = androidx.compose.ui.graphics.Path()

                        for (idx in values.indices) {
                            val amplitude = values[idx] * (0.4f + trafficLoad * 0.6f)
                            val x = idx * stepX
                            val y = h - (amplitude * h * 0.8f) - (h * 0.05f)
                            if (idx == 0) {
                                mainPath.moveTo(x, y)
                            } else {
                                val prevX = (idx - 1) * stepX
                                val prevY = h - (values[idx - 1] * (0.4f + trafficLoad * 0.6f) * h * 0.8f) - (h * 0.05f)
                                mainPath.cubicTo(
                                    (prevX + x) / 2f, prevY,
                                    (prevX + x) / 2f, y,
                                    x, y
                                )
                            }
                        }

                        drawPath(
                            path = mainPath,
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFFA855F7), Color(0xFF06B6D4), Color(0xFF10B981))
                            ),
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Draw visual gradient shading underneath
                        val closedPath = androidx.compose.ui.graphics.Path().apply {
                            addPath(mainPath)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(
                            path = closedPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x33A855F7), Color(0x00A855F7))
                            )
                        )

                        // Pulse tracker dot on latest point
                        val lastIdx = values.size - 1
                        val trackerX = lastIdx * stepX
                        val trackerY = h - (values[lastIdx] * (0.4f + trafficLoad * 0.6f) * h * 0.8f) - (h * 0.05f)
                        drawCircle(
                            color = Color(0xFF06B6D4),
                            radius = (4f + 3f * Math.sin(pulse.toDouble() * 2 * Math.PI).toFloat()).dp.toPx(),
                            center = Offset(trackerX, trackerY)
                        )
                    }
                }
            }
        }

        // Active Endpoints List Overview
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "ACTIVE GATEWAY ROUTE SCHEMAS",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF7C3AED),
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    endpoints.forEach { endpoint ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                .clickable { onSelectEndpoint(endpoint.id) }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1.3f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // HTTP Method Badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(getMethodColor(endpoint.method).copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                        .widthIn(min = 42.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = endpoint.method,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = getMethodColor(endpoint.method)
                                    )
                                }

                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = endpoint.path,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E293B),
                                            fontFamily = FontFamily.Monospace
                                        )

                                        // Auth icon indicators
                                        if (endpoint.requireAuth) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = "Requires Token Auth",
                                                tint = Color(0xFF64748B),
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Text(
                                        text = "Target: ${endpoint.integrationType} -> ${endpoint.integrationTarget}",
                                        fontSize = 8.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }

                            // Info details
                            Row(
                                modifier = Modifier.weight(0.7f),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                when (endpoint.status) {
                                                    "Active" -> Color(0xFFDCFCE7)
                                                    "Draft" -> Color(0xFFFEF9C3)
                                                    else -> Color(0xFFF1F5F9)
                                                }
                                            )
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = endpoint.status.uppercase(),
                                            fontSize = 6.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (endpoint.status) {
                                                "Active" -> Color(0xFF15803D)
                                                "Draft" -> Color(0xFFA16207)
                                                else -> Color(0xFF475569)
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${endpoint.responseLatencyMs}ms lat",
                                        fontSize = 8.sp,
                                        color = Color(0xFF0284C7),
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Modify endpoint",
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier
                                        .padding(start = 4.dp)
                                        .size(16.dp)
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
fun ApiDashboardMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B)
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.1f))
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = color,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Column {
                Text(
                    text = value,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = subtitle,
                    fontSize = 7.5.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}

// ==========================================
// 2. VISUAL FLOW ENDPOINT CREATOR & DESIGNER
// ==========================================
@Composable
fun ApiVisualDesignerPanel(
    endpoints: List<ApiEndpoint>,
    selectedEndpoint: ApiEndpoint,
    onSelectEndpointId: (String) -> Unit,
    onUpdateEndpoint: (ApiEndpoint) -> Unit,
    onCreateEndpoint: (ApiEndpoint) -> Unit,
    onDeleteEndpoint: (String) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var activeDesignNode by remember { mutableStateOf("gateway") } // "gateway", "security", "integration", "response"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Left Column: Navigation Selector list
        Card(
            modifier = Modifier
                .width(135.dp)
                .height(390.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ENDPOINTS",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    IconButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Endpoint",
                            tint = Color(0xFF6750A4),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFFE2E8F0))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(endpoints) { ep ->
                        val isSelected = ep.id == selectedEndpoint.id
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isSelected) Color(0xFFF3E8FF) else Color(0xFFF8FAFC)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) Color(0xFFA855F7) else Color(0xFFE2E8F0),
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { onSelectEndpointId(ep.id) }
                                .padding(5.dp)
                        ) {
                            Column {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ep.method,
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = getMethodColor(ep.method)
                                    )
                                    Text(
                                        text = ep.status.uppercase(),
                                        fontSize = 5.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ep.status == "Active") Color(0xFF16A34A) else Color.Gray
                                    )
                                }
                                Text(
                                    text = ep.path,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF334155),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        // Right Column: Canvas visual flow diagram & config sheets
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Interactive Pipeline diagram visualizer
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                border = BorderStroke(1.dp, Color(0xFF334155)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "VISUAL PIPELINE EXECUTION TRANSIT",
                        color = Color(0xFF94A3B8),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Node Layout inside a box
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        // Drawing connecting flow lines
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            
                            val activeStroke = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            )
                            
                            // Draw path connecting gateway -> security -> integration -> response
                            drawLine(
                                color = Color(0xFF475569),
                                start = Offset(w * 0.15f, h * 0.5f),
                                end = Offset(w * 0.85f, h * 0.5f),
                                strokeWidth = 2.dp.toPx()
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 1. GATEWAY GATE NODE
                            PipelineNodeItem(
                                title = "Client HTTP",
                                icon = Icons.Default.Cloud,
                                color = Color(0xFF38BDF8),
                                isActive = activeDesignNode == "gateway",
                                onClick = { activeDesignNode = "gateway" }
                            )

                            // 2. SECURITY POLICY FILTER
                            PipelineNodeItem(
                                title = if (selectedEndpoint.requireAuth) "Auth / Rate" else "Rate Limit Only",
                                icon = if (selectedEndpoint.requireAuth) Icons.Default.Shield else Icons.Default.LockOpen,
                                color = if (selectedEndpoint.requireAuth) Color(0xFFF43F5E) else Color(0xFF64748B),
                                isActive = activeDesignNode == "security",
                                onClick = { activeDesignNode = "security" }
                            )

                            // 3. SERVICE BACKEND INTEGRATION
                            PipelineNodeItem(
                                title = when (selectedEndpoint.integrationType) {
                                    "Database Auto-CRUD" -> "ScyllaDB"
                                    "Cloud Function" -> "Serverless"
                                    "External Proxy" -> "HttpProxy"
                                    else -> "StaticMock"
                                },
                                icon = when (selectedEndpoint.integrationType) {
                                    "Database Auto-CRUD" -> Icons.Default.Storage
                                    "Cloud Function" -> Icons.Default.Bolt
                                    "External Proxy" -> Icons.Default.AltRoute
                                    else -> Icons.Default.DataArray
                                },
                                color = Color(0xFFA855F7),
                                isActive = activeDesignNode == "integration",
                                onClick = { activeDesignNode = "integration" }
                            )

                            // 4. TRANSFORMATION PIPELINE
                            PipelineNodeItem(
                                title = "JSON Out",
                                icon = Icons.Default.Transform,
                                color = Color(0xFF10B981),
                                isActive = activeDesignNode == "response",
                                onClick = { activeDesignNode = "response" }
                            )
                        }
                    }
                    
                    Text(
                        text = "💡 Tap any pipeline node above to inspect or update configure nodes visually.",
                        color = Color(0xFF64748B),
                        fontSize = 7.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Context-sensitive Node Configuration Panel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(202.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    AnimatedContent(
                        targetState = activeDesignNode,
                        label = "node_config_anim"
                    ) { targetNode ->
                        when (targetNode) {
                            "gateway" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "CLIENT PATHWAY ROUTER CONFIGURATION",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0284C7)
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        // Edit Path Input
                                        OutlinedTextField(
                                            value = selectedEndpoint.path,
                                            onValueChange = { 
                                                onUpdateEndpoint(selectedEndpoint.copy(path = it))
                                            },
                                            label = { Text("API Inbound Path", fontSize = 8.sp) },
                                            textStyle = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace),
                                            singleLine = true,
                                            modifier = Modifier.weight(1.3f)
                                        )

                                        // Status Toggle dropdown
                                        Column(modifier = Modifier.weight(0.7f)) {
                                            Text("Status Label", fontSize = 7.sp, color = Color.Gray)
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.padding(top = 4.dp)
                                            ) {
                                                listOf("Active", "Draft", "Paused").forEach { st ->
                                                    val isSel = selectedEndpoint.status == st
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(if (isSel) Color(0xFFE0F2FE) else Color(0xFFF1F5F9))
                                                            .border(1.dp, if (isSel) Color(0xFF0284C7) else Color.Transparent, RoundedCornerShape(4.dp))
                                                            .clickable { onUpdateEndpoint(selectedEndpoint.copy(status = st)) }
                                                            .padding(horizontal = 4.dp, vertical = 3.dp)
                                                    ) {
                                                        Text(st, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = if (isSel) Color(0xFF0369A1) else Color.Gray)
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = selectedEndpoint.description,
                                        onValueChange = { 
                                            onUpdateEndpoint(selectedEndpoint.copy(description = it))
                                        },
                                        label = { Text("Route Description", fontSize = 8.sp) },
                                        textStyle = TextStyle(fontSize = 10.5.sp),
                                        singleLine = false,
                                        maxLines = 2,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            "security" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "SECURITY FILTER & SECURITY GATE POLICIES",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFEF4444)
                                    )

                                    // Toggle require auth
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFFEF2F2))
                                            .padding(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Shield,
                                                contentDescription = "Shield Guard",
                                                tint = Color(0xFFEF4444),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "Require JWT Token Authorization",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF7F1D1D)
                                                )
                                                Text(
                                                    text = "Rejects unauthorized client requests automatically at the gateway edge.",
                                                    fontSize = 7.5.sp,
                                                    color = Color(0xFF991B1B)
                                                )
                                            }
                                        }
                                        Switch(
                                            checked = selectedEndpoint.requireAuth,
                                            onCheckedChange = {
                                                onUpdateEndpoint(selectedEndpoint.copy(requireAuth = it))
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color(0xFFEF4444),
                                                checkedTrackColor = Color(0xFFFCA5A5)
                                            ),
                                            modifier = Modifier.scale(0.7f)
                                        )
                                    }

                                    // Rate Limiter Input Slider
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Gateway Ingress Rate Limit (IP throttling)",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF334155)
                                            )
                                            Text(
                                                text = "${selectedEndpoint.rateLimitReqPerMin} req/min",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFEF4444)
                                            )
                                        }
                                        Slider(
                                            value = selectedEndpoint.rateLimitReqPerMin.toFloat(),
                                            onValueChange = {
                                                onUpdateEndpoint(selectedEndpoint.copy(rateLimitReqPerMin = it.toInt()))
                                            },
                                            valueRange = 10f..500f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = Color(0xFFEF4444),
                                                activeTrackColor = Color(0xFFEF4444)
                                            )
                                        )
                                    }
                                }
                            }
                            "integration" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "DOWNSTREAM BACKEND INTEGRATION ATTACHMENT",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFA855F7)
                                    )

                                    // Integration type selection
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        val integrations = listOf("Mock JSON", "Database Auto-CRUD", "Cloud Function", "External Proxy")
                                        integrations.forEach { type ->
                                            val isSel = selectedEndpoint.integrationType == type
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (isSel) Color(0xFFF3E8FF) else Color(0xFFF8FAFC))
                                                    .border(1.dp, if (isSel) Color(0xFFA855F7) else Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
                                                    .clickable {
                                                        val targetStr = when (type) {
                                                            "Database Auto-CRUD" -> "products_catalog"
                                                            "Cloud Function" -> "stripePaymentWebhook"
                                                            "External Proxy" -> "https://api.external.com/v1"
                                                            else -> "{\n  \"status\": \"success\"\n}"
                                                        }
                                                        onUpdateEndpoint(
                                                            selectedEndpoint.copy(
                                                                integrationType = type,
                                                                integrationTarget = targetStr
                                                            )
                                                        )
                                                    }
                                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = type,
                                                    fontSize = 7.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center,
                                                    color = if (isSel) Color(0xFF7C3AED) else Color(0xFF64748B)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(2.dp))

                                    // Target Target Config Value
                                    OutlinedTextField(
                                        value = selectedEndpoint.integrationTarget,
                                        onValueChange = {
                                            onUpdateEndpoint(selectedEndpoint.copy(integrationTarget = it))
                                        },
                                        label = {
                                            Text(
                                                text = when (selectedEndpoint.integrationType) {
                                                    "Database Auto-CRUD" -> "Auto-CRUD DB Table Name"
                                                    "Cloud Function" -> "Target Serverless Lambda Name"
                                                    "External Proxy" -> "Forwarding Destination Base URL"
                                                    else -> "Mock Response Body (JSON String)"
                                                },
                                                fontSize = 8.sp
                                            )
                                        },
                                        textStyle = TextStyle(fontSize = 10.5.sp, fontFamily = FontFamily.Monospace),
                                        modifier = Modifier.fillMaxWidth(),
                                        maxLines = 3
                                    )
                                }
                            }
                            "response" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "TRANSFORMATION & RESPONSE SETTINGS",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF10B981)
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = selectedEndpoint.responseCode.toString(),
                                            onValueChange = {
                                                val parsed = it.toIntOrNull() ?: 200
                                                onUpdateEndpoint(selectedEndpoint.copy(responseCode = parsed))
                                            },
                                            label = { Text("Default HTTP Code", fontSize = 8.sp) },
                                            textStyle = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )

                                        OutlinedTextField(
                                            value = selectedEndpoint.responseLatencyMs.toString(),
                                            onValueChange = {
                                                val parsed = it.toIntOrNull() ?: 10
                                                onUpdateEndpoint(selectedEndpoint.copy(responseLatencyMs = parsed))
                                            },
                                            label = { Text("Simulated Latency (ms)", fontSize = 8.sp) },
                                            textStyle = TextStyle(fontSize = 11.sp),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    // Delete route button as a safeguard
                                    Button(
                                        onClick = { onDeleteEndpoint(selectedEndpoint.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEF2F2), contentColor = Color(0xFFEF4444)),
                                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(36.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Route", modifier = Modifier.size(14.dp))
                                            Text("DELETE ENDPOINT ROUTE RULE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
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

    // CREATE ENDPOINT SHEET DIALOG
    if (showCreateDialog) {
        var inputMethod by remember { mutableStateOf("GET") }
        var inputPath by remember { mutableStateOf("/api/v1/") }
        var inputDesc by remember { mutableStateOf("Visual API rule generated via builder UI.") }
        var inputType by remember { mutableStateOf("Mock JSON") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create New API Routing Rule", fontSize = 14.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("HTTP ROUTING VERB", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("GET", "POST", "PUT", "DELETE").forEach { m ->
                            val isSel = inputMethod == m
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) getMethodColor(m) else Color(0xFFF1F5F9))
                                    .clickable { inputMethod = m }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = m,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else Color.Gray
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = inputPath,
                        onValueChange = { inputPath = it },
                        label = { Text("Routing Inbound Path", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = inputDesc,
                        onValueChange = { inputDesc = it },
                        label = { Text("Description", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 11.sp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("DOWNSTREAM EXECUTION TARGET", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Mock JSON", "Database Auto-CRUD", "Cloud Function").forEach { ty ->
                            val isSel = inputType == ty
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) Color(0xFFEADDFF) else Color(0xFFF1F5F9))
                                    .border(1.dp, if (isSel) Color(0xFF6750A4) else Color.Transparent, RoundedCornerShape(6.dp))
                                    .clickable { inputType = ty }
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ty,
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = if (isSel) Color(0xFF21005D) else Color.Gray
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val defaultTarget = when (inputType) {
                            "Database Auto-CRUD" -> "new_table"
                            "Cloud Function" -> "generateUserAvatarThumbnail"
                            else -> "{\n  \"success\": true\n}"
                        }
                        onCreateEndpoint(
                            ApiEndpoint(
                                id = "api_" + System.currentTimeMillis(),
                                method = inputMethod,
                                path = inputPath,
                                description = inputDesc,
                                status = "Active",
                                integrationType = inputType,
                                integrationTarget = defaultTarget,
                                requireAuth = false,
                                rateLimitReqPerMin = 60
                            )
                        )
                        showCreateDialog = false
                    }
                ) {
                    Text("Provision Route", fontSize = 10.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", fontSize = 10.sp)
                }
            }
        )
    }
}

@Composable
fun PipelineNodeItem(
    title: String,
    icon: ImageVector,
    color: Color,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (isActive) color else Color(0xFF1E293B)
                )
                .border(
                    width = 2.dp,
                    color = if (isActive) Color.White else color.copy(alpha = 0.5f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isActive) Color.White else color,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            color = if (isActive) Color.White else Color(0xFF94A3B8),
            fontSize = 8.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

// Helper to style methods
fun getMethodColor(method: String): Color {
    return when (method) {
        "GET" -> Color(0xFF0EA5E9)
        "POST" -> Color(0xFF10B981)
        "PUT" -> Color(0xFFF59E0B)
        "DELETE" -> Color(0xFFEF4444)
        else -> Color(0xFF7C3AED)
    }
}

// ==========================================
// 3. LIVE SANDBOX API CLIENT (POSTMAN CLIENT)
// ==========================================
@Composable
fun ApiSandboxTestingPanel(
    endpoints: List<ApiEndpoint>,
    selectedEndpoint: ApiEndpoint,
    onSelectEndpointId: (String) -> Unit,
    state: InfinityState
) {
    val scope = rememberCoroutineScope()
    var isSending by remember { mutableStateOf(false) }
    var resultStatus by remember { mutableStateOf<String?>(null) }
    var resultResponseCode by remember { mutableStateOf(200) }
    var resultLatency by remember { mutableStateOf(0) }
    var resultBodyText by remember { mutableStateOf("") }
    
    // Console tracer output
    val traceLogs = remember { mutableStateListOf<String>() }

    // Headers & query visual mockup input key-values
    var queryValueInput by remember(selectedEndpoint.id) { mutableStateOf("limit=10&category=premium") }
    var authHeaderInput by remember { mutableStateOf("Bearer eyJhbGciOiJIUzI1NiIsInR...") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = "INTERACTIVE MOCK SANDBOX GATEWAY CLIENT",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7C3AED)
            )
            Text(
                text = "Dispatch test requests directly into the running simulated router loop.",
                fontSize = 8.sp,
                color = Color.Gray
            )

            Divider(modifier = Modifier.padding(vertical = 6.dp), color = Color(0xFFF1F5F9))

            // Endpoint dropdown selector and HTTP Address bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Dropdown mock trigger list
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(getMethodColor(selectedEndpoint.method).copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .widthIn(min = 65.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        selectedEndpoint.method,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = getMethodColor(selectedEndpoint.method)
                    )
                }

                // Path input URL bar
                OutlinedTextField(
                    value = "https://infinity-gateway.local${selectedEndpoint.path}",
                    onValueChange = {},
                    readOnly = true,
                    textStyle = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF8FAFC),
                        unfocusedContainerColor = Color(0xFFF8FAFC)
                    )
                )

                // Dispatch call button
                Button(
                    onClick = {
                        scope.launch {
                            isSending = true
                            traceLogs.clear()
                            resultStatus = null
                            
                            val sdf = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
                            
                            traceLogs.add("[${sdf.format(Date())}] 🚀 Dispatching Gateway Transit...")
                            delay(200)
                            traceLogs.add("[${sdf.format(Date())}] GATEWAY: Matched path '${selectedEndpoint.path}'")
                            delay(180)

                            // Security check simulation
                            if (selectedEndpoint.requireAuth) {
                                traceLogs.add("[${sdf.format(Date())}] SECURITY: Validating headers Bearer JWT Auth signature...")
                                delay(220)
                                if (authHeaderInput.isEmpty() || !authHeaderInput.startsWith("Bearer ")) {
                                    traceLogs.add("[${sdf.format(Date())}] ❌ SECURITY FAILED: 401 Unauthorized token header absent.")
                                    resultStatus = "401 Unauthorized"
                                    resultResponseCode = 401
                                    resultLatency = 14
                                    resultBodyText = "{\n  \"error\": \"Unauthorized\",\n  \"message\": \"Authorization bearer token is missing or malformed.\",\n  \"code\": 401\n}"
                                    isSending = false
                                    state.addLog("[SANDBOX] Test blocked at ${selectedEndpoint.method} ${selectedEndpoint.path} -> 401 Unauthorized")
                                    return@launch
                                } else {
                                    traceLogs.add("[${sdf.format(Date())}] SECURITY: Verified signature valid. Subject: user_identity_7720")
                                }
                            }

                            // Rate limit check
                            traceLogs.add("[${sdf.format(Date())}] LIMITER: Checked client usage throttle. Leaky-bucket: OK")
                            delay(150)

                            // Backend routing integration
                            traceLogs.add("[${sdf.format(Date())}] GATEWAY: Forwarding proxy mapping to ${selectedEndpoint.integrationType}...")
                            delay(selectedEndpoint.responseLatencyMs.toLong() + 100)

                            when (selectedEndpoint.integrationType) {
                                "Database Auto-CRUD" -> {
                                    traceLogs.add("[${sdf.format(Date())}] DATABASE: Wide-column scan matching ScyllaDB index for table '${selectedEndpoint.integrationTarget}' completed.")
                                    resultBodyText = "{\n  \"rows_returned\": 3,\n  \"cached\": true,\n  \"schema\": \"${selectedEndpoint.integrationTarget}\",\n  \"data\": [\n    {\n      \"id\": \"prod_881\",\n      \"name\": \"Supercharged API Gateway Shard\",\n      \"created_at\": \"2026-06-30\"\n    },\n    {\n      \"id\": \"prod_882\",\n      \"name\": \"Serverless Endpoint Container\",\n      \"created_at\": \"2026-06-30\"\n    }\n  ]\n}"
                                }
                                "Cloud Function" -> {
                                    traceLogs.add("[${sdf.format(Date())}] FUNCTIONS: Invoking Serverless lambda '${selectedEndpoint.integrationTarget}' in v2 runtime pod cluster...")
                                    resultBodyText = "{\n  \"lambda_invocation_id\": \"faas_job_${Random.nextInt(10000)}\",\n  \"function\": \"${selectedEndpoint.integrationTarget}\",\n  \"execution_status\": \"succeeded\",\n  \"response_payload\": {\n    \"payment_captured\": true,\n    \"charge_id\": \"ch_stripe_98aF3\"\n  }\n}"
                                }
                                "External Proxy" -> {
                                    traceLogs.add("[${sdf.format(Date())}] PROXY: Establishing connection redirect to external host: ${selectedEndpoint.integrationTarget}...")
                                    resultBodyText = "{\n  \"proxy_host\": \"api.openweathermap.org\",\n  \"temperature_celsius\": 22.4,\n  \"conditions\": \"Scattered cloud covers at edge nodes\"\n}"
                                }
                                else -> {
                                    resultBodyText = selectedEndpoint.integrationTarget.replace("\${CURRENT_TIME}", sdf.format(Date()))
                                }
                            }

                            resultStatus = "${selectedEndpoint.responseCode} ${if (selectedEndpoint.responseCode == 201) "Created" else "OK"}"
                            resultResponseCode = selectedEndpoint.responseCode
                            resultLatency = selectedEndpoint.responseLatencyMs + Random.nextInt(4, 12)
                            isSending = false
                            traceLogs.add("[${sdf.format(Date())}] 🎯 GATEWAY: Finished edge compilation transit successfully with ${resultStatus}.")
                            state.addLog("[SANDBOX] Dispatched REST call ${selectedEndpoint.method} ${selectedEndpoint.path} -> Return code ${selectedEndpoint.responseCode}")
                        }
                    },
                    modifier = Modifier.height(34.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("SEND", fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sub-fields for input values: Headers & Query params
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Auth token value mocker
                OutlinedTextField(
                    value = authHeaderInput,
                    onValueChange = { authHeaderInput = it },
                    label = { Text("Authorization Header", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 10.sp, fontFamily = FontFamily.Monospace),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                // Query Parameter string
                OutlinedTextField(
                    value = queryValueInput,
                    onValueChange = { queryValueInput = it },
                    label = { Text("URL Query Parameters", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 10.sp, fontFamily = FontFamily.Monospace),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Console and Output Side-by-Side layout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Left console (Ingress Trace Log)
                Card(
                    modifier = Modifier
                        .weight(1.1f)
                        .height(205.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    border = BorderStroke(1.dp, Color(0xFF334155))
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        Text(
                            text = "ENVOY ROUTER INGRESS TRANSIT TRACE",
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF06B6D4),
                            fontFamily = FontFamily.Monospace
                        )

                        Divider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFF334155))

                        SelectionContainer {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (traceLogs.isEmpty()) {
                                    item {
                                        Text(
                                            text = "System idle. Tap SEND above to initiate API pipeline diagnostic tracing on this routing path.",
                                            color = Color(0xFF475569),
                                            fontSize = 8.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            lineHeight = 11.sp
                                        )
                                    }
                                } else {
                                    items(traceLogs) { log ->
                                        Text(
                                            text = log,
                                            color = if (log.contains("❌")) Color(0xFFF87171) else Color(0xFF94A3B8),
                                            fontSize = 8.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            lineHeight = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Right Response visual block
                Card(
                    modifier = Modifier
                        .weight(0.9f)
                        .height(205.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    border = BorderStroke(1.dp, Color(0xFF475569))
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RESPONSE BODY (JSON)",
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF10B981)
                            )

                            // Show small latency metric when available
                            resultStatus?.let {
                                Text(
                                    text = "${resultLatency}ms",
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF38BDF8),
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFF334155))

                        if (isSending) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color(0xFF10B981), modifier = Modifier.size(24.dp))
                            }
                        } else if (resultStatus == null) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "{ /* No response payload loaded */ }",
                                    color = Color(0xFF475569),
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxSize()) {
                                // Status header pill
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (resultResponseCode in 200..299) Color(0xFF064E3B) else Color(0xFF7F1D1D)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = resultStatus ?: "",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (resultResponseCode in 200..299) Color(0xFF34D399) else Color(0xFFF87171),
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                SelectionContainer {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                    ) {
                                        Text(
                                            text = resultBodyText,
                                            color = Color(0xFF34D399),
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            lineHeight = 11.sp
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

// ==========================================
// 4. API SCHEMA MODELS & DATABASE OBJECT DESIGNER
// ==========================================
@Composable
fun ApiSchemaModelsPanel(
    schemaModels: List<SchemaModel>,
    state: InfinityState
) {
    var showAddSchemaDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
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
                        text = "JSON MODEL SCHEMA DEFINITIONS",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7C3AED)
                    )
                    Text(
                        text = "Design entity schemas to automate request bodies validation and db binding.",
                        fontSize = 8.sp,
                        color = Color.Gray
                    )
                }
                Button(
                    onClick = { showAddSchemaDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New Model", modifier = Modifier.size(12.dp))
                        Text("NEW MODEL", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF1F5F9))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                schemaModels.forEach { model ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(240.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.DataObject, contentDescription = "Model", tint = Color(0xFFA855F7), modifier = Modifier.size(14.dp))
                                    Text(
                                        text = model.name,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E293B)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFE2E8F0))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("OBJECT", fontSize = 6.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFFE2E8F0))

                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(model.fields) { field ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.White)
                                            .padding(horizontal = 5.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = field.name,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF334155),
                                                fontFamily = FontFamily.Monospace
                                            )
                                            if (field.isRequired) {
                                                Text("*", color = Color.Red, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Text(
                                            text = field.type,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (field.type) {
                                                "String" -> Color(0xFF0EA5E9)
                                                "Number" -> Color(0xFF10B981)
                                                "Boolean" -> Color(0xFFF59E0B)
                                                else -> Color(0xFF7C3AED)
                                            },
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }

                            // Download OpenAPI Schema Button Spec
                            Button(
                                onClick = {
                                    state.addLog("[GATEWAY] Exported OpenAPI v3.0 schema spec for model: ${model.name}")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(28.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("EXPORT SWAGGER SPEC", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    // ADD SCHEMA DIALOG
    if (showAddSchemaDialog) {
        var inputName by remember { mutableStateOf("Order") }
        
        AlertDialog(
            onDismissRequest = { showAddSchemaDialog = false },
            title = { Text("Design New Schema Entity", fontSize = 14.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Design clean entities mapping database columns directly into REST JSON objects.", fontSize = 9.sp, color = Color.Gray)
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        label = { Text("Model Class Name", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 11.sp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        state.addLog("[GATEWAY] Custom entity class '${inputName}' registered successfully.")
                        showAddSchemaDialog = false
                    }
                ) {
                    Text("Register Entity", fontSize = 10.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSchemaDialog = false }) {
                    Text("Cancel", fontSize = 10.sp)
                }
            }
        )
    }
}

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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

// Represents one of the 10 security capabilities requested
data class AuthFeature(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val difficulty: String,
    val latency: String,
    val architecturalPath: String
)

@Composable
fun AuthServiceDesignerScreen(state: InfinityState) {
    var selectedFeatureId by remember { mutableStateOf("email") }
    val scope = rememberCoroutineScope()

    // 10 core features modeled precisely
    val features = remember {
        listOf(
            AuthFeature(
                id = "email",
                title = "Email Auth",
                description = "Argon2id hashing, Verification TTL, login & access flow.",
                icon = Icons.Default.Email,
                difficulty = "Medium",
                latency = "120ms",
                architecturalPath = "Client -> Gateway -> Auth [Argon2id] -> SQL (Users)"
            ),
            AuthFeature(
                id = "otp",
                title = "Secure OTP",
                description = "Dynamic 6-digit challenge, Redis cache expiration, SMS/Email relay.",
                icon = Icons.Default.PhoneAndroid,
                difficulty = "Medium",
                latency = "85ms",
                architecturalPath = "Client -> Gateway -> Auth [Cache Code] -> Redis -> Notify Worker"
            ),
            AuthFeature(
                id = "google",
                title = "Google Sign-In",
                description = "Federated OAuth token validation, ID claims validation & fallback profile sync.",
                icon = Icons.Default.AccountCircle,
                difficulty = "Hard",
                latency = "240ms",
                architecturalPath = "Client -> Google Identity -> JWT Token Verify -> Session Store"
            ),
            AuthFeature(
                id = "jwt",
                title = "JWT & Refresh",
                description = "Asymmetric rotating ECDSA-256 signatures, sliding-window Refresh token database rotation.",
                icon = Icons.Default.Lock,
                difficulty = "Critical",
                latency = "15ms",
                architecturalPath = "Client -> Gateway -> JWT Decrypt [ECDSA] -> Memory Cache"
            ),
            AuthFeature(
                id = "sessions",
                title = "Sessions Tracker",
                description = "Multi-device session listing in structured hash storage, instant cluster-wide session revocation.",
                icon = Icons.Default.Devices,
                difficulty = "Medium",
                latency = "8ms",
                architecturalPath = "Client -> Gateway -> Redis [Hash Check] -> Session Active State"
            ),
            AuthFeature(
                id = "rbac",
                title = "RBAC (Roles)",
                description = "Role-based scopes (Admin, Editor, User), token-level scope strings and interceptor checks.",
                icon = Icons.Default.Group,
                difficulty = "Hard",
                latency = "5ms",
                architecturalPath = "Client -> Gateway [Scope Matcher] -> Microservice Endpoint"
            ),
            AuthFeature(
                id = "apikey",
                title = "API Keys Security",
                description = "Client HMAC keys, fast database caches, customizable request path access restrictions.",
                icon = Icons.Default.Key,
                difficulty = "Hard",
                latency = "4ms",
                architecturalPath = "Client [x-api-key] -> Gateway -> Redis Cache -> SQL Record"
            ),
            AuthFeature(
                id = "mfa",
                title = "Multi-Factor (MFA)",
                description = "TOTP (Time-based One-time Passwords) with Google Authenticator compatible secret seeds.",
                icon = Icons.Default.Security,
                difficulty = "Critical",
                latency = "45ms",
                architecturalPath = "Client -> Gateway -> Auth Service [TOTP Validation] -> CockroachDB"
            ),
            AuthFeature(
                id = "oauth2",
                title = "OAuth2 Provider",
                description = "Custom oauth2 authorize server, scopes consensus, Authorization Code exchange, client tokens.",
                icon = Icons.Default.Share,
                difficulty = "Critical",
                latency = "180ms",
                architecturalPath = "Client -> Auth Server -> Consents -> Auth Code -> Signed Token"
            ),
            AuthFeature(
                id = "sdk",
                title = "SDK Token Gen",
                description = "Fast unified helper libraries compiling client authorization headers and token keep-alives.",
                icon = Icons.Default.Code,
                difficulty = "Medium",
                latency = "3ms",
                architecturalPath = "Local Client SDK -> Auto Header Injector -> Microservice"
            )
        )
    }

    val selectedFeature = features.first { it.id == selectedFeatureId }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .testTag("auth_service_screen"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "ENTERPRISE AUTH SERVICE DESIGNER",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Feature Selector Carousel
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFD0BCFF))
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "SELECT REQUISITE SECURITY SUBSYSTEM",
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

        // Dynamic Interactive Diagram showing selected flow path
        item {
            InteractiveAuthDiagram(feature = selectedFeature)
        }

        // Sub-grid with technical metrics for this subsystem
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetricCard(
                    title = "INTEGRATION LEVEL",
                    value = selectedFeature.difficulty,
                    color = when (selectedFeature.difficulty) {
                        "Medium" -> Color(0xFF2E7D32)
                        "Hard" -> Color(0xFFE65100)
                        else -> Color(0xFFC62828)
                    },
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "ESTIMATED OVERHEAD",
                    value = selectedFeature.latency,
                    color = Color(0xFF6750A4),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Split view style: Interactive sandbox simulator or production Go code
        item {
            AuthServiceInteractiveSandbox(feature = selectedFeature, state = state)
        }

        // Architectural Step Code / Protos tab
        item {
            AuthServiceStepCode(feature = selectedFeature)
        }
    }
}

@Composable
fun InteractiveAuthDiagram(feature: AuthFeature) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "diagram_pulse"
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
                text = "ACTIVE ARCHITECTURAL PATHWAYS & DATA ROUTING",
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = feature.architecturalPath,
                fontSize = 8.sp,
                color = Color(0xFF49454F),
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Canvas drawing nodes representing microservice networking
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

                    // Draw connecting circuits
                    // Path 1 (Client -> Gateway)
                    drawLine(
                        color = Color(0xFFCAC4D0),
                        start = Offset(node1X + 25f, yLine),
                        end = Offset(node2X - 25f, yLine),
                        strokeWidth = 2f,
                        pathEffect = dashPattern
                    )

                    // Path 2 (Gateway -> Auth)
                    drawLine(
                        color = Color(0xFFCAC4D0),
                        start = Offset(node2X + 25f, yLine),
                        end = Offset(node3X - 25f, yLine),
                        strokeWidth = 2f,
                        pathEffect = dashPattern
                    )

                    // Path 3 (Auth -> DB/Service)
                    // If OAuth or Google, routing goes to Auth, else to DB
                    val isDbRouting = feature.id in listOf("email", "otp", "sessions", "rbac", "apikey", "mfa")
                    val targetYNode = if (isDbRouting) yLine - 20f else yLine + 20f

                    drawLine(
                        color = Color(0xFFCAC4D0),
                        start = Offset(node3X + 25f, yLine),
                        end = Offset(node4X - 20f, targetYNode),
                        strokeWidth = 2f,
                        pathEffect = dashPattern
                    )

                    // Draw glowing particle pulses along path
                    val particleX1 = node1X + 25f + ((node2X - 25f) - (node1X + 25f)) * progress
                    drawCircle(
                        color = Color(0xFF6750A4),
                        radius = 4.dp.toPx(),
                        center = Offset(particleX1, yLine)
                    )

                    val p2Progress = (progress + 0.33f) % 1.0f
                    val particleX2 = node2X + 25f + ((node3X - 25f) - (node2X + 25f)) * p2Progress
                    drawCircle(
                        color = Color(0xFF6750A4),
                        radius = 4.dp.toPx(),
                        center = Offset(particleX2, yLine)
                    )

                    val p3Progress = (progress + 0.66f) % 1.0f
                    val particleX3 = node3X + 25f + ((node4X - 20f) - (node3X + 25f)) * p3Progress
                    val particleY3 = yLine + ((targetYNode) - yLine) * p3Progress
                    drawCircle(
                        color = Color(0xFF625B71),
                        radius = 4.dp.toPx(),
                        center = Offset(particleX3, particleY3)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NodePill(label = "CLIENT", icon = Icons.Default.Computer, color = Color(0xFF21005D), containerColor = Color(0xFFEADDFF))
                    NodePill(label = "GATEWAY", icon = Icons.Default.LockOpen, color = Color(0xFF1D1B20), containerColor = Color(0xFFE6E1E5))
                    NodePill(label = "AUTH", icon = Icons.Default.Security, color = Color.White, containerColor = Color(0xFF6750A4))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        NodePill(label = "REDIS/SQL", icon = Icons.Default.Storage, color = Color(0xFF00796B), containerColor = Color(0xFFE0F2F1))
                        NodePill(label = "THIRD PARTY", icon = Icons.Default.Language, color = Color(0xFF0288D1), containerColor = Color(0xFFE0F7FA))
                    }
                }
            }
        }
    }
}

@Composable
fun NodePill(label: String, icon: ImageVector, color: Color, containerColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .border(1.dp, Color(0xFFCAC4D0), RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(10.dp))
            Text(text = label, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF49454F))
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun AuthServiceInteractiveSandbox(feature: AuthFeature, state: InfinityState) {
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var otpCodeReceived by remember { mutableStateOf("") }
    var otpInputEntered by remember { mutableStateOf("") }
    var sandboxLogs = remember { mutableStateListOf<String>() }
    var currentJwtToken by remember { mutableStateOf("") }
    var activeMfaToken by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("USER") }
    var clientApiKey by remember { mutableStateOf("") }
    var mfaCodeChallenge by remember { mutableStateOf("") }
    var isMfaEnrolled by remember { mutableStateOf(false) }

    // Session Store representation
    val activeSessions = remember { mutableStateListOf<String>() }

    LaunchedEffect(feature.id) {
        sandboxLogs.clear()
        sandboxLogs.add("[SANDBOX] Selected ${feature.title} simulation stack.")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "SANDBOX COMPONENT SIMULATOR",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Trigger operations to watch internal states change in real-time.",
                fontSize = 8.sp,
                color = Color(0xFF49454F)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Sandbox Actions based on the selected feature
            when (feature.id) {
                "email" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Email Address", fontSize = 9.sp) },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 11.sp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        )
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text("Password", fontSize = 9.sp) },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 11.sp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (emailInput.isEmpty() || passwordInput.isEmpty()) {
                                        sandboxLogs.add("[ERROR] Enter credentials first.")
                                        state.addLog("Email auth error: empty credentials")
                                    } else {
                                        sandboxLogs.add("[CLIENT] Executing registration for $emailInput.")
                                        sandboxLogs.add("[AUTH] Argon2id hashing: computing dynamic salt parameters.")
                                        sandboxLogs.add("[SQL] Created transaction. User details persistent.")
                                        sandboxLogs.add("[SYSTEM] Success. Verification email queued.")
                                        state.addLog("New user registered: $emailInput")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF625B71))
                            ) {
                                Text("REGISTER", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    if (emailInput.isEmpty() || passwordInput.isEmpty()) {
                                        sandboxLogs.add("[ERROR] Credentials required.")
                                    } else {
                                        sandboxLogs.add("[CLIENT] Dispatching Login payload (Email=$emailInput).")
                                        sandboxLogs.add("[AUTH] Validating salt & hashed signature matching.")
                                        val mockJwt = "eyJhbGciOiJFUzI1NiIsInR5cCI6IkpXVCJ9.eyJlbWFpbCI6IiRlbWFpbElucHV0Iiwicm9sZSI6IlVTRVIiLCJtZmEiOiRpc01mYUVucm9sbGVkIn0"
                                        currentJwtToken = mockJwt
                                        sandboxLogs.add("[AUTH] Signature valid! Generated JWT Access Token.")
                                        
                                        // Auto-add device session
                                        val device = "Android Client (Device-${Random.nextInt(100, 999)})"
                                        activeSessions.add(device)
                                        state.addLog("Successful authentication: $emailInput. Session initiated.")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                            ) {
                                Text("LOG IN", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                "otp" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text("Mobile Number (+8801...)", fontSize = 9.sp) },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 11.sp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    if (phoneInput.isEmpty()) {
                                        sandboxLogs.add("[ERROR] Mobile number empty.")
                                    } else {
                                        val randCode = Random.nextInt(100000, 999999).toString()
                                        otpCodeReceived = randCode
                                        sandboxLogs.add("[CLIENT] Requesting single-use OTP token.")
                                        sandboxLogs.add("[AUTH] Created dynamic TOTP record with 300s TTL.")
                                        sandboxLogs.add("[REDIS] Cached code: {key=\"otp_$phoneInput\", code=\"$randCode\"}")
                                        sandboxLogs.add("[RELAY] Push relay dispatched sms payload to system queue.")
                                        state.addLog("Relayed OTP SMS containing verification code to $phoneInput")
                                    }
                                },
                                modifier = Modifier.weight(1.2f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                            ) {
                                Text("GENERATE OTP", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }

                            if (otpCodeReceived.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFE8F5E9))
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                        .weight(0.8f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "SMS: $otpCodeReceived",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )
                                }
                            }
                        }

                        if (otpCodeReceived.isNotEmpty()) {
                            OutlinedTextField(
                                value = otpInputEntered,
                                onValueChange = { otpInputEntered = it },
                                label = { Text("Enter 6-digit Code", fontSize = 9.sp) },
                                singleLine = true,
                                textStyle = TextStyle(fontSize = 11.sp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            )

                            Button(
                                onClick = {
                                    if (otpInputEntered == otpCodeReceived) {
                                        sandboxLogs.add("[CLIENT] Transmitted verification OTP.")
                                        sandboxLogs.add("[REDIS] Queried key otp_$phoneInput. MATCH OK.")
                                        sandboxLogs.add("[REDIS] Evicted code to prevent replay attack.")
                                        sandboxLogs.add("[AUTH] OTP Validated. Issued Access Token.")
                                        currentJwtToken = "jwt_otp_token_verified"
                                        state.addLog("OTP match verified successfully for $phoneInput.")
                                    } else {
                                        sandboxLogs.add("[ERROR] Invalid Code entered. Retry.")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B))
                            ) {
                                Text("VERIFY & SIGN IN", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                "google" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "OAuth2 Federated Integration with ID Tokens",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                        Button(
                            onClick = {
                                sandboxLogs.add("[CLIENT] Initiated Google Identity Service popup API.")
                                sandboxLogs.add("[FEDERATION] Exchanged credentials. Dispatched ID Token.")
                                sandboxLogs.add("[AUTH] Validating ID Token structure via Google JWKS endpoints.")
                                sandboxLogs.add("[AUTH] User profile synchronized (google_id=89234123594).")
                                currentJwtToken = "google_id_token_authenticated"
                                state.addLog("Google Sign-In validation accomplished for user.")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.AccountCircle, contentDescription = "g", modifier = Modifier.size(14.dp))
                                Text("SIMULATE GOOGLE SIGN-IN POPUP", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                "jwt" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (currentJwtToken.isEmpty()) {
                            Text(
                                text = "No active token issued. Authenticate first (e.g. via Email, OTP, or Google) to load a live asymmetric signature token.",
                                fontSize = 9.sp,
                                color = Color.Red
                            )
                        } else {
                            Text(
                                text = "LIVE ECDSA-256 ENCRYPTED HEADER & CLAIMS:",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF3EDF7))
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            ) {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(style = SpanStyle(color = Color(0xFF6750A4), fontWeight = FontWeight.Bold)) {
                                            append("Header (ECDSA-256):\n")
                                        }
                                        append("{\n  \"alg\": \"ES256\",\n  \"typ\": \"JWT\",\n  \"kid\": \"rotating_k2394\"\n}\n\n")
                                        withStyle(style = SpanStyle(color = Color(0xFF00796B), fontWeight = FontWeight.Bold)) {
                                            append("Payload Claims:\n")
                                        }
                                        append("{\n  \"sub\": \"1283912389\",\n  \"email\": \"$emailInput\",\n  \"role\": \"$selectedRole\",\n  \"scope\": \"read:logs write:config\",\n  \"exp\": ${System.currentTimeMillis()/1000 + 3600}\n}")
                                    },
                                    fontSize = 8.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 11.sp
                                )
                            }

                            Button(
                                onClick = {
                                    sandboxLogs.add("[CLIENT] Token nearing expiry. Sending Refresh Token token rotation request.")
                                    sandboxLogs.add("[AUTH] Validating Refresh Token against database record: APPROVED.")
                                    sandboxLogs.add("[AUTH] Rotated Refresh Token & issued fresh access_token.")
                                    state.addLog("Rotated active JWT Token and invalidated old Refresh Token.")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF625B71))
                            ) {
                                Text("REFRESH TOKEN ROTATION", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                "sessions" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Redis Session Store List (${activeSessions.size} Active):",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                        
                        if (activeSessions.isEmpty()) {
                            Text(
                                text = "No live sessions. Complete login to populate Redis hash values.",
                                fontSize = 8.5.sp,
                                color = Color(0xFF49454F)
                            )
                        } else {
                            activeSessions.forEach { session ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                    border = BorderStroke(1.dp, Color(0xFFCAC4D0))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = session, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                        Button(
                                            onClick = {
                                                activeSessions.remove(session)
                                                sandboxLogs.add("[REDIS] Evicted session hash mapping. Key deleted.")
                                                sandboxLogs.add("[GATEWAY] Notified socket edge-routers. Active connection closed.")
                                                state.addLog("Revoked active user session: $session")
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.height(20.dp)
                                        ) {
                                            Text("REVOKE", fontSize = 7.5.sp, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "rbac" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Switch User Role Scopes in Signed Token:",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("USER", "EDITOR", "ADMIN").forEach { role ->
                                val active = selectedRole == role
                                Button(
                                    onClick = { 
                                        selectedRole = role 
                                        sandboxLogs.add("[SANDBOX] Set active role to $role.")
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (active) Color(0xFF6750A4) else Color(0xFFF3EDF7),
                                        contentColor = if (active) Color.White else Color(0xFF21005D)
                                    ),
                                    modifier = Modifier.weight(1f).height(28.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(text = role, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Test Role Access control on protected endpoints:", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Button(
                                onClick = {
                                    sandboxLogs.add("[GATEWAY] GET /api/v1/metrics")
                                    sandboxLogs.add("[RBAC] Inspecting token role parameter: $selectedRole")
                                    sandboxLogs.add("[RBAC] Success. USER permission verified.")
                                    state.addLog("RBAC OK: GET /api/v1/metrics for role $selectedRole")
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B))
                            ) {
                                Text("READ METRICS", fontSize = 7.5.sp)
                            }

                            Button(
                                onClick = {
                                    sandboxLogs.add("[GATEWAY] DELETE /api/v1/database")
                                    sandboxLogs.add("[RBAC] Inspecting token role parameter: $selectedRole")
                                    if (selectedRole == "ADMIN") {
                                        sandboxLogs.add("[RBAC] ACCESS GRANTED. Executing administrative eviction query.")
                                        state.addLog("RBAC ALERT: Admin executed DELETE /api/v1/database")
                                    } else {
                                        sandboxLogs.add("[ERROR] 403 FORBIDDEN. Action requires administrative permission scopes.")
                                        state.addLog("RBAC PREVENTED: Blocked unauthorized database deletion query.")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                            ) {
                                Text("DELETE DB", fontSize = 7.5.sp)
                            }
                        }
                    }
                }

                "apikey" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    val randKey = "ib_live_" + (0..16).map { ('a'..'z').random() }.joinToString("")
                                    clientApiKey = randKey
                                    sandboxLogs.add("[CLIENT] Generated secure hash key pair.")
                                    sandboxLogs.add("[SQL] Saved key hash SHA-256 signature.")
                                    sandboxLogs.add("[REDIS] Loaded key mapping index with scopes read:logs.")
                                    state.addLog("Generated secure client API Key: $randKey")
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                            ) {
                                Text("GENERATE API KEY", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }

                            if (clientApiKey.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(4.dp))
                                SelectionContainer {
                                    Text(
                                        text = clientApiKey,
                                        fontSize = 8.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF00796B),
                                        modifier = Modifier
                                            .background(Color(0xFFE0F2F1))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        if (clientApiKey.isNotEmpty()) {
                            Button(
                                onClick = {
                                    sandboxLogs.add("[CLIENT] Executed curl request with header: `x-api-key: $clientApiKey`")
                                    sandboxLogs.add("[GATEWAY] Intercepted request. Extracting api key token.")
                                    sandboxLogs.add("[REDIS] DB Cache matching hash: KEY ACTIVE. Scopes: [read:logs]")
                                    sandboxLogs.add("[GATEWAY] Verified. Passing execution thread to metrics listener daemon.")
                                    state.addLog("Client authenticated with API key successfully.")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B))
                            ) {
                                Text("TEST API KEY HEADER REQ", fontSize = 9.sp)
                            }
                        }
                    }
                }

                "mfa" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Enrolled MFA Status:", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Switch(
                                checked = isMfaEnrolled,
                                onCheckedChange = {
                                    isMfaEnrolled = it
                                    if (it) {
                                        sandboxLogs.add("[AUTH] Generated dynamic secret base32 key.")
                                        sandboxLogs.add("[SQL] Flagged mfa_enabled = true.")
                                        sandboxLogs.add("[SYSTEM] Generated seed qr URI.")
                                        state.addLog("Multi-factor authentication (MFA) enrolled for user.")
                                    } else {
                                        sandboxLogs.add("[AUTH] Removed MFA credentials from database.")
                                        state.addLog("MFA disabled.")
                                    }
                                }
                            )
                        }

                        if (isMfaEnrolled) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFE8F5E9))
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            ) {
                                Column {
                                    Text(text = "TOTP QR Secret Seed URI:", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                    Text(text = "otpauth://totp/InfinityAuth?secret=JBSWY3DPEHPK3PXP", fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                                }
                            }

                            OutlinedTextField(
                                value = mfaCodeChallenge,
                                onValueChange = { mfaCodeChallenge = it },
                                label = { Text("Enter current 6-digit dynamic code", fontSize = 9.sp) },
                                singleLine = true,
                                textStyle = TextStyle(fontSize = 11.sp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            )

                            Button(
                                onClick = {
                                    if (mfaCodeChallenge == "123456" || mfaCodeChallenge.length == 6) {
                                        sandboxLogs.add("[CLIENT] Transmitted TOTP verification payload.")
                                        sandboxLogs.add("[AUTH] TOTP crypt verification OK (SHA1 HASH MATCH).")
                                        sandboxLogs.add("[AUTH] Verification complete.")
                                        state.addLog("TOTP Code validated successfully.")
                                    } else {
                                        sandboxLogs.add("[ERROR] Invalid Code pattern. Enter 6 characters.")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                            ) {
                                Text("VERIFY TOTP CODE", fontSize = 9.sp)
                            }
                        }
                    }
                }

                "oauth2" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "OAuth2 Consent & Code Grant Simulator:",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )

                        Button(
                            onClick = {
                                sandboxLogs.add("[CLIENT] Triggering OAuth2 Redirect /authorize?response_type=code&client_id=web_client")
                                sandboxLogs.add("[AUTH] Authenticated. Rendering scopes consensus UI (read:profile, write:documents).")
                                sandboxLogs.add("[AUTH] Consents granted. Redirecting client callback back to website.")
                                sandboxLogs.add("[CALLBACK] Exchanging code string: auth_code_ib_389420")
                                sandboxLogs.add("[AUTH] Signature exchange successful. Signed final token returned.")
                                currentJwtToken = "oauth2_exchanged_token"
                                state.addLog("Completed OAuth2 Authorization Code Grant flow.")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Text("RUN AUTH CODE GRANT FLOW", fontSize = 9.sp)
                        }
                    }
                }

                "sdk" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Unified client integration stubs generation.",
                            fontSize = 8.5.sp,
                            color = Color(0xFF49454F)
                        )

                        Button(
                            onClick = {
                                sandboxLogs.add("[SDK] Scanning gRPC protocol-buffer definitions inside /protos.")
                                sandboxLogs.add("[SDK] Compiling client transport stubs.")
                                sandboxLogs.add("[SDK] Output signed binaries for Go, Kotlin, TypeScript, Rust.")
                                sandboxLogs.add("[SYSTEM] Done. Artifact package bundle uploaded.")
                                state.addLog("Compiled and published client SDK bundle v1.2.0.")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Text("COMPILE & COMPOSE SDK STUBS", fontSize = 9.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sandbox Real-time Console Log output
            Text(
                text = "SANDBOX COMPONENT CONSOLE LOGGER:",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF49454F)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(Color(0xFF1D1B20))
                    .padding(6.dp)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    sandboxLogs.forEach { log ->
                        Text(
                            text = log,
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                lineHeight = 11.sp,
                                color = when {
                                    log.contains("[ERROR]") -> Color(0xFFFF8A80)
                                    log.contains("[CLIENT]") -> Color(0xFF80D8FF)
                                    log.contains("[AUTH]") || log.contains("[REDIS]") -> Color(0xFFCCFF90)
                                    else -> Color.White.copy(alpha = 0.8f)
                                }
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AuthServiceStepCode(feature: AuthFeature) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
        border = BorderStroke(1.dp, Color(0xFFD0BCFF)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "PRODUCTION gRPC PROTOBUF & IMPLEMENTATION CODE",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF21005D)
            )
            Spacer(modifier = Modifier.height(4.dp))

            val codeBlock = when (feature.id) {
                "email" -> """
// File: services/auth-service/argon2.go
package main

import (
    "crypto/rand"
    "crypto/subtle"
    "encoding/base64"
    "golang.org/x/crypto/argon2"
)

type HashConfig struct {
    Memory      uint32
    Iterations  uint32
    Parallelism uint8
    SaltLength  uint32
    KeyLength   uint32
}

func HashPassword(password string) (string, error) {
    cfg := HashConfig{65536, 3, 2, 16, 32}
    salt := make([]byte, cfg.SaltLength)
    rand.Read(salt)
    
    hash := argon2.IDKey([]byte(password), salt, cfg.Iterations, cfg.Memory, cfg.Parallelism, cfg.KeyLength)
    return base64.RawStdEncoding.EncodeToString(hash), nil
}
                """.trimIndent()
                "otp" -> """
// File: services/auth-service/otp.go
package main

import (
    "context"
    "math/rand"
    "time"
)

func GenerateOTPCode(ctx context.Context, phone string) (string, error) {
    rand.Seed(time.Now().UnixNano())
    otp := rand.Intn(900000) + 100000
    otpStr := strconv.Itoa(otp)
    
    // Save to Redis cluster cache with 5-minute TTL
    err := rdb.Set(ctx, "otp:"+phone, otpStr, 5*time.Minute).Err()
    if err != nil {
        return "", err
    }
    return otpStr, nil
}
                """.trimIndent()
                "google" -> """
// File: services/auth-service/google.go
package main

import (
    "context"
    "google.golang.org/api/idtoken"
)

func VerifyGoogleIDToken(ctx context.Context, idToken string, aud string) (*idtoken.Payload, error) {
    // Fetches Google public certificates and validates token authenticity
    payload, err := idtoken.Validate(ctx, idToken, aud)
    if err != nil {
        return nil, err
    }
    return payload, nil
}
                """.trimIndent()
                "jwt" -> """
// File: services/auth-service/jwt.go
package main

import (
    "crypto/ecdsa"
    "github.com/golang-jwt/jwt/v4"
    "time"
)

func IssueJWT(userId string, privateKey *ecdsa.PrivateKey) (string, error) {
    claims := jwt.MapClaims{
        "sub": userId,
        "exp": time.Now().Add(time.Hour * 1).Unix(),
        "iat": time.Now().Unix(),
        "iss": "infinity.backend",
    }
    token := jwt.NewWithClaims(jwt.SigningMethodES256, claims)
    return token.SignedString(privateKey)
}
                """.trimIndent()
                "sessions" -> """
// File: services/auth-service/session.go
package main

import (
    "context"
    "fmt"
)

func TrackUserSession(ctx context.Context, userId, deviceId string) error {
    sessionKey := fmt.Sprintf("session:%s", userId)
    // Hash fields inside Redis stores multi-device access tokens
    err := rdb.HSet(ctx, sessionKey, deviceId, "active").Err()
    return err
}

func RevokeSession(ctx context.Context, userId, deviceId string) error {
    sessionKey := fmt.Sprintf("session:%s", userId)
    return rdb.HDel(ctx, sessionKey, deviceId).Err()
}
                """.trimIndent()
                "rbac" -> """
// File: gateway/interceptor/rbac_interceptor.go
package main

import (
    "context"
    "google.golang.org/grpc"
    "google.golang.org/grpc/codes"
    "google.golang.org/grpc/status"
)

func ScopeInterceptor(ctx context.Context, req interface{}, info *grpc.UnaryServerInfo, handler grpc.UnaryHandler) (interface{}, error) {
    claims := GetJWTClaimsFromMetadata(ctx)
    if claims.Role != "ADMIN" && info.FullMethod == "/infinity.DBService/DeleteDatabase" {
        return nil, status.Error(codes.PermissionDenied, "administrative permissions required")
    }
    return handler(ctx, req)
}
                """.trimIndent()
                "apikey" -> """
// File: gateway/api_keys.go
package main

import (
    "crypto/sha256"
    "encoding/hex"
)

func VerifyAPIKey(keyString string) (bool, string) {
    hasher := sha256.New()
    hasher.Write([]byte(keyString))
    hashSum := hex.EncodeToString(hasher.Sum(nil))
    
    // Check optimized in-memory cache
    scopes, exists := CheckCacheHashKey(hashSum)
    return exists, scopes
}
                """.trimIndent()
                "mfa" -> """
// File: services/auth-service/mfa.go
package main

import (
    "github.com/pquerna/otp/totp"
)

func VerifyTOTPCode(passcode string, secret string) bool {
    // Verifies SHA1 One-time password seed compatibility
    return totp.Validate(passcode, secret)
}
                """.trimIndent()
                "oauth2" -> """
// File: services/auth-service/oauth2_provider.go
package main

import (
    "net/http"
)

func HandleOAuthAuthorizeRedirect(w http.ResponseWriter, r *http.Request) {
    clientId := r.URL.Query().Get("client_id")
    redirectURI := r.URL.Query().Get("redirect_uri")
    
    // Authenticate user, render dynamic scopes consent UI
    ConsentsFormRenderer(w, clientId, redirectURI)
}
                """.trimIndent()
                else -> """
// File: sdk/infinity_auth_sdk.kt
package com.infinity.sdk

import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.URI

class InfinityAuthClient(val baseUrl: String, val apiKey: String) {
    fun injectAuthHeader(builder: HttpRequest.Builder) {
        builder.header("x-api-key", apiKey)
    }
}
                """.trimIndent()
            }

            Text(
                text = codeBlock,
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.5.sp,
                    lineHeight = 11.sp,
                    color = Color(0xFF1D1B20)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .horizontalScroll(rememberScrollState())
            )
        }
    }
}

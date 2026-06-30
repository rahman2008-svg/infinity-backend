package com.example

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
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
import java.util.*
import kotlin.math.sin
import kotlin.random.Random

// Represents an administrative console tab
enum class AdminTab(val displayName: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    PROJECT("Project", Icons.Default.Info),
    USERS("Users", Icons.Default.People),
    API_KEYS("API Keys", Icons.Default.VpnKey),
    DATABASE("Database Explorer", Icons.Default.Dataset),
    STORAGE("Storage Explorer", Icons.Default.FolderOpen),
    LOGS("Logs", Icons.Default.Terminal),
    ANALYTICS("Analytics", Icons.Default.Analytics),
    BILLING("Billing", Icons.Default.ReceiptLong),
    NOTIFICATIONS("Notifications", Icons.Default.NotificationsActive),
    SECURITY("Security Center", Icons.Default.Security)
}

// Data models for the admin panel
data class AdminUser(val id: String, val email: String, val role: String, val status: String, val createdAt: String)
data class ApiKeyModel(val id: String, val name: String, val value: String, val scope: String, val status: String, val createdAt: String)
data class DbCollectionItem(val collectionName: String, val docs: List<DbDocumentItem>)
data class DbDocumentItem(val id: String, val payloadJson: String)
data class StorageFileItem(val name: String, val sizeKb: Int, val contentType: String, val updatedAt: String)
data class SystemLogLine(val timestamp: String, val level: String, val service: String, val message: String)
data class InvoiceModel(val id: String, val date: String, val amount: String, val status: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WebAdminDashboardScreen(state: InfinityState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var currentSubTab by remember { mutableStateOf(AdminTab.PROJECT) }

    // --- Dynamic Console Simulation States ---
    var projectName by remember { mutableStateOf("Infinity Cloud Production") }
    var projectId by remember { mutableStateOf("inf_proj_production_98x42e") }
    var projectRegion by remember { mutableStateOf("us-east1 (N. Virginia)") }
    var projectPlan by remember { mutableStateOf("Enterprise Pay-As-You-Go") }
    var projectStatus by remember { mutableStateOf("OPTIMAL") }

    // Users state
    val adminUsers = remember {
        mutableStateListOf(
            AdminUser("usr_01", "sarah.jenkins@company.com", "Owner", "Active", "2026-01-12"),
            AdminUser("usr_02", "john.doe@enterprise.com", "Administrator", "Active", "2026-02-28"),
            AdminUser("usr_03", "alex.dev@infinity.io", "Developer", "Active", "2026-03-05"),
            AdminUser("usr_04", "billing.finance@partner.com", "Billing Reader", "Active", "2026-05-18"),
            AdminUser("usr_05", "temp.tester@sandbox.com", "Viewer", "Suspended", "2026-06-20")
        )
    }
    var showAddUserDialog by remember { mutableStateOf(false) }

    // API Keys state
    val apiKeys = remember {
        mutableStateListOf(
            ApiKeyModel("key_01", "Default Web Client Key", "inf_key_live_8f3d...8e11a", "Full Auth & Read", "Active", "2026-01-12"),
            ApiKeyModel("key_02", "Android Production SDK Key", "inf_key_live_2a7c...4f98e", "Full Access", "Active", "2026-03-01"),
            ApiKeyModel("key_03", "Third-party Sync Broker", "inf_key_live_66b1...2c01d", "Database Write Only", "Active", "2026-05-15"),
            ApiKeyModel("key_04", "Staging Environment Key", "inf_key_test_90fa...12ccb", "Read-Only Sandbox", "Revoked", "2026-06-10")
        )
    }
    var showAddKeyDialog by remember { mutableStateOf(false) }

    // Database state
    val dbCollections = remember {
        mutableStateListOf(
            DbCollectionItem("customers", listOf(
                DbDocumentItem("cust_101", "{\n  \"name\": \"Sarah Jenkins\",\n  \"tier\": \"Enterprise\",\n  \"seatCount\": 45,\n  \"status\": \"Active\"\n}"),
                DbDocumentItem("cust_102", "{\n  \"name\": \"Delta Tech Corp\",\n  \"tier\": \"Professional\",\n  \"seatCount\": 12,\n  \"status\": \"Onboarding\"\n}"),
                DbDocumentItem("cust_103", "{\n  \"name\": \"Aegis Solutions\",\n  \"tier\": \"Enterprise\",\n  \"seatCount\": 110,\n  \"status\": \"Active\"\n}")
            )),
            DbCollectionItem("products", listOf(
                DbDocumentItem("prod_001", "{\n  \"name\": \"Infinity Wide-Column DB\",\n  \"category\": \"Storage\",\n  \"basePrice\": 149.00\n}"),
                DbDocumentItem("prod_002", "{\n  \"name\": \"Envoy Edge Routing Proxy\",\n  \"category\": \"Networking\",\n  \"basePrice\": 89.00\n}")
            )),
            DbCollectionItem("transactions", listOf(
                DbDocumentItem("tx_8402", "{\n  \"amount\": 1450.25,\n  \"currency\": \"USD\",\n  \"gateway\": \"Stripe\",\n  \"settled\": true\n}"),
                DbDocumentItem("tx_8403", "{\n  \"amount\": 89.00,\n  \"currency\": \"USD\",\n  \"gateway\": \"Stripe\",\n  \"settled\": true\n}")
            ))
        )
    }
    var selectedCollectionIndex by remember { mutableStateOf(0) }
    var selectedDocumentIndex by remember { mutableStateOf(0) }
    var showAddDocDialog by remember { mutableStateOf(false) }

    // Storage state
    val storageFiles = remember {
        mutableStateListOf(
            StorageFileItem("assets/branding_logo.svg", 24, "image/svg+xml", "2026-01-15 10:22"),
            StorageFileItem("avatars/sarah_profile_pic.png", 342, "image/png", "2026-02-28 14:05"),
            StorageFileItem("backups/scylladb_snapshot_daily.tar.gz", 14850, "application/gzip", "2026-06-30 01:00"),
            StorageFileItem("configs/security_policy_v2.json", 12, "application/json", "2026-06-29 18:35"),
            StorageFileItem("documents/invoice_partner_delta.pdf", 112, "application/pdf", "2026-06-25 09:12")
        )
    }
    var showUploadFileDialog by remember { mutableStateOf(false) }

    // Logs state
    val logsList = remember {
        mutableStateListOf(
            SystemLogLine("10:01:22.145", "INFO", "ENVOY", "Multiplexed edge connection established from node us-east-1a"),
            SystemLogLine("10:01:23.901", "WARN", "SCYLLADB", "Flush latency temporarily peaked at 12ms under heavy write buffer"),
            SystemLogLine("10:01:25.045", "INFO", "AUTH", "Handshook OAuth user session for: john.doe@enterprise.com"),
            SystemLogLine("10:01:26.312", "INFO", "STORAGE", "CDN Purge triggered for path /assets/branding_logo.svg"),
            SystemLogLine("10:01:27.185", "ERROR", "FUNCTIONS", "V8 engine timeout executing 'onCustomerRegister' cloud trigger"),
            SystemLogLine("10:01:28.452", "INFO", "SCHEDULER", "Successfully compiled and synchronised security rules schema to 12 clusters")
        )
    }
    var searchLogQuery by remember { mutableStateOf("") }
    var filterLogLevel by remember { mutableStateOf("ALL") }

    // Billing state
    var currentUsageTotal by remember { mutableStateOf("$342.12") }
    val billingInvoices = remember {
        listOf(
            InvoiceModel("INV-2026-05", "2026-06-01", "$321.45", "Paid"),
            InvoiceModel("INV-2026-04", "2026-05-01", "$298.00", "Paid"),
            InvoiceModel("INV-2026-03", "2026-04-01", "$245.10", "Paid")
        )
    }

    // Security Rules state
    var activeSecurityRules by remember {
        mutableStateOf(
            "{\n" +
            "  \"rules\": {\n" +
            "    \"customers\": {\n" +
            "      \".read\": \"auth != null && auth.role == 'Administrator'\",\n" +
            "      \".write\": \"auth != null && data.seatCount < 200\"\n" +
            "    },\n" +
            "    \"products\": {\n" +
            "      \".read\": \"true\",\n" +
            "      \".write\": \"auth != null && auth.role == 'Owner'\"\n" +
            "    },\n" +
            "    \"transactions\": {\n" +
            "      \".read\": \"auth != null && auth.uid == resource.data.uid\",\n" +
            "      \".write\": \"false\"\n" +
            "    }\n" +
            "  }\n" +
            "}"
        )
    }

    // Notifications dispatch state
    var pushTitleInput by remember { mutableStateOf("Alert: Database maintenance scheduled") }
    var pushBodyInput by remember { mutableStateOf("Infinity Cloud will update ScyllaDB clusters tonight. Expected downtime is under 15 seconds.") }
    var pushTargetDevice by remember { mutableStateOf("All Android Clients") }

    // Security Center configurations
    var jwtSecretState by remember { mutableStateOf("hs256_inf_core_token_verification_secret_prod_89x12a") }
    var jwtExpiryState by remember { mutableStateOf("24 Hours") }
    var oauthGoogleEnabled by remember { mutableStateOf(true) }
    var oauthGithubEnabled by remember { mutableStateOf(false) }
    var oauthAppleEnabled by remember { mutableStateOf(true) }
    var rateLimitState by remember { mutableStateOf(120f) }
    var burstThresholdState by remember { mutableStateOf(200f) }
    var ddosShieldActive by remember { mutableStateOf(false) }
    val ipBlockList = remember { mutableStateListOf("185.190.140.21", "45.22.105.18", "198.51.100.4") }
    var ipInputText by remember { mutableStateOf("") }
    val securityAuditLogs = remember {
        mutableStateListOf(
            Pair("10:12:04", "JWT configuration modified: Updated default session expiry to 24 Hours"),
            Pair("09:45:11", "AES-256 Database Key Rotated successfully. Next rotation in 90 days."),
            Pair("08:15:33", "IP 185.190.140.21 blocked. Reason: Triggered SQL injection scanner."),
            Pair("06:02:40", "Envoy Reverse Proxy: Blocked 450 requests/sec burst pattern from suspicious subnet.")
        )
    }

    // Dynamically insert logs in the background occasionally
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            val services = listOf("ENVOY", "SCYLLADB", "AUTH", "STORAGE", "FUNCTIONS")
            val levels = listOf("INFO", "INFO", "INFO", "WARN", "ERROR")
            val selectedLevel = levels.random()
            val selectedService = services.random()
            val msg = when (selectedService) {
                "ENVOY" -> "Edge node cluster balance adjusted to optimal weight."
                "SCYLLADB" -> "Transaction log committed successfully in 1.4ms."
                "AUTH" -> "Bearer JWT token signature verified successfully."
                "STORAGE" -> "Pre-signed URL issued for bucket reference path."
                else -> "Cloud Function worker initialized in 45ms cold start."
            }
            val time = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(Date())
            logsList.add(0, SystemLogLine(time, selectedLevel, selectedService, msg))
            if (logsList.size > 20) logsList.removeLast()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .testTag("web_admin_dashboard_screen"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Bengali Header & Subtitle Block
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF9FB)),
                border = BorderStroke(1.dp, Color(0xFFE5DDF8)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF6750A4))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "INFINITY CLOUD PLATFORM",
                                color = Color(0xFF6750A4),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "একটি ওয়েব অ্যাডমিন প্যানেল (Web Admin Console)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1C1B1F)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Manage serverless microservices, wide-column database explorer, CDN storage assets, JWT token scopes, and client notifications directly from our high-density unified admin dashboard.",
                            fontSize = 8.5.sp,
                            color = Color(0xFF49454F),
                            lineHeight = 11.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Panel",
                        tint = Color(0xFF6750A4),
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
                        text = "CONSOLE WORKSPACE MODULES",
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
                        items(AdminTab.values()) { tab ->
                            val isSelected = currentSubTab == tab
                            Button(
                                onClick = { currentSubTab = tab },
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
                                        imageVector = tab.icon,
                                        contentDescription = tab.displayName,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(text = tab.displayName, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Content Area depending on currentSubTab selection
        item {
            AnimatedContent(
                targetState = currentSubTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(180))
                },
                label = "admin_workspace_transition"
            ) { targetTab ->
                when (targetTab) {
                    AdminTab.PROJECT -> ProjectModuleScreen(
                        projectName = projectName,
                        projectId = projectId,
                        region = projectRegion,
                        plan = projectPlan,
                        status = projectStatus,
                        onNameChange = { projectName = it },
                        onRegionChange = { projectRegion = it },
                        onPlanChange = { projectPlan = it }
                    )
                    AdminTab.USERS -> UsersModuleScreen(
                        users = adminUsers,
                        onAddUser = { email, role ->
                            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            adminUsers.add(AdminUser("usr_${Random.nextInt(10, 99)}", email, role, "Active", today))
                            state.addLog("Admin Console: Registered new tenant user $email with role $role")
                        },
                        onDeleteUser = { user ->
                            adminUsers.remove(user)
                            state.addLog("Admin Console: Removed user ${user.email} from company workspace")
                        },
                        onToggleStatus = { user ->
                            val idx = adminUsers.indexOf(user)
                            if (idx != -1) {
                                val nextStatus = if (user.status == "Active") "Suspended" else "Active"
                                adminUsers[idx] = user.copy(status = nextStatus)
                                state.addLog("Admin Console: Changed status of ${user.email} to $nextStatus")
                            }
                        }
                    )
                    AdminTab.API_KEYS -> ApiKeysModuleScreen(
                        apiKeys = apiKeys,
                        onAddKey = { name, scopeStr ->
                            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            val randomHex = UUID.randomUUID().toString().take(8)
                            apiKeys.add(0, ApiKeyModel("key_${Random.nextInt(10, 99)}", name, "inf_key_live_$randomHex...8e2a", scopeStr, "Active", today))
                            state.addLog("Admin Console: Provisions API Credential path for '$name'")
                        },
                        onRevokeKey = { key ->
                            val idx = apiKeys.indexOf(key)
                            if (idx != -1) {
                                val nextStatus = if (key.status == "Active") "Revoked" else "Active"
                                apiKeys[idx] = key.copy(status = nextStatus)
                                state.addLog("Admin Console: Credentials status for '${key.name}' set to $nextStatus")
                            }
                        }
                    )
                    AdminTab.DATABASE -> DatabaseExplorerScreen(
                        dbCollections = dbCollections,
                        selectedCollectionIndex = selectedCollectionIndex,
                        selectedDocumentIndex = selectedDocumentIndex,
                        onCollectionSelect = {
                            selectedCollectionIndex = it
                            selectedDocumentIndex = 0
                        },
                        onDocumentSelect = { selectedDocumentIndex = it },
                        onAddDoc = { colIdx, docId, docJson ->
                            val col = dbCollections[colIdx]
                            val newDocs = col.docs.toMutableList()
                            newDocs.add(DbDocumentItem(docId, docJson))
                            dbCollections[colIdx] = col.copy(docs = newDocs)
                            state.addLog("Admin Console: Wrote SQLite/ScyllaDB document mapping for /$docId")
                        },
                        onDeleteDoc = { colIdx, docIdx ->
                            val col = dbCollections[colIdx]
                            val newDocs = col.docs.toMutableList()
                            val doc = newDocs.removeAt(docIdx)
                            dbCollections[colIdx] = col.copy(docs = newDocs)
                            selectedDocumentIndex = 0
                            state.addLog("Admin Console: Purged wide-column record entity matching KEY: ${doc.id}")
                        }
                    )
                    AdminTab.STORAGE -> StorageExplorerScreen(
                        files = storageFiles,
                        onUploadFile = { name, size, mime ->
                            val today = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                            storageFiles.add(0, StorageFileItem(name, size, mime, today))
                            state.addLog("Admin Console: Received CDN multipart upload chunk: /$name")
                        },
                        onDeleteFile = { file ->
                            storageFiles.remove(file)
                            state.addLog("Admin Console: Dispatched bucket lifecycle delete signal for path: /${file.name}")
                        }
                    )
                    AdminTab.LOGS -> LogsViewerScreen(
                        logs = logsList,
                        searchQuery = searchLogQuery,
                        onQueryChange = { searchLogQuery = it },
                        filterLevel = filterLogLevel,
                        onFilterChange = { filterLogLevel = it }
                    )
                    AdminTab.ANALYTICS -> AnalyticsMetricsScreen()
                    AdminTab.BILLING -> BillingModuleScreen(
                        usageTotal = currentUsageTotal,
                        invoices = billingInvoices,
                        currentPlan = projectPlan,
                        onPlanSelect = { newPlan ->
                            projectPlan = newPlan
                            state.addLog("Admin Console: Subscription plan upgraded/changed to $newPlan.")
                        },
                        onPayBalance = {
                            currentUsageTotal = "$0.00"
                            state.addLog("Admin Console: Handshook recurring Stripe invoice pipeline. Clear balance.")
                        }
                    )
                    AdminTab.NOTIFICATIONS -> NotificationsBroadcastScreen(
                        pushTitle = pushTitleInput,
                        pushBody = pushBodyInput,
                        targetDevice = pushTargetDevice,
                        onTitleChange = { pushTitleInput = it },
                        onBodyChange = { pushBodyInput = it },
                        onTargetChange = { pushTargetDevice = it },
                        onBroadcast = {
                            state.addLog("Admin Console: Dispatched FCM push multicast trigger. Audience: '$pushTargetDevice'")
                        }
                    )
                    AdminTab.SECURITY -> SecurityCenterScreen(
                        rules = activeSecurityRules,
                        onRulesChange = { activeSecurityRules = it },
                        onCompile = {
                            state.addLog("Admin Console: Security rules compiles and validated.")
                        },
                        jwtSecret = jwtSecretState,
                        onJwtSecretChange = { 
                            jwtSecretState = it
                            securityAuditLogs.add(0, Pair(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()), "JWT security secret modified: HMAC-SHA256 credentials adjusted."))
                            state.addLog("Admin Console: JWT authentication verification secret refreshed.")
                        },
                        jwtExpiry = jwtExpiryState,
                        onJwtExpiryChange = {
                            jwtExpiryState = it
                            securityAuditLogs.add(0, Pair(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()), "JWT Session TTL changed to $it."))
                            state.addLog("Admin Console: Global JWT auth expiration set to $it.")
                        },
                        oauthGoogle = oauthGoogleEnabled,
                        onOauthGoogleChange = {
                            oauthGoogleEnabled = it
                            val statusStr = if (it) "ENABLED" else "DISABLED"
                            securityAuditLogs.add(0, Pair(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()), "Google OAuth2 identity provider $statusStr."))
                            state.addLog("Admin Console: Google OAuth provider status changed to $statusStr.")
                        },
                        oauthGithub = oauthGithubEnabled,
                        onOauthGithubChange = {
                            oauthGithubEnabled = it
                            val statusStr = if (it) "ENABLED" else "DISABLED"
                            securityAuditLogs.add(0, Pair(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()), "GitHub OAuth2 identity provider $statusStr."))
                            state.addLog("Admin Console: GitHub OAuth provider status changed to $statusStr.")
                        },
                        oauthApple = oauthAppleEnabled,
                        onOauthAppleChange = {
                            oauthAppleEnabled = it
                            val statusStr = if (it) "ENABLED" else "DISABLED"
                            securityAuditLogs.add(0, Pair(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()), "Apple Identity Provider $statusStr."))
                            state.addLog("Admin Console: Apple OAuth provider status changed to $statusStr.")
                        },
                        rateLimit = rateLimitState,
                        onRateLimitChange = {
                            rateLimitState = it
                            state.addLog("Admin Console: Adjusted global API route IP rate limiter threshold to ${it.toInt()} req/sec.")
                        },
                        burstLimit = burstThresholdState,
                        onBurstLimitChange = {
                            burstThresholdState = it
                        },
                        ddosShield = ddosShieldActive,
                        onDdosShieldChange = {
                            ddosShieldActive = it
                            val shieldStr = if (it) "SHIELD ACTIVE" else "SHIELD STANDBY"
                            securityAuditLogs.add(0, Pair(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()), "DDoS Protection Shield changed to: $shieldStr (Envoy reverse proxy)."))
                            state.addLog("Admin Console: DDoS shield proxy filtering mode set to $shieldStr.")
                        },
                        ipBlockList = ipBlockList,
                        onAddIp = { ip ->
                            if (ip.isNotBlank() && !ipBlockList.contains(ip)) {
                                ipBlockList.add(ip)
                                securityAuditLogs.add(0, Pair(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()), "Firewall rule created: IP Block list updated. Added $ip."))
                                state.addLog("Admin Console: Created blackhole IP rule to drop traffic from $ip.")
                            }
                        },
                        onRemoveIp = { ip ->
                            ipBlockList.remove(ip)
                            securityAuditLogs.add(0, Pair(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()), "Firewall rule deleted: Removed blocked IP entry for $ip."))
                            state.addLog("Admin Console: De-escalated firewall block for address $ip.")
                        },
                        auditLogs = securityAuditLogs,
                        onLogAction = { action ->
                            securityAuditLogs.add(0, Pair(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()), action))
                        }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

// ==========================================
// 1. PROJECT DETAILS COMPONENT
// ==========================================
@Composable
fun ProjectModuleScreen(
    projectName: String,
    projectId: String,
    region: String,
    plan: String,
    status: String,
    onNameChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
    onPlanChange: (String) -> Unit
) {
    var editMode by remember { mutableStateOf(false) }
    var tempName by remember { mutableStateOf(projectName) }
    var tempRegion by remember { mutableStateOf(region) }
    var tempPlan by remember { mutableStateOf(plan) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PROJECT METRICS & GATEWAY CONTROL",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6750A4),
                    letterSpacing = 0.5.sp
                )
                
                Button(
                    onClick = {
                        if (editMode) {
                            onNameChange(tempName)
                            onRegionChange(tempRegion)
                            onPlanChange(tempPlan)
                        } else {
                            tempName = projectName
                            tempRegion = region
                            tempPlan = plan
                        }
                        editMode = !editMode
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (editMode) Color(0xFF10B981) else Color(0xFF6750A4),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(26.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(if (editMode) "SAVE CHANGES" else "EDIT PROFILE", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (!editMode) {
                // Read Only Specs View
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Project Workspace Name:", fontSize = 9.sp, color = Color.Gray)
                        Text(projectName, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1B1F))
                    }
                    Divider(color = Color(0xFFF1F5F9))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Deployment Project ID:", fontSize = 9.sp, color = Color.Gray)
                        Text(projectId, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, color = Color(0xFF1C1B1F))
                    }
                    Divider(color = Color(0xFFF1F5F9))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Cloud Region Hosting:", fontSize = 9.sp, color = Color.Gray)
                        Text(region, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1B1F))
                    }
                    Divider(color = Color(0xFFF1F5F9))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subscription Tier Plan:", fontSize = 9.sp, color = Color.Gray)
                        Text(plan, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                    }
                    Divider(color = Color(0xFFF1F5F9))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Global Systems Health:", fontSize = 9.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF10B981)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(status, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                        }
                    }
                }
            } else {
                // Editable Specs View
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Project Workspace Name", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 10.sp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempRegion,
                        onValueChange = { tempRegion = it },
                        label = { Text("Hosting Cloud Region", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 10.sp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempPlan,
                        onValueChange = { tempPlan = it },
                        label = { Text("Subscription Tier Plan", fontSize = 8.sp) },
                        textStyle = TextStyle(fontSize = 10.sp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // REST Gateway links
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "ENVOY GATEWAY API ENDPOINTS",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Authentication endpoint:\nhttps://auth.inf_proj.us-east1.infinitybackend.io/v1/auth\n\nScyllaDB Synced Client Endpoint:\nhttps://db.inf_proj.us-east1.infinitybackend.io/v1/graphql\n\nCDN Assets Edge Server Storage:\nhttps://cdn.infinitybackend.io/$projectId/",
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

// ==========================================
// 2. USERS MANAGEMENT COMPONENT
// ==========================================
@Composable
fun UsersModuleScreen(
    users: List<AdminUser>,
    onAddUser: (email: String, role: String) -> Unit,
    onDeleteUser: (AdminUser) -> Unit,
    onToggleStatus: (AdminUser) -> Unit
) {
    var emailInput by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Developer") }
    val roles = listOf("Owner", "Administrator", "Developer", "Billing Reader", "Viewer")
    var expandedDropdown by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "ACCESS MANAGEMENT & ROLE CONTROL",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6750A4),
                letterSpacing = 0.5.sp
            )

            // Direct Insert Form
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text("Collaborator Email", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 10.sp),
                    singleLine = true,
                    modifier = Modifier.weight(1.3f)
                )

                Box(modifier = Modifier.weight(0.9f)) {
                    OutlinedButton(
                        onClick = { expandedDropdown = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(2.dp)
                    ) {
                        Text(selectedRole, fontSize = 8.5.sp, maxLines = 1)
                    }
                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false }
                    ) {
                        roles.forEach { role ->
                            DropdownMenuItem(
                                text = { Text(role, fontSize = 9.sp) },
                                onClick = {
                                    selectedRole = role
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (emailInput.isNotBlank()) {
                            onAddUser(emailInput, selectedRole)
                            emailInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(34.dp).weight(0.6f),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Text("ADD COLLAB", fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Users Table
            LazyColumn(modifier = Modifier.height(130.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(users) { user ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(user.email, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFECE6F0))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(user.role, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                                }
                            }
                            Text("UID: ${user.id} | Joined: ${user.createdAt}", fontSize = 7.5.sp, color = Color.Gray)
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Status Badge (click to toggle status)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (user.status == "Active") Color(0xFFD1FAE5) else Color(0xFFFEE2E2))
                                    .clickable { onToggleStatus(user) }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = user.status,
                                    color = if (user.status == "Active") Color(0xFF065F46) else Color(0xFF991B1B),
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Delete Action
                            IconButton(
                                onClick = { onDeleteUser(user) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. API KEYS COMPONENT
// ==========================================
@Composable
fun ApiKeysModuleScreen(
    apiKeys: List<ApiKeyModel>,
    onAddKey: (name: String, scope: String) -> Unit,
    onRevokeKey: (ApiKeyModel) -> Unit
) {
    var keyNameInput by remember { mutableStateOf("") }
    var selectedScope by remember { mutableStateOf("Full Access") }
    val scopeOptions = listOf("Full Access", "Full Auth & Read", "Database Write Only", "Read-Only Sandbox", "Storage Sync Only")
    var showScopeDropdown by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "ENCRYPTION API CREDENTIALS MANAGER",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6750A4),
                letterSpacing = 0.5.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = keyNameInput,
                    onValueChange = { keyNameInput = it },
                    label = { Text("API Key Purpose Name", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 10.sp),
                    singleLine = true,
                    modifier = Modifier.weight(1.3f)
                )

                Box(modifier = Modifier.weight(0.9f)) {
                    OutlinedButton(
                        onClick = { showScopeDropdown = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(2.dp)
                    ) {
                        Text(selectedScope, fontSize = 8.5.sp, maxLines = 1)
                    }
                    DropdownMenu(
                        expanded = showScopeDropdown,
                        onDismissRequest = { showScopeDropdown = false }
                    ) {
                        scopeOptions.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt, fontSize = 9.sp) },
                                onClick = {
                                    selectedScope = opt
                                    showScopeDropdown = false
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (keyNameInput.isNotBlank()) {
                            onAddKey(keyNameInput, selectedScope)
                            keyNameInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(34.dp).weight(0.6f),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Text("CREATE KEY", fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Keys list
            LazyColumn(modifier = Modifier.height(130.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(apiKeys) { key ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(key.name, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFFEF3C7))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(key.scope, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(key.value, fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = Color.Gray)
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy Key",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(10.dp).clickable {
                                        clipboardManager.setText(AnnotatedString("inf_key_live_example_98x42e_token_secret_jwt"))
                                    }
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (key.status == "Active") Color(0xFFD1FAE5) else Color(0xFFF3F4F6))
                                .clickable { onRevokeKey(key) }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = key.status,
                                color = if (key.status == "Active") Color(0xFF065F46) else Color(0xFF4B5563),
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. DATABASE EXPLORER MODULE
// ==========================================
@Composable
fun DatabaseExplorerScreen(
    dbCollections: List<DbCollectionItem>,
    selectedCollectionIndex: Int,
    selectedDocumentIndex: Int,
    onCollectionSelect: (Int) -> Unit,
    onDocumentSelect: (Int) -> Unit,
    onAddDoc: (colIdx: Int, docId: String, docJson: String) -> Unit,
    onDeleteDoc: (colIdx: Int, docIdx: Int) -> Unit
) {
    var newDocId by remember { mutableStateOf("") }
    var newDocJson by remember { mutableStateOf("{\n  \"field\": \"value\"\n}") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "SCYLLADB COLUMN FAMILY SCHEMA EXPLORER",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3B82F6),
                letterSpacing = 0.5.sp
            )

            // Collection Tabs Row
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(dbCollections.toList()) { idx, col ->
                    val isSel = selectedCollectionIndex == idx
                    Button(
                        onClick = { onCollectionSelect(idx) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSel) Color(0xFF3B82F6) else Color(0xFFEFF6FF),
                            contentColor = if (isSel) Color.White else Color(0xFF2563EB)
                        ),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(24.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(10.dp))
                            Text(col.collectionName, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Documents column (Left Pane)
                val activeCol = dbCollections.getOrNull(selectedCollectionIndex)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                        .padding(4.dp)
                ) {
                    Text("Document Keys", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(4.dp))
                    
                    if (activeCol != null && activeCol.docs.isNotEmpty()) {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            itemsIndexed(activeCol.docs) { dIdx, doc ->
                                val isDocSel = selectedDocumentIndex == dIdx
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isDocSel) Color(0xFFDBEAFE) else Color.White)
                                        .border(1.dp, if (isDocSel) Color(0xFF93C5FD) else Color(0xFFF1F5F9), RoundedCornerShape(4.dp))
                                        .clickable { onDocumentSelect(dIdx) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(doc.id, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                    IconButton(
                                        onClick = { onDeleteDoc(selectedCollectionIndex, dIdx) },
                                        modifier = Modifier.size(14.dp)
                                    ) {
                                        Icon(Icons.Default.Clear, contentDescription = "Purge", tint = Color.Red, modifier = Modifier.size(10.dp))
                                    }
                                }
                            }
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Empty", fontSize = 8.sp, color = Color.Gray)
                        }
                    }
                }

                // Document JSON specs details (Right Pane)
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .fillMaxHeight()
                        .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                        .padding(6.dp)
                ) {
                    Text("Document JSON Fields", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                    Spacer(modifier = Modifier.height(4.dp))
                    val selDoc = activeCol?.docs?.getOrNull(selectedDocumentIndex)
                    if (selDoc != null) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            item {
                                Text(
                                    text = selDoc.payloadJson,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.sp,
                                    color = Color(0xFF38BDF8),
                                    lineHeight = 10.sp
                                )
                            }
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No Doc Selected", fontSize = 8.sp, color = Color(0xFF475569))
                        }
                    }
                }
            }

            // Insert New Doc Form row
            Divider(color = Color(0xFFE2E8F0))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newDocId,
                    onValueChange = { newDocId = it },
                    label = { Text("Doc Key ID", fontSize = 7.sp) },
                    textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = newDocJson,
                    onValueChange = { newDocJson = it },
                    label = { Text("Payload Fields JSON", fontSize = 7.sp) },
                    textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                    singleLine = true,
                    modifier = Modifier.weight(1.5f)
                )

                Button(
                    onClick = {
                        if (newDocId.isNotBlank()) {
                            onAddDoc(selectedCollectionIndex, newDocId, newDocJson)
                            newDocId = ""
                            newDocJson = "{\n  \"field\": \"value\"\n}"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(34.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("INSERT", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// 5. STORAGE EXPLORER MODULE
// ==========================================
@Composable
fun StorageExplorerScreen(
    files: List<StorageFileItem>,
    onUploadFile: (name: String, sizeKb: Int, contentType: String) -> Unit,
    onDeleteFile: (StorageFileItem) -> Unit
) {
    var uploadNameInput by remember { mutableStateOf("images/customer_pic_new.jpg") }
    var uploadSizeKb by remember { mutableStateOf("128") }
    var uploadMime by remember { mutableStateOf("image/jpeg") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "CDN EDGE BUCKET STORAGE EXPLORER",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0D9488),
                letterSpacing = 0.5.sp
            )

            // Local Upload Box Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uploadNameInput,
                    onValueChange = { uploadNameInput = it },
                    label = { Text("Object Destination Path", fontSize = 7.sp) },
                    textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                    singleLine = true,
                    modifier = Modifier.weight(1.5f)
                )

                OutlinedTextField(
                    value = uploadSizeKb,
                    onValueChange = { uploadSizeKb = it },
                    label = { Text("Size KB", fontSize = 7.sp) },
                    textStyle = TextStyle(fontSize = 9.sp),
                    singleLine = true,
                    modifier = Modifier.weight(0.5f)
                )

                Button(
                    onClick = {
                        if (uploadNameInput.isNotBlank()) {
                            val sizeInt = uploadSizeKb.toIntOrNull() ?: 12
                            onUploadFile(uploadNameInput, sizeInt, uploadMime)
                            uploadNameInput = "images/customer_pic_new.jpg"
                            uploadSizeKb = "128"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(34.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text("UPLOAD FILE", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Files Tree View
            LazyColumn(modifier = Modifier.height(130.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(files) { file ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF0FDF4))
                            .border(1.dp, Color(0xFFCCFBF1), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = if (file.name.contains("/")) Icons.Default.FolderOpen else Icons.Default.InsertDriveFile,
                                contentDescription = null,
                                tint = Color(0xFF0D9488),
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(file.name, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                Text("Mime: ${file.contentType} | Size: ${file.sizeKb} KB | Last sync: ${file.updatedAt}", fontSize = 7.5.sp, color = Color.Gray)
                            }
                        }

                        IconButton(
                            onClick = { onDeleteFile(file) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Object", tint = Color.Red, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. LOGS SYSTEM VIEW
// ==========================================
@Composable
fun LogsViewerScreen(
    logs: List<SystemLogLine>,
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    filterLevel: String,
    onFilterChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REALTIME STREAMING SYSTEM LOGS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF38BDF8),
                    fontFamily = FontFamily.Monospace
                )

                // Log filters row
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("ALL", "INFO", "WARN", "ERROR").forEach { lvl ->
                        val isSel = filterLevel == lvl
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSel) Color(0xFF38BDF8) else Color(0x331E293B))
                                .clickable { onFilterChange(lvl) }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(lvl, fontSize = 7.sp, fontWeight = FontWeight.Bold, color = if (isSel) Color.Black else Color(0xFF94A3B8))
                        }
                    }
                }
            }

            // Search query textfield
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text("Filter logs text query...", fontSize = 8.sp, color = Color.Gray) },
                textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color.White),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().height(42.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0x221E293B),
                    focusedContainerColor = Color(0x221E293B),
                    focusedBorderColor = Color(0xFF38BDF8),
                    unfocusedBorderColor = Color(0xFF1E293B)
                )
            )

            // Logs feed box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(Color(0xFF090D16), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                    .padding(6.dp)
            ) {
                val filtered = logs.filter { log ->
                    (filterLevel == "ALL" || log.level == filterLevel) &&
                            (searchQuery.isBlank() || log.message.contains(searchQuery, ignoreCase = true) || log.service.contains(searchQuery, ignoreCase = true))
                }

                if (filtered.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No matching logs recorded...", fontSize = 8.5.sp, color = Color(0xFF475569), fontFamily = FontFamily.Monospace)
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        items(filtered) { log ->
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(style = SpanStyle(color = Color(0xFF475569))) { append("[${log.timestamp}] ") }
                                    withStyle(
                                        style = SpanStyle(
                                            color = when (log.level) {
                                                "ERROR" -> Color(0xFFEF4444)
                                                "WARN" -> Color(0xFFFBBF24)
                                                else -> Color(0xFF34D399)
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                    ) { append("${log.level.padEnd(5)} ") }
                                    withStyle(style = SpanStyle(color = Color(0xFF818CF8))) { append("<${log.service}> ") }
                                    withStyle(style = SpanStyle(color = Color(0xFFE2E8F0))) { append(log.message) }
                                },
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
}

// ==========================================
// 7. ANALYTICS ENGINE COMPONENT
// ==========================================
@Composable
fun AnalyticsMetricsScreen() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "TRAFFIC THROUGHPUT & EDGE NODE METRICS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6750A4),
                letterSpacing = 0.5.sp
            )

            // Mini stats metrics grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    Triple("Peak Requests", "1,845 /s", Color(0xFF3B82F6)),
                    Triple("Avg Latency", "14.2 ms", Color(0xFF10B981)),
                    Triple("HTTP Error Rate", "0.02 %", Color(0xFFEF4444))
                ).forEach { metric ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(metric.first, fontSize = 7.5.sp, color = Color.Gray, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(metric.second, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = metric.third)
                    }
                }
            }

            // Real Canvas Graph showing active loads
            Text("LIVE EDGE TRAFFIC FLUCTUATION (Last 15 minutes)", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(Color(0xFFFAF9FB), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFECE6F0), RoundedCornerShape(8.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 6.dp)) {
                    val w = size.width
                    val h = size.height
                    
                    // Draw grid reference lines
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    drawLine(Color(0xFFE5DDF8), Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 1f, pathEffect = dashEffect)
                    drawLine(Color(0xFFE5DDF8), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 1f, pathEffect = dashEffect)
                    drawLine(Color(0xFFE5DDF8), Offset(0f, h * 0.75f), Offset(w, h * 0.75f), strokeWidth = 1f, pathEffect = dashEffect)

                    // Wave path calculation
                    val points = mutableListOf<Offset>()
                    val segments = 24
                    val step = w / segments
                    for (i in 0..segments) {
                        val x = i * step
                        val waveOffset = sin(i * 0.6 + System.currentTimeMillis() * 0.0003) * 15f
                        val noise = (Random(i).nextFloat() - 0.5f) * 8f
                        val y = h * 0.6f + waveOffset.toFloat() + noise
                        points.add(Offset(x, y.coerceIn(5f, h - 5f)))
                    }

                    // Draw line paths
                    for (i in 0 until points.size - 1) {
                        drawLine(
                            color = Color(0xFF6750A4),
                            start = points[i],
                            end = points[i+1],
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 8. BILLING WORKSPACE
// ==========================================
@Composable
fun BillingModuleScreen(
    usageTotal: String,
    invoices: List<InvoiceModel>,
    currentPlan: String,
    onPlanSelect: (String) -> Unit,
    onPayBalance: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // --- SUBSCRIPTION SELECTION SECTION ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PLAN SUBSCRIPTION TIERS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6750A4),
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Upgrade or switch your active workspace subscription instantly",
                            fontSize = 8.sp,
                            color = Color.Gray
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFEADDFF))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ACTIVE: ${currentPlan.uppercase()}",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF21005D)
                        )
                    }
                }

                // 4 plan tiers displayed in a neat vertical list of high-density cards
                val plans = listOf(
                    Triple("Free", "$0/mo", listOf("1 Project", "100 DB Ops/day", "50MB SSD storage", "Community Support")),
                    Triple("Pro", "$29/mo", listOf("5 Projects", "50,000 DB Ops/day", "10GB SSD storage", "Email Support (24h)")),
                    Triple("Business", "$99/mo", listOf("20 Projects", "1,000,000 DB Ops/day", "100GB SSD storage", "24/7 Priority Support")),
                    Triple("Enterprise", "Custom", listOf("Unlimited Projects", "Unlimited DB Ops", "Custom SSD storage size", "Dedicated SLA Support"))
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    plans.forEach { (name, price, features) ->
                        val isActive = currentPlan.equals(name, ignoreCase = true) || 
                                       (name == "Enterprise" && currentPlan.contains("Enterprise", ignoreCase = true))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isActive) Color(0xFFF3EDF7) else Color(0xFFF8FAFC))
                                .border(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive) Color(0xFF6750A4) else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.3f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = name,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isActive) Color(0xFF21005D) else Color(0xFF1E293B)
                                    )
                                    Text(
                                        text = price,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF6750A4)
                                    )
                                    if (isActive) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFF6750A4))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "ACTIVE",
                                                color = Color.White,
                                                fontSize = 6.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                // Core specifications text summary
                                Text(
                                    text = features.joinToString(" • "),
                                    fontSize = 7.5.sp,
                                    color = Color(0xFF475569)
                                )
                            }

                            if (!isActive) {
                                Button(
                                    onClick = { onPlanSelect(name) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .height(26.dp)
                                        .weight(0.6f),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "SWITCH PLAN",
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.weight(0.6f),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Active",
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- ACCOUNT BALANCES & RECURRING USAGE CHARGES ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "RECURRING USAGE CHARGES & INVOICING",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6750A4),
                    letterSpacing = 0.5.sp
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF3EDF7))
                        .border(1.dp, Color(0xFFD0BCFF), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Current Statement Charges:", fontSize = 8.sp, color = Color.Gray)
                            Text(usageTotal, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF21005D))
                            Text("Cycle: Jun 1 - Jun 30, 2026", fontSize = 7.5.sp, color = Color.Gray)
                        }

                        if (usageTotal != "$0.00") {
                            Button(
                                onClick = onPayBalance,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.height(30.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text("PAY OUT BAL", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(14.dp))
                                Text("Fully Clear", fontSize = 8.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text("HISTORIC STATEMENT STATS", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                
                LazyColumn(modifier = Modifier.height(72.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(invoices) { inv ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(inv.id, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                                Text("Dispatched on ${inv.date}", fontSize = 7.5.sp, color = Color.Gray)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(inv.amount, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFD1FAE5))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(inv.status, fontSize = 7.sp, color = Color(0xFF065F46), fontWeight = FontWeight.Bold)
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
// 9. NOTIFICATIONS BROADCASTER
// ==========================================
@Composable
fun NotificationsBroadcastScreen(
    pushTitle: String,
    pushBody: String,
    targetDevice: String,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onBroadcast: () -> Unit
) {
    var showTargetDropdown by remember { mutableStateOf(false) }
    val targetDevicesList = listOf("All Android Clients", "All iOS Clients", "Beta User Segment", "Owner Collab Group")

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "FCM PUSH MULTICAST TARGET BROADCASTER",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6750A4),
                letterSpacing = 0.5.sp
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Broadcast Segment Target Audience:", fontSize = 8.sp, color = Color.Gray, modifier = Modifier.weight(1f))
                Box(modifier = Modifier.weight(1.3f)) {
                    OutlinedButton(
                        onClick = { showTargetDropdown = true },
                        modifier = Modifier.fillMaxWidth().height(32.dp),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(targetDevice, fontSize = 8.5.sp)
                    }
                    DropdownMenu(
                        expanded = showTargetDropdown,
                        onDismissRequest = { showTargetDropdown = false }
                    ) {
                        targetDevicesList.forEach { dev ->
                            DropdownMenuItem(
                                text = { Text(dev, fontSize = 9.sp) },
                                onClick = {
                                    onTargetChange(dev)
                                    showTargetDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = pushTitle,
                onValueChange = onTitleChange,
                label = { Text("Push Alert Title Header", fontSize = 8.sp) },
                textStyle = TextStyle(fontSize = 10.sp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = pushBody,
                onValueChange = onBodyChange,
                label = { Text("Alert message body context details", fontSize = 8.sp) },
                textStyle = TextStyle(fontSize = 10.sp),
                singleLine = false,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onBroadcast,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth().height(32.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(12.dp))
                    Text("DISPATCH BROADCAST NOTIFICATION ALERT", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// 10. SECURITY CENTER COMPONENT
// ==========================================
@Composable
fun SecurityCenterScreen(
    rules: String,
    onRulesChange: (String) -> Unit,
    onCompile: () -> Unit,
    jwtSecret: String,
    onJwtSecretChange: (String) -> Unit,
    jwtExpiry: String,
    onJwtExpiryChange: (String) -> Unit,
    oauthGoogle: Boolean,
    onOauthGoogleChange: (Boolean) -> Unit,
    oauthGithub: Boolean,
    onOauthGithubChange: (Boolean) -> Unit,
    oauthApple: Boolean,
    onOauthAppleChange: (Boolean) -> Unit,
    rateLimit: Float,
    onRateLimitChange: (Float) -> Unit,
    burstLimit: Float,
    onBurstLimitChange: (Float) -> Unit,
    ddosShield: Boolean,
    onDdosShieldChange: (Boolean) -> Unit,
    ipBlockList: List<String>,
    onAddIp: (String) -> Unit,
    onRemoveIp: (String) -> Unit,
    auditLogs: List<Pair<String, String>>,
    onLogAction: (String) -> Unit
) {
    var activeSubTab by remember { mutableStateOf("firewall") } // "firewall", "auth", "data", "rules", "audit"
    val scope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Sub-tabs navigation Row
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "SECURITY WORKSPACE HUB",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6750A4),
                    letterSpacing = 0.5.sp
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val subTabs = listOf(
                        Triple("firewall", "Firewall & Rate Limit", Icons.Default.GppBad),
                        Triple("auth", "JWT & OAuth2", Icons.Default.VpnKey),
                        Triple("data", "Data Encryption", Icons.Default.Lock),
                        Triple("rules", "Policy Rules", Icons.Default.Gavel),
                        Triple("audit", "Security Audit Logs", Icons.Default.ReceiptLong)
                    )
                    items(subTabs) { tab ->
                        val isSelected = activeSubTab == tab.first
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) Color(0xFF6750A4) else Color(0xFFF1F5F9))
                                .clickable { activeSubTab = tab.first }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = tab.third,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else Color(0xFF64748B),
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = tab.second,
                                    color = if (isSelected) Color.White else Color(0xFF334155),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Animated Content pane
        when (activeSubTab) {
            "firewall" -> {
                // Rate Limiting, DDoS and IP blocking
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("DDOS SHIELD & REVERSE PROXY", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF21005D))
                                Text("Mitigate denial of service via Edge Envoy Gateway filter-chains.", fontSize = 7.5.sp, color = Color.Gray)
                            }
                            Switch(
                                checked = ddosShield,
                                onCheckedChange = onDdosShieldChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF10B981)
                                ),
                                modifier = Modifier.scale(0.7f)
                            )
                        }

                        // DDoS Status Banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (ddosShield) Color(0xFFECFDF5) else Color(0xFFFFFBEB))
                                .border(1.dp, if (ddosShield) Color(0xFFA7F3D0) else Color(0xFFFDE68A), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = if (ddosShield) Icons.Default.Shield else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (ddosShield) Color(0xFF059669) else Color(0xFFD97706),
                                    modifier = Modifier.size(14.dp)
                                )
                                Column {
                                    Text(
                                        text = if (ddosShield) "SHIELD MODE ACTIVE: STRICT REVERSE PROXY FILTERING" else "SHIELD INACTIVE (STANDARD RATE LIMITS ONLY)",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ddosShield) Color(0xFF065F46) else Color(0xFF92400E)
                                    )
                                    Text(
                                        text = if (ddosShield) "DDoS traffic patterns actively blackholed via Edge routing logic." else "Activate strict mode under heavy target stress or DDoS attacks.",
                                        fontSize = 7.sp,
                                        color = if (ddosShield) Color(0xFF047857) else Color(0xFFB45309)
                                    )
                                }
                            }
                        }

                        // Sliders for rate limiting
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Rate Limit (req/sec per IP):", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Text("${rateLimit.toInt()} req/sec", fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF6750A4))
                            }
                            Slider(
                                value = rateLimit,
                                onValueChange = onRateLimitChange,
                                valueRange = 10f..1000f,
                                modifier = Modifier.height(18.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Burst Buffer Threshold (req/sec):", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Text("${burstLimit.toInt()} req/sec", fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF6750A4))
                            }
                            Slider(
                                value = burstLimit,
                                onValueChange = onBurstLimitChange,
                                valueRange = 50f..1500f,
                                modifier = Modifier.height(18.dp)
                            )
                        }

                        // IP blocklist section
                        Divider(color = Color(0xFFF1F5F9))
                        Text("IP ADDRESS BLOCKLIST / FIREWALL", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF21005D))

                        var blockIpInput by remember { mutableStateOf("") }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = blockIpInput,
                                onValueChange = { blockIpInput = it },
                                placeholder = { Text("E.g. 192.168.1.104", fontSize = 8.5.sp) },
                                textStyle = TextStyle(fontSize = 9.sp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                singleLine = true
                            )
                            Button(
                                onClick = {
                                    if (blockIpInput.isNotBlank()) {
                                        onAddIp(blockIpInput)
                                        blockIpInput = ""
                                    }
                                },
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("BLOCK IP", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        LazyColumn(modifier = Modifier.height(72.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(ipBlockList) { ip ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFFEF2F2))
                                        .border(1.dp, Color(0xFFFCA5A5), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.Block, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(11.dp))
                                        Text(ip, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF991B1B))
                                    }
                                    Text(
                                        "UNBLOCK",
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFDC2626),
                                        modifier = Modifier.clickable { onRemoveIp(ip) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            "auth" -> {
                // JWT & OAuth2 Settings
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("JWT AUTHENTICATOR CONFIGURATION", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF21005D))

                        OutlinedTextField(
                            value = jwtSecret,
                            onValueChange = onJwtSecretChange,
                            label = { Text("HMAC-SHA256 Secret Verification Key", fontSize = 8.sp) },
                            textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        var showExpiryDropdown by remember { mutableStateOf(false) }
                        val expiryList = listOf("1 Hour", "2 Hours", "24 Hours", "7 Days", "30 Days")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Token Default Life Expiry (TTL):", fontSize = 8.5.sp, color = Color.Gray)
                            Box {
                                OutlinedButton(
                                    onClick = { showExpiryDropdown = true },
                                    modifier = Modifier.height(30.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text(jwtExpiry, fontSize = 8.5.sp)
                                }
                                DropdownMenu(
                                    expanded = showExpiryDropdown,
                                    onDismissRequest = { showExpiryDropdown = false }
                                ) {
                                    expiryList.forEach { exp ->
                                        DropdownMenuItem(
                                            text = { Text(exp, fontSize = 9.sp) },
                                            onClick = {
                                                onJwtExpiryChange(exp)
                                                showExpiryDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Divider(color = Color(0xFFF1F5F9))
                        Text("OAUTH2 SOCIAL IDENTITY PROVIDERS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF21005D))

                        // Google Provider
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Google Identity Service Provider", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                Text("Allow client-side Google sign-ins", fontSize = 7.5.sp, color = Color.Gray)
                            }
                            Switch(
                                checked = oauthGoogle,
                                onCheckedChange = onOauthGoogleChange,
                                modifier = Modifier.scale(0.7f)
                            )
                        }

                        // GitHub Provider
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("GitHub Developers Client OAuth", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                Text("Allow sign-ins with GitHub profiles", fontSize = 7.5.sp, color = Color.Gray)
                            }
                            Switch(
                                checked = oauthGithub,
                                onCheckedChange = onOauthGithubChange,
                                modifier = Modifier.scale(0.7f)
                            )
                        }

                        // Apple Provider
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Sign In With Apple (SIWA)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                Text("Native security token payload matching", fontSize = 7.5.sp, color = Color.Gray)
                            }
                            Switch(
                                checked = oauthApple,
                                onCheckedChange = onOauthAppleChange,
                                modifier = Modifier.scale(0.7f)
                            )
                        }
                    }
                }
            }
            "data" -> {
                // Encryption key rotation
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("DATABASE FIELD-LEVEL AES-256 ENCRYPTION", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF21005D))
                        Text("Encrypt sensitive database table attributes automatically at the storage engine level.", fontSize = 7.5.sp, color = Color.Gray)

                        var encryptCustomers by remember { mutableStateOf(true) }
                        var encryptTransactions by remember { mutableStateOf(true) }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Checkbox(checked = encryptCustomers, onCheckedChange = { encryptCustomers = it }, modifier = Modifier.scale(0.7f))
                                Text("Encrypt customer email/role payloads", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Checkbox(checked = encryptTransactions, onCheckedChange = { encryptTransactions = it }, modifier = Modifier.scale(0.7f))
                                Text("Encrypt transactions monetary values / accounts details", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Divider(color = Color(0xFFF1F5F9))
                        Text("CRYPTOGRAPHIC ENCRYPTION KEYS ROTATION", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF21005D))

                        var isRotating by remember { mutableStateOf(false) }
                        var rotateSuccess by remember { mutableStateOf(false) }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Master Key Age: 12 days", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                                Text("Cryptographic standard rotates every 90 days", fontSize = 7.5.sp, color = Color.Gray)
                            }

                            Button(
                                onClick = {
                                    isRotating = true
                                    rotateSuccess = false
                                    scope.launch {
                                        delay(1500)
                                        isRotating = false
                                        rotateSuccess = true
                                        onLogAction("AES-256 Master Database key rotated manually. Recrypted existing columns cache.")
                                    }
                                },
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                modifier = Modifier.height(28.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                if (isRotating) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(12.dp), strokeWidth = 1.dp)
                                } else {
                                    Text("ROTATE MASTER KEY", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (rotateSuccess) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFECFDF5))
                                    .border(1.dp, Color(0xFFA7F3D0), RoundedCornerShape(6.dp))
                                    .padding(6.dp)
                            ) {
                                Text("Master Cryptographic Key Rotated & re-encrypted ScyllaDB blocks.", fontSize = 8.sp, color = Color(0xFF047857), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            "rules" -> {
                // Policy Rules JSON Editor (Original SecurityRulesEditorScreen implementation)
                var compileStatus by remember { mutableStateOf<String?>(null) }
                var isCompiling by remember { mutableStateOf(false) }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "REALTIME POLICY SECURITY SCHEMAS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6750A4),
                                letterSpacing = 0.5.sp
                            )

                            Button(
                                onClick = {
                                    isCompiling = true
                                    compileStatus = null
                                    scope.launch {
                                        delay(1000)
                                        onCompile()
                                        compileStatus = "SUCCESS"
                                        isCompiling = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.height(26.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                if (isCompiling) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(12.dp), strokeWidth = 1.dp)
                                } else {
                                    Text("VALIDATE & PUBLISH RULES", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Quick templates shortcuts row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Insert Preset Rule Configuration:", fontSize = 7.5.sp, color = Color.Gray)
                            
                            listOf(
                                Pair("Fully Public", "{\n  \"rules\": {\n    \"*\": {\n      \".read\": \"true\",\n      \".write\": \"true\"\n    }\n  }\n}"),
                                Pair("Fully Secure", "{\n  \"rules\": {\n    \"*\": {\n      \".read\": \"false\",\n      \".write\": \"false\"\n    }\n  }\n}"),
                                Pair("Authenticated Only", "{\n  \"rules\": {\n    \"*\": {\n      \".read\": \"auth != null\",\n      \".write\": \"auth != null\"\n    }\n  }\n}")
                            ).forEach { preset ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFEFF6FF))
                                        .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(4.dp))
                                        .clickable { onRulesChange(preset.second) }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(preset.first, fontSize = 7.sp, color = Color(0xFF1D4ED8), fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = rules,
                            onValueChange = onRulesChange,
                            label = { Text("Security Policy JSON Configuration Editor", fontSize = 8.sp) },
                            textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                            singleLine = false,
                            maxLines = 8,
                            modifier = Modifier.fillMaxWidth()
                        )

                        compileStatus?.let { status ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFECFDF5))
                                    .border(1.dp, Color(0xFFA7F3D0), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(16.dp))
                                    Column {
                                        Text("VALIDATION PASSED", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                                        Text("Security rules compiles correctly and deployed to 12 clusters.", fontSize = 7.5.sp, color = Color(0xFF047857))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            "audit" -> {
                // Security Audit Logs list
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("SECURITY AUDIT HISTORIC TRAIL", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF21005D))
                        Text("Immutable blockchain ledger of administrators security actions and edge blocks.", fontSize = 7.5.sp, color = Color.Gray)

                        LazyColumn(modifier = Modifier.height(180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(auditLogs) { log ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFF8FAFC))
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
                                        .padding(6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = log.first,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF6750A4),
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = log.second,
                                        fontSize = 8.sp,
                                        color = Color(0xFF334155),
                                        modifier = Modifier.weight(1f)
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

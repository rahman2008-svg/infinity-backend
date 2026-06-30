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

// Data structure representing a deployed Cloud Function
data class CloudFunction(
    val id: String,
    val name: String,
    val language: String, // "Kotlin" or "JavaScript"
    val triggerType: String, // "HTTP Request", "Database Event", "Authentication Event", "Schedule (Cron)", "Queue Message"
    val triggerConfig: String, // Config path, CRON pattern or queue name
    var code: String,
    val envVars: Map<String, String>,
    var status: String, // "Active", "Deploying", "Paused"
    var invocations: Int,
    var errors: Int,
    var avgDurationMs: Int
)

@Composable
fun CloudFunctionsDesignerScreen(state: InfinityState) {
    var activeSubTab by remember { mutableStateOf("dashboard") }
    val scope = rememberCoroutineScope()

    // Core simulated serverless state
    val deployedFunctions = remember {
        mutableStateListOf(
            CloudFunction(
                id = "fn_stripe_webhook",
                name = "stripePaymentWebhook",
                language = "JavaScript",
                triggerType = "HTTP Request",
                triggerConfig = "POST /webhooks/payments",
                code = """
// Node.js 20 Stripe Webhook Processor
const stripe = require('stripe')(process.env.STRIPE_SECRET_KEY);

exports.handler = async (req, res) => {
    console.log("Inbound payment webhook received.");
    const signature = req.headers['stripe-signature'];
    
    if (!signature) {
        console.error("Missing signature header.");
        return res.status(400).send("Signature verification failed.");
    }

    const payload = req.body;
    console.log("Verifying payload authenticity with secret key...");
    
    if (payload.type === 'payment_intent.succeeded') {
        const paymentIntent = payload.data.object;
        console.log(`Payment succeeded! Amount: ${'$'}{paymentIntent.amount / 100} USD`);
        
        // Trigger downstream database update
        await database.ref(`payments/${'$'}{paymentIntent.id}`).update({
            status: 'completed',
            processedAt: new Date().toISOString()
        });
        
        return res.status(200).json({ success: true, processed: true });
    }
    
    return res.status(200).json({ success: true, ignored: true });
};
                """.trimIndent(),
                envVars = mapOf("STRIPE_SECRET_KEY" to "sk_live_51Psz...", "NODE_ENV" to "production"),
                status = "Active",
                invocations = 12450,
                errors = 14,
                avgDurationMs = 84
            ),
            CloudFunction(
                id = "fn_resize_avatar",
                name = "generateUserAvatarThumbnail",
                language = "Kotlin",
                triggerType = "Database Event",
                triggerConfig = "users/{userId}/onWrite",
                code = """
package com.infinity.functions

import com.infinity.database.DbEvent
import com.infinity.database.Context
import com.infinity.storage.BucketManager

class GenerateUserAvatarThumbnail {
    fun handle(event: DbEvent, context: Context) {
        val path = event.documentPath
        println("DB write detected at path: ${'$'}path")
        
        val afterData = event.afterData
        val avatarUrl = afterData["avatarUrl"] as? String
        
        if (avatarUrl == null) {
            println("No 'avatarUrl' present in write payload. Skipping resizing.")
            return
        }
        
        println("Avatar URL found: ${'$'}avatarUrl")
        println("Downloading original image into ephemeral scratch space (/tmp)...")
        
        // Resize utilizing standard image scaler
        val thumbnailBytes = ImageScaler.scale(avatarUrl, width = 128, height = 128)
        println("Created scaled thumbnail image bytes. Size: ${'$'}{thumbnailBytes.size} bytes.")
        
        val uploadPath = "thumbnails/" + context.params["userId"] + "_128.png"
        BucketManager.upload("user-assets", uploadPath, thumbnailBytes)
        println("Successfully uploaded thumbnail to user-assets bucket at: ${'$'}uploadPath")
    }
}
                """.trimIndent(),
                envVars = mapOf("TARGET_BUCKET" to "user-assets", "MAX_SIZE" to "10MB"),
                status = "Active",
                invocations = 4298,
                errors = 3,
                avgDurationMs = 210
            ),
            CloudFunction(
                id = "fn_welcome_email",
                name = "sendWelcomeOnRegister",
                language = "JavaScript",
                triggerType = "Authentication Event",
                triggerConfig = "onUserCreated",
                code = """
// Node.js 20 welcome email dispatcher
const mailgun = require('mailgun-js')({
    apiKey: process.env.MAILGUN_API_KEY, 
    domain: 'mail.infinity.cloud'
});

exports.handler = async (user, context) => {
    console.log(`Processing signup trigger for uid: ${'$'}{user.uid}`);
    console.log(`Sending welcome email to address: ${'$'}{user.email}`);

    const emailData = {
        from: 'Infinity Cloud <no-reply@infinity.cloud>',
        to: user.email,
        subject: 'Welcome to your Infinite Serverless Cluster!',
        html: `<h1>Welcome, ${'$'}{user.displayName || 'Developer'}!</h1>
               <p>Your cloud environment is ready. Dive into serverless microservices now.</p>`
    };

    try {
        const response = await mailgun.messages().send(emailData);
        console.log("Email successfully queued. Mailgun ID: " + response.id);
        return { success: true, messageId: response.id };
    } catch (err) {
        console.error("Failed to dispatch email via Mailgun:", err);
        throw err;
    }
};
                """.trimIndent(),
                envVars = mapOf("MAILGUN_API_KEY" to "key-3408a7b...", "REPLY_TO" to "support@infinity.cloud"),
                status = "Active",
                invocations = 8120,
                errors = 42,
                avgDurationMs = 145
            ),
            CloudFunction(
                id = "fn_db_janitor",
                name = "nightlySessionJanitor",
                language = "Kotlin",
                triggerType = "Schedule (Cron)",
                triggerConfig = "0 2 * * *", // every day at 2 AM
                code = """
package com.infinity.functions

import com.infinity.scheduler.CronEvent
import com.infinity.database.SQLClient
import java.time.Instant

class NightlySessionJanitor {
    fun handle(event: CronEvent) {
        val client = SQLClient.connect(process.env.DB_DSN)
        val cutoffUnix = Instant.now().minusSeconds(86400 * 30).epochSecond // 30 days ago
        
        println("Initiating nightly session cleanup sweep...")
        println("Deleting guest sessions expired before Unix Timestamp: ${'$'}cutoffUnix")
        
        val deletedCount = client.executeUpdate(
            "DELETE FROM user_sessions WHERE is_guest = true AND last_active < ${'$'}cutoffUnix"
        )
        
        println("Pruning completed. Total records removed: ${'$'}deletedCount sessions.")
        client.close()
    }
}
                """.trimIndent(),
                envVars = mapOf("DB_DSN" to "postgresql://db.infinity.local:5432/sessions", "AUTO_PRUNE" to "true"),
                status = "Active",
                invocations = 84,
                errors = 0,
                avgDurationMs = 920
            ),
            CloudFunction(
                id = "fn_queue_processor",
                name = "paymentQueueListener",
                language = "Kotlin",
                triggerType = "Queue Message",
                triggerConfig = "order-intake-queue",
                code = """
package com.infinity.queue

import com.infinity.queue.QueueMessage
import com.infinity.services.OrderService

class PaymentQueueListener {
    fun handle(message: QueueMessage) {
        println("Received queue message ID: ${'$'}{message.id}")
        val orderId = message.attributes["orderId"]
        
        if (orderId == null) {
            println("ERROR: Missing 'orderId' attribute. Poison queue dispatching.")
            message.nack() // Negative ACK
            return
        }
        
        println("Processing intake for order ID: ${'$'}orderId")
        val success = OrderService.fulfillOrder(orderId)
        
        if (success) {
            println("Order fulfilled successfully. Sending ACK.")
            message.ack()
        } else {
            println("Fulfillment failed. Retrying in backing queue broker.")
            message.nack()
        }
    }
}
                """.trimIndent(),
                envVars = mapOf("BROKER_ADDRESS" to "amqp://mq.infinity.local", "RETRIES" to "3"),
                status = "Active",
                invocations = 145020,
                errors = 148,
                avgDurationMs = 42
            )
        )
    }

    var selectedFunctionId by remember { mutableStateOf(deployedFunctions.first().id) }
    val selectedFunction = deployedFunctions.find { it.id == selectedFunctionId } ?: deployedFunctions.first()

    // Dashboard Statistics Counters
    var totalInvocations by remember { mutableStateOf(178200) }
    var activeInstancesCount by remember { mutableStateOf(14) }
    var runningAveragesDuration by remember { mutableStateOf(132) }
    var totalServerlessErrors by remember { mutableStateOf(207) }

    // Simulation Background Task to keep background traffic running
    LaunchedEffect(state.trafficLoad) {
        while (true) {
            delay(1800 + Random.nextLong(1500))
            val loadMultiplier = (1 + (state.trafficLoad * 8)).toInt()
            totalInvocations += loadMultiplier
            
            // Randomly trigger background executions to increase stats
            if (Random.nextFloat() > 0.4f) {
                val randIndex = Random.nextInt(deployedFunctions.size)
                val targetFn = deployedFunctions[randIndex]
                targetFn.invocations += loadMultiplier
                if (Random.nextFloat() > 0.98f) {
                    targetFn.errors++
                    totalServerlessErrors++
                    state.addLog("[FUNCTIONS] Error logged on background invocation of '${targetFn.name}': Error code 500.")
                }
                
                if (Random.nextFloat() > 0.9f) {
                    state.addLog("[FUNCTIONS] Triggered background execution for function '${targetFn.name}' via ${targetFn.triggerType}.")
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .testTag("cloud_functions_designer_screen"),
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
                            text = "INFINITY CLOUD FUNCTIONS",
                            color = Color(0xFF38BDF8),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Serverless Functions Engine (FaaS)",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Zero-overhead serverless execution platform. Auto-scales from 0 to 10k instances with instantaneous reactive triggering.",
                            color = Color(0xFF94A3B8),
                            fontSize = 9.sp,
                            lineHeight = 12.sp
                        )
                    }
                    
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Serverless Functions Icon",
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        // Functions Subtabs Navigation
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFD0BCFF))
            ) {
                Column(modifier = Modifier.padding(6.dp)) {
                    Text(
                        text = "SERVERLESS PLATFORM PANELS",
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
                            Triple("editor", "Code Playground & Runner", Icons.Default.Code),
                            Triple("deploy", "Deploy Function", Icons.Default.CloudUpload),
                            Triple("secrets", "Runtimes & Env Secrets", Icons.Default.Key)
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

        // Screen selection
        item {
            AnimatedContent(
                targetState = activeSubTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
                },
                label = "functions_panels"
            ) { targetTab ->
                when (targetTab) {
                    "dashboard" -> FunctionsDashboardPanel(
                        totalInvocations = totalInvocations,
                        activeInstances = activeInstancesCount,
                        avgDuration = runningAveragesDuration,
                        totalErrors = totalServerlessErrors,
                        functionsList = deployedFunctions,
                        selectedFnId = selectedFunctionId,
                        onSelectFn = { selectedFunctionId = it; activeSubTab = "editor" },
                        trafficLoad = state.trafficLoad
                    )
                    "editor" -> FunctionsPlaygroundPanel(
                        selectedFunction = selectedFunction,
                        deployedFunctions = deployedFunctions,
                        onFunctionChange = { selectedFunctionId = it },
                        onSaveCode = { updatedCode ->
                            selectedFunction.code = updatedCode
                            state.addLog("[FUNCTIONS] Updated live code source for '${selectedFunction.name}'.")
                        },
                        state = state
                    )
                    "deploy" -> DeployFunctionForm(
                        onDeploy = { newFn ->
                            deployedFunctions.add(newFn)
                            selectedFunctionId = newFn.id
                            activeSubTab = "editor"
                            state.addLog("[DEPLOY] Serverless orchestrator initiated provisioning container for lambda: '${newFn.name}'.")
                        }
                    )
                    "secrets" -> GlobalSecretsConfigPanel(state = state)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

// 1. FUNCTIONS DASHBOARD PANEL
@Composable
fun FunctionsDashboardPanel(
    totalInvocations: Int,
    activeInstances: Int,
    avgDuration: Int,
    totalErrors: Int,
    functionsList: List<CloudFunction>,
    selectedFnId: String,
    onSelectFn: (String) -> Unit,
    trafficLoad: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // High level stats card grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FunctionsMetricCard(
                title = "TOTAL INVOCATIONS",
                value = String.format("%,d", totalInvocations),
                icon = Icons.Default.TrendingUp,
                color = Color(0xFF6750A4),
                modifier = Modifier.weight(1f)
            )
            FunctionsMetricCard(
                title = "ACTIVE RUNTIME PODS",
                value = "$activeInstances pods",
                subtitle = "Auto-scaled on KEDA",
                icon = Icons.Default.Dns,
                color = Color(0xFF0D9488),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FunctionsMetricCard(
                title = "AVG EXECUTION LATENCY",
                value = "$avgDuration ms",
                subtitle = "Warm start average: 8ms",
                icon = Icons.Default.Timer,
                color = Color(0xFF0284C7),
                modifier = Modifier.weight(1f)
            )
            FunctionsMetricCard(
                title = "PLATFORM ERROR RATE",
                value = String.format("%.2f%%", (totalErrors.toFloat() / totalInvocations.toFloat()) * 100f),
                subtitle = "$totalErrors invocation fails",
                icon = Icons.Default.ReportProblem,
                color = if (totalErrors > 500) Color(0xFFEF4444) else Color(0xFFF59E0B),
                modifier = Modifier.weight(1f)
            )
        }

        // Live Performance Chart (Invocations over Time)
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
                            text = "CLUSTER INVOCATIONS THROUGHTPUT (REQ/SEC)",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Serverless edge node clusters auto-scaling dynamically. Current traffic load: ${(trafficLoad * 100).toInt()}%",
                            fontSize = 8.sp,
                            color = Color.Gray
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFE0F2FE))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "200 OK FEED",
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0369A1)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Beautiful custom canvas telemetry graph
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(85.dp)
                ) {
                    val progressTransition = rememberInfiniteTransition("lambda_pulse")
                    val pulseFactor by progressTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(3500, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "pulse"
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height

                        // Draw dotted horizontal grid lines
                        val dottedStroke = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                        for (i in 1..3) {
                            val y = height * (i / 4f)
                            drawLine(
                                color = Color(0xFFE2E8F0),
                                start = Offset(0f, y),
                                end = Offset(width, y),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
                            )
                        }

                        // Plotting points with some high-density traffic curves
                        val points = listOf(0.12f, 0.35f, 0.28f, 0.65f, 0.42f, 0.78f, 0.52f, 0.89f, 0.64f, 0.95f)
                        val stepX = width / (points.size - 1)
                        val path = androidx.compose.ui.graphics.Path()

                        for (i in points.indices) {
                            val dynamicFluctuation = points[i] * (0.5f + trafficLoad * 0.5f)
                            val x = i * stepX
                            val y = height - (dynamicFluctuation * height * 0.75f) - (height * 0.1f)
                            if (i == 0) {
                                path.moveTo(x, y)
                            } else {
                                val prevX = (i - 1) * stepX
                                val prevY = height - (points[i - 1] * (0.5f + trafficLoad * 0.5f) * height * 0.75f) - (height * 0.1f)
                                val controlX = (prevX + x) / 2f
                                path.quadraticTo(prevX, prevY, controlX, y)
                                path.lineTo(x, y)
                            }
                        }

                        // Draw path stroke with gradient
                        drawPath(
                            path = path,
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF3B82F6), Color(0xFF10B981), Color(0xFFF59E0B))
                            ),
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Draw gradient fill area
                        val fillPath = androidx.compose.ui.graphics.Path().apply {
                            addPath(path)
                            lineTo(width, height)
                            lineTo(0f, height)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x223B82F6), Color(0x003B82F6))
                            )
                        )

                        // Pulse dot on latest item
                        val lastIndex = points.size - 1
                        val pulseX = lastIndex * stepX
                        val pulseY = height - (points[lastIndex] * (0.5f + trafficLoad * 0.5f) * height * 0.75f) - (height * 0.1f)
                        drawCircle(
                            color = Color(0xFF10B981),
                            radius = (4f + 3f * Math.sin(pulseFactor.toDouble() * 2 * Math.PI).toFloat()).dp.toPx(),
                            center = Offset(pulseX, pulseY)
                        )
                    }
                }
            }
        }

        // Deployed Functions List Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE6E1E5)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "DEPLOYED SERVERLESS FUNCTIONS",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    functionsList.forEach { function ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                .clickable { onSelectFn(function.id) }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1.5f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Language Badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (function.language == "Kotlin") Color(0xFFE0F2FE) else Color(0xFFFEF3C7)
                                        )
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (function.language == "Kotlin") "KT" else "JS",
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (function.language == "Kotlin") Color(0xFF0369A1) else Color(0xFFB45309)
                                    )
                                }

                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = function.name,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E293B)
                                        )
                                        
                                        // Trigger small badge
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFFF1F5F9))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = function.triggerType,
                                                fontSize = 6.5.sp,
                                                color = Color(0xFF64748B),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(1.dp))
                                    Text(
                                        text = "Trigger config: ${function.triggerConfig}",
                                        fontSize = 8.sp,
                                        color = Color(0xFF64748B),
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            // Performance Stats Column
                            Row(
                                modifier = Modifier.weight(1.2f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Invocations",
                                        fontSize = 7.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                    Text(
                                        text = String.format("%,d", function.invocations),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E293B)
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(0.8f)) {
                                    Text(
                                        text = "Avg Latency",
                                        fontSize = 7.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                    Text(
                                        text = "${function.avgDurationMs}ms",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0284C7)
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(0.8f)) {
                                    Text(
                                        text = "Fails",
                                        fontSize = 7.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                    Text(
                                        text = "${function.errors}",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (function.errors > 0) Color(0xFFEF4444) else Color(0xFF10B981)
                                    )
                                }
                            }

                            // Arrow details
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Edit Function Code",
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

// 2. CODE PLAYGROUND & SIMULATOR PANEL
@Composable
fun FunctionsPlaygroundPanel(
    selectedFunction: CloudFunction,
    deployedFunctions: List<CloudFunction>,
    onFunctionChange: (String) -> Unit,
    onSaveCode: (String) -> Unit,
    state: InfinityState
) {
    var editedCode by remember(selectedFunction.id) { mutableStateOf(selectedFunction.code) }
    val scope = rememberCoroutineScope()
    
    // Test execution inputs depending on selected trigger type
    var httpMethod by remember { mutableStateOf("POST") }
    var testPayload by remember { mutableStateOf("{\n  \"id\": \"evt_test_778\",\n  \"amount\": 8500,\n  \"currency\": \"usd\",\n  \"type\": \"payment_intent.succeeded\"\n}") }
    var dbPath by remember { mutableStateOf("users/usr_98a2") }
    var dbOperation by remember { mutableStateOf("INSERT") }
    var dbWritePayload by remember { mutableStateOf("{\n  \"displayName\": \"John Doe\",\n  \"avatarUrl\": \"https://infinity.storage/avatars/user98.png\"\n}") }
    
    var authEmail by remember { mutableStateOf("developer@infinity.cloud") }
    var authName by remember { mutableStateOf("Cloud Guru") }
    
    var cronPattern by remember { mutableStateOf("0 2 * * *") }
    var queueMessageBody by remember { mutableStateOf("{\n  \"orderId\": \"ord_a98f12\",\n  \"itemsCount\": 3,\n  \"userIp\": \"128.0.0.1\"\n}") }

    // Runner states
    var isExecuting by remember { mutableStateOf(false) }
    val consoleLogs = remember { mutableStateListOf<String>() }
    var executionStats by remember { mutableStateOf<Triple<Int, Int, String>?>(null) } // Duration, Memory, Status

    // Auto update edited code if function selection changes
    LaunchedEffect(selectedFunction.id) {
        // Set sample payload according to trigger type
        when (selectedFunction.triggerType) {
            "HTTP Request" -> {
                testPayload = "{\n  \"id\": \"evt_test_778\",\n  \"amount\": 8500,\n  \"currency\": \"usd\",\n  \"type\": \"payment_intent.succeeded\"\n}"
            }
            "Database Event" -> {
                dbPath = "users/usr_8820"
                dbWritePayload = "{\n  \"displayName\": \"Alex River\",\n  \"avatarUrl\": \"https://infinity.storage/avatars/avatar882.png\"\n}"
            }
            "Authentication Event" -> {
                authEmail = "alex.river@infinity.cloud"
                authName = "Alex River"
            }
            "Schedule (Cron)" -> {
                cronPattern = selectedFunction.triggerConfig
            }
            "Queue Message" -> {
                queueMessageBody = "{\n  \"orderId\": \"ord_b9f872\",\n  \"itemsCount\": 2,\n  \"userIp\": \"198.162.2.4\"\n}"
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Function Selector & Metadata Header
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
                            text = "ACTIVE WORKSPACE",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = selectedFunction.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFE2E8F0))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = selectedFunction.language.uppercase(),
                                    fontSize = 7.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF475569)
                                )
                            }
                        }
                    }

                    // Dropdown simulation (Simple LazyRow selection tabs)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.widthIn(max = 160.dp)
                    ) {
                        items(deployedFunctions) { fn ->
                            val isSelected = fn.id == selectedFunction.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) Color(0xFFEADDFF) else Color(0xFFF1F5F9))
                                    .border(1.dp, if (isSelected) Color(0xFF6750A4) else Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
                                    .clickable { onFunctionChange(fn.id) }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = fn.name,
                                    fontSize = 8.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color(0xFF21005D) else Color(0xFF475569)
                                )
                            }
                        }
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFE2E8F0))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (selectedFunction.triggerType) {
                                "HTTP Request" -> Icons.Default.Http
                                "Database Event" -> Icons.Default.Storage
                                "Authentication Event" -> Icons.Default.Security
                                "Schedule (Cron)" -> Icons.Default.Schedule
                                else -> Icons.Default.SwapCalls
                            },
                            contentDescription = "Trigger Icon",
                            tint = Color(0xFF6750A4),
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = "TRIGGER PATH / CONFLICT REGION",
                                fontSize = 7.sp,
                                color = Color(0xFF64748B)
                            )
                            Text(
                                text = "${selectedFunction.triggerType}: ${selectedFunction.triggerConfig}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF334155),
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Button(
                        onClick = { onSaveCode(editedCode) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = "Save Code", modifier = Modifier.size(12.dp))
                            Text("SAVE SOURCE", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Interactive Code Editor Window
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Column {
                // Header of editor
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Colored windows circles
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFF59E0B)))
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF10B981)))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${selectedFunction.name}.${if (selectedFunction.language == "Kotlin") "kt" else "js"}",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8),
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Text(
                        text = "UTF-8 • Tab Size: 4 spaces",
                        fontSize = 7.5.sp,
                        color = Color(0xFF475569),
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Interactive text editor (SelectionContainer + Basic OutlinedTextField without border/background)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(Color(0xFF0F172A))
                ) {
                    OutlinedTextField(
                        value = editedCode,
                        onValueChange = { editedCode = it },
                        textStyle = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            color = Color(0xFFE2E8F0),
                            lineHeight = 13.sp
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    )
                }
            }
        }

        // Trigger Payload Customizer Sandbox & Execution Trigger
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "EMULATE RUNTIME INVOCATION SANDBOX",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Provide mock payloads to test execution behaviors, console log assertions, and scaling triggers.",
                    fontSize = 8.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Custom form inputs depending on the trigger type of selected function
                when (selectedFunction.triggerType) {
                    "HTTP Request" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Method Selection Row
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("GET", "POST", "PUT").forEach { method ->
                                        val isSelected = httpMethod == method
                                        Button(
                                            onClick = { httpMethod = method },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isSelected) Color(0xFF6750A4) else Color(0xFFF1F5F9),
                                                contentColor = if (isSelected) Color.White else Color(0xFF475569)
                                            ),
                                            contentPadding = PaddingValues(horizontal = 6.dp),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier
                                                .height(26.dp)
                                                .weight(1f)
                                        ) {
                                            Text(method, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = selectedFunction.triggerConfig,
                                    onValueChange = {},
                                    readOnly = true,
                                    textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                                    modifier = Modifier
                                        .weight(1.5f)
                                        .height(38.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            OutlinedTextField(
                                value = testPayload,
                                onValueChange = { testPayload = it },
                                label = { Text("HTTP Request JSON Body", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 8.5.sp, fontFamily = FontFamily.Monospace),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                            )
                        }
                    }

                    "Database Event" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = dbPath,
                                    onValueChange = { dbPath = it },
                                    label = { Text("Database Node Path", fontSize = 8.sp) },
                                    textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                                    modifier = Modifier
                                        .weight(1.5f)
                                        .height(44.dp)
                                )

                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("INSERT", "UPDATE").forEach { op ->
                                        val isSelected = dbOperation == op
                                        Button(
                                            onClick = { dbOperation = op },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isSelected) Color(0xFF0D9488) else Color(0xFFF1F5F9),
                                                contentColor = if (isSelected) Color.White else Color(0xFF475569)
                                            ),
                                            contentPadding = PaddingValues(horizontal = 4.dp),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier
                                                .height(26.dp)
                                                .weight(1f)
                                        ) {
                                            Text(op, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            OutlinedTextField(
                                value = dbWritePayload,
                                onValueChange = { dbWritePayload = it },
                                label = { Text("Database After Document State (JSON)", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 8.5.sp, fontFamily = FontFamily.Monospace),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                            )
                        }
                    }

                    "Authentication Event" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    value = authName,
                                    onValueChange = { authName = it },
                                    label = { Text("User Display Name", fontSize = 8.sp) },
                                    textStyle = TextStyle(fontSize = 9.sp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                )
                                OutlinedTextField(
                                    value = authEmail,
                                    onValueChange = { authEmail = it },
                                    label = { Text("User Email Address", fontSize = 8.sp) },
                                    textStyle = TextStyle(fontSize = 9.sp),
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(44.dp)
                                )
                            }
                            Text(
                                text = "Simulates registration. The function fires in Node.js/JVM runtime environment in background and passes client claims in context claims.",
                                fontSize = 7.5.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    "Schedule (Cron)" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedTextField(
                                value = cronPattern,
                                onValueChange = { cronPattern = it },
                                label = { Text("Cron Interval Expression", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            )
                            Text(
                                text = "A cron scheduler event injects general context metadata to verify the timestamp cutoff and trigger janitor tasks.",
                                fontSize = 7.5.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    "Queue Message" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedTextField(
                                value = queueMessageBody,
                                onValueChange = { queueMessageBody = it },
                                label = { Text("Message Broker Payload (JSON)", fontSize = 8.sp) },
                                textStyle = TextStyle(fontSize = 8.5.sp, fontFamily = FontFamily.Monospace),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // TRIGGER BUTTON
                Button(
                    onClick = {
                        isExecuting = true
                        consoleLogs.clear()
                        executionStats = null
                        
                        scope.launch {
                            consoleLogs.add("[INFRA] Initializing microservice runtime sandbox container...")
                            delay(400)
                            
                            val isColdStart = Random.nextFloat() > 0.4f
                            val coldStartStr = if (isColdStart) "Cold start penalty applied (microvm boot): +120ms\n" else ""
                            if (isColdStart) {
                                consoleLogs.add("[INFRA] Cold Start: Creating a secure Firecracker microVM instance.")
                                delay(300)
                            }
                            
                            consoleLogs.add("[INFRA] Fetching encrypted environment variables (process.env)...")
                            delay(150)
                            consoleLogs.add("[RUN] Injecting custom variables and bootstrapping ${selectedFunction.language} dependencies.")
                            delay(200)

                            when (selectedFunction.triggerType) {
                                "HTTP Request" -> {
                                    consoleLogs.add("[LOG] processing inbound HTTP request: $httpMethod ${selectedFunction.triggerConfig}")
                                    delay(200)
                                    consoleLogs.add("[LOG] request body parsed successfully.")
                                    if (testPayload.contains("payment_intent.succeeded")) {
                                        consoleLogs.add("[LOG] Verified event type: payment_intent.succeeded")
                                        consoleLogs.add("[LOG] Updating relational wide-column cluster to completed.")
                                        consoleLogs.add("[SUCCESS] Inbound Stripe webhook validated and stored.")
                                    } else {
                                        consoleLogs.add("[LOG] Generic payload processed.")
                                    }
                                }
                                "Database Event" -> {
                                    consoleLogs.add("[LOG] Database listener active. Intercepted event on document path: $dbPath")
                                    delay(250)
                                    if (dbWritePayload.contains("avatarUrl")) {
                                        consoleLogs.add("[LOG] Detected write to key: avatarUrl")
                                        consoleLogs.add("[LOG] Spawning asynchronous thumbnail compression worker.")
                                        consoleLogs.add("[LOG] Target: 128x128 crop, upload to bucket 'thumbnails/'.")
                                        consoleLogs.add("[SUCCESS] Thumbnail successfully saved.")
                                    } else {
                                        consoleLogs.add("[WARN] 'avatarUrl' missing. Exited execution early.")
                                    }
                                }
                                "Authentication Event" -> {
                                    consoleLogs.add("[LOG] Trigger: Authentication signup intercepted.")
                                    delay(180)
                                    consoleLogs.add("[LOG] Target Email: $authEmail, Name: $authName")
                                    consoleLogs.add("[LOG] Dispatched SMTP payload envelope over Mailgun SMTP Proxy.")
                                    consoleLogs.add("[SUCCESS] User registration flow executed. Invitation queued.")
                                }
                                "Schedule (Cron)" -> {
                                    consoleLogs.add("[LOG] Scheduler tick captured at instant: ${System.currentTimeMillis()}")
                                    delay(300)
                                    consoleLogs.add("[LOG] Pruning outdated web session tokens older than 30 days...")
                                    consoleLogs.add("[SUCCESS] Cleaned up guest indexes. Reclaiming database shard space.")
                                }
                                "Queue Message" -> {
                                    consoleLogs.add("[LOG] Message read from Queue Broker: order-intake-queue")
                                    delay(200)
                                    if (queueMessageBody.contains("orderId")) {
                                        consoleLogs.add("[LOG] Acknowledging message. Sending ACK frame.")
                                        consoleLogs.add("[SUCCESS] Queue processed. Order saved to inventory stream.")
                                    } else {
                                        consoleLogs.add("[ERROR] Missing required properties in packet payload.")
                                        consoleLogs.add("[LOG] Rejected message. Sending NACK frame for poison dead-lettering.")
                                    }
                                }
                            }

                            delay(200)
                            val finalDuration = selectedFunction.avgDurationMs + if (isColdStart) 120 else Random.nextInt(-10, 15)
                            val finalMemory = Random.nextInt(48, 88)
                            
                            isExecuting = false
                            executionStats = Triple(
                                finalDuration,
                                finalMemory,
                                if (consoleLogs.any { it.contains("ERROR") }) "500 Internal Error" else "200 OK"
                            )

                            // Save statistics inside the function list
                            selectedFunction.invocations++
                            if (consoleLogs.any { it.contains("ERROR") }) {
                                selectedFunction.errors++
                            }

                            state.addLog("[SANDBOX] Manual simulation run completed for '${selectedFunction.name}'. Status: ${executionStats?.third}")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isExecuting
                ) {
                    if (isExecuting) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("EXECUTING RUNTIME MicroVM...", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Run", modifier = Modifier.size(14.dp))
                            Text("RUN TEST INVOCATION NOW", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Live Logs Console Terminal Terminal Output
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CONSOLE TERMINAL & EXECUTION RESULTS",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF1F5F9),
                        fontFamily = FontFamily.Monospace
                    )
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF1E293B))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "STDOUT",
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8),
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                SelectionContainer {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF020617))
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (consoleLogs.isEmpty()) {
                            Text(
                                text = "Idle. Click 'RUN TEST INVOCATION NOW' to trigger simulated function container execution.",
                                color = Color(0xFF475569),
                                fontSize = 8.5.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            consoleLogs.forEach { log ->
                                val color = when {
                                    log.contains("[SUCCESS]") -> Color(0xFF10B981)
                                    log.contains("[ERROR]") -> Color(0xFFEF4444)
                                    log.contains("[INFRA]") -> Color(0xFF38BDF8)
                                    log.contains("[WARN]") -> Color(0xFFF59E0B)
                                    else -> Color(0xFFCBD5E1)
                                }
                                Text(
                                    text = log,
                                    color = color,
                                    fontSize = 8.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 11.sp
                                )
                            }
                        }

                        // Render Stats if completed
                        executionStats?.let { stats ->
                            Divider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFF1E293B))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Status: ${stats.third}",
                                    color = if (stats.third == "200 OK") Color(0xFF10B981) else Color(0xFFEF4444),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "Duration: ${stats.first}ms  |  Memory: ${stats.second}MB / 256MB",
                                    color = Color(0xFF94A3B8),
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
}

// 3. DEPLOY NEW FUNCTION SCREEN
@Composable
fun DeployFunctionForm(
    onDeploy: (CloudFunction) -> Unit
) {
    var nameInput by remember { mutableStateOf("stripeWebhookHandler") }
    var languageInput by remember { mutableStateOf("JavaScript") }
    var triggerTypeInput by remember { mutableStateOf("HTTP Request") }
    var triggerConfigInput by remember { mutableStateOf("POST /webhooks/stripe-payouts") }
    var memoryInput by remember { mutableStateOf("256 MB") }

    // Generates pre-populated code template based on inputs
    val generatedCodeTemplate = remember(languageInput, triggerTypeInput, nameInput) {
        if (languageInput == "JavaScript") {
            when (triggerTypeInput) {
                "HTTP Request" -> """
// Node.js 20 HTTP trigger for $nameInput
exports.handler = async (req, res) => {
    console.log("HTTP Trigger $nameInput active.");
    
    if (req.method === 'POST') {
        const body = req.body;
        console.log("Inbound payload: ", JSON.stringify(body));
        return res.status(200).json({ success: true, received: true });
    }
    
    return res.status(200).send("Hello from Infinity serverless!");
};
                """.trimIndent()
                "Database Event" -> """
// Node.js 20 DB event trigger for $nameInput
exports.handler = async (change, context) => {
    const documentId = context.params.id;
    console.log("DB entry changed: " + documentId);
    
    const beforeData = change.before.data();
    const afterData = change.after.data();
    
    console.log("Before: ", JSON.stringify(beforeData));
    console.log("After: ", JSON.stringify(afterData));
};
                """.trimIndent()
                "Authentication Event" -> """
// Node.js 20 Auth register trigger for $nameInput
exports.handler = async (user, context) => {
    console.log("User accounts signup event captured.");
    console.log("Email address: " + user.email);
    console.log("User UID: " + user.uid);
};
                """.trimIndent()
                "Schedule (Cron)" -> """
// Node.js 20 Cron Scheduler for $nameInput
exports.handler = async (context) => {
    console.log("Cron ticker initiated. Target rule: " + context.rule);
    console.log("Executing session garbage collector sweeping...");
};
                """.trimIndent()
                else -> """
// Node.js 20 Queue broker trigger for $nameInput
exports.handler = async (message, context) => {
    console.log("Queue packet read. Message ID: " + message.id);
    const body = message.json;
    console.log("Parsing data body: " + JSON.stringify(body));
};
                """.trimIndent()
            }
        } else {
            // Kotlin
            when (triggerTypeInput) {
                "HTTP Request" -> """
package com.infinity.functions

import com.infinity.http.HttpRequest
import com.infinity.http.HttpResponse

class $nameInput {
    fun handle(request: HttpRequest): HttpResponse {
        println("Kotlin HTTP request received to routing: ${'$'}{request.path}")
        
        return HttpResponse(
            statusCode = 200,
            headers = mapOf("Content-Type" to "application/json"),
            body = "{\"status\": \"active\", \"service\": \"$nameInput\"}"
        )
    }
}
                """.trimIndent()
                "Database Event" -> """
package com.infinity.functions

import com.infinity.database.DbEvent
import com.infinity.database.Context

class $nameInput {
    fun handle(event: DbEvent, context: Context) {
        val documentPath = event.documentPath
        println("Kotlin database write captured at path: ${'$'}documentPath")
        println("Operation classification: ${'$'}{event.operationType}")
    }
}
                """.trimIndent()
                "Authentication Event" -> """
package com.infinity.functions

import com.infinity.auth.AuthEvent
import com.infinity.auth.Context

class $nameInput {
    fun handle(event: AuthEvent, context: Context) {
        val user = event.user
        println("Kotlin registration signup captured for: ${'$'}{user.email}")
    }
}
                """.trimIndent()
                "Schedule (Cron)" -> """
package com.infinity.functions

import com.infinity.scheduler.CronEvent

class $nameInput {
    fun handle(event: CronEvent) {
        println("Kotlin cron runner triggered. Expiry sweeping initiated.")
    }
}
                """.trimIndent()
                else -> """
package com.infinity.queue

import com.infinity.queue.QueueMessage

class $nameInput {
    fun handle(message: QueueMessage) {
        println("Kotlin Queue listener active. Read payload envelope ID: ${'$'}{message.id}")
        message.ack()
    }
}
                """.trimIndent()
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "DEPLOY NEW MICRO-LAMBDA FUNCTION",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Define the triggers, runtime languages, and specifications. The cluster orchestrator dynamically provisions serverless pods.",
                fontSize = 8.sp,
                color = Color.Gray
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Function Name", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 10.sp),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.5f)
                        .height(48.dp)
                )

                // Language Choice
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("JavaScript", "Kotlin").forEach { lang ->
                        val isSelected = languageInput == lang
                        Button(
                            onClick = { languageInput = lang },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) Color(0xFF6750A4) else Color(0xFFF1F5F9),
                                contentColor = if (isSelected) Color.White else Color(0xFF475569)
                            ),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .height(28.dp)
                                .weight(1f)
                        ) {
                            Text(lang, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Trigger Type dropdown simulation
            Column {
                Text("TRIGGERING ACTION / EVENT", fontSize = 7.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(listOf("HTTP Request", "Database Event", "Authentication Event", "Schedule (Cron)", "Queue Message")) { trig ->
                        val isSelected = triggerTypeInput == trig
                        Button(
                            onClick = {
                                triggerTypeInput = trig
                                // Set sensible default config path
                                triggerConfigInput = when (trig) {
                                    "HTTP Request" -> "POST /api/v1/endpoints"
                                    "Database Event" -> "orders/{orderId}/onWrite"
                                    "Authentication Event" -> "onUserCreated"
                                    "Schedule (Cron)" -> "*/15 * * * *"
                                    else -> "order-fulfillment-queue"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) Color(0xFF0D9488) else Color(0xFFF1F5F9),
                                contentColor = if (isSelected) Color.White else Color(0xFF475569)
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Text(trig, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = triggerConfigInput,
                    onValueChange = { triggerConfigInput = it },
                    label = { Text("Trigger Rule Config", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.5f)
                        .height(48.dp)
                )

                OutlinedTextField(
                    value = memoryInput,
                    onValueChange = { memoryInput = it },
                    label = { Text("Allocated RAM", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 9.sp),
                    singleLine = true,
                    modifier = Modifier
                        .weight(0.8f)
                        .height(48.dp)
                )
            }

            // Small code preview box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A))
                    .padding(6.dp)
            ) {
                Text(
                    text = "AUTO-GENERATED RUNTIME TEMPLATE CODE:",
                    fontSize = 7.5.sp,
                    color = Color(0xFF94A3B8),
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = generatedCodeTemplate.take(150) + "...\n// [And more boilerplate rules generated...]",
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFCBD5E1),
                    lineHeight = 11.sp
                )
            }

            Button(
                onClick = {
                    val newFn = CloudFunction(
                        id = "fn_" + nameInput.lowercase(),
                        name = nameInput,
                        language = languageInput,
                        triggerType = triggerTypeInput,
                        triggerConfig = triggerConfigInput,
                        code = generatedCodeTemplate,
                        envVars = mapOf("NODE_ENV" to "production", "MEMORY_LIMIT" to memoryInput),
                        status = "Active",
                        invocations = 0,
                        errors = 0,
                        avgDurationMs = if (languageInput == "Kotlin") 180 else 75
                    )
                    onDeploy(newFn)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("PROVISION & DEPLOY FUNCTION NOW", fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 4. GLOBALS RUNTIMES & SECRET INGREDIENTS PANEL
@Composable
fun GlobalSecretsConfigPanel(
    state: InfinityState
) {
    val scope = rememberCoroutineScope()
    var dbSecret by remember { mutableStateOf("jdbc:postgresql://postgres.infinity:5432/main?ssl=true") }
    var stripeKeySecret by remember { mutableStateOf("sk_live_51PszA7HB28HLa...") }
    var geminiKeySecret by remember { mutableStateOf("AIzaSyB_90uA1Z...") }
    var mailSecret by remember { mutableStateOf("key-738ba9d328...") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "GLOBAL ENVIRONMENT VARIABLE ENVELOPS",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "These keys are securely encrypted at rest inside Vault Cluster shards and injected directly into micro-runtime lambdas on cold startup.",
                fontSize = 8.sp,
                color = Color.Gray
            )

            Divider(color = Color(0xFFE2E8F0))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = dbSecret,
                    onValueChange = { dbSecret = it },
                    label = { Text("DATABASE_DSN_SECRET", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                )

                OutlinedTextField(
                    value = stripeKeySecret,
                    onValueChange = { stripeKeySecret = it },
                    label = { Text("STRIPE_SECRET_KEY", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                )

                OutlinedTextField(
                    value = geminiKeySecret,
                    onValueChange = { geminiKeySecret = it },
                    label = { Text("GEMINI_API_KEY", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                )

                OutlinedTextField(
                    value = mailSecret,
                    onValueChange = { mailSecret = it },
                    label = { Text("MAILGUN_API_KEY", fontSize = 8.sp) },
                    textStyle = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                )
            }

            Button(
                onClick = {
                    scope.launch {
                        state.addLog("[VAULT] Successfully synced and encrypted global system environment variables.")
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("SYNC VAULT SECRETS ENVELOPE", fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Custom reusable Metric Card styled specifically for Serverless Functions
@Composable
fun FunctionsMetricCard(
    title: String,
    value: String,
    subtitle: String? = null,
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
                
                subtitle?.let {
                    Text(
                        text = it,
                        fontSize = 7.5.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }
        }
    }
}

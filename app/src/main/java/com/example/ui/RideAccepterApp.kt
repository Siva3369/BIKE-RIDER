@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LogEntryEntity
import com.example.data.RideHistoryEntity
import com.example.data.RideRequest
import com.example.data.SettingsEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RideAccepterApp(viewModel: RideAccepterViewModel) {
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val rideHistory by viewModel.rideHistory.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val currentRide by viewModel.currentRide.collectAsStateWithLifecycle()
    val currentReport by viewModel.currentReport.collectAsStateWithLifecycle()
    val isSimulatingAutomatically by viewModel.isSimulatingAutomatically.collectAsStateWithLifecycle()
    val acceptingCountdown by viewModel.acceptingCountdown.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DirectionsCar,
                            contentDescription = "Car Icon",
                            tint = NeonGreen
                        )
                        Text(
                            text = "RIDE ACCEPTER",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 20.sp
                        )
                    }
                },
                actions = {
                    // Active badge
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (settings.isEnabled) NeonGreen.copy(alpha = 0.2f) else SlateMuted)
                            .border(
                                width = 1.dp,
                                color = if (settings.isEnabled) NeonGreen else TextMuted,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (settings.isEnabled) {
                                PulseGreenDot()
                                Text(
                                    text = "ACTIVE",
                                    color = NeonGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(TextMuted)
                                )
                                Text(
                                    text = "OFFLINE",
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SlateDark,
                    titleContentColor = TextLight
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SlateDark,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.WifiTethering,
                            contentDescription = "Monitor"
                        )
                    },
                    label = { Text("Monitor", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TextDark,
                        selectedTextColor = NeonGreen,
                        indicatorColor = NeonGreen,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("nav_tab_monitor")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Filters"
                        )
                    },
                    label = { Text("Filters", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TextDark,
                        selectedTextColor = NeonGreen,
                        indicatorColor = NeonGreen,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("nav_tab_filters")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = "History"
                        )
                    },
                    label = { Text("History", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TextDark,
                        selectedTextColor = NeonGreen,
                        indicatorColor = NeonGreen,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("nav_tab_history")
                )
            }
        },
        containerColor = SlateDark
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> MonitorTab(
                    settings = settings,
                    stats = stats,
                    currentRide = currentRide,
                    currentReport = currentReport,
                    isSimulating = isSimulatingAutomatically,
                    countdown = acceptingCountdown,
                    logs = logs,
                    onToggleMaster = { viewModel.toggleMasterSwitch(it) },
                    onToggleAutoSim = { viewModel.toggleAutoSimulation(it) },
                    onForceSim = { viewModel.triggerManualSimulation() },
                    onAccept = { viewModel.acceptRide(it, wasAutoAccepted = false) },
                    onDecline = { viewModel.declineRide(it) },
                    onClearLogs = { viewModel.clearAllLogs() }
                )
                1 -> FiltersTab(
                    settings = settings,
                    onSave = { viewModel.saveSettings(it) }
                )
                2 -> HistoryTab(
                    history = rideHistory,
                    stats = stats,
                    onClearHistory = { viewModel.clearStatsAndHistory() }
                )
            }
        }
    }
}

@Composable
fun PulseGreenDot() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(NeonGreen.copy(alpha = alpha))
            .border(1.dp, NeonGreen, CircleShape)
    )
}

// --- MONITOR TAB ---
@Composable
fun MonitorTab(
    settings: SettingsEntity,
    stats: DashboardStats,
    currentRide: RideRequest?,
    currentReport: FilterReport?,
    isSimulating: Boolean,
    countdown: Int?,
    logs: List<LogEntryEntity>,
    onToggleMaster: (Boolean) -> Unit,
    onToggleAutoSim: (Boolean) -> Unit,
    onForceSim: () -> Unit,
    onAccept: (RideRequest) -> Unit,
    onDecline: (RideRequest) -> Unit,
    onClearLogs: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Master Activation Switch Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (settings.isEnabled) "AUTO-ACCEPTOR ONLINE" else "AUTO-ACCEPTOR OFFLINE",
                        color = if (settings.isEnabled) NeonGreen else TextLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = if (settings.isEnabled) "Monitoring device screen for Indian dispatches..." else "Passive background screening offline.",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = settings.isEnabled,
                    onCheckedChange = onToggleMaster,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextDark,
                        checkedTrackColor = NeonGreen,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = SlateMuted
                    ),
                    modifier = Modifier.testTag("master_accept_switch")
                )
            }
        }

        // Real-time Mini Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatItem(
                label = "Revenue",
                value = "₹${stats.totalEarnings.toInt()}",
                color = NeonGreen,
                modifier = Modifier.weight(1f)
            )
            StatItem(
                label = "Accepted",
                value = stats.totalAccepted.toString(),
                color = AccentBlue,
                modifier = Modifier.weight(1f)
            )
            StatItem(
                label = "Filtered",
                value = stats.totalRejected.toString(),
                color = WarningYellow,
                modifier = Modifier.weight(1f)
            )
        }

        // Live Active Scanner Panel or Ride Offer Screen
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SlateCard)
                .border(1.dp, SlateMuted, RoundedCornerShape(16.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (currentRide != null && currentReport != null) {
                // Interactive Dispatch Alert
                DispatchAlertCard(
                    ride = currentRide,
                    report = currentReport,
                    countdown = countdown,
                    isEnabled = settings.isEnabled,
                    onAccept = { onAccept(currentRide) },
                    onDecline = { onDecline(currentRide) }
                )
            } else {
                // Background Scanner Animation
                ScannerIdleView(
                    isEnabled = settings.isEnabled,
                    isSimulating = isSimulating,
                    onToggleAutoSim = onToggleAutoSim,
                    onForceSim = onForceSim
                )
            }
        }

        // Terminal Log Console View
        Card(
            modifier = Modifier
                .height(180.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            border = BorderStroke(1.dp, SlateMuted),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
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
                                .background(if (settings.isEnabled) NeonGreen else WarningYellow)
                        )
                        Text(
                            text = "SYSTEM SCANNER LOGS",
                            fontSize = 11.sp,
                            color = TextMuted,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    IconButton(
                        onClick = onClearLogs,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Clear logs",
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Divider(color = SlateMuted, modifier = Modifier.padding(vertical = 4.dp))
                if (logs.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Logs appear in real-time as Ola, Rapido & Uber feeds scan.",
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(logs) { log ->
                            LogLineItem(log)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(1.dp, SlateMuted),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label.uppercase(),
                color = TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = color,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LogLineItem(log: LogEntryEntity) {
    val df = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val timeStr = df.format(Date(log.timestamp))

    val color = when (log.type) {
        "SUCCESS" -> NeonGreen
        "WARNING" -> WarningYellow
        "ERROR" -> ErrorRed
        else -> TextMuted
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "[$timeStr]",
            color = TextMuted,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = log.message,
            color = color,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            lineHeight = 14.sp
        )
    }
}

@Composable
fun ScannerIdleView(
    isEnabled: Boolean,
    isSimulating: Boolean,
    onToggleAutoSim: (Boolean) -> Unit,
    onForceSim: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        // Beautiful Scanner Canvas Graphic
        Box(
            modifier = Modifier.size(160.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isEnabled) {
                AnimatedRadarScanner()
            } else {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(SlateMuted)
                        .border(1.dp, TextMuted, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudOff,
                        contentDescription = "Offline Radar",
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isEnabled) "SCANNING DISPATCH FEEDS..." else "MONITORING OFFLINE",
            fontWeight = FontWeight.Bold,
            color = if (isEnabled) NeonGreen else TextMuted,
            fontSize = 15.sp,
            letterSpacing = 1.sp
        )
        Text(
            text = if (isEnabled) "Scanning screen feeds. Real-time Auto-Acceptor running." else "Turn on Master Switch to begin instant auto-accepting.",
            color = TextMuted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Playground controls
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Checkbox(
                    checked = isSimulating,
                    onCheckedChange = onToggleAutoSim,
                    colors = CheckboxDefaults.colors(
                        checkedColor = NeonGreen,
                        uncheckedColor = TextMuted
                    )
                )
                Text("Auto-dispatch", color = TextLight, fontSize = 12.sp)
            }

            Button(
                onClick = onForceSim,
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Simulate",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Simulate", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AnimatedRadarScanner() {
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val waveCount = 3
    val pulseScales = List(waveCount) { index ->
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 1800,
                    delayMillis = index * 600,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulse_$index"
        )
    }

    val pulseAlphas = List(waveCount) { index ->
        infiniteTransition.animateFloat(
            initialValue = 0.6f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 1800,
                    delayMillis = index * 600,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "alpha_$index"
        )
    }

    Canvas(modifier = Modifier.size(120.dp)) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.width / 2.2f

        // 1. Draw pulsing concentric rings
        for (i in 0 until waveCount) {
            val scale = pulseScales[i].value
            val alpha = pulseAlphas[i].value
            if (scale > 0) {
                drawCircle(
                    color = NeonGreen.copy(alpha = alpha),
                    radius = radius * scale,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }

        // 2. Draw static scope ring grid
        drawCircle(
            color = SlateMuted,
            radius = radius,
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = SlateMuted.copy(alpha = 0.6f),
            radius = radius * 0.66f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = SlateMuted.copy(alpha = 0.4f),
            radius = radius * 0.33f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )

        // Draw cross lines
        drawLine(
            color = SlateMuted.copy(alpha = 0.5f),
            start = Offset(center.x - radius, center.y),
            end = Offset(center.x + radius, center.y),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = SlateMuted.copy(alpha = 0.5f),
            start = Offset(center.x, center.y - radius),
            end = Offset(center.x, center.y + radius),
            strokeWidth = 1.dp.toPx()
        )

        // 3. Draw rotating radar beam
        val angleRad = Math.toRadians(rotation.toDouble())
        val beamEnd = Offset(
            x = center.x + radius * Math.cos(angleRad).toFloat(),
            y = center.y + radius * Math.sin(angleRad).toFloat()
        )
        drawLine(
            color = NeonGreen,
            start = center,
            end = beamEnd,
            strokeWidth = 2.dp.toPx()
        )

        // Sweep gradient / shadow trailing the beam
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(Color.Transparent, NeonGreen.copy(alpha = 0.25f), Color.Transparent),
                center = center
            ),
            startAngle = rotation - 45f,
            sweepAngle = 45f,
            useCenter = true,
            size = size
        )

        // 4. Draw blinking central hub
        drawCircle(
            color = NeonGreen,
            radius = 6.dp.toPx(),
            center = center
        )
    }
}

@Composable
fun DispatchAlertCard(
    ride: RideRequest,
    report: FilterReport,
    countdown: Int?,
    isEnabled: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val platformColor = when (ride.platform) {
        "Uber" -> Color.Black
        "Ola" -> Color(0xFF99CC00) // Lime Green for Ola
        else -> Color(0xFFFFCC00) // Bright Yellow for Rapido
    }
    val platformTextColor = if (ride.platform == "Uber") Color.White else Color.Black

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Card Header (Platform & Category)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(platformColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ride.platform.first().toString(),
                        color = platformTextColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                }
                Column {
                    Text(
                        text = ride.platform.uppercase(),
                        color = TextLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = ride.category,
                        color = TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Surge multiplier pill
            if (ride.isSurge) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(WarningYellow.copy(alpha = 0.2f))
                        .border(1.dp, WarningYellow, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FlashOn,
                            contentDescription = "Surge",
                            tint = WarningYellow,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${ride.surgeMultiplier}x Surge",
                            color = WarningYellow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Center Content (FARE REVENUE)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "₹${ride.fare.toInt()}",
                color = if (report.isAccepted) NeonGreen else WarningYellow,
                fontSize = 42.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp
            )
            Text(
                text = "ESTIMATED FARE IN RUPEES",
                color = TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Map stats / metrics Row (India uses km!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(SlateDark)
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            MetricItem(
                label = "Pickup",
                value = "${ride.pickupDistance} km"
            )
            MetricItem(
                label = "Trip Dist",
                value = "${ride.dropoffDistance} km"
            )
            MetricItem(
                label = "Trip Time",
                value = "${ride.durationMinutes}m"
            )
            MetricItem(
                label = "Rating",
                value = "★ ${ride.passengerRating}"
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Rules check grid
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "FILTER MATCH VERIFICATION",
                color = TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterBadge(name = "Min Fare (₹)", passed = report.passedFare)
                    FilterBadge(name = "Rate/Km (₹${String.format("%.1f", ride.ratePerKm)})", passed = report.passedRatePerKm)
                    FilterBadge(name = "Rate/Min (₹${String.format("%.1f", ride.ratePerMinute)})", passed = report.passedRatePerMinute)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterBadge(name = "Pickup Dist", passed = report.passedPickupDistance)
                    FilterBadge(name = "Rating", passed = report.passedRating)
                    FilterBadge(name = "Category Toggles", passed = report.passedCategory)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Auto-accept state banners & Actions
        if (isEnabled) {
            if (report.isAccepted) {
                // Counting down or accepted
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NeonGreen.copy(alpha = 0.15f)),
                    border = BorderStroke(1.dp, NeonGreen)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val progressValue = if (countdown != null) countdown.toFloat() / 4f else 0f
                        Text(
                            text = if (countdown != null && countdown > 0) "AUTO-ACCEPTING INSTANTLY IN ${(countdown.toFloat() / 10f)}s..." else "RIDE ACCEPTED",
                            color = NeonGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progressValue },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = NeonGreen,
                            trackColor = SlateDark
                        )
                    }
                }
            } else {
                // Rejected by rules
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.15f)),
                    border = BorderStroke(1.dp, ErrorRed)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cancel,
                            contentDescription = "Filtered Out",
                            tint = ErrorRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "FILTER BLOCK: " + (report.reasons.firstOrNull() ?: "Rules failed"),
                            color = ErrorRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Accept / Decline manual override buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onDecline,
                modifier = Modifier
                    .weight(1f)
                    .testTag("decline_ride_button"),
                border = BorderStroke(1.dp, SlateMuted),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextLight),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("DECLINE / IGNORE", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onAccept,
                modifier = Modifier
                    .weight(1.2f)
                    .testTag("accept_ride_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (report.isAccepted) NeonGreen else AccentBlue
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (report.isAccepted && isEnabled) "AUTO ACCEPTING..." else "MANUAL ACCEPT",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            }
        }
    }
}

@Composable
fun MetricItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label.uppercase(), color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(text = value, color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun FilterBadge(name: String, passed: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = if (passed) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
            contentDescription = if (passed) "Pass" else "Fail",
            tint = if (passed) NeonGreen else ErrorRed,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = name,
            color = if (passed) TextLight else TextMuted,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}

// --- FILTERS TAB ---
@Composable
fun FiltersTab(
    settings: SettingsEntity,
    onSave: (SettingsEntity) -> Unit
) {
    var minFare by remember(settings) { mutableStateOf(settings.minFare.toFloat()) }
    var minRatePerKm by remember(settings) { mutableStateOf(settings.minRatePerKm.toFloat()) }
    var minRatePerMinute by remember(settings) { mutableStateOf(settings.minRatePerMinute.toFloat()) }
    var maxPickupDistance by remember(settings) { mutableStateOf(settings.maxPickupDistance.toFloat()) }
    var maxDropoffDistance by remember(settings) { mutableStateOf(settings.maxDropoffDistance.toFloat()) }
    var minPassengerRating by remember(settings) { mutableStateOf(settings.minPassengerRating.toFloat()) }
    var acceptSurgeOnly by remember(settings) { mutableStateOf(settings.acceptSurgeOnly) }

    var acceptUberMoto by remember(settings) { mutableStateOf(settings.acceptUberMoto) }
    var acceptUberAuto by remember(settings) { mutableStateOf(settings.acceptUberAuto) }
    var acceptUberGo by remember(settings) { mutableStateOf(settings.acceptUberGo) }
    var acceptUberPremier by remember(settings) { mutableStateOf(settings.acceptUberPremier) }
    var acceptOlaBike by remember(settings) { mutableStateOf(settings.acceptOlaBike) }
    var acceptOlaAuto by remember(settings) { mutableStateOf(settings.acceptOlaAuto) }
    var acceptOlaMini by remember(settings) { mutableStateOf(settings.acceptOlaMini) }
    var acceptOlaPrime by remember(settings) { mutableStateOf(settings.acceptOlaPrime) }
    var acceptRapidoBike by remember(settings) { mutableStateOf(settings.acceptRapidoBike) }
    var acceptRapidoAuto by remember(settings) { mutableStateOf(settings.acceptRapidoAuto) }
    var acceptRapidoCab by remember(settings) { mutableStateOf(settings.acceptRapidoCab) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "AUTO-ACCEPT RULES (₹ / km)",
                fontWeight = FontWeight.Bold,
                color = NeonGreen,
                fontSize = 16.sp,
                letterSpacing = 1.sp
            )
            Text(
                text = "Set thresholds. Matching Indian rides will accept instantly.",
                color = TextMuted,
                fontSize = 12.sp
            )
        }

        // Section 1: Rates & Earnings
        item {
            FilterSectionCard(title = "Earning Thresholds") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SliderSetting(
                        label = "Minimum Fare",
                        value = minFare,
                        onValueChange = { minFare = it },
                        valueRange = 25f..250f,
                        displayValue = "₹${minFare.toInt()}",
                        testTag = "slider_min_fare"
                    )

                    SliderSetting(
                        label = "Min Rate per Kilometer",
                        value = minRatePerKm,
                        onValueChange = { minRatePerKm = it },
                        valueRange = 6f..35f,
                        displayValue = "₹${String.format("%.1f", minRatePerKm)}/km",
                        testTag = "slider_rate_km"
                    )

                    SliderSetting(
                        label = "Min Rate per Minute",
                        value = minRatePerMinute,
                        onValueChange = { minRatePerMinute = it },
                        valueRange = 1.0f..8.0f,
                        displayValue = "₹${String.format("%.1f", minRatePerMinute)}/min",
                        testTag = "slider_rate_minute"
                    )
                }
            }
        }

        // Section 2: Distance constraints
        item {
            FilterSectionCard(title = "Distance Constraints") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SliderSetting(
                        label = "Max Pickup Distance",
                        value = maxPickupDistance,
                        onValueChange = { maxPickupDistance = it },
                        valueRange = 1f..10f,
                        displayValue = "${String.format("%.1f", maxPickupDistance)} km",
                        testTag = "slider_pickup_dist"
                    )

                    SliderSetting(
                        label = "Max Dropoff Distance",
                        value = maxDropoffDistance,
                        onValueChange = { maxDropoffDistance = it },
                        valueRange = 3f..35f,
                        displayValue = "${String.format("%.1f", maxDropoffDistance)} km",
                        testTag = "slider_dropoff_dist"
                    )
                }
            }
        }

        // Section 3: Passenger Ratings & Settings
        item {
            FilterSectionCard(title = "Passenger & Surge Rules") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SliderSetting(
                        label = "Min Passenger Rating",
                        value = minPassengerRating,
                        onValueChange = { minPassengerRating = it },
                        valueRange = 4.0f..5.0f,
                        displayValue = "★ ${String.format("%.1f", minPassengerRating)}",
                        testTag = "slider_passenger_rating"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Surge Pricing Only", color = TextLight, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Only accept surge multiplier rides", color = TextMuted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = acceptSurgeOnly,
                            onCheckedChange = { acceptSurgeOnly = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = TextDark, checkedTrackColor = NeonGreen),
                            modifier = Modifier.testTag("switch_surge_only")
                        )
                    }
                }
            }
        }

        // Section 4: Platforms and Categories
        item {
            FilterSectionCard(title = "Indian Service Portals") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select which categories to scan:", color = TextMuted, fontSize = 12.sp)

                    // RAPIDO
                    Text("RAPIDO PORTAL", color = Color(0xFFFFCC00), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryChip(label = "Rapido Bike", checked = acceptRapidoBike, onCheckedChange = { acceptRapidoBike = it }, modifier = Modifier.weight(1f))
                        CategoryChip(label = "Rapido Auto", checked = acceptRapidoAuto, onCheckedChange = { acceptRapidoAuto = it }, modifier = Modifier.weight(1f))
                    }
                    CategoryChip(label = "Rapido Cab", checked = acceptRapidoCab, onCheckedChange = { acceptRapidoCab = it }, modifier = Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(4.dp))

                    // OLA
                    Text("OLA CABS PORTAL", color = Color(0xFF99CC00), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryChip(label = "Ola Bike", checked = acceptOlaBike, onCheckedChange = { acceptOlaBike = it }, modifier = Modifier.weight(1f))
                        CategoryChip(label = "Ola Auto", checked = acceptOlaAuto, onCheckedChange = { acceptOlaAuto = it }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryChip(label = "Ola Mini", checked = acceptOlaMini, onCheckedChange = { acceptOlaMini = it }, modifier = Modifier.weight(1f))
                        CategoryChip(label = "Prime Sedan", checked = acceptOlaPrime, onCheckedChange = { acceptOlaPrime = it }, modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // UBER
                    Text("UBER INDIA PORTAL", color = TextLight, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryChip(label = "Uber Moto", checked = acceptUberMoto, onCheckedChange = { acceptUberMoto = it }, modifier = Modifier.weight(1f))
                        CategoryChip(label = "Uber Auto", checked = acceptUberAuto, onCheckedChange = { acceptUberAuto = it }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryChip(label = "UberGo", checked = acceptUberGo, onCheckedChange = { acceptUberGo = it }, modifier = Modifier.weight(1f))
                        CategoryChip(label = "Uber Premier", checked = acceptUberPremier, onCheckedChange = { acceptUberPremier = it }, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Reset & Save actions
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        minFare = 60.0f
                        minRatePerKm = 12.0f
                        minRatePerMinute = 2.0f
                        maxPickupDistance = 3.5f
                        maxDropoffDistance = 15.0f
                        minPassengerRating = 4.6f
                        acceptSurgeOnly = false
                        acceptUberMoto = true
                        acceptUberAuto = true
                        acceptUberGo = true
                        acceptUberPremier = true
                        acceptOlaBike = true
                        acceptOlaAuto = true
                        acceptOlaMini = true
                        acceptOlaPrime = true
                        acceptRapidoBike = true
                        acceptRapidoAuto = true
                        acceptRapidoCab = true
                    },
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, SlateMuted),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextLight),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("DEFAULTS", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        val updated = SettingsEntity(
                            id = settings.id,
                            isEnabled = settings.isEnabled,
                            minFare = minFare.toDouble(),
                            minRatePerKm = minRatePerKm.toDouble(),
                            minRatePerMinute = minRatePerMinute.toDouble(),
                            maxPickupDistance = maxPickupDistance.toDouble(),
                            maxDropoffDistance = maxDropoffDistance.toDouble(),
                            minPassengerRating = minPassengerRating.toDouble(),
                            acceptSurgeOnly = acceptSurgeOnly,
                            acceptUberMoto = acceptUberMoto,
                            acceptUberAuto = acceptUberAuto,
                            acceptUberGo = acceptUberGo,
                            acceptUberPremier = acceptUberPremier,
                            acceptOlaBike = acceptOlaBike,
                            acceptOlaAuto = acceptOlaAuto,
                            acceptOlaMini = acceptOlaMini,
                            acceptOlaPrime = acceptOlaPrime,
                            acceptRapidoBike = acceptRapidoBike,
                            acceptRapidoAuto = acceptRapidoAuto,
                            acceptRapidoCab = acceptRapidoCab
                        )
                        onSave(updated)
                    },
                    modifier = Modifier.weight(1.2f).testTag("save_filters_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("SAVE RULES", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
            }
        }
    }
}

@Composable
fun FilterSectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(1.dp, SlateMuted),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title.uppercase(),
                color = TextLight,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Divider(color = SlateMuted)
            content()
        }
    }
}

@Composable
fun SliderSetting(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    displayValue: String,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(text = displayValue, color = NeonGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = NeonGreen,
                activeTrackColor = NeonGreen,
                inactiveTrackColor = SlateMuted
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun CategoryChip(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (checked) NeonGreen.copy(alpha = 0.15f) else SlateDark
    val borderColor = if (checked) NeonGreen else SlateMuted
    val textColor = if (checked) NeonGreen else TextMuted

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (checked) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                color = if (checked) TextLight else TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

// --- HISTORY TAB ---
@Composable
fun HistoryTab(
    history: List<RideHistoryEntity>,
    stats: DashboardStats,
    onClearHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Analytics block
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            border = BorderStroke(1.dp, SlateMuted),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "LIFETIME SCANNING ANALYSIS",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "₹${stats.totalEarnings.toInt()}", color = NeonGreen, fontSize = 32.sp, fontWeight = FontWeight.Black)
                        Text(text = "SAVED EARNINGS", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "${stats.totalAccepted} rides", color = TextLight, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(text = "INSTANT ACCEPTED", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Divider(color = SlateMuted)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    HistoryStatMini(
                        label = "Blocked Requests",
                        value = stats.totalRejected.toString()
                    )
                    HistoryStatMini(
                        label = "Avg Fare / Km",
                        value = "₹${String.format("%.1f", stats.avgRatePerKm)}"
                    )
                    HistoryStatMini(
                        label = "Taps Saved",
                        value = "${stats.totalAccepted * 2} taps"
                    )
                }
            }
        }

        // Header / actions row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LOGGED ACTIVITY HISTORY (${history.size})",
                color = TextLight,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )

            if (history.isNotEmpty()) {
                TextButton(
                    onClick = onClearHistory,
                    colors = ButtonDefaults.textButtonColors(contentColor = ErrorRed),
                    modifier = Modifier.testTag("clear_history_button")
                ) {
                    Icon(imageVector = Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset Logs", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // List
        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = "Empty History",
                        tint = SlateMuted,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "History is clear",
                        color = TextMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Matched and filtered rides appear here.",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(history) { record ->
                    HistoryCard(record)
                }
            }
        }
    }
}

@Composable
fun HistoryStatMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = TextLight, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(text = label, color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun HistoryCard(record: RideHistoryEntity) {
    val df = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
    val dateStr = df.format(Date(record.timestamp))

    val isAccepted = record.status == "ACCEPTED"
    val cardBorderColor = if (isAccepted) NeonGreen.copy(alpha = 0.5f) else SlateMuted
    val statusColor = if (isAccepted) NeonGreen else ErrorRed

    val platformColor = when (record.platform) {
        "Uber" -> Color.Black
        "Ola" -> Color(0xFF99CC00)
        else -> Color(0xFFFFCC00)
    }
    val platformTextColor = if (record.platform == "Uber") Color.White else Color.Black

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(1.dp, cardBorderColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
                            .size(24.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(platformColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = record.platform.first().toString(),
                            color = platformTextColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Column {
                        Text(
                            text = "${record.platform} ${record.category}",
                            color = TextLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = dateStr,
                            color = TextMuted,
                            fontSize = 9.sp
                        )
                    }
                }

                Text(
                    text = if (isAccepted) "AUTO-ACCEPTED" else "FILTER BLOCKED",
                    color = statusColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column {
                        Text(text = "₹${record.fare.toInt()}", color = if (isAccepted) NeonGreen else TextLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Fare", color = TextMuted, fontSize = 9.sp)
                    }
                    Column {
                        Text(text = "${record.pickupDistance + record.dropoffDistance} km", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Total Dist", color = TextMuted, fontSize = 9.sp)
                    }
                    Column {
                        Text(text = "★ ${record.passengerRating}", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Rating", color = TextMuted, fontSize = 9.sp)
                    }
                }

                if (record.isSurge) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(WarningYellow.copy(alpha = 0.1f))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${record.surgeMultiplier}x Surge",
                            color = WarningYellow,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (!isAccepted && record.rejectionReason.isNotEmpty()) {
                Divider(color = SlateMuted.copy(alpha = 0.5f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Filled.Block, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(12.dp))
                    Text(
                        text = "Block reason: ${record.rejectionReason}",
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AbsoluteUiState
import com.example.model.DayStat
import com.example.model.VpnNode
import com.example.ui.theme.AbsoluteTheme
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import java.util.Locale

@Composable
fun WidgetsScreen(
    state: AbsoluteUiState,
    onToggleClockFormat: () -> Unit,
    onSwitchNode: () -> Unit,
    onOpenShieldHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = AbsoluteTheme.extras

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 12.dp,
            bottom = 110.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = "TELEMETRY // ${state.dateLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 1.4.sp
                    ),
                    color = extras.textMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Widgets & Analytics",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = SpaceGrotesk,
                        fontSize = 30.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Top Bento Row: Retro Stacked Digital Clock + Monochrome Weather
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RetroClockCard(
                    hour24 = state.clockHour24,
                    minute = state.clockMinute,
                    second = state.clockSecond,
                    is24Hour = state.is24HourClock,
                    onToggleFormat = onToggleClockFormat,
                    modifier = Modifier.weight(1f)
                )
                MonochromeWeatherCard(
                    city = state.activeNode.city,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Dot-Matrix World Map & IP Masking Card
        item {
            DotMatrixWorldMapCard(
                node = state.activeNode,
                vpnConnected = state.vpnConnected,
                onSwitchNode = onSwitchNode
            )
        }

        // Privacy Analytics 7D Chart Card
        item {
            PrivacyAnalyticsCard(
                weeklyStats = state.weeklyStats,
                adsCount = state.adsBlockedTotal,
                trackersCount = state.trackersBlockedTotal,
                ipLeaksCount = state.ipLeaksBlockedTotal,
                dataSavedMb = state.dataSavedMb,
                onOpenShield = onOpenShieldHub
            )
        }
    }
}

@Composable
private fun RetroClockCard(
    hour24: Int,
    minute: Int,
    second: Int,
    is24Hour: Boolean,
    onToggleFormat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = AbsoluteTheme.extras
    val displayHour = if (is24Hour) {
        hour24
    } else {
        when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
    }
    val amPm = if (hour24 >= 12) "PM" else "AM"

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = extras.bentoDarkCard,
        border = BorderStroke(1.dp, extras.bentoDarkBorder),
        modifier = modifier.height(216.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (is24Hour) "LOCAL" else amPm,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 1.sp
                    ),
                    color = extras.bentoDarkMuted
                )

                Surface(
                    onClick = onToggleFormat,
                    shape = CircleShape,
                    color = Color(0xFF1E1E22),
                    border = BorderStroke(1.dp, Color(0xFF333338)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("clock_format_toggle")
                ) {
                    Text(
                        text = if (is24Hour) "24H" else "12H",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = extras.signalOrange,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy((-8).dp)
            ) {
                Text(
                    text = String.format(Locale.US, "%02d", displayHour),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                        lineHeight = 46.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = extras.bentoDarkInk
                )
                Text(
                    text = String.format(Locale.US, "%02d", minute),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                        lineHeight = 46.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = extras.bentoDarkInk.copy(alpha = 0.62f)
                )
                Text(
                    text = String.format(Locale.US, "%02d", second),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 42.sp,
                        lineHeight = 42.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = extras.bentoDarkInk.copy(alpha = 0.30f)
                )
            }
        }
    }
}

@Composable
private fun MonochromeWeatherCard(
    city: String,
    modifier: Modifier = Modifier
) {
    val extras = AbsoluteTheme.extras

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = extras.cardSurface,
        border = BorderStroke(1.dp, extras.subtleBorder),
        modifier = modifier.height(216.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = city.uppercase(Locale.US),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 1.sp
                    ),
                    color = extras.textMuted
                )
                Icon(
                    imageVector = Icons.Outlined.Cloud,
                    contentDescription = "Weather condition",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = "24°",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Normal,
                        fontSize = 62.sp,
                        lineHeight = 60.sp,
                        letterSpacing = (-2).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "CLEAR · OVERCAST",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 0.6.sp
                    ),
                    color = extras.textMuted
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WeatherMiniStat(Icons.Outlined.Thermostat, "23°")
                WeatherMiniStat(Icons.Outlined.WaterDrop, "48%")
                WeatherMiniStat(Icons.Outlined.Air, "12k")
            }
        }
    }
}

@Composable
private fun WeatherMiniStat(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    val extras = AbsoluteTheme.extras
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = extras.textMuted,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DotMatrixWorldMapCard(
    node: VpnNode,
    vpnConnected: Boolean,
    onSwitchNode: () -> Unit
) {
    val extras = AbsoluteTheme.extras
    val infinite = rememberInfiniteTransition(label = "nodePulse")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseFactor"
    )

    // Simplified low-res 28x13 world continent dot mask (1 = land)
    val worldMask = listOf(
        "0000111000001100000000000000",
        "0011111110001110111111111000",
        "0111111111000001111111111110",
        "0011111110000011111111111100",
        "0001111100000111111111111000",
        "0000111000001111111111110000",
        "0000011100001111110110100100",
        "0000001111000111100010000000",
        "0000001111100111100000011000",
        "0000000111000011000000111100",
        "0000000110000011000000111100",
        "0000000100000000000000000000",
        "0000000000000000000000000000"
    )

    fun mapCoord(lon: Float, lat: Float, size: Size): Offset {
        val xNorm = (lon + 180f) / 360f
        val yNorm = (85f - lat) / 145f
        return Offset(
            x = (xNorm * size.width).coerceIn(10f, size.width - 10f),
            y = (yNorm * size.height).coerceIn(10f, size.height - 10f)
        )
    }

    val originLon = -74.0f
    val originLat = 40.7f

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = extras.cardSurface,
        border = BorderStroke(1.dp, extras.subtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Public,
                        contentDescription = "World map exit node",
                        tint = if (vpnConnected) extras.signalOrange else extras.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "TUNNEL EXIT NODE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMono,
                            letterSpacing = 1.sp
                        ),
                        color = extras.textMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (vpnConnected) extras.signalOrangeSoft else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (vpnConnected) "${node.latencyMs}ms LIVE" else "OFFLINE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (vpnConnected) extras.signalOrange else extras.textMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dot-matrix procedural map canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2.1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(extras.bentoDarkCard)
                    .border(1.dp, extras.bentoDarkBorder, RoundedCornerShape(18.dp))
                    .padding(12.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cols = worldMask[0].length
                    val rows = worldMask.size
                    val cellW = size.width / cols
                    val cellH = size.height / rows

                    for (r in 0 until rows) {
                        val rowStr = worldMask[r]
                        for (c in 0 until cols) {
                            val cx = c * cellW + cellW / 2f
                            val cy = r * cellH + cellH / 2f
                            if (rowStr[c] == '1') {
                                drawCircle(
                                    color = Color(0xFF525258),
                                    radius = minOf(cellW, cellH) * 0.25f,
                                    center = Offset(cx, cy)
                                )
                            } else {
                                drawCircle(
                                    color = Color(0xFF1F1F23),
                                    radius = minOf(cellW, cellH) * 0.08f,
                                    center = Offset(cx, cy)
                                )
                            }
                        }
                    }

                    val start = mapCoord(originLon, originLat, size)
                    val end = mapCoord(node.lon, node.lat, size)
                    val ctrl = Offset(
                        x = (start.x + end.x) / 2f,
                        y = minOf(start.y, end.y) - size.height * 0.28f
                    )

                    val arcPath = Path().apply {
                        moveTo(start.x, start.y)
                        quadraticTo(ctrl.x, ctrl.y.coerceAtLeast(6f), end.x, end.y)
                    }

                    drawPath(
                        path = arcPath,
                        color = if (vpnConnected) Color(0xFFFF5E00) else Color(0xFF66666B),
                        style = Stroke(
                            width = 2.2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), phase = if (vpnConnected) -pulse * 36f else 0f)
                        )
                    )

                    // Origin anchor dot
                    drawCircle(
                        color = Color(0xFFF4F4F2),
                        radius = 4.dp.toPx(),
                        center = start
                    )

                    // Active pulsing VPN exit node dot
                    if (vpnConnected) {
                        drawCircle(
                            color = Color(0xFFFF5E00).copy(alpha = (1f - pulse) * 0.55f),
                            radius = (6f + pulse * 18f).dp.toPx(),
                            center = end
                        )
                    }
                    drawCircle(
                        color = if (vpnConnected) Color(0xFFFF5E00) else Color(0xFF7D7D82),
                        radius = 5.5.dp.toPx(),
                        center = end
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.dp.toPx(),
                        center = end
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${node.city}, ${node.countryCode}",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGrotesk),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (vpnConnected) "MASKED IP · ${node.maskedIp}" else "IP UNMASKED · STANDBY",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                        color = if (vpnConnected) extras.signalOrange else extras.textMuted
                    )
                }

                Surface(
                    onClick = onSwitchNode,
                    shape = CircleShape,
                    color = extras.bentoDarkCard,
                    border = BorderStroke(1.dp, extras.bentoDarkBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("widgets_switch_node_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SwapHoriz,
                            contentDescription = "Switch VPN exit node",
                            tint = extras.signalOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "SWITCH NODE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = extras.bentoDarkInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyAnalyticsCard(
    weeklyStats: List<DayStat>,
    adsCount: Int,
    trackersCount: Int,
    ipLeaksCount: Int,
    dataSavedMb: Float,
    onOpenShield: () -> Unit
) {
    val extras = AbsoluteTheme.extras
    val total7d = weeklyStats.sumOf { it.count }
    val maxBar = (weeklyStats.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = extras.cardSurface,
        border = BorderStroke(1.dp, extras.subtleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenShield)
            .testTag("widgets_analytics_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // High-contrast dark header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(extras.bentoDarkCard)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "THREATS BLOCKED (7D)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            letterSpacing = 1.sp
                        ),
                        color = extras.bentoDarkMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format(Locale.US, "%,d", total7d),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = extras.bentoDarkInk
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "DATA SAVED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            letterSpacing = 1.sp
                        ),
                        color = extras.bentoDarkMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f MB", dataSavedMb),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = extras.signalOrange
                    )
                }
            }

            Column(modifier = Modifier.padding(18.dp)) {
                // Vertical Bar Chart (last bar highlighted in Signal Orange)
                val barIdleColor = if (extras.isDark) Color(0xFF34343A) else Color(0xFFD2D2CA)
                val barAccent = extras.signalOrange

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                ) {
                    val n = weeklyStats.size.coerceAtLeast(1)
                    val gap = 12.dp.toPx()
                    val barW = (size.width - gap * (n - 1)) / n

                    weeklyStats.forEachIndexed { idx, stat ->
                        val ratio = (stat.count.toFloat() / maxBar.toFloat()).coerceIn(0.08f, 1f)
                        val barH = size.height * ratio
                        val x = idx * (barW + gap)
                        val y = size.height - barH

                        drawRoundRect(
                            color = if (idx == weeklyStats.lastIndex) barAccent else barIdleColor,
                            topLeft = Offset(x, y),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    weeklyStats.forEachIndexed { idx, stat ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stat.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = if (idx == weeklyStats.lastIndex) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (idx == weeklyStats.lastIndex) extras.signalOrange else extras.textMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(vertical = 12.dp, horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AnalyticsPill("ADS", adsCount, extras.tagAd)
                    AnalyticsPill("TRACKERS", trackersCount, extras.tagTracker)
                    AnalyticsPill("IP LEAKS", ipLeaksCount, extras.tagIp)
                }
            }
        }
    }
}

@Composable
private fun AnalyticsPill(label: String, count: Int, dotColor: Color) {
    val extras = AbsoluteTheme.extras
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                color = extras.textMuted
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "$count",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

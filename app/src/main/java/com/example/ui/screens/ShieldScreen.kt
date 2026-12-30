package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AbsoluteUiState
import com.example.model.AppFirewallState
import com.example.model.FirewallEvent
import com.example.model.MiniAppId
import com.example.model.OvpnProfile
import com.example.model.ThreatTag
import com.example.ui.components.IndustrialToggleSwitch
import com.example.ui.components.formatSessionTimer
import com.example.ui.components.iconVector
import com.example.ui.theme.AbsoluteTheme
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk

@Composable
fun ShieldScreen(
    state: AbsoluteUiState,
    onToggleVpn: () -> Unit,
    onImportOvpnContent: (String, String) -> Unit,
    onLoadSampleOvpn: () -> Unit,
    onToggleSuiteSetting: (String) -> Unit,
    onToggleAppFirewall: (MiniAppId) -> Unit,
    onSimulateBurst: () -> Unit,
    onClearLog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = AbsoluteTheme.extras
    val context = LocalContext.current

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                var displayName = "imported.ovpn"
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIdx >= 0 && cursor.moveToFirst()) {
                        displayName = cursor.getString(nameIdx) ?: displayName
                    }
                }
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()
                    ?.use { it.readText() } ?: ""
                onImportOvpnContent(displayName, text)
            }.onFailure {
                onImportOvpnContent("error.ovpn", "")
            }
        }
    }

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
                    text = "SECURITY SUITE // OPENVPN",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 1.4.sp
                    ),
                    color = extras.signalOrange
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Absolute Shield",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = SpaceGrotesk,
                        fontSize = 30.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Master OpenVPN Power Card
        item {
            MasterVpnPowerCard(
                vpnConnected = state.vpnConnected,
                sessionSeconds = state.vpnSessionSeconds,
                profile = state.activeProfile,
                maskedIp = state.activeNode.maskedIp,
                autoBoot = state.suite.autoConnectOnBoot,
                onToggleVpn = onToggleVpn
            )
        }

        // .ovpn Config Importer & Sample Button
        item {
            OvpnImporterCard(
                onPickFile = {
                    filePicker.launch(arrayOf("*/*"))
                },
                onLoadSample = onLoadSampleOvpn
            )
        }

        // Core Protection Suite Toggles
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = extras.cardSurface,
                border = BorderStroke(1.dp, extras.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "CORE PROTECTION SUITE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMono,
                            letterSpacing = 1.sp
                        ),
                        color = extras.textMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val items = listOf(
                        Triple("ad", "Global Ad Blocker", "Brave-style system filter lists") to state.suite.globalAdBlocker,
                        Triple("tracker", "Cross-App Tracker Shield", "Blocks behavioral SDK pings") to state.suite.crossAppTrackerShield,
                        Triple("doh", "DNS-over-HTTPS (DoH)", "Encrypted resolver queries") to state.suite.dnsOverHttps,
                        Triple("kill", "VPN Kill Switch", "Drop packets if tunnel falls") to state.suite.vpnKillSwitch,
                        Triple("fp", "Anti-Fingerprinting", "Randomize header entropy") to state.suite.antiFingerprinting,
                        Triple("boot", "Auto-Connect VPN on Boot", "Tunnel activates on launch") to state.suite.autoConnectOnBoot
                    )

                    items.forEachIndexed { idx, (meta, checked) ->
                        SuiteToggleRow(
                            title = meta.second,
                            subtitle = meta.third,
                            checked = checked,
                            testTag = "shield_toggle_${meta.first}",
                            onToggle = { onToggleSuiteSetting(meta.first) }
                        )
                        if (idx < items.lastIndex) {
                            HorizontalDivider(
                                color = extras.subtleBorder.copy(alpha = 0.6f),
                                thickness = 1.dp
                            )
                        }
                    }
                }
            }
        }

        // Per-App Ad & IP Firewall
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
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
                        Text(
                            text = "PER-APP FIREWALL",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMono,
                                letterSpacing = 1.sp
                            ),
                            color = extras.textMuted
                        )
                        Text(
                            text = "${state.protectedAppsCount}/${state.apps.size} PROTECTED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = extras.signalOrange
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    state.apps.forEachIndexed { idx, app ->
                        PerAppFirewallRow(
                            appState = app,
                            onToggle = { onToggleAppFirewall(app.appId) }
                        )
                        if (idx < state.apps.lastIndex) {
                            HorizontalDivider(
                                color = extras.subtleBorder.copy(alpha = 0.5f),
                                thickness = 1.dp
                            )
                        }
                    }
                }
            }
        }

        // Live Firewall Block Log Header + Actions
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = extras.bentoDarkCard,
                border = BorderStroke(1.dp, extras.bentoDarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "FIREWALL BLOCK LOG",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    letterSpacing = 1.sp
                                ),
                                color = extras.bentoDarkMuted
                            )
                            Text(
                                text = "${state.firewallLog.size} recent events",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.bentoDarkMuted.copy(alpha = 0.7f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = onSimulateBurst,
                                shape = CircleShape,
                                color = extras.signalOrange,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("shield_test_burst_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Bolt,
                                        contentDescription = "Simulate threat burst",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "TEST BURST",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White
                                    )
                                }
                            }

                            Surface(
                                onClick = onClearLog,
                                shape = CircleShape,
                                color = Color(0xFF1F1F24),
                                border = BorderStroke(1.dp, Color(0xFF333338)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("shield_clear_log_button")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteSweep,
                                        contentDescription = "Clear firewall log",
                                        tint = extras.bentoDarkMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (state.firewallLog.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Log empty — tap TEST BURST to simulate blocked traffic.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extras.bentoDarkMuted
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.firewallLog.take(18).forEach { event ->
                                FirewallLogRow(event = event)
                            }
                        }
                    }
                }
            }
        }

        // Simulation transparency footer
        item {
            Text(
                text = "NOTE: .ovpn directive parsing runs natively on selected files. System-wide VPN routing & packet firewall are live-simulated here, architected to bind into Android VpnService + OpenVPN core.",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMono,
                    lineHeight = 15.sp
                ),
                color = extras.textDim,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }
    }
}

@Composable
private fun MasterVpnPowerCard(
    vpnConnected: Boolean,
    sessionSeconds: Long,
    profile: OvpnProfile,
    maskedIp: String,
    autoBoot: Boolean,
    onToggleVpn: () -> Unit
) {
    val extras = AbsoluteTheme.extras
    val infinite = rememberInfiniteTransition(label = "powerPulse")
    val ringScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringScale"
    )
    val buttonBg by animateColorAsState(
        targetValue = if (vpnConnected) extras.signalOrange else Color(0xFF232328),
        label = "powerBg"
    )

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = extras.bentoDarkCard,
        border = BorderStroke(
            1.dp,
            if (vpnConnected) extras.signalOrange.copy(alpha = 0.55f) else extras.bentoDarkBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (vpnConnected) extras.signalOrangeSoft else Color(0xFF222226))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (vpnConnected) "TUNNEL ACTIVE" else "DISCONNECTED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (vpnConnected) extras.signalOrange else extras.bentoDarkMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(1.dp, Color(0xFF34343A), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (autoBoot) "AUTO-BOOT ON" else "AUTO-BOOT OFF",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = if (autoBoot) extras.bentoDarkInk else extras.bentoDarkMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Giant one-tap orange power button
            Box(contentAlignment = Alignment.Center) {
                if (vpnConnected) {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .scale(ringScale)
                            .clip(CircleShape)
                            .background(extras.signalOrange.copy(alpha = 0.16f))
                    )
                }
                Surface(
                    onClick = onToggleVpn,
                    shape = CircleShape,
                    color = buttonBg,
                    border = BorderStroke(
                        2.dp,
                        if (vpnConnected) Color.White.copy(alpha = 0.2f) else Color(0xFF3A3A40)
                    ),
                    modifier = Modifier
                        .size(96.dp)
                        .testTag("shield_master_power_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = "Toggle OpenVPN connection",
                            tint = if (vpnConnected) Color.White else extras.bentoDarkMuted,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = formatSessionTimer(sessionSeconds),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = extras.bentoDarkInk
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${profile.name} · $maskedIp",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                color = if (vpnConnected) extras.signalOrange else extras.bentoDarkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF19191D))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                VpnMetaCell("ENDPOINT", profile.endpoint)
                VpnMetaCell("PROTO", "${profile.protocol}/${profile.dev}")
                VpnMetaCell("CIPHER", profile.cipher.take(11))
            }
        }
    }
}

@Composable
private fun VpnMetaCell(label: String, value: String) {
    val extras = AbsoluteTheme.extras
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMono,
                fontSize = 9.sp
            ),
            color = extras.bentoDarkMuted.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold
            ),
            color = extras.bentoDarkInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun OvpnImporterCard(
    onPickFile: () -> Unit,
    onLoadSample: () -> Unit
) {
    val extras = AbsoluteTheme.extras

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = extras.cardSurface,
        border = BorderStroke(1.dp, extras.subtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "OPENVPN CONFIG PARSER (.OVPN)",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMono,
                    letterSpacing = 1.sp
                ),
                color = extras.textMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Parses remote, port, proto, cipher, dev, and auth directives live and activates the tunnel.",
                style = MaterialTheme.typography.bodyMedium,
                color = extras.textMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onPickFile,
                    shape = CircleShape,
                    color = extras.signalOrange,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("shield_import_ovpn_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.UploadFile,
                            contentDescription = "Import .ovpn file",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "IMPORT .OVPN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                }

                Surface(
                    onClick = onLoadSample,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extras.subtleBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("shield_load_sample_ovpn_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = "Load sample .ovpn profile",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SAMPLE .OVPN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuiteToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onToggle: () -> Unit
) {
    val extras = AbsoluteTheme.extras
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = extras.textMuted
            )
        }
        IndustrialToggleSwitch(checked = checked, onToggle = onToggle, testTag = testTag)
    }
}

@Composable
private fun PerAppFirewallRow(
    appState: AppFirewallState,
    onToggle: () -> Unit
) {
    val extras = AbsoluteTheme.extras
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = appState.appId.iconVector(),
            contentDescription = null,
            tint = if (appState.isProtected) MaterialTheme.colorScheme.onSurface else extras.textDim,
            modifier = Modifier.size(19.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = appState.appId.displayName,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${appState.blockedCount} blocked",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                color = extras.textMuted
            )
        }
        IndustrialToggleSwitch(
            checked = appState.isProtected,
            onToggle = onToggle,
            testTag = "firewall_toggle_${appState.appId.name.lowercase()}"
        )
    }
}

@Composable
private fun FirewallLogRow(event: FirewallEvent) {
    val extras = AbsoluteTheme.extras
    val tagColor = when (event.tag) {
        ThreatTag.AD -> extras.tagAd
        ThreatTag.TRK -> extras.tagTracker
        ThreatTag.IP -> extras.tagIp
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF18181C))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(tagColor.copy(alpha = 0.2f))
                .border(1.dp, tagColor.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                .padding(vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = event.tag.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                ),
                color = tagColor
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = event.domain,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp
                ),
                color = extras.bentoDarkInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = event.appId.displayName,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = extras.bentoDarkMuted
            )
        }
        Text(
            text = event.timestamp,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
            color = extras.bentoDarkMuted.copy(alpha = 0.7f)
        )
    }
}

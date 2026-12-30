package com.example.ui.miniapps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AbsoluteUiState
import com.example.model.MiniAppId
import com.example.model.VaultPhoto
import com.example.ui.components.IndustrialToggleSwitch
import com.example.ui.components.iconVector
import com.example.ui.theme.AbsoluteTheme
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk

@Composable
fun GalleryMiniApp() {
    val extras = AbsoluteTheme.extras
    val photos = listOf(
        VaultPhoto("1", "CONCRETE_01.RAW", "EXIF SCRUBBED · AES-256", R.drawable.img_vault_arch_1798594150999),
        VaultPhoto("2", "HORIZON_04.RAW", "EXIF SCRUBBED · AES-256", R.drawable.img_vault_ocean_1798594152378),
        VaultPhoto("3", "RIDGE_09.RAW", "EXIF SCRUBBED · AES-256", R.drawable.img_vault_peak_1798594151380)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = "Offline vault",
                tint = extras.signalOrange,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "OFFLINE LOCAL ENCRYPTED VAULT · 3 ITEMS",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        photos.forEach { photo ->
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(photo.drawableRes)
            } else null

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = extras.bentoDarkCard,
                border = BorderStroke(1.dp, extras.bentoDarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = photo.drawableRes,
                        contentDescription = photo.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(96.dp)
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = photo.title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = extras.bentoDarkInk
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = photo.meta,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = extras.bentoDarkMuted
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
fun MapsMiniApp(
    state: AbsoluteUiState,
    onSelectNode: (String) -> Unit
) {
    val extras = AbsoluteTheme.extras

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Select an exit node to spoof GPS coordinates and route VPN traffic simultaneously.",
            style = MaterialTheme.typography.bodyMedium,
            color = extras.textMuted
        )

        state.nodes.forEach { node ->
            val selected = node.id == state.activeNodeId
            Surface(
                onClick = { onSelectNode(node.id) },
                shape = RoundedCornerShape(18.dp),
                color = if (selected) extras.bentoDarkCard else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    1.dp,
                    if (selected) extras.signalOrange else extras.subtleBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("maps_node_${node.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (selected) extras.signalOrangeSoft else MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = node.city,
                            tint = if (selected) extras.signalOrange else extras.textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${node.city}, ${node.country}",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGrotesk),
                            color = if (selected) extras.bentoDarkInk else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${node.coordinatesLabel} · ${node.maskedIp}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = if (selected) extras.signalOrange else extras.textMuted
                        )
                    }
                    Text(
                        text = "${node.latencyMs}ms",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                        color = if (selected) extras.bentoDarkInk else extras.textDim
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
fun FilesMiniApp(
    state: AbsoluteUiState,
    onActivateProfile: (String) -> Unit,
    onLoadSample: () -> Unit
) {
    val extras = AbsoluteTheme.extras

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Storage meter bar
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = extras.bentoDarkCard,
            border = BorderStroke(1.dp, extras.bentoDarkBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ENCRYPTED STORAGE",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = extras.bentoDarkMuted
                    )
                    Text(
                        text = "18.4 / 128 GB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = extras.bentoDarkInk
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF28282D))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.18f)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(extras.signalOrange)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "IMPORTED .OVPN PROFILES (${state.profiles.size})",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                color = extras.textMuted
            )
            Text(
                text = "+ LOAD SAMPLE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold
                ),
                color = extras.signalOrange,
                modifier = Modifier
                    .clickable(onClick = onLoadSample)
                    .padding(vertical = 4.dp, horizontal = 6.dp)
            )
        }

        state.profiles.forEach { prof ->
            val active = prof.id == state.activeProfileId
            Surface(
                onClick = { onActivateProfile(prof.id) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, if (active) extras.signalOrange else extras.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (active) Icons.Outlined.CheckCircle else Icons.Outlined.Description,
                        contentDescription = null,
                        tint = if (active) extras.signalOrange else extras.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prof.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${prof.endpoint} · ${prof.protocol} · ${prof.cipher}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = extras.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = prof.importedAtLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = extras.textDim
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
fun SettingsMiniApp(
    state: AbsoluteUiState,
    onToggleTheme: () -> Unit,
    onToggleClockFormat: () -> Unit,
    onToggleBootConnect: () -> Unit
) {
    val extras = AbsoluteTheme.extras

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, extras.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                SettingRow(
                    title = "Dark Mode",
                    subtitle = if (state.isDarkTheme) "Matte charcoal (#0B0B0C)" else "Warm paper light (#F1F1EE)",
                    checked = state.isDarkTheme,
                    tag = "settings_theme_toggle",
                    onToggle = onToggleTheme
                )
                HorizontalDivider(color = extras.subtleBorder.copy(alpha = 0.6f))
                SettingRow(
                    title = "24-Hour Clock",
                    subtitle = "Tabular monospace digits",
                    checked = state.is24HourClock,
                    tag = "settings_clock_toggle",
                    onToggle = onToggleClockFormat
                )
                HorizontalDivider(color = extras.subtleBorder.copy(alpha = 0.6f))
                SettingRow(
                    title = "Auto-Connect on Boot",
                    subtitle = "Engage OpenVPN when launcher starts",
                    checked = state.suite.autoConnectOnBoot,
                    tag = "settings_boot_toggle",
                    onToggle = onToggleBootConnect
                )
            }
        }

        // OS version & Android VpnService roadmap card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = extras.bentoDarkCard,
            border = BorderStroke(1.dp, extras.bentoDarkBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "ABSOLUTE OS v1.0.0-PROTOTYPE",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold
                    ),
                    color = extras.signalOrange
                )
                Text(
                    text = "HOME Intent Registered · Ready for Default Launcher",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extras.bentoDarkInk
                )
                Text(
                    text = "Note: .ovpn config parsing runs natively against selected files. System-level packet routing and cross-app ad blocking are live-simulated in this build, architected to attach directly to Android's VpnService and OpenVPN 2.6 native core.",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        lineHeight = 16.sp
                    ),
                    color = extras.bentoDarkMuted
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onToggle: () -> Unit
) {
    val extras = AbsoluteTheme.extras
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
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
        IndustrialToggleSwitch(checked = checked, onToggle = onToggle, testTag = tag)
    }
}

@Composable
fun QuickSearchSheetContent(
    state: AbsoluteUiState,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (MiniAppId) -> Unit
) {
    val extras = AbsoluteTheme.extras
    val filtered = state.apps.filter {
        state.searchQuery.isBlank() ||
            it.appId.displayName.contains(state.searchQuery, ignoreCase = true) ||
            it.appId.subtitle.contains(state.searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onQueryChange,
            placeholder = { Text("Search Absolute OS apps...") },
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = extras.signalOrange
                )
            },
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = extras.signalOrange,
                unfocusedBorderColor = extras.subtleBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_modal_input")
        )

        filtered.forEach { app ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onLaunchApp(app.appId) }
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = app.appId.iconVector(),
                    contentDescription = app.appId.displayName,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.appId.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGrotesk),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = app.appId.subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = extras.textMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (app.isProtected && state.vpnConnected) extras.signalOrange else extras.textDim)
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
    }
}

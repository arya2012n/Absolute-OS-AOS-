package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.model.AppFirewallState
import com.example.model.MiniAppId
import com.example.ui.components.iconVector
import com.example.ui.theme.AbsoluteTheme
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk

@Composable
fun HomeScreen(
    state: AbsoluteUiState,
    onToggleTheme: () -> Unit,
    onOpenShieldHub: () -> Unit,
    onOpenApp: (MiniAppId) -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = AbsoluteTheme.extras

    Box(modifier = modifier.fillMaxSize()) {
        // Wallpaper layer (dark monochrome shoreline on Dark mode; clean architectural paper on Light)
        if (state.isDarkTheme) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_shoreline_dark_1798594150751)
            } else null
            AsyncImage(
                model = R.drawable.img_shoreline_dark_1798594150751,
                contentDescription = "Dark monochrome shoreline wallpaper",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle directional gradient scrim ensuring crisp left-column readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color(0xEB0B0B0C),
                            0.62f to Color(0xAA0B0B0C),
                            1.0f to Color(0x330B0B0C)
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 22.dp,
                end = 22.dp,
                top = 12.dp,
                bottom = 110.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Bold uppercase greeting + Day of week + Theme Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ABSOLUTE OS // ${state.dateLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                letterSpacing = 1.4.sp
                            ),
                            color = extras.textMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "IT'S\n${state.dayOfWeekUpper}",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = SpaceGrotesk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 40.sp,
                                lineHeight = 40.sp,
                                letterSpacing = (-1.5).sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(extras.glassSurface)
                            .border(1.dp, extras.subtleBorder, CircleShape)
                            .testTag("home_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (state.isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "Toggle light or dark theme",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Live Absolute Shield Pill
            item {
                Spacer(modifier = Modifier.height(4.dp))
                AbsoluteShieldPill(
                    state = state,
                    onClick = onOpenShieldHub
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Section micro label
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "APPLICATIONS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            letterSpacing = 1.4.sp
                        ),
                        color = extras.textDim
                    )
                    Text(
                        text = "${state.protectedAppsCount}/${state.apps.size} SHIELDED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            letterSpacing = 0.8.sp
                        ),
                        color = if (state.vpnConnected) extras.signalOrange else extras.textDim
                    )
                }
            }

            // Single-column minimalist vertical app list
            items(state.apps, key = { it.appId.name }) { appState ->
                LauncherAppRow(
                    appState = appState,
                    vpnActive = state.vpnConnected,
                    onClick = { onOpenApp(appState.appId) }
                )
            }

            // Quick App Search Bar
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    onClick = onOpenSearch,
                    shape = CircleShape,
                    color = extras.glassSurface,
                    border = BorderStroke(1.dp, extras.subtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("home_search_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Quick app search",
                            tint = extras.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Search apps, privacy tools...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extras.textMuted
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "⌘K",
                            style = MaterialTheme.typography.labelSmall,
                            color = extras.textDim
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AbsoluteShieldPill(
    state: AbsoluteUiState,
    onClick: () -> Unit
) {
    val extras = AbsoluteTheme.extras
    val active = state.vpnConnected

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = extras.bentoDarkCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) extras.signalOrange.copy(alpha = 0.65f) else extras.bentoDarkBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_shield_pill")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (active) extras.signalOrangeSoft else Color(0xFF232327)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = "Absolute Shield",
                    tint = if (active) extras.signalOrange else extras.bentoDarkMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (active) "SHIELD ON" else "SHIELD PAUSED",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        color = if (active) extras.signalOrange else extras.bentoDarkMuted
                    )
                    Text(
                        text = "· ${state.totalBlocked} BLOCKED",
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.bentoDarkInk
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (active) {
                        "OpenVPN ${state.activeNode.city} · ${state.activeNode.maskedIp}"
                    } else {
                        "Tap to reconnect OpenVPN tunnel"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                    color = extras.bentoDarkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "Open Shield Hub",
                tint = extras.bentoDarkMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun LauncherAppRow(
    appState: AppFirewallState,
    vpnActive: Boolean,
    onClick: () -> Unit
) {
    val extras = AbsoluteTheme.extras
    val dotActive = appState.isProtected && vpnActive

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("home_app_${appState.appId.name.lowercase()}")
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(extras.glassSurface)
                .border(1.dp, extras.subtleBorder, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = appState.appId.iconVector(),
                contentDescription = appState.appId.displayName,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(19.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = appState.appId.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (dotActive) extras.signalOrange else extras.textDim.copy(alpha = 0.4f))
                )
            }
            Text(
                text = appState.appId.subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = extras.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = "${appState.blockedCount}",
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = JetBrainsMono
            ),
            color = if (dotActive && appState.blockedCount > 0) extras.textMuted else extras.textDim
        )
    }
}

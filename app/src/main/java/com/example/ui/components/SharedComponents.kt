package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MiniAppId
import com.example.model.ToastNotification
import com.example.ui.theme.AbsoluteTheme
import com.example.ui.theme.JetBrainsMono
import java.util.Locale

fun MiniAppId.iconVector(): ImageVector = when (this) {
    MiniAppId.BROWSER -> Icons.Outlined.Language
    MiniAppId.PHONE -> Icons.Outlined.Call
    MiniAppId.MESSAGES -> Icons.Outlined.ChatBubbleOutline
    MiniAppId.CAMERA -> Icons.Outlined.PhotoCamera
    MiniAppId.GALLERY -> Icons.Outlined.PhotoLibrary
    MiniAppId.MAPS -> Icons.Outlined.Map
    MiniAppId.FILES -> Icons.Outlined.Folder
    MiniAppId.SETTINGS -> Icons.Outlined.Settings
}

fun formatTimeShort(hour24: Int, minute: Int, is24Hour: Boolean): String {
    return if (is24Hour) {
        String.format(Locale.US, "%02d:%02d", hour24, minute)
    } else {
        val h12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        String.format(Locale.US, "%d:%02d", h12, minute)
    }
}

fun formatSessionTimer(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

@Composable
fun AbsoluteStatusBar(
    timeLabel: String,
    vpnConnected: Boolean,
    nodeCode: String,
    onIslandClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = AbsoluteTheme.extras
    val islandBg = Color(0xFF0A0A0B)
    val dotColor by animateColorAsState(
        targetValue = if (vpnConnected) extras.signalOrange else Color(0xFF6B6B6E),
        label = "islandDot"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = timeLabel,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        // Clickable Dynamic Island pill
        Surface(
            onClick = onIslandClick,
            shape = CircleShape,
            color = islandBg,
            border = BorderStroke(
                width = 1.dp,
                color = if (vpnConnected) extras.signalOrange.copy(alpha = 0.45f) else Color(0xFF2B2B30)
            ),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("dynamic_island_vpn_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = if (vpnConnected) "VPN · $nodeCode" else "VPN OFF",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = Color(0xFFF4F4F2)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (vpnConnected) Icons.Rounded.Shield else Icons.Outlined.Shield,
                contentDescription = "Shield status",
                tint = if (vpnConnected) extras.signalOrange else extras.textMuted,
                modifier = Modifier.size(14.dp)
            )
            Icon(
                imageVector = Icons.Outlined.Wifi,
                contentDescription = "Wi-Fi",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(14.dp)
            )
            Icon(
                imageVector = Icons.Outlined.BatteryStd,
                contentDescription = "Battery",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
fun AbsoluteBottomBar(
    currentPage: Int,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = AbsoluteTheme.extras
    val labels = listOf("HOME", "WIDGETS", "SHIELD")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(top = 6.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(extras.glassSurface)
                .border(1.dp, extras.subtleBorder, CircleShape)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            labels.forEachIndexed { index, title ->
                val selected = currentPage == index
                val bg by animateColorAsState(
                    targetValue = if (selected) {
                        if (index == 2) extras.signalOrange else MaterialTheme.colorScheme.onBackground
                    } else Color.Transparent,
                    label = "tabBg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) {
                        if (index == 2) Color.White else MaterialTheme.colorScheme.background
                    } else extras.textMuted,
                    label = "tabFg"
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(bg)
                        .clickable { onSelectPage(index) }
                        .testTag("nav_tab_${title.lowercase(Locale.US)}")
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = fg
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        // Minimal gesture pill indicator
        Box(
            modifier = Modifier
                .width(108.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f))
        )
    }
}

@Composable
fun IndustrialToggleSwitch(
    checked: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val extras = AbsoluteTheme.extras
    val trackColor by animateColorAsState(
        targetValue = if (checked) extras.signalOrange else MaterialTheme.colorScheme.surfaceVariant,
        label = "switchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 2.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "switchThumb"
    )
    val borderColor = if (checked) extras.signalOrange else extras.subtleBorder

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(46.dp)
                .height(26.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(1.dp, borderColor, CircleShape),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        if (checked) Color.White else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
            )
        }
    }
}

@Composable
fun FloatingToastHost(
    toast: ToastNotification?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = AbsoluteTheme.extras
    AnimatedVisibility(
        visible = toast != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        toast?.let {
            Surface(
                onClick = onDismiss,
                shape = CircleShape,
                color = extras.bentoDarkCard,
                border = BorderStroke(
                    1.dp,
                    if (it.isAccent) extras.signalOrange else extras.bentoDarkBorder
                ),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .testTag("toast_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (it.isAccent) extras.signalOrange else extras.bentoDarkMuted)
                    )
                    Text(
                        text = it.message,
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.bentoDarkInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

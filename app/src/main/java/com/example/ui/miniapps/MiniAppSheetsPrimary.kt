package com.example.ui.miniapps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AbsoluteUiState
import com.example.ui.theme.AbsoluteTheme
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import kotlinx.coroutines.delay

@Composable
fun BrowserMiniApp(
    state: AbsoluteUiState,
    onUpdateUrl: (String) -> Unit,
    onToggleShield: () -> Unit
) {
    val extras = AbsoluteTheme.extras
    val bookmarks = listOf("news.ycombinator.com", "duckduckgo.com", "eff.org", "signal.org")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Address bar + Shield pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.browserUrl,
                onValueChange = onUpdateUrl,
                singleLine = true,
                textStyle = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "HTTPS",
                        tint = if (state.browserShieldEnabled) extras.signalOrange else extras.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                },
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = extras.signalOrange,
                    unfocusedBorderColor = extras.subtleBorder,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("browser_url_input")
            )

            Surface(
                onClick = onToggleShield,
                shape = CircleShape,
                color = if (state.browserShieldEnabled) extras.signalOrange else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("browser_shield_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = "Toggle browser shield",
                        tint = if (state.browserShieldEnabled) Color.White else extras.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (state.browserShieldEnabled) "ON" else "OFF",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (state.browserShieldEnabled) Color.White else extras.textMuted
                    )
                }
            }
        }

        // Quick privacy bookmarks
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            bookmarks.forEach { domain ->
                Surface(
                    onClick = { onUpdateUrl("https://$domain") },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extras.subtleBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = domain.substringBefore('.').uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontSize = 9.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Simulated rendered webpage demonstrating live ad/tracker stripping
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, extras.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.browserUrl.removePrefix("https://").substringBefore('/'),
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGrotesk),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (state.browserShieldEnabled) "4 ADS · 7 TRK STRIPPED" else "TRACKERS EXPOSED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (state.browserShieldEnabled) extras.signalOrange else extras.textMuted
                    )
                }

                // Simulated Ad Banner slot
                if (!state.browserShieldEnabled) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x33FF3B30))
                            .border(1.dp, Color(0x88FF3B30), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "[AD] Third-party ad network banner loaded (doubleclick.net)",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(extras.signalOrangeSoft)
                            .border(1.dp, extras.signalOrange.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "SHIELD ACTIVE · Ad slot & behavioral scripts removed cleanly.",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = extras.signalOrange
                        )
                    }
                }

                Text(
                    text = "Minimal Privacy Reader",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGrotesk),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Absolute Browser isolates cookies per tab, routes requests through ${state.activeNode.city} (${state.activeNode.maskedIp}), and blocks fingerprinting APIs before scripts execute.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extras.textMuted
                )

                if (!state.browserShieldEnabled) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x28E5A93C))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "[TRACKER] Pixel beacon active: analytics.tracker-sdk.io",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun PhoneMiniApp(
    state: AbsoluteUiState,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onCall: () -> Unit,
    onEndCall: () -> Unit
) {
    val extras = AbsoluteTheme.extras
    val keypad = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("*", "0", "#")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.callActiveWith != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(extras.signalOrangeSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = "Encrypted call",
                    tint = extras.signalOrange,
                    modifier = Modifier.size(34.dp)
                )
            }
            Text(
                text = state.callActiveWith,
                style = MaterialTheme.typography.displayMedium.copy(fontFamily = JetBrainsMono),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "SRTP ENCRYPTED · ${state.activeNode.city.uppercase()} RELAY",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                color = extras.signalOrange
            )
            Spacer(modifier = Modifier.height(24.dp))
            Surface(
                onClick = onEndCall,
                shape = CircleShape,
                color = Color(0xFFFF3B30),
                modifier = Modifier
                    .size(68.dp)
                    .testTag("phone_end_call_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.CallEnd,
                        contentDescription = "End call",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        } else {
            // Readout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = state.dialedNumber.ifEmpty { "+41 44 580 19 20" },
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 1.sp
                    ),
                    color = if (state.dialedNumber.isEmpty()) extras.textDim else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onBackspace,
                    modifier = Modifier.testTag("phone_backspace")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Backspace,
                        contentDescription = "Delete digit",
                        tint = extras.textMuted
                    )
                }
            }

            HorizontalDivider(color = extras.subtleBorder)

            keypad.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { digit ->
                        Surface(
                            onClick = { onDigit(digit) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, extras.subtleBorder),
                            modifier = Modifier
                                .size(66.dp)
                                .testTag("phone_key_$digit")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = digit,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMono),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                onClick = onCall,
                shape = CircleShape,
                color = extras.signalOrange,
                modifier = Modifier
                    .size(66.dp)
                    .testTag("phone_call_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Start encrypted call",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun MessagesMiniApp(
    state: AbsoluteUiState,
    onSendMessage: (String) -> Unit
) {
    val extras = AbsoluteTheme.extras
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(extras.signalOrangeSoft)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = "END-TO-END ENCRYPTED · ZERO METADATA LOGGING",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold
                ),
                color = extras.signalOrange
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp, max = 300.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isOutgoing) Arrangement.End else Arrangement.Start
                ) {
                    Column(
                        modifier = Modifier
                            .width(260.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (msg.isOutgoing) extras.bentoDarkCard else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                1.dp,
                                if (msg.isOutgoing) extras.signalOrange.copy(alpha = 0.45f) else extras.subtleBorder,
                                RoundedCornerShape(18.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (msg.isOutgoing) extras.bentoDarkInk else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = msg.timestamp,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontSize = 9.sp),
                            color = if (msg.isOutgoing) extras.bentoDarkMuted else extras.textDim
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Encrypted message...", style = MaterialTheme.typography.bodyMedium) },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = extras.signalOrange,
                    unfocusedBorderColor = extras.subtleBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("messages_input")
            )
            Surface(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSendMessage(draft)
                        draft = ""
                    }
                },
                shape = CircleShape,
                color = extras.signalOrange,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("messages_send_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send encrypted message",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CameraMiniApp(
    state: AbsoluteUiState,
    onToggleGrid: () -> Unit,
    onCapture: () -> Unit
) {
    val extras = AbsoluteTheme.extras
    var showFlash by remember { mutableStateOf(false) }

    LaunchedEffect(state.cameraFlashTrigger) {
        if (state.cameraFlashTrigger > 0) {
            showFlash = true
            delay(140L)
            showFlash = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0A0A0B))
                .border(1.dp, extras.bentoDarkBorder, RoundedCornerShape(24.dp))
        ) {
            // Viewfinder reticle + rule-of-thirds grid
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (state.cameraGridEnabled) {
                    val gridColor = Color.White.copy(alpha = 0.22f)
                    drawLine(gridColor, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), 1f)
                    drawLine(gridColor, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), 1f)
                    drawLine(gridColor, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), 1f)
                    drawLine(gridColor, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), 1f)
                }
                // Center focus reticle
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawCircle(
                    color = Color(0xFFFF5E00),
                    radius = 22.dp.toPx(),
                    center = Offset(cx, cy),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
                )
            }

            // GPS & EXIF Scrubbed badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC0B0B0C))
                    .border(1.dp, extras.signalOrange.copy(alpha = 0.6f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "GPS & EXIF SCRUBBED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold
                    ),
                    color = extras.signalOrange
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC0B0B0C))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "SHOTS: ${state.cameraShotCount}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                    color = Color(0xFFF4F4F2)
                )
            }

            // Animated shutter flash overlay
            androidx.compose.animation.AnimatedVisibility(
                visible = showFlash,
                enter = fadeIn(tween(40)),
                exit = fadeOut(tween(120)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(modifier = Modifier.fillMaxSize().background(Color.White))
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onToggleGrid,
                shape = CircleShape,
                color = if (state.cameraGridEnabled) extras.signalOrangeSoft else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, if (state.cameraGridEnabled) extras.signalOrange else extras.subtleBorder),
                modifier = Modifier
                    .size(52.dp)
                    .testTag("camera_grid_toggle")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.GridOn,
                        contentDescription = "Toggle grid",
                        tint = if (state.cameraGridEnabled) extras.signalOrange else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Industrial shutter ring
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                    .clickable(onClick = onCapture)
                    .testTag("camera_shutter_button")
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface)
                )
            }

            Spacer(modifier = Modifier.size(52.dp))
        }
    }
}

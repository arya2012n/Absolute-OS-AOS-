package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AbsoluteUiState
import com.example.model.MiniAppId
import com.example.ui.components.AbsoluteBottomBar
import com.example.ui.components.AbsoluteStatusBar
import com.example.ui.components.FloatingToastHost
import com.example.ui.components.formatTimeShort
import com.example.ui.components.iconVector
import com.example.ui.miniapps.BrowserMiniApp
import com.example.ui.miniapps.CameraMiniApp
import com.example.ui.miniapps.FilesMiniApp
import com.example.ui.miniapps.GalleryMiniApp
import com.example.ui.miniapps.MapsMiniApp
import com.example.ui.miniapps.MessagesMiniApp
import com.example.ui.miniapps.PhoneMiniApp
import com.example.ui.miniapps.QuickSearchSheetContent
import com.example.ui.miniapps.SettingsMiniApp
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ShieldScreen
import com.example.ui.screens.WidgetsScreen
import com.example.ui.theme.AbsoluteOsTheme
import com.example.ui.theme.AbsoluteTheme
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import com.example.viewmodel.AbsoluteViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AbsoluteViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(state.isDarkTheme) {
                if (state.isDarkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        ),
                        navigationBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    )
                }
            }

            AbsoluteOsTheme(darkTheme = state.isDarkTheme) {
                AbsoluteOsShell(state = state, viewModel = vm)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AbsoluteOsShell(
    state: AbsoluteUiState,
    viewModel: AbsoluteViewModel
) {
    val extras = AbsoluteTheme.extras
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = state.currentPage, pageCount = { 3 })

    // Keep ViewModel synced when user swipes
    LaunchedEffect(pagerState.currentPage) {
        if (state.currentPage != pagerState.currentPage) {
            viewModel.setCurrentPage(pagerState.currentPage)
        }
    }

    // Keep Pager synced when ViewModel or tab switches page
    LaunchedEffect(state.currentPage) {
        if (pagerState.currentPage != state.currentPage) {
            pagerState.animateScrollToPage(state.currentPage)
        }
    }

    // Back button behavior on secondary pages
    BackHandler(enabled = state.activeMiniApp != null || state.isSearchOpen || state.currentPage != 0) {
        when {
            state.activeMiniApp != null -> viewModel.closeMiniApp()
            state.isSearchOpen -> viewModel.setSearchOpen(false)
            state.currentPage != 0 -> viewModel.setCurrentPage(0)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (state.isDarkTheme) Color(0xFF070708) else Color(0xFFE7E7E2)
            )
    ) {
        val isWideScreen = maxWidth >= 700.dp

        val osContent: @Composable (Modifier) -> Unit = { phoneMod ->
            Box(
                modifier = phoneMod
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // 3-screen swipeable HorizontalPager
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (page) {
                        0 -> HomeScreen(
                            state = state,
                            onToggleTheme = viewModel::toggleTheme,
                            onOpenShieldHub = { viewModel.setCurrentPage(2) },
                            onOpenApp = viewModel::openMiniApp,
                            onOpenSearch = { viewModel.setSearchOpen(true) },
                            modifier = Modifier.padding(top = 56.dp)
                        )
                        1 -> WidgetsScreen(
                            state = state,
                            onToggleClockFormat = viewModel::toggleClockFormat,
                            onSwitchNode = viewModel::cycleNextNode,
                            onOpenShieldHub = { viewModel.setCurrentPage(2) },
                            modifier = Modifier.padding(top = 56.dp)
                        )
                        2 -> ShieldScreen(
                            state = state,
                            onToggleVpn = viewModel::toggleVpnConnection,
                            onImportOvpnContent = viewModel::importOvpnContent,
                            onLoadSampleOvpn = viewModel::loadSampleOvpn,
                            onToggleSuiteSetting = viewModel::toggleSuiteSetting,
                            onToggleAppFirewall = viewModel::toggleAppFirewall,
                            onSimulateBurst = { viewModel.simulateThreatBurst(5) },
                            onClearLog = viewModel::clearFirewallLog,
                            modifier = Modifier.padding(top = 56.dp)
                        )
                    }
                }

                // Persistent Dynamic Island top status bar
                AbsoluteStatusBar(
                    timeLabel = formatTimeShort(
                        state.clockHour24,
                        state.clockMinute,
                        state.is24HourClock
                    ),
                    vpnConnected = state.vpnConnected,
                    nodeCode = state.activeNode.countryCode,
                    onIslandClick = {
                        viewModel.setCurrentPage(2)
                    },
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Floating Toast notification below status bar
                FloatingToastHost(
                    toast = state.toast,
                    onDismiss = viewModel::dismissToast,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = 54.dp)
                )

                // Floating Bottom Tab & Gesture Bar
                AbsoluteBottomBar(
                    currentPage = pagerState.currentPage,
                    onSelectPage = { idx ->
                        scope.launch {
                            pagerState.animateScrollToPage(idx)
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        if (isWideScreen) {
            // Centered phone frame + Quick-Control Rail on tablets / foldables
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(412.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(42.dp))
                        .border(2.dp, extras.subtleBorder, RoundedCornerShape(42.dp))
                ) {
                    osContent(Modifier.fillMaxSize())
                }

                TabletQuickControlRail(
                    state = state,
                    onToggleTheme = viewModel::toggleTheme,
                    onToggleVpn = viewModel::toggleVpnConnection,
                    onSimulateBurst = { viewModel.simulateThreatBurst(5) },
                    onLoadSampleOvpn = viewModel::loadSampleOvpn,
                    onJumpPage = { p -> scope.launch { pagerState.animateScrollToPage(p) } }
                )
            }
        } else {
            osContent(Modifier.fillMaxSize())
        }

        // Slide-up Mini App Modal Bottom Sheet
        state.activeMiniApp?.let { appId ->
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = viewModel::closeMiniApp,
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp)
                ) {
                    // Mini App Sheet Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = appId.iconVector(),
                                    contentDescription = appId.displayName,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = appId.displayName,
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGrotesk),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = appId.packageHint,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                    color = extras.textMuted
                                )
                            }
                        }
                        IconButton(
                            onClick = viewModel::closeMiniApp,
                            modifier = Modifier.testTag("mini_app_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close mini app",
                                tint = extras.textMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    when (appId) {
                        MiniAppId.BROWSER -> BrowserMiniApp(
                            state = state,
                            onUpdateUrl = viewModel::updateBrowserUrl,
                            onToggleShield = viewModel::toggleBrowserShield
                        )
                        MiniAppId.PHONE -> PhoneMiniApp(
                            state = state,
                            onDigit = viewModel::appendDialDigit,
                            onBackspace = viewModel::deleteDialDigit,
                            onCall = viewModel::triggerEncryptedCall,
                            onEndCall = viewModel::endCall
                        )
                        MiniAppId.MESSAGES -> MessagesMiniApp(
                            state = state,
                            onSendMessage = viewModel::sendMessage
                        )
                        MiniAppId.CAMERA -> CameraMiniApp(
                            state = state,
                            onToggleGrid = viewModel::toggleCameraGrid,
                            onCapture = viewModel::capturePhoto
                        )
                        MiniAppId.GALLERY -> GalleryMiniApp()
                        MiniAppId.MAPS -> MapsMiniApp(
                            state = state,
                            onSelectNode = viewModel::selectNode
                        )
                        MiniAppId.FILES -> FilesMiniApp(
                            state = state,
                            onActivateProfile = viewModel::activateProfile,
                            onLoadSample = viewModel::loadSampleOvpn
                        )
                        MiniAppId.SETTINGS -> SettingsMiniApp(
                            state = state,
                            onToggleTheme = viewModel::toggleTheme,
                            onToggleClockFormat = viewModel::toggleClockFormat,
                            onToggleBootConnect = { viewModel.toggleSuiteSetting("boot") }
                        )
                    }
                }
            }
        }

        // Quick App Search Sheet
        if (state.isSearchOpen) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.setSearchOpen(false) },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                QuickSearchSheetContent(
                    state = state,
                    onQueryChange = viewModel::updateSearchQuery,
                    onLaunchApp = viewModel::openMiniApp
                )
            }
        }
    }
}

@Composable
private fun TabletQuickControlRail(
    state: AbsoluteUiState,
    onToggleTheme: () -> Unit,
    onToggleVpn: () -> Unit,
    onSimulateBurst: () -> Unit,
    onLoadSampleOvpn: () -> Unit,
    onJumpPage: (Int) -> Unit
) {
    val extras = AbsoluteTheme.extras
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = extras.cardSurface,
        border = BorderStroke(1.dp, extras.subtleBorder),
        modifier = Modifier.width(236.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "QUICK CONTROL RAIL",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMono,
                    letterSpacing = 1.2.sp
                ),
                color = extras.textMuted
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = extras.bentoDarkCard,
                border = BorderStroke(1.dp, if (state.vpnConnected) extras.signalOrange else extras.bentoDarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (state.vpnConnected) "TUNNEL LIVE" else "DISCONNECTED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (state.vpnConnected) extras.signalOrange else extras.bentoDarkMuted
                    )
                    Text(
                        text = state.activeNode.maskedIp,
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
                        color = extras.bentoDarkInk
                    )
                    Text(
                        text = "${state.totalBlocked} threats blocked",
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.bentoDarkMuted
                    )
                }
            }

            RailActionButton(
                label = if (state.isDarkTheme) "Light Mode" else "Dark Mode",
                icon = if (state.isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                onClick = onToggleTheme
            )
            RailActionButton(
                label = if (state.vpnConnected) "Disconnect VPN" else "Connect VPN",
                icon = Icons.Outlined.PowerSettingsNew,
                accent = state.vpnConnected,
                onClick = onToggleVpn
            )
            RailActionButton(
                label = "Simulate Burst",
                icon = Icons.Outlined.Bolt,
                accent = true,
                onClick = onSimulateBurst
            )
            RailActionButton(
                label = "Load Sample .ovpn",
                icon = Icons.Outlined.Description,
                onClick = onLoadSampleOvpn
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "JUMP TO SCREEN",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                color = extras.textDim
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("HOME", "DATA", "VPN").forEachIndexed { idx, label ->
                    val sel = state.currentPage == idx
                    Surface(
                        onClick = { onJumpPage(idx) },
                        shape = CircleShape,
                        color = if (sel) extras.signalOrange else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RailActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Boolean = false,
    onClick: () -> Unit
) {
    val extras = AbsoluteTheme.extras
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (accent) extras.signalOrangeSoft else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (accent) extras.signalOrange.copy(alpha = 0.5f) else extras.subtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (accent) extras.signalOrange else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OvpnParser
import com.example.model.AbsoluteUiState
import com.example.model.AppFirewallState
import com.example.model.ChatMessage
import com.example.model.DayStat
import com.example.model.FirewallEvent
import com.example.model.MiniAppId
import com.example.model.OvpnProfile
import com.example.model.ProtectionSuite
import com.example.model.ThreatTag
import com.example.model.ToastNotification
import com.example.model.VpnNode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class AbsoluteViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs: SharedPreferences =
        application.getSharedPreferences("absolute_os_prefs", Context.MODE_PRIVATE)

    private var eventIdCounter = 100L
    private var toastIdCounter = 1L

    private val defaultNodes = listOf(
        VpnNode(
            id = "zurich",
            city = "Zurich",
            country = "Switzerland",
            countryCode = "CH",
            maskedIp = "185.156.73.42",
            lat = 47.3769f,
            lon = 8.5417f,
            latencyMs = 18,
            coordinatesLabel = "47.38° N, 8.54° E"
        ),
        VpnNode(
            id = "reykjavik",
            city = "Reykjavik",
            country = "Iceland",
            countryCode = "IS",
            maskedIp = "193.200.14.88",
            lat = 64.1466f,
            lon = -21.9426f,
            latencyMs = 34,
            coordinatesLabel = "64.15° N, 21.94° W"
        ),
        VpnNode(
            id = "osaka",
            city = "Osaka",
            country = "Japan",
            countryCode = "JP",
            maskedIp = "103.214.68.19",
            lat = 34.6937f,
            lon = 135.5023f,
            latencyMs = 112,
            coordinatesLabel = "34.69° N, 135.50° E"
        ),
        VpnNode(
            id = "seattle",
            city = "Seattle",
            country = "United States",
            countryCode = "US",
            maskedIp = "198.54.132.71",
            lat = 47.6062f,
            lon = -122.3321f,
            latencyMs = 47,
            coordinatesLabel = "47.61° N, 122.33° W"
        )
    )

    private val builtInProfile = OvpnProfile(
        id = "builtin-ch",
        name = "Absolute Core CH",
        remoteHost = "ch-zrh-01.absolute.vpn",
        remotePort = 1194,
        protocol = "UDP",
        cipher = "AES-256-GCM",
        dev = "TUN",
        auth = "SHA256",
        rawSizeBytes = 2480,
        importedAtLabel = "Built-in",
        isBuiltIn = true
    )

    private val initialApps = listOf(
        AppFirewallState(MiniAppId.BROWSER, true, 148),
        AppFirewallState(MiniAppId.PHONE, true, 6),
        AppFirewallState(MiniAppId.MESSAGES, true, 19),
        AppFirewallState(MiniAppId.CAMERA, true, 4),
        AppFirewallState(MiniAppId.GALLERY, true, 11),
        AppFirewallState(MiniAppId.MAPS, true, 37),
        AppFirewallState(MiniAppId.FILES, true, 8),
        AppFirewallState(MiniAppId.SETTINGS, true, 12)
    )

    private val initialLogs = listOf(
        FirewallEvent(1L, ThreatTag.AD, "doubleclick.net", MiniAppId.BROWSER, "17:28:12"),
        FirewallEvent(2L, ThreatTag.TRK, "graph.instagram.com", MiniAppId.BROWSER, "17:27:49"),
        FirewallEvent(3L, ThreatTag.IP, "telemetry.sdk.io", MiniAppId.MAPS, "17:26:58"),
        FirewallEvent(4L, ThreatTag.AD, "ads.mopub.com", MiniAppId.BROWSER, "17:25:14"),
        FirewallEvent(5L, ThreatTag.TRK, "mixpanel.com", MiniAppId.MESSAGES, "17:24:03"),
        FirewallEvent(6L, ThreatTag.IP, "stun.l.google.com", MiniAppId.PHONE, "17:22:41")
    )

    private val initialWeekly = listOf(
        DayStat("M", 182),
        DayStat("T", 214),
        DayStat("W", 164),
        DayStat("T", 279),
        DayStat("F", 241),
        DayStat("S", 198),
        DayStat("S", 245)
    )

    private val initialMessages = listOf(
        ChatMessage(1L, "Keys verified via safety number. Session is end-to-end encrypted.", false, "16:40"),
        ChatMessage(2L, "Routing through Zurich exit node now. Zero WebRTC leaks detected.", true, "16:42"),
        ChatMessage(3L, "Drop the .ovpn profile into Files when you rotate to Reykjavik.", false, "16:44")
    )

    private val threatCatalog = listOf(
        Triple(ThreatTag.AD, "pagead2.googlesyndication.com", MiniAppId.BROWSER),
        Triple(ThreatTag.AD, "adservice.google.com", MiniAppId.BROWSER),
        Triple(ThreatTag.AD, "taboola.com", MiniAppId.BROWSER),
        Triple(ThreatTag.AD, "unityads.unity3d.com", MiniAppId.GALLERY),
        Triple(ThreatTag.TRK, "connect.facebook.net", MiniAppId.BROWSER),
        Triple(ThreatTag.TRK, "analytics.tiktok.com", MiniAppId.MESSAGES),
        Triple(ThreatTag.TRK, "amplitude.com", MiniAppId.FILES),
        Triple(ThreatTag.TRK, "branch.io", MiniAppId.MAPS),
        Triple(ThreatTag.TRK, "crashlytics.com", MiniAppId.SETTINGS),
        Triple(ThreatTag.IP, "stun.rtc-relay.net", MiniAppId.PHONE),
        Triple(ThreatTag.IP, "geoip.tracker-node.io", MiniAppId.MAPS),
        Triple(ThreatTag.IP, "exif-ping.cloudcam.net", MiniAppId.CAMERA)
    )

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<AbsoluteUiState> = _uiState.asStateFlow()

    init {
        startClockAndSessionLoop()
        if (_uiState.value.suite.autoConnectOnBoot) {
            pushToast("OpenVPN auto-connected via ${_uiState.value.activeNode.city}", isAccent = true)
        }
    }

    private fun createInitialState(): AbsoluteUiState {
        val isDark = prefs.getBoolean("is_dark", true)
        val is24h = prefs.getBoolean("is_24h", true)
        val autoBoot = prefs.getBoolean("auto_boot", true)
        val nodeId = prefs.getString("node_id", "zurich") ?: "zurich"
        val cal = Calendar.getInstance()
        val dayFmt = SimpleDateFormat("EEEE", Locale.US)
        val dateFmt = SimpleDateFormat("MMM d", Locale.US)

        return AbsoluteUiState(
            isDarkTheme = isDark,
            is24HourClock = is24h,
            vpnConnected = autoBoot,
            vpnSessionSeconds = if (autoBoot) 421L else 0L,
            activeNodeId = nodeId,
            nodes = defaultNodes,
            profiles = listOf(builtInProfile),
            activeProfileId = builtInProfile.id,
            suite = ProtectionSuite(autoConnectOnBoot = autoBoot),
            apps = initialApps,
            firewallLog = initialLogs,
            weeklyStats = initialWeekly,
            adsBlockedTotal = 148,
            trackersBlockedTotal = 68,
            ipLeaksBlockedTotal = 29,
            messages = initialMessages,
            clockHour24 = cal.get(Calendar.HOUR_OF_DAY),
            clockMinute = cal.get(Calendar.MINUTE),
            clockSecond = cal.get(Calendar.SECOND),
            dayOfWeekUpper = dayFmt.format(cal.time).uppercase(Locale.US),
            dateLabel = dateFmt.format(cal.time).uppercase(Locale.US)
        )
    }

    private fun startClockAndSessionLoop() {
        viewModelScope.launch {
            val dayFmt = SimpleDateFormat("EEEE", Locale.US)
            val dateFmt = SimpleDateFormat("MMM d", Locale.US)
            while (true) {
                val cal = Calendar.getInstance()
                _uiState.update { state ->
                    state.copy(
                        clockHour24 = cal.get(Calendar.HOUR_OF_DAY),
                        clockMinute = cal.get(Calendar.MINUTE),
                        clockSecond = cal.get(Calendar.SECOND),
                        dayOfWeekUpper = dayFmt.format(cal.time).uppercase(Locale.US),
                        dateLabel = dateFmt.format(cal.time).uppercase(Locale.US),
                        vpnSessionSeconds = if (state.vpnConnected) state.vpnSessionSeconds + 1L else 0L
                    )
                }
                delay(1000L)
            }
        }
    }

    fun toggleTheme() {
        _uiState.update {
            val next = !it.isDarkTheme
            prefs.edit().putBoolean("is_dark", next).apply()
            it.copy(isDarkTheme = next)
        }
        pushToast(if (_uiState.value.isDarkTheme) "Matte Dark mode enabled" else "Warm Paper Light mode enabled")
    }

    fun toggleClockFormat() {
        _uiState.update {
            val next = !it.is24HourClock
            prefs.edit().putBoolean("is_24h", next).apply()
            it.copy(is24HourClock = next)
        }
        pushToast(if (_uiState.value.is24HourClock) "24-hour clock format" else "12-hour clock format")
    }

    fun setCurrentPage(page: Int) {
        _uiState.update { it.copy(currentPage = page.coerceIn(0, 2)) }
    }

    fun toggleVpnConnection() {
        val next = !_uiState.value.vpnConnected
        _uiState.update {
            it.copy(
                vpnConnected = next,
                vpnSessionSeconds = if (next) 0L else 0L
            )
        }
        if (next) {
            pushToast("Tunnel UP · ${_uiState.value.activeNode.city} (${_uiState.value.activeNode.maskedIp})", isAccent = true)
        } else {
            val killHint = if (_uiState.value.suite.vpnKillSwitch) " (Kill Switch armed)" else ""
            pushToast("Tunnel disconnected$killHint")
        }
    }

    fun cycleNextNode() {
        val list = _uiState.value.nodes
        val idx = list.indexOfFirst { it.id == _uiState.value.activeNodeId }
        val next = list[(idx + 1) % list.size]
        selectNode(next.id)
    }

    fun selectNode(nodeId: String) {
        val target = _uiState.value.nodes.firstOrNull { it.id == nodeId } ?: return
        prefs.edit().putString("node_id", target.id).apply()
        _uiState.update { state ->
            // Update built-in profile endpoint so Shield reflects the node switch cleanly
            val updatedProfiles = state.profiles.map { prof ->
                if (prof.isBuiltIn) {
                    val code = target.countryCode.lowercase(Locale.US)
                    val cityShort = target.city.take(3).lowercase(Locale.US)
                    prof.copy(
                        name = "Absolute Core ${target.countryCode}",
                        remoteHost = "$code-$cityShort-01.absolute.vpn"
                    )
                } else prof
            }
            state.copy(
                activeNodeId = target.id,
                profiles = updatedProfiles,
                vpnConnected = true,
                vpnSessionSeconds = 0L
            )
        }
        pushToast("Exit node switched to ${target.city} · ${target.maskedIp}", isAccent = true)
    }

    fun importOvpnContent(fileName: String, content: String) {
        OvpnParser.parse(fileName, content)
            .onSuccess { parsed ->
                _uiState.update { state ->
                    val existingFiltered = state.profiles.filterNot {
                        it.remoteHost == parsed.remoteHost && it.remotePort == parsed.remotePort && !it.isBuiltIn
                    }
                    state.copy(
                        profiles = listOf(parsed) + existingFiltered,
                        activeProfileId = parsed.id,
                        vpnConnected = true,
                        vpnSessionSeconds = 0L
                    )
                }
                pushToast("Imported ${parsed.name} (${parsed.protocol} ${parsed.remotePort})", isAccent = true)
            }
            .onFailure { err ->
                pushToast("Invalid .ovpn: ${err.message ?: "Parse error"}")
            }
    }

    fun loadSampleOvpn() {
        importOvpnContent(OvpnParser.SAMPLE_OVPN_FILENAME, OvpnParser.SAMPLE_OVPN_CONTENT)
    }

    fun activateProfile(profileId: String) {
        val prof = _uiState.value.profiles.firstOrNull { it.id == profileId } ?: return
        _uiState.update {
            it.copy(
                activeProfileId = prof.id,
                vpnConnected = true,
                vpnSessionSeconds = 0L
            )
        }
        pushToast("Active profile: ${prof.name}", isAccent = true)
    }

    fun toggleSuiteSetting(key: String) {
        _uiState.update { state ->
            val s = state.suite
            val next = when (key) {
                "ad" -> s.copy(globalAdBlocker = !s.globalAdBlocker)
                "tracker" -> s.copy(crossAppTrackerShield = !s.crossAppTrackerShield)
                "doh" -> s.copy(dnsOverHttps = !s.dnsOverHttps)
                "kill" -> s.copy(vpnKillSwitch = !s.vpnKillSwitch)
                "fp" -> s.copy(antiFingerprinting = !s.antiFingerprinting)
                "boot" -> {
                    val b = !s.autoConnectOnBoot
                    prefs.edit().putBoolean("auto_boot", b).apply()
                    s.copy(autoConnectOnBoot = b)
                }
                else -> s
            }
            state.copy(suite = next)
        }
        val msg = when (key) {
            "ad" -> if (_uiState.value.suite.globalAdBlocker) "Global Ad Blocker enabled" else "Global Ad Blocker paused"
            "tracker" -> if (_uiState.value.suite.crossAppTrackerShield) "Cross-App Tracker Shield ON" else "Tracker Shield paused"
            "doh" -> if (_uiState.value.suite.dnsOverHttps) "DNS-over-HTTPS active" else "DoH disabled"
            "kill" -> if (_uiState.value.suite.vpnKillSwitch) "VPN Kill Switch armed" else "Kill Switch disarmed"
            "fp" -> if (_uiState.value.suite.antiFingerprinting) "Anti-Fingerprinting enabled" else "Anti-Fingerprinting off"
            "boot" -> if (_uiState.value.suite.autoConnectOnBoot) "Auto-Connect on boot ON" else "Auto-Connect on boot OFF"
            else -> "Setting updated"
        }
        pushToast(msg, isAccent = key in listOf("ad", "tracker", "boot"))
    }

    fun toggleAppFirewall(appId: MiniAppId) {
        var nowProtected = true
        _uiState.update { state ->
            val updated = state.apps.map { item ->
                if (item.appId == appId) {
                    nowProtected = !item.isProtected
                    item.copy(isProtected = nowProtected)
                } else item
            }
            state.copy(apps = updated)
        }
        pushToast("${appId.displayName}: ${if (nowProtected) "Firewall protected" else "Firewall bypassed"}")
    }

    fun simulateThreatBurst(count: Int = 5) {
        val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.US)
        val nowStr = timeFmt.format(Date())
        var adDelta = 0
        var trkDelta = 0
        var ipDelta = 0
        val appDeltas = mutableMapOf<MiniAppId, Int>()
        val newEvents = mutableListOf<FirewallEvent>()

        repeat(count) {
            val pick = threatCatalog[Random.nextInt(threatCatalog.size)]
            when (pick.first) {
                ThreatTag.AD -> adDelta++
                ThreatTag.TRK -> trkDelta++
                ThreatTag.IP -> ipDelta++
            }
            appDeltas[pick.third] = (appDeltas[pick.third] ?: 0) + 1
            newEvents.add(
                FirewallEvent(
                    id = ++eventIdCounter,
                    tag = pick.first,
                    domain = pick.second,
                    appId = pick.third,
                    timestamp = nowStr
                )
            )
        }

        _uiState.update { state ->
            val updatedApps = state.apps.map { app ->
                val d = appDeltas[app.appId] ?: 0
                if (d > 0) app.copy(blockedCount = app.blockedCount + d) else app
            }
            val updatedWeekly = state.weeklyStats.mapIndexed { index, stat ->
                if (index == state.weeklyStats.lastIndex) {
                    stat.copy(count = stat.count + count)
                } else stat
            }
            state.copy(
                adsBlockedTotal = state.adsBlockedTotal + adDelta,
                trackersBlockedTotal = state.trackersBlockedTotal + trkDelta,
                ipLeaksBlockedTotal = state.ipLeaksBlockedTotal + ipDelta,
                apps = updatedApps,
                weeklyStats = updatedWeekly,
                firewallLog = (newEvents + state.firewallLog).take(60)
            )
        }
        pushToast("Blocked $count threats ($adDelta AD · $trkDelta TRK · $ipDelta IP)", isAccent = true)
    }

    fun clearFirewallLog() {
        _uiState.update { it.copy(firewallLog = emptyList()) }
        pushToast("Firewall log cleared")
    }

    // Search modal
    fun setSearchOpen(open: Boolean) {
        _uiState.update { it.copy(isSearchOpen = open, searchQuery = if (!open) "" else it.searchQuery) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    // Mini Apps
    fun openMiniApp(appId: MiniAppId) {
        _uiState.update { it.copy(activeMiniApp = appId, isSearchOpen = false, searchQuery = "") }
    }

    fun closeMiniApp() {
        _uiState.update { it.copy(activeMiniApp = null, callActiveWith = null) }
    }

    // Browser actions
    fun updateBrowserUrl(url: String) {
        _uiState.update { it.copy(browserUrl = url) }
    }

    fun toggleBrowserShield() {
        _uiState.update { it.copy(browserShieldEnabled = !it.browserShieldEnabled) }
        val enabled = _uiState.value.browserShieldEnabled
        pushToast(if (enabled) "Browser Shield ON — ads & scripts stripped" else "Browser Shield PAUSED", isAccent = enabled)
    }

    // Phone actions
    fun appendDialDigit(digit: String) {
        _uiState.update {
            if (it.dialedNumber.length < 18) it.copy(dialedNumber = it.dialedNumber + digit) else it
        }
    }

    fun deleteDialDigit() {
        _uiState.update {
            if (it.dialedNumber.isNotEmpty()) it.copy(dialedNumber = it.dialedNumber.dropLast(1)) else it
        }
    }

    fun triggerEncryptedCall() {
        val number = _uiState.value.dialedNumber.ifBlank { "+41 44 580 19 20" }
        _uiState.update { it.copy(callActiveWith = number) }
        pushToast("SRTP encrypted call initiated", isAccent = true)
    }

    fun endCall() {
        _uiState.update { it.copy(callActiveWith = null) }
        pushToast("Call ended")
    }

    // Messages actions
    fun sendMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val fmt = SimpleDateFormat("HH:mm", Locale.US)
        val msg = ChatMessage(
            id = ++eventIdCounter,
            text = trimmed,
            isOutgoing = true,
            timestamp = fmt.format(Date())
        )
        _uiState.update { it.copy(messages = it.messages + msg) }
        viewModelScope.launch {
            delay(800L)
            val reply = ChatMessage(
                id = ++eventIdCounter,
                text = "Received over Zero-Tracker tunnel. Metadata scrubbed.",
                isOutgoing = false,
                timestamp = fmt.format(Date())
            )
            _uiState.update { it.copy(messages = it.messages + reply) }
        }
    }

    // Camera actions
    fun toggleCameraGrid() {
        _uiState.update { it.copy(cameraGridEnabled = !it.cameraGridEnabled) }
    }

    fun capturePhoto() {
        _uiState.update {
            it.copy(
                cameraShotCount = it.cameraShotCount + 1,
                cameraFlashTrigger = it.cameraFlashTrigger + 1
            )
        }
        pushToast("Captured — GPS & EXIF metadata scrubbed", isAccent = true)
    }

    fun pushToast(message: String, isAccent: Boolean = false) {
        val id = ++toastIdCounter
        _uiState.update { it.copy(toast = ToastNotification(id, message, isAccent)) }
        viewModelScope.launch {
            delay(2600L)
            _uiState.update { state ->
                if (state.toast?.id == id) state.copy(toast = null) else state
            }
        }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toast = null) }
    }
}

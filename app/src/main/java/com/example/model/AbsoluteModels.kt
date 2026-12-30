package com.example.model

enum class MiniAppId(
    val displayName: String,
    val subtitle: String,
    val packageHint: String
) {
    BROWSER("Absolute Browser", "Ad-free private web", "os.absolute.browser"),
    PHONE("Phone", "Encrypted dialer", "os.absolute.dialer"),
    MESSAGES("Messages", "Zero-tracker SMS", "os.absolute.messages"),
    CAMERA("Camera", "EXIF/GPS stripped", "os.absolute.camera"),
    GALLERY("Gallery", "Offline encrypted vault", "os.absolute.vault"),
    MAPS("Maps", "Privacy maps + GPS spoof", "os.absolute.maps"),
    FILES("Files", "Encrypted storage & .ovpn", "os.absolute.files"),
    SETTINGS("Settings", "Theme, clock & VpnService", "os.absolute.settings")
}

enum class ThreatTag(val label: String) {
    AD("AD"),
    TRK("TRK"),
    IP("IP")
}

data class VpnNode(
    val id: String,
    val city: String,
    val country: String,
    val countryCode: String,
    val maskedIp: String,
    val lat: Float,
    val lon: Float,
    val latencyMs: Int,
    val coordinatesLabel: String
)

data class OvpnProfile(
    val id: String,
    val name: String,
    val remoteHost: String,
    val remotePort: Int,
    val protocol: String,
    val cipher: String,
    val dev: String,
    val auth: String,
    val rawSizeBytes: Int,
    val importedAtLabel: String,
    val isBuiltIn: Boolean = false
) {
    val endpoint: String get() = "$remoteHost:$remotePort"
}

data class FirewallEvent(
    val id: Long,
    val tag: ThreatTag,
    val domain: String,
    val appId: MiniAppId,
    val timestamp: String
)

data class DayStat(
    val label: String,
    val count: Int
)

data class ChatMessage(
    val id: Long,
    val text: String,
    val isOutgoing: Boolean,
    val timestamp: String
)

data class ProtectionSuite(
    val globalAdBlocker: Boolean = true,
    val crossAppTrackerShield: Boolean = true,
    val dnsOverHttps: Boolean = true,
    val vpnKillSwitch: Boolean = true,
    val antiFingerprinting: Boolean = true,
    val autoConnectOnBoot: Boolean = true
)

data class VaultPhoto(
    val id: String,
    val title: String,
    val meta: String,
    val drawableRes: Int
)

data class AppFirewallState(
    val appId: MiniAppId,
    val isProtected: Boolean = true,
    val blockedCount: Int = 0
)

data class ToastNotification(
    val id: Long,
    val message: String,
    val isAccent: Boolean = false
)

data class AbsoluteUiState(
    val isDarkTheme: Boolean = true,
    val is24HourClock: Boolean = true,
    val currentPage: Int = 0,
    val vpnConnected: Boolean = true,
    val vpnSessionSeconds: Long = 0L,
    val activeNodeId: String = "zurich",
    val nodes: List<VpnNode> = emptyList(),
    val profiles: List<OvpnProfile> = emptyList(),
    val activeProfileId: String = "builtin-ch",
    val suite: ProtectionSuite = ProtectionSuite(),
    val apps: List<AppFirewallState> = emptyList(),
    val firewallLog: List<FirewallEvent> = emptyList(),
    val weeklyStats: List<DayStat> = emptyList(),
    val adsBlockedTotal: Int = 0,
    val trackersBlockedTotal: Int = 0,
    val ipLeaksBlockedTotal: Int = 0,
    val activeMiniApp: MiniAppId? = null,
    val isSearchOpen: Boolean = false,
    val searchQuery: String = "",
    // Mini-app states
    val browserUrl: String = "https://news.ycombinator.com",
    val browserShieldEnabled: Boolean = true,
    val dialedNumber: String = "",
    val callActiveWith: String? = null,
    val messages: List<ChatMessage> = emptyList(),
    val cameraGridEnabled: Boolean = true,
    val cameraShotCount: Int = 14,
    val cameraFlashTrigger: Int = 0,
    val toast: ToastNotification? = null,
    // Live clock values
    val clockHour24: Int = 17,
    val clockMinute: Int = 28,
    val clockSecond: Int = 45,
    val dayOfWeekUpper: String = "WEDNESDAY",
    val dateLabel: String = "DEC 29"
) {
    val activeNode: VpnNode
        get() = nodes.firstOrNull { it.id == activeNodeId } ?: nodes.first()

    val activeProfile: OvpnProfile
        get() = profiles.firstOrNull { it.id == activeProfileId } ?: profiles.first()

    val totalBlocked: Int
        get() = adsBlockedTotal + trackersBlockedTotal + ipLeaksBlockedTotal

    val dataSavedMb: Float
        get() = (totalBlocked * 0.14f)

    val protectedAppsCount: Int
        get() = apps.count { it.isProtected }

    val shieldActive: Boolean
        get() = vpnConnected && (suite.globalAdBlocker || suite.crossAppTrackerShield)
}

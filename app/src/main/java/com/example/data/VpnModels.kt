package com.example.data

import kotlinx.serialization.Serializable

@Serializable
enum class VpnProtocol(val displayName: String, val subtitle: String, val defaultPort: Int) {
    AUTO("Auto", "Best speed & stability automatically", 443),
    WIREGUARD("WireGuard", "Modern, lightweight & fastest tunnel", 51820),
    OPENVPN_UDP("OpenVPN (UDP)", "Fast streaming & low latency", 1194),
    OPENVPN_TCP("OpenVPN (TCP)", "Reliable on strict networks", 443),
    IKEV2("IKEv2 / IPsec", "Seamless Wi-Fi to mobile switching", 500),
    SOCKS5("SOCKS5 Proxy", "Custom proxy endpoint forwarding", 1080)
}

@Serializable
enum class ServerCategory(val label: String) {
    ALL("All"),
    FASTEST("Fastest"),
    STREAMING("Streaming"),
    GAMING("Gaming"),
    P2P("P2P"),
    FAVORITES("Favorites"),
    CUSTOM("Custom")
}

@Serializable
enum class DnsProvider(val label: String, val address: String, val description: String) {
    AUTO("Auto (Encrypted)", "1.1.1.1", "Smart low-latency DNS routing"),
    CLOUDFLARE("Cloudflare", "1.1.1.1", "Fast privacy-first DNS"),
    QUAD9("Quad9", "9.9.9.9", "Blocks known malware domains"),
    GOOGLE("Google DNS", "8.8.8.8", "Global redundant DNS"),
    ADGUARD("AdGuard DNS", "94.140.14.14", "Blocks ads & trackers at DNS level")
}

@Serializable
enum class SpeedUnit(val label: String) {
    MBPS("Mbps"),
    MBS("MB/s")
}

@Serializable
data class VpnServer(
    val id: String,
    val countryName: String,
    val countryCode: String,
    val city: String,
    val flagEmoji: String,
    val proxyName: String,
    val proxyHost: String,
    val virtualIp: String,
    val port: Int = 443,
    val pingMs: Int,
    val loadPercent: Int,
    val categories: List<String> = emptyList(),
    val isCustom: Boolean = false,
    val protocol: VpnProtocol = VpnProtocol.AUTO,
    val region: String = "Global"
) {
    val displayLocation: String get() = "$countryName · $city"
}

enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    DISCONNECTING
}

data class SpeedSample(
    val downloadMbps: Float,
    val uploadMbps: Float
)

data class ConnectionState(
    val status: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val activeServer: VpnServer? = null,
    val activeProtocol: VpnProtocol = VpnProtocol.AUTO,
    val connectedSinceMillis: Long = 0L,
    val elapsedSeconds: Long = 0L,
    val downloadMbps: Float = 0f,
    val uploadMbps: Float = 0f,
    val totalDownloadBytes: Long = 0L,
    val totalUploadBytes: Long = 0L,
    val livePingMs: Int = 0,
    val packetLossPercent: Float = 0f,
    val devicePublicIp: String = "—",
    val networkTransport: String = "Checking…",
    val isVpnPermissionGranted: Boolean = false,
    val isRealServiceRunning: Boolean = false,
    val speedHistory: List<SpeedSample> = emptyList(),
    val lastCheckMessage: String? = null,
    val isCheckingSpeed: Boolean = false
)

@Serializable
data class ConnectionRecord(
    val id: String,
    val proxyName: String,
    val countryName: String,
    val city: String,
    val flagEmoji: String,
    val virtualIp: String,
    val protocol: String,
    val durationSeconds: Long,
    val downloadBytes: Long,
    val uploadBytes: Long,
    val timestampMillis: Long
)

@Serializable
data class SplitTunnelRule(
    val id: String,
    val appName: String,
    val category: String,
    val packageHint: String,
    val bypassVpn: Boolean
)

@Serializable
data class VpnSettings(
    val protocol: VpnProtocol = VpnProtocol.AUTO,
    val dnsProvider: DnsProvider = DnsProvider.ADGUARD,
    val customDns: String = "",
    val killSwitchEnabled: Boolean = true,
    val autoConnectOnLaunch: Boolean = false,
    val autoConnectUnsafeWifi: Boolean = true,
    val ipv6LeakProtection: Boolean = true,
    val adTrackerBlocker: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val splitTunnelEnabled: Boolean = false,
    val speedUnit: SpeedUnit = SpeedUnit.MBPS,
    val selectedServerId: String? = null, // null == Auto Select
    val favoriteServerIds: Set<String> = emptySet(),
    val customServers: List<VpnServer> = emptyList(),
    val splitTunnelRules: List<SplitTunnelRule> = defaultSplitTunnelRules(),
    val history: List<ConnectionRecord> = emptyList()
)

fun defaultSplitTunnelRules(): List<SplitTunnelRule> = listOf(
    SplitTunnelRule("bank", "Banking & Finance Apps", "Security", "Direct local IP for bank apps", true),
    SplitTunnelRule("maps", "Maps & Ride-Hailing", "Navigation", "Accurate local GPS & traffic", true),
    SplitTunnelRule("lan", "Local Wi-Fi / Casting", "Network", "Chromecast, printers & LAN shares", true),
    SplitTunnelRule("stream", "Video Streaming Apps", "Media", "Route through streaming proxy", false),
    SplitTunnelRule("games", "Mobile Games", "Gaming", "Route through low-ping game proxy", false),
    SplitTunnelRule("browser", "Web Browsers", "Privacy", "Protect browsing with encrypted DNS", false),
    SplitTunnelRule("social", "Social & Messaging", "Comms", "Route chats & calls through VPN", false)
)

fun formatBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format("%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format("%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format("%.2f GB", gb)
}

fun formatDuration(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return String.format("%02d:%02d:%02d", h, m, s)
}

fun formatSpeed(mbps: Float, unit: SpeedUnit): String {
    return when (unit) {
        SpeedUnit.MBPS -> String.format("%.1f Mbps", mbps)
        SpeedUnit.MBS -> String.format("%.2f MB/s", mbps / 8f)
    }
}

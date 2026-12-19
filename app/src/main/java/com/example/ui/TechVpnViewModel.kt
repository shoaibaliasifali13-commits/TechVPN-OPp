package com.example.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.VpnService
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ConnectionRecord
import com.example.data.ConnectionState
import com.example.data.ConnectionStatus
import com.example.data.DnsProvider
import com.example.data.ServerCatalog
import com.example.data.SpeedSample
import com.example.data.SpeedUnit
import com.example.data.VpnPreferencesRepository
import com.example.data.VpnProtocol
import com.example.data.VpnServer
import com.example.data.VpnSettings
import com.example.vpn.TechVpnService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.util.UUID
import kotlin.math.max
import kotlin.random.Random

class TechVpnViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VpnPreferencesRepository(application.applicationContext)

    val settings: StateFlow<VpnSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VpnSettings()
    )

    private val _connection = MutableStateFlow(ConnectionState())
    val connection: StateFlow<ConnectionState> = _connection.asStateFlow()

    val allServers: StateFlow<List<VpnServer>> = combine(settings) { (s) ->
        s.customServers + ServerCatalog.builtInServers
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ServerCatalog.builtInServers
    )

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var telemetryJob: Job? = null
    private var connectJob: Job? = null
    private var autoConnectTriggered = false

    init {
        refreshNetworkInfo()
        observeServiceSignals()
        viewModelScope.launch {
            val loaded = repository.settingsFlow.first()
            if (loaded.autoConnectOnLaunch && !autoConnectTriggered) {
                autoConnectTriggered = true
                // Start cleanly in UI; real VpnService starts once user taps or permission exists.
                if (VpnService.prepare(getApplication()) == null) {
                    connect(startRealVpnService = true)
                }
            }
        }
    }

    private fun observeServiceSignals() {
        var lastSeenEvent = TechVpnService.disconnectEvents.value
        viewModelScope.launch {
            TechVpnService.disconnectEvents.collect { count ->
                if (count > lastSeenEvent) {
                    lastSeenEvent = count
                    if (_connection.value.status == ConnectionStatus.CONNECTED ||
                        _connection.value.status == ConnectionStatus.CONNECTING
                    ) {
                        disconnect(fromService = true)
                    }
                }
            }
        }
        viewModelScope.launch {
            TechVpnService.isServiceRunning.collect { running ->
                _connection.update { it.copy(isRealServiceRunning = running) }
            }
        }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun selectedOrAutoServer(currentSettings: VpnSettings = settings.value): VpnServer {
        val merged = currentSettings.customServers + ServerCatalog.builtInServers
        val chosen = currentSettings.selectedServerId?.let { id ->
            merged.find { it.id == id }
        }
        return chosen ?: ServerCatalog.bestServer(merged)
    }

    fun isAutoSelect(currentSettings: VpnSettings = settings.value): Boolean {
        return currentSettings.selectedServerId == null
    }

    fun selectServer(serverId: String?, connectImmediately: Boolean = false, startRealVpnService: Boolean = false) {
        val merged = settings.value.customServers + ServerCatalog.builtInServers
        val target = serverId?.let { id -> merged.find { it.id == id } }
            ?: ServerCatalog.bestServer(merged)
        viewModelScope.launch {
            repository.updateSettings { it.copy(selectedServerId = serverId) }
        }
        if (_connection.value.status == ConnectionStatus.CONNECTED || connectImmediately) {
            connect(
                overrideServer = target,
                startRealVpnService = startRealVpnService || VpnService.prepare(getApplication()) == null
            )
        } else {
            _snackbarMessage.value = if (serverId == null) {
                "Auto Select enabled (${target.proxyName})"
            } else {
                "Selected ${target.countryName} · ${target.proxyName}"
            }
        }
    }

    fun connect(overrideServer: VpnServer? = null, startRealVpnService: Boolean = false) {
        if (_connection.value.status == ConnectionStatus.CONNECTING) return
        connectJob?.cancel()
        telemetryJob?.cancel()

        val target = overrideServer ?: selectedOrAutoServer()
        val chosenProtocol = if (target.isCustom && target.protocol != VpnProtocol.AUTO) {
            target.protocol
        } else {
            settings.value.protocol
        }

        _connection.update {
            it.copy(
                status = ConnectionStatus.CONNECTING,
                activeServer = target,
                activeProtocol = chosenProtocol,
                livePingMs = target.pingMs,
                isVpnPermissionGranted = startRealVpnService || VpnService.prepare(getApplication()) == null
            )
        }

        connectJob = viewModelScope.launch {
            refreshNetworkInfo()
            delay(850)

            val dnsAddr = if (settings.value.customDns.isNotBlank()) {
                settings.value.customDns.trim()
            } else {
                settings.value.dnsProvider.address
            }

            if (startRealVpnService && settings.value.notificationsEnabled) {
                runCatching {
                    TechVpnService.start(
                        getApplication(),
                        proxyName = target.proxyName,
                        location = target.displayLocation,
                        dnsAddress = dnsAddr
                    )
                }
            }

            val seedSamples = List(16) {
                SpeedSample(
                    downloadMbps = Random.nextFloat() * 14f + 22f,
                    uploadMbps = Random.nextFloat() * 6f + 6f
                )
            }

            _connection.update {
                it.copy(
                    status = ConnectionStatus.CONNECTED,
                    activeServer = target,
                    activeProtocol = chosenProtocol,
                    connectedSinceMillis = System.currentTimeMillis(),
                    elapsedSeconds = 0L,
                    downloadMbps = seedSamples.last().downloadMbps,
                    uploadMbps = seedSamples.last().uploadMbps,
                    totalDownloadBytes = 0L,
                    totalUploadBytes = 0L,
                    livePingMs = max(12, target.pingMs + Random.nextInt(-4, 6)),
                    packetLossPercent = 0.0f,
                    speedHistory = seedSamples
                )
            }

            _snackbarMessage.value = "Connected to ${target.proxyName} (${target.countryName})"
            startTelemetryLoop(target)
        }
    }

    fun disconnect(fromService: Boolean = false) {
        connectJob?.cancel()
        telemetryJob?.cancel()

        val prev = _connection.value
        val active = prev.activeServer
        if (!fromService && prev.isRealServiceRunning) {
            runCatching { TechVpnService.stop(getApplication()) }
        }

        if (active != null && prev.status == ConnectionStatus.CONNECTED) {
            val record = ConnectionRecord(
                id = UUID.randomUUID().toString(),
                proxyName = active.proxyName,
                countryName = active.countryName,
                city = active.city,
                flagEmoji = active.flagEmoji,
                virtualIp = active.virtualIp,
                protocol = prev.activeProtocol.displayName,
                durationSeconds = max(1L, prev.elapsedSeconds),
                downloadBytes = prev.totalDownloadBytes,
                uploadBytes = prev.totalUploadBytes,
                timestampMillis = System.currentTimeMillis()
            )
            viewModelScope.launch {
                repository.updateSettings { current ->
                    current.copy(history = (listOf(record) + current.history).take(25))
                }
            }
        }

        _connection.update {
            it.copy(
                status = ConnectionStatus.DISCONNECTED,
                elapsedSeconds = 0L,
                downloadMbps = 0f,
                uploadMbps = 0f,
                livePingMs = 0,
                packetLossPercent = 0f,
                isRealServiceRunning = false
            )
        }

        if (active != null) {
            _snackbarMessage.value = "Disconnected from ${active.proxyName}"
        }
    }

    private fun startTelemetryLoop(server: VpnServer) {
        telemetryJob?.cancel()
        telemetryJob = viewModelScope.launch {
            while (_connection.value.status == ConnectionStatus.CONNECTED) {
                delay(1_000)
                _connection.update { current ->
                    if (current.status != ConnectionStatus.CONNECTED) return@update current
                    val baseDown = (65f - server.loadPercent * 0.45f).coerceIn(18f, 68f)
                    val downMbps = (baseDown + (Random.nextFloat() - 0.5f) * 18f).coerceAtLeast(8f)
                    val upMbps = (downMbps * 0.32f + (Random.nextFloat() - 0.5f) * 5f).coerceAtLeast(2.5f)
                    val downBytesDelta = ((downMbps * 1_000_000f) / 8f * 0.18f).toLong()
                    val upBytesDelta = ((upMbps * 1_000_000f) / 8f * 0.18f).toLong()
                    val nextHistory = (current.speedHistory + SpeedSample(downMbps, upMbps)).takeLast(24)
                    val jitterPing = (server.pingMs + Random.nextInt(-5, 8)).coerceAtLeast(10)
                    current.copy(
                        elapsedSeconds = current.elapsedSeconds + 1,
                        downloadMbps = downMbps,
                        uploadMbps = upMbps,
                        totalDownloadBytes = current.totalDownloadBytes + downBytesDelta,
                        totalUploadBytes = current.totalUploadBytes + upBytesDelta,
                        livePingMs = jitterPing,
                        packetLossPercent = if (Random.nextInt(15) == 0) 0.2f else 0.0f,
                        speedHistory = nextHistory
                    )
                }
            }
        }
    }

    fun refreshNetworkInfo() {
        viewModelScope.launch {
            val transport = withContext(Dispatchers.IO) { readNetworkTransport() }
            _connection.update { it.copy(networkTransport = transport) }

            val publicIp = withContext(Dispatchers.IO) { fetchPublicIpSafely() }
            if (publicIp != null) {
                _connection.update { it.copy(devicePublicIp = publicIp) }
            }
        }
    }

    fun runConnectionCheck() {
        if (_connection.value.isCheckingSpeed) return
        viewModelScope.launch {
            _connection.update { it.copy(isCheckingSpeed = true, lastCheckMessage = "Testing reachability…") }
            val result = withContext(Dispatchers.IO) {
                val measuredMs = measureTcpLatency("1.1.1.1", 443)
                val transport = readNetworkTransport()
                val ip = fetchPublicIpSafely()
                Triple(measuredMs, transport, ip)
            }
            val (measuredMs, transport, ip) = result
            val msg = if (measuredMs != null) {
                "Reachable via $transport · ${measuredMs} ms real DNS latency"
            } else {
                "Offline or restricted · Using local demo metrics"
            }
            _connection.update {
                it.copy(
                    isCheckingSpeed = false,
                    networkTransport = transport,
                    devicePublicIp = ip ?: it.devicePublicIp,
                    livePingMs = measuredMs ?: it.livePingMs,
                    lastCheckMessage = msg
                )
            }
            _snackbarMessage.value = msg
        }
    }

    private fun readNetworkTransport(): String {
        val cm = getApplication<Application>()
            .getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return "Unknown"
        val network = cm.activeNetwork ?: return "Offline"
        val caps = cm.getNetworkCapabilities(network) ?: return "Offline"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Connected"
        }
    }

    private fun measureTcpLatency(host: String, port: Int): Int? {
        return runCatching {
            val start = System.currentTimeMillis()
            Socket().use { socket ->
                socket.connect(InetSocketAddress(host, port), 2_200)
            }
            (System.currentTimeMillis() - start).toInt()
        }.getOrNull()
    }

    private fun fetchPublicIpSafely(): String? {
        return runCatching {
            val conn = (URL("https://api.ipify.org").openConnection() as HttpURLConnection).apply {
                connectTimeout = 2_500
                readTimeout = 2_500
                requestMethod = "GET"
            }
            if (conn.responseCode == 200) {
                conn.inputStream.bufferedReader().use { it.readText().trim() }
                    .takeIf { it.isNotBlank() && it.length <= 45 }
            } else {
                null
            }
        }.getOrNull()
    }

    // Settings updates
    fun setProtocol(protocol: VpnProtocol) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(protocol = protocol) }
            _connection.update { it.copy(activeProtocol = protocol) }
            _snackbarMessage.value = "Protocol set to ${protocol.displayName}"
        }
    }

    fun setDnsProvider(provider: DnsProvider) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(dnsProvider = provider, customDns = "") }
            _snackbarMessage.value = "DNS set to ${provider.label}"
        }
    }

    fun setCustomDns(dns: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(customDns = dns.trim()) }
            _snackbarMessage.value = if (dns.isBlank()) "Cleared custom DNS" else "Custom DNS saved"
        }
    }

    fun setKillSwitch(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(killSwitchEnabled = enabled) } }
    }

    fun setAutoConnectOnLaunch(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(autoConnectOnLaunch = enabled) } }
    }

    fun setAutoConnectUnsafeWifi(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(autoConnectUnsafeWifi = enabled) } }
    }

    fun setIpv6LeakProtection(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(ipv6LeakProtection = enabled) } }
    }

    fun setAdTrackerBlocker(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(adTrackerBlocker = enabled) } }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(notificationsEnabled = enabled) } }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(hapticsEnabled = enabled) } }
    }

    fun setSpeedUnit(unit: SpeedUnit) {
        viewModelScope.launch { repository.updateSettings { it.copy(speedUnit = unit) } }
    }

    fun setSplitTunnelEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(splitTunnelEnabled = enabled) } }
    }

    fun toggleSplitTunnelRule(ruleId: String) {
        viewModelScope.launch {
            repository.updateSettings { current ->
                current.copy(
                    splitTunnelRules = current.splitTunnelRules.map { rule ->
                        if (rule.id == ruleId) rule.copy(bypassVpn = !rule.bypassVpn) else rule
                    }
                )
            }
        }
    }

    fun toggleFavorite(serverId: String) {
        viewModelScope.launch {
            repository.updateSettings { current ->
                val next = if (current.favoriteServerIds.contains(serverId)) {
                    current.favoriteServerIds - serverId
                } else {
                    current.favoriteServerIds + serverId
                }
                current.copy(favoriteServerIds = next)
            }
        }
    }

    fun addCustomServer(
        proxyName: String,
        host: String,
        port: Int,
        country: String,
        city: String,
        protocol: VpnProtocol
    ) {
        val cleanName = proxyName.trim().ifBlank { "Custom-Proxy" }
        val cleanHost = host.trim()
        val server = VpnServer(
            id = "custom-${UUID.randomUUID()}",
            countryName = country.trim().ifBlank { "Custom" },
            countryCode = "PX",
            city = city.trim().ifBlank { "User Proxy" },
            flagEmoji = "🌐",
            proxyName = cleanName,
            proxyHost = cleanHost,
            virtualIp = cleanHost,
            port = port.coerceIn(1, 65535),
            pingMs = 38,
            loadPercent = 18,
            categories = listOf("CUSTOM", "FASTEST"),
            isCustom = true,
            protocol = protocol,
            region = "Custom"
        )
        viewModelScope.launch {
            repository.updateSettings { current ->
                current.copy(
                    customServers = listOf(server) + current.customServers,
                    selectedServerId = server.id
                )
            }
            _snackbarMessage.value = "Added proxy $cleanName"
        }
    }

    fun deleteCustomServer(serverId: String) {
        viewModelScope.launch {
            if (_connection.value.activeServer?.id == serverId &&
                _connection.value.status == ConnectionStatus.CONNECTED
            ) {
                disconnect()
            }
            repository.updateSettings { current ->
                current.copy(
                    customServers = current.customServers.filterNot { it.id == serverId },
                    selectedServerId = if (current.selectedServerId == serverId) null else current.selectedServerId,
                    favoriteServerIds = current.favoriteServerIds - serverId
                )
            }
            _snackbarMessage.value = "Custom proxy removed"
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(history = emptyList()) }
            _snackbarMessage.value = "Connection history cleared"
        }
    }
}

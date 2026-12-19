package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ConnectionStatus
import com.example.data.ServerCategory
import com.example.ui.TechVpnViewModel
import com.example.ui.components.AboutDialog
import com.example.ui.components.DnsPickerSheet
import com.example.ui.components.FeatureInfoDialog
import com.example.ui.components.ProtocolPickerSheet
import com.example.ui.components.SplitTunnelSheet
import com.example.ui.components.TechVpnDrawerContent
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ServersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianNavBg
import com.example.ui.theme.TechVpnTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private enum class AppTab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Rounded.Home),
    STATS("stats", "Stats", Icons.Rounded.BarChart),
    SERVERS("servers", "Servers", Icons.Rounded.Dns),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent {
            TechVpnTheme {
                TechVpnApp()
            }
        }
    }
}

@Composable
private fun TechVpnApp(
    viewModel: TechVpnViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val connection by viewModel.connection.collectAsStateWithLifecycle()
    val allServers by viewModel.allServers.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var serverInitialCategory by remember { mutableStateOf(ServerCategory.ALL) }
    var showProtocolSheet by remember { mutableStateOf(false) }
    var showDnsSheet by remember { mutableStateOf(false) }
    var showSplitTunnelSheet by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var featureDialog by remember { mutableStateOf<Pair<String, String>?>(null) }

    var pendingServerId by remember { mutableStateOf<String?>(null) }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val granted = result.resultCode == Activity.RESULT_OK
        val pending = pendingServerId
        pendingServerId = null
        if (pending != null) {
            viewModel.selectServer(
                serverId = pending.takeIf { it != "__auto__" },
                connectImmediately = true,
                startRealVpnService = granted
            )
        } else {
            viewModel.connect(startRealVpnService = granted)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setNotificationsEnabled(granted)
    }

    fun requestConnectFlow() {
        if (connection.status == ConnectionStatus.CONNECTED ||
            connection.status == ConnectionStatus.CONNECTING
        ) {
            viewModel.disconnect()
            return
        }
        val prepareIntent = runCatching { VpnService.prepare(context) }.getOrNull()
        if (prepareIntent != null) {
            vpnPermissionLauncher.launch(prepareIntent)
        } else {
            viewModel.connect(startRealVpnService = true)
        }
    }

    fun shareApp() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Try techVPN — 100% Free, No Ads, 32+ Countries & Live Proxy Name Display!"
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share techVPN"))
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    BackHandler(enabled = drawerState.isOpen || currentTab != AppTab.HOME) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            currentTab = AppTab.HOME
        }
    }

    val selectedServer = viewModel.selectedOrAutoServer(settings)
    val isAutoSelect = viewModel.isAutoSelect(settings)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            TechVpnDrawerContent(
                currentTab = currentTab.route,
                connection = connection,
                onNavigateTab = { route ->
                    currentTab = AppTab.entries.find { it.route == route } ?: AppTab.HOME
                    serverInitialCategory = ServerCategory.ALL
                    scope.launch { drawerState.close() }
                },
                onOpenProtocol = {
                    scope.launch { drawerState.close() }
                    showProtocolSheet = true
                },
                onOpenSplitTunnel = {
                    scope.launch { drawerState.close() }
                    showSplitTunnelSheet = true
                },
                onOpenDns = {
                    scope.launch { drawerState.close() }
                    showDnsSheet = true
                },
                onRunSpeedCheck = {
                    scope.launch { drawerState.close() }
                    currentTab = AppTab.STATS
                    viewModel.runConnectionCheck()
                },
                onShareApp = {
                    scope.launch { drawerState.close() }
                    shareApp()
                },
                onOpenSupport = {
                    scope.launch { drawerState.close() }
                    featureDialog = "24/7 Support & Tips" to
                        "techVPN is free and ad-free. If a proxy feels slow, pick a nearby country (Pakistan, India, UAE, Singapore), switch to WireGuard in Settings, or tap Stats → Run Latency & IP Check."
                },
                onOpenAbout = {
                    scope.launch { drawerState.close() }
                    showAboutDialog = true
                }
            )
        }
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
        ) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = ObsidianBg,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = ObsidianCardElevated,
                            contentColor = EmeraldBright,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = ObsidianNavBg,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        currentTab = tab
                                        if (tab == AppTab.SERVERS) {
                                            serverInitialCategory = ServerCategory.ALL
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = EmeraldBright,
                                        selectedTextColor = EmeraldPrimary,
                                        indicatorColor = EmeraldDim,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = ObsidianNavBg,
                            contentColor = TextPrimary,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        currentTab = tab
                                        if (tab == AppTab.SERVERS) {
                                            serverInitialCategory = ServerCategory.ALL
                                        }
                                    },
                                    icon = {
                                        Icon(imageVector = tab.icon, contentDescription = tab.label)
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = EmeraldBright,
                                        selectedTextColor = EmeraldPrimary,
                                        indicatorColor = EmeraldDim,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (currentTab) {
                            AppTab.HOME -> HomeScreen(
                                connection = connection,
                                settings = settings,
                                selectedServer = selectedServer,
                                isAutoSelect = isAutoSelect,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onToggleConnection = { requestConnectFlow() },
                                onOpenServers = {
                                    serverInitialCategory = ServerCategory.ALL
                                    currentTab = AppTab.SERVERS
                                },
                                onOpenFastServers = {
                                    serverInitialCategory = ServerCategory.FASTEST
                                    currentTab = AppTab.SERVERS
                                },
                                onOpenStats = { currentTab = AppTab.STATS },
                                onOpenSettings = { currentTab = AppTab.SETTINGS },
                                onOpenProtocolSheet = { showProtocolSheet = true },
                                onOpenOtherOptions = { showSplitTunnelSheet = true },
                                onOpenAbout = { showAboutDialog = true },
                                onOpenFeatureInfo = { title, body -> featureDialog = title to body }
                            )

                            AppTab.STATS -> StatsScreen(
                                connection = connection,
                                settings = settings,
                                onRunConnectionCheck = { viewModel.runConnectionCheck() },
                                onClearHistory = { viewModel.clearHistory() }
                            )

                            AppTab.SERVERS -> ServersScreen(
                                servers = allServers,
                                settings = settings,
                                connection = connection,
                                initialCategory = serverInitialCategory,
                                onSelectServer = { id ->
                                    currentTab = AppTab.HOME
                                    val prepareIntent = runCatching { VpnService.prepare(context) }.getOrNull()
                                    if (prepareIntent != null && connection.status != ConnectionStatus.CONNECTED) {
                                        pendingServerId = id ?: "__auto__"
                                        vpnPermissionLauncher.launch(prepareIntent)
                                    } else {
                                        viewModel.selectServer(
                                            serverId = id,
                                            connectImmediately = true,
                                            startRealVpnService = prepareIntent == null
                                        )
                                    }
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onAddCustomServer = { name, host, port, country, city, proto ->
                                    viewModel.addCustomServer(name, host, port, country, city, proto)
                                },
                                onDeleteCustomServer = { viewModel.deleteCustomServer(it) }
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                settings = settings,
                                onOpenProtocolSheet = { showProtocolSheet = true },
                                onOpenDnsSheet = { showDnsSheet = true },
                                onOpenSplitTunnelSheet = { showSplitTunnelSheet = true },
                                onOpenAbout = { showAboutDialog = true },
                                onToggleKillSwitch = { viewModel.setKillSwitch(it) },
                                onToggleAutoConnectLaunch = { viewModel.setAutoConnectOnLaunch(it) },
                                onToggleAutoConnectWifi = { viewModel.setAutoConnectUnsafeWifi(it) },
                                onToggleIpv6Protection = { viewModel.setIpv6LeakProtection(it) },
                                onToggleAdBlocker = { viewModel.setAdTrackerBlocker(it) },
                                onToggleNotifications = { enable ->
                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        viewModel.setNotificationsEnabled(enable)
                                    }
                                },
                                onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                                onToggleSpeedUnit = { viewModel.setSpeedUnit(it) },
                                onClearHistory = { viewModel.clearHistory() }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showProtocolSheet) {
        ProtocolPickerSheet(
            current = settings.protocol,
            onSelect = { viewModel.setProtocol(it) },
            onDismiss = { showProtocolSheet = false }
        )
    }

    if (showDnsSheet) {
        DnsPickerSheet(
            current = settings.dnsProvider,
            customDns = settings.customDns,
            onSelectProvider = { viewModel.setDnsProvider(it) },
            onSaveCustomDns = { viewModel.setCustomDns(it) },
            onDismiss = { showDnsSheet = false }
        )
    }

    if (showSplitTunnelSheet) {
        SplitTunnelSheet(
            settings = settings,
            onToggleEnabled = { viewModel.setSplitTunnelEnabled(it) },
            onToggleRule = { viewModel.toggleSplitTunnelRule(it) },
            onDismiss = { showSplitTunnelSheet = false }
        )
    }

    featureDialog?.let { (title, body) ->
        FeatureInfoDialog(
            title = title,
            body = body,
            onDismiss = { featureDialog = null }
        )
    }

    if (showAboutDialog) {
        AboutDialog(
            isRealServiceRunning = connection.isRealServiceRunning,
            onDismiss = { showAboutDialog = false }
        )
    }
}

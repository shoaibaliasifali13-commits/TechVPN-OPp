package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConnectionState
import com.example.data.ConnectionStatus
import com.example.data.ServerCatalog
import com.example.data.ServerCategory
import com.example.data.VpnProtocol
import com.example.data.VpnServer
import com.example.data.VpnSettings
import com.example.ui.components.EmeraldGlobeBadge
import com.example.ui.theme.AmberBolt
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderStrong
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.OnEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun ServersScreen(
    servers: List<VpnServer>,
    settings: VpnSettings,
    connection: ConnectionState,
    initialCategory: ServerCategory = ServerCategory.ALL,
    onSelectServer: (String?) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddCustomServer: (proxyName: String, host: String, port: Int, country: String, city: String, protocol: VpnProtocol) -> Unit,
    onDeleteCustomServer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var showAddDialog by remember { mutableStateOf(false) }

    val bestServer = remember(servers) { ServerCatalog.bestServer(servers) }
    val isConnected = connection.status == ConnectionStatus.CONNECTED

    val filteredServers by remember(servers, searchQuery, selectedCategory, settings.favoriteServerIds) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            servers.filter { server ->
                val matchesCategory = when (selectedCategory) {
                    ServerCategory.ALL -> true
                    ServerCategory.FAVORITES -> settings.favoriteServerIds.contains(server.id)
                    ServerCategory.CUSTOM -> server.isCustom
                    ServerCategory.FASTEST -> server.categories.contains("FASTEST") || server.pingMs <= 50
                    else -> server.categories.contains(selectedCategory.name)
                }
                val matchesSearch = q.isEmpty() ||
                    server.countryName.lowercase().contains(q) ||
                    server.city.lowercase().contains(q) ||
                    server.proxyName.lowercase().contains(q) ||
                    server.region.lowercase().contains(q) ||
                    server.countryCode.lowercase().contains(q)
                matchesCategory && matchesSearch
            }.sortedBy {
                if (selectedCategory == ServerCategory.FASTEST) it.pingMs else 0
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Server Locations",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${servers.size} Free Proxy Nodes · All Unlocked",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(EmeraldDim)
                        .border(1.dp, EmeraldPrimary.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "NO ADS",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("servers_search_input"),
                placeholder = {
                    Text(
                        text = "Search country, city, or proxy name…",
                        color = TextTertiary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search servers",
                        tint = EmeraldPrimary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = TextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = EmeraldPrimary
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Category Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ServerCategory.entries) { category ->
                    val selected = category == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = category.label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = OnEmerald,
                            containerColor = ObsidianCard,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ObsidianBorder,
                            selectedBorderColor = EmeraldPrimary
                        ),
                        modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Auto Select Card
                if (searchQuery.isBlank() && selectedCategory == ServerCategory.ALL) {
                    item(key = "auto_select") {
                        AutoSelectServerCard(
                            bestServer = bestServer,
                            isSelected = settings.selectedServerId == null,
                            onClick = { onSelectServer(null) }
                        )
                    }
                }

                if (filteredServers.isEmpty()) {
                    item(key = "empty_state") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = TextTertiary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = when (selectedCategory) {
                                    ServerCategory.FAVORITES -> "No favorite servers yet"
                                    ServerCategory.CUSTOM -> "No custom proxy added yet"
                                    else -> "No matching country or proxy"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = when (selectedCategory) {
                                    ServerCategory.FAVORITES -> "Tap the heart icon on any country to save it here."
                                    ServerCategory.CUSTOM -> "Tap + Add Proxy below to add your own server."
                                    else -> "Try searching Pakistan, USA, UK, UAE, or Singapore."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    items(filteredServers, key = { it.id }) { server ->
                        val isSelected = settings.selectedServerId == server.id
                        val isActiveConnection = isConnected && connection.activeServer?.id == server.id
                        ServerListItemCard(
                            server = server,
                            isSelected = isSelected,
                            isActiveConnection = isActiveConnection,
                            isFavorite = settings.favoriteServerIds.contains(server.id),
                            onClick = { onSelectServer(server.id) },
                            onToggleFavorite = { onToggleFavorite(server.id) },
                            onDeleteCustom = if (server.isCustom) {
                                { onDeleteCustomServer(server.id) }
                            } else null
                        )
                    }
                }
            }
        }

        // FAB to add a custom proxy endpoint
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = EmeraldPrimary,
            contentColor = OnEmerald,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_custom_proxy_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add custom proxy"
            )
        }
    }

    if (showAddDialog) {
        AddCustomProxyDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, host, port, country, city, proto ->
                onAddCustomServer(name, host, port, country, city, proto)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AutoSelectServerCard(
    bestServer: VpnServer,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (isSelected) EmeraldDim.copy(alpha = 0.65f) else ObsidianCard)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) EmeraldPrimary else ObsidianBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("auto_select_server_card"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        EmeraldGlobeBadge(size = 42.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Auto Select (Fastest)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = AmberBolt,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = "Best right now: ${bestServer.flagEmoji} ${bestServer.countryName} · ${bestServer.proxyName} (${bestServer.pingMs} ms)",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldBright,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Selected",
                tint = EmeraldPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun ServerListItemCard(
    server: VpnServer,
    isSelected: Boolean,
    isActiveConnection: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDeleteCustom: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isActiveConnection) EmeraldDim.copy(alpha = 0.72f)
                else if (isSelected) ObsidianCardElevated
                else ObsidianCard
            )
            .border(
                width = if (isActiveConnection || isSelected) 1.5.dp else 1.dp,
                color = when {
                    isActiveConnection -> EmeraldBright
                    isSelected -> EmeraldPrimary.copy(alpha = 0.7f)
                    else -> ObsidianBorder
                },
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
            .testTag("server_item_${server.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = server.flagEmoji,
            fontSize = 26.sp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = server.countryName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isActiveConnection) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(EmeraldPrimary)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "LIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (server.isCustom) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(ObsidianBorderStrong)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "CUSTOM",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldBright
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${server.city} · ${server.proxyName}",
                fontFamily = MonoFontFamily,
                fontSize = 11.sp,
                color = if (isActiveConnection) EmeraldBright else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SignalBars(pingMs = server.pingMs)
                Text(
                    text = "${server.pingMs} ms",
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    color = pingColor(server.pingMs)
                )
                Text(
                    text = "• Load ${server.loadPercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
                Text(
                    text = "• FREE",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (onDeleteCustom != null) {
            IconButton(onClick = onDeleteCustom) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete custom proxy",
                    tint = CoralAlert,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                tint = if (isFavorite) EmeraldPrimary else TextTertiary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SignalBars(pingMs: Int) {
    val activeBars = when {
        pingMs <= 45 -> 4
        pingMs <= 70 -> 3
        pingMs <= 110 -> 2
        else -> 1
    }
    val barColor = pingColor(pingMs)
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val heights = listOf(4.dp, 7.dp, 10.dp, 13.dp)
        heights.forEachIndexed { idx, h ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(h)
                    .clip(RoundedCornerShape(1.dp))
                    .background(if (idx < activeBars) barColor else ObsidianBorderStrong)
            )
        }
    }
}

private fun pingColor(pingMs: Int): Color = when {
    pingMs <= 50 -> EmeraldPrimary
    pingMs <= 95 -> AmberBolt
    else -> CoralAlert
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCustomProxyDialog(
    onDismiss: () -> Unit,
    onSave: (proxyName: String, host: String, port: Int, country: String, city: String, protocol: VpnProtocol) -> Unit
) {
    var proxyName by remember { mutableStateOf("") }
    var host by remember { mutableStateOf("") }
    var portText by remember { mutableStateOf("1080") }
    var country by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var protocol by remember { mutableStateOf(VpnProtocol.SOCKS5) }
    var expanded by remember { mutableStateOf(false) }
    var hostError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        titleContentColor = TextPrimary,
        title = {
            Text("Add Custom Proxy", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = proxyName,
                    onValueChange = { proxyName = it },
                    label = { Text("Proxy Name (e.g. My-UK-Proxy)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = host,
                    onValueChange = {
                        host = it
                        hostError = false
                    },
                    label = { Text("Host / IP Address *") },
                    isError = hostError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = portText,
                        onValueChange = { portText = it.filter(Char::isDigit).take(5) },
                        label = { Text("Port") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                    OutlinedTextField(
                        value = country,
                        onValueChange = { country = it },
                        label = { Text("Country") },
                        singleLine = true,
                        modifier = Modifier.weight(1.1f)
                    )
                }
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City / Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = protocol.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Protocol") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        containerColor = ObsidianCard
                    ) {
                        VpnProtocol.entries.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p.displayName, color = TextPrimary) },
                                onClick = {
                                    protocol = p
                                    portText = p.defaultPort.toString()
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (host.isBlank()) {
                        hostError = true
                    } else {
                        onSave(
                            proxyName.ifBlank { "Custom-${host.take(10)}" },
                            host,
                            portText.toIntOrNull() ?: protocol.defaultPort,
                            country.ifBlank { "Custom" },
                            city.ifBlank { "User Proxy" },
                            protocol
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = OnEmerald
                )
            ) {
                Text("Save Proxy", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

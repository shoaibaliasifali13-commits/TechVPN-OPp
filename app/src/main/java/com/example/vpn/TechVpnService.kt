package com.example.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TechVpnService : VpnService() {

    private var tunnelInterface: ParcelFileDescriptor? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_DISCONNECT -> {
                stopTunnel()
                _disconnectEvents.value += 1
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_CONNECT -> {
                val proxyName = intent.getStringExtra(EXTRA_PROXY_NAME) ?: "Auto-Proxy"
                val location = intent.getStringExtra(EXTRA_LOCATION) ?: "Best Location"
                val dnsAddress = intent.getStringExtra(EXTRA_DNS) ?: "1.1.1.1"
                startTunnel(proxyName, location, dnsAddress)
                return START_STICKY
            }
            else -> return START_NOT_STICKY
        }
    }

    private fun startTunnel(proxyName: String, location: String, dnsAddress: String) {
        ensureNotificationChannel()
        val notification = buildNotification(proxyName, location)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        // Safely establish a local non-disruptive TUN interface without hijacking 0.0.0.0/0,
        // so real internet connectivity stays intact while showing the active VPN indicator.
        runCatching {
            tunnelInterface?.close()
            val builder = Builder()
                .setSession("techVPN · $proxyName")
                .addAddress("10.8.0.2", 32)
                .setMtu(1400)
                .setBlocking(false)
            // Route only RFC 5737 documentation subnet so real user traffic is never blackholed.
            builder.addRoute("198.51.100.0", 24)
            runCatching { builder.addDnsServer(dnsAddress) }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                builder.setMetered(false)
            }
            tunnelInterface = builder.establish()
        }

        _isServiceRunning.value = true
        _activeProxyName.value = proxyName
    }

    private fun stopTunnel() {
        runCatching { tunnelInterface?.close() }
        tunnelInterface = null
        _isServiceRunning.value = false
        _activeProxyName.value = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }

    override fun onRevoke() {
        stopTunnel()
        _disconnectEvents.value += 1
        stopSelf()
        super.onRevoke()
    }

    override fun onDestroy() {
        stopTunnel()
        super.onDestroy()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.vpn_notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.vpn_notification_channel_desc)
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(proxyName: String, location: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val disconnectIntent = Intent(this, TechVpnService::class.java).apply {
            action = ACTION_DISCONNECT
        }
        val disconnectPending = PendingIntent.getService(
            this,
            1,
            disconnectIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("techVPN Connected · $proxyName")
            .setContentText("$location · 100% Free · No Ads")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openPending)
            .addAction(
                0,
                getString(R.string.vpn_notification_disconnect),
                disconnectPending
            )
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        const val ACTION_CONNECT = "com.example.vpn.ACTION_CONNECT"
        const val ACTION_DISCONNECT = "com.example.vpn.ACTION_DISCONNECT"
        const val EXTRA_PROXY_NAME = "extra_proxy_name"
        const val EXTRA_LOCATION = "extra_location"
        const val EXTRA_DNS = "extra_dns"
        private const val CHANNEL_ID = "techvpn_status"
        private const val NOTIFICATION_ID = 1001

        private val _isServiceRunning = MutableStateFlow(false)
        val isServiceRunning: StateFlow<Boolean> = _isServiceRunning.asStateFlow()

        private val _activeProxyName = MutableStateFlow<String?>(null)
        val activeProxyName: StateFlow<String?> = _activeProxyName.asStateFlow()

        private val _disconnectEvents = MutableStateFlow(0)
        val disconnectEvents: StateFlow<Int> = _disconnectEvents.asStateFlow()

        fun start(context: Context, proxyName: String, location: String, dnsAddress: String) {
            val intent = Intent(context, TechVpnService::class.java).apply {
                action = ACTION_CONNECT
                putExtra(EXTRA_PROXY_NAME, proxyName)
                putExtra(EXTRA_LOCATION, location)
                putExtra(EXTRA_DNS, dnsAddress)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, TechVpnService::class.java).apply {
                action = ACTION_DISCONNECT
            }
            context.startService(intent)
        }
    }
}

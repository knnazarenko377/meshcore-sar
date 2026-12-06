package com.meshcore.sar.meshcore_sar_app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {

    private var batteryPromptShown = false

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        // Register BuildInfoChannel to expose build information to Flutter
        MethodChannel(
            flutterEngine.dartExecutor.binaryMessenger,
            BuildInfoChannel.CHANNEL_NAME
        ).setMethodCallHandler(BuildInfoChannel())

        // Keep-alive: foreground service to hold the mesh connection in background
        MethodChannel(
            flutterEngine.dartExecutor.binaryMessenger,
            "meshcore_sar/keepalive"
        ).setMethodCallHandler { call, result ->
            when (call.method) {
                "start" -> {
                    startKeepAlive(call.argument<String>("text") ?: "Connected")
                    result.success(null)
                }
                "stop" -> {
                    stopService(Intent(this, MeshKeepAliveService::class.java))
                    result.success(null)
                }
                "moveToBack" -> {
                    moveTaskToBack(true)
                    result.success(null)
                }
                else -> result.notImplemented()
            }
        }
    }

    private fun startKeepAlive(text: String) {
        // Android 13+: runtime permission for notifications
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 4711)
        }
        requestIgnoreBatteryOptimizations()

        val intent = Intent(this, MeshKeepAliveService::class.java)
            .putExtra(MeshKeepAliveService.EXTRA_TEXT, text)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
    }

    // Ask once per app launch
    private fun requestIgnoreBatteryOptimizations() {
        if (batteryPromptShown || Build.VERSION.SDK_INT < 23) return
        val pm = getSystemService(PowerManager::class.java)
        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            batteryPromptShown = true
            try {
                startActivity(
                    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                        .setData(Uri.parse("package:$packageName"))
                )
            } catch (_: Exception) { }
        }
    }
}

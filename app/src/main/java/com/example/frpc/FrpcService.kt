package com.example.frpc

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

/**
 * 前台 Service：负责释放 frpc 二进制、生成配置、启动/停止 frpc 进程。
 * 通过前台通知保活，避免被系统杀掉。
 */
class FrpcService : Service() {

    private var process: Process? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(NOTIFICATION_ID, buildNotification("frpc 未运行"))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.getStringExtra("action") ?: "start"
        if (action == "stop") {
            stopFrpc()
        } else {
            startFrpc()
        }
        return START_STICKY
    }

    private fun startFrpc() {
        stopFrpc()
        Thread {
            try {
                val frpcPath = ensureBinary()
                val config = ConfigStore.get(this)
                val tomlPath = filesDir.absolutePath + "/frpc.toml"
                java.io.File(tomlPath).writeText(config.toToml())

                updateNotification("frpc 运行中")

                val pb = ProcessBuilder(frpcPath, "-c", tomlPath)
                pb.redirectErrorStream(true)
                process = pb.start()
                // 读取日志，便于调试
                process?.inputStream?.bufferedReader()?.forEachLine {
                    android.util.Log.d("FrpcService", it)
                }
            } catch (e: Exception) {
                updateNotification("frpc 启动失败: ${e.message}")
                stopSelf()
            }
        }.start()
    }

    private fun stopFrpc() {
        process?.destroy()
        process = null
        updateNotification("frpc 已停止")
    }

    /** 从 assets 释放 frpc 二进制到应用私有目录，并赋予执行权限。 */
    private fun ensureBinary(): String {
        val out = java.io.File(filesDir, "frpc")
        if (!out.exists() || out.length() == 0L) {
            assets.open("frpc_arm64").use { input ->
                out.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            out.setExecutable(true, false)
        }
        return out.absolutePath
    }

    private fun updateNotification(text: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification(text))
    }

    private fun buildNotification(text: String): Notification {
        createChannel()
        val pi = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Frpc")
            .setContentText(text)
            .setContentIntent(pi)
            .setOngoing(true)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "frpc", NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        process?.destroy()
        process = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "frpc_channel"
        private const val NOTIFICATION_ID = 1
    }
}

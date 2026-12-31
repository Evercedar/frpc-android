package com.example.frpc

import android.content.Context

/**
 * 用 SharedPreferences 保存 frpc 配置。
 */
object ConfigStore {
    private const val PREFS = "frpc_prefs"

    fun get(ctx: Context): FrpcConfig {
        val sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return FrpcConfig(
            serverAddr = sp.getString("serverAddr", "") ?: "",
            serverPort = sp.getString("serverPort", "7000") ?: "7000",
            token = sp.getString("token", "") ?: "",
            localPort = sp.getString("localPort", "") ?: "",
            remotePort = sp.getString("remotePort", "") ?: "",
            protocol = sp.getString("protocol", "tcp") ?: "tcp",
        )
    }

    fun save(ctx: Context, c: FrpcConfig) {
        val sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        sp.edit()
            .putString("serverAddr", c.serverAddr)
            .putString("serverPort", c.serverPort)
            .putString("token", c.token)
            .putString("localPort", c.localPort)
            .putString("remotePort", c.remotePort)
            .putString("protocol", c.protocol)
            .apply()
    }
}

data class FrpcConfig(
    val serverAddr: String,
    val serverPort: String,
    val token: String,
    val localPort: String,
    val remotePort: String,
    val protocol: String,
) {
    /** 生成 frpc 需要的 toml 配置内容。 */
    fun toToml(): String {
        val sb = StringBuilder()
        sb.append("serverAddr = \"$serverAddr\"\n")
        sb.append("serverPort = $serverPort\n")
        if (token.isNotBlank()) {
            sb.append("auth.token = \"$token\"\n")
        }
        sb.append("\n[[proxies]]\n")
        sb.append("name = \"frpc\"\n")
        sb.append("type = \"$protocol\"\n")
        sb.append("localIP = \"127.0.0.1\"\n")
        sb.append("localPort = $localPort\n")
        sb.append("remotePort = $remotePort\n")
        return sb.toString()
    }
}

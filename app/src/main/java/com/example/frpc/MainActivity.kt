package com.example.frpc

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var etServer: EditText
    private lateinit var etPort: EditText
    private lateinit var etToken: EditText
    private lateinit var etLocalPort: EditText
    private lateinit var etRemotePort: EditText
    private lateinit var spProtocol: Spinner
    private lateinit var btnToggle: Button

    private var running = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etServer = findViewById(R.id.etServer)
        etPort = findViewById(R.id.etPort)
        etToken = findViewById(R.id.etToken)
        etLocalPort = findViewById(R.id.etLocalPort)
        etRemotePort = findViewById(R.id.etRemotePort)
        spProtocol = findViewById(R.id.spProtocol)
        btnToggle = findViewById(R.id.btnToggle)

        spProtocol.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item,
            arrayOf("tcp", "udp")
        )

        loadConfig()

        btnToggle.setOnClickListener {
            if (running) {
                stopService()
            } else {
                startService()
            }
        }

        requestNotifyPermission()
    }

    private fun loadConfig() {
        val c = ConfigStore.get(this)
        etServer.setText(c.serverAddr)
        etPort.setText(c.serverPort)
        etToken.setText(c.token)
        etLocalPort.setText(c.localPort)
        etRemotePort.setText(c.remotePort)
        val idx = if (c.protocol == "udp") 1 else 0
        spProtocol.setSelection(idx)
    }

    private fun saveConfig() {
        val c = FrpcConfig(
            serverAddr = etServer.text.toString().trim(),
            serverPort = etPort.text.toString().trim(),
            token = etToken.text.toString().trim(),
            localPort = etLocalPort.text.toString().trim(),
            remotePort = etRemotePort.text.toString().trim(),
            protocol = spProtocol.selectedItem.toString(),
        )
        ConfigStore.save(this, c)
    }

    private fun startService() {
        saveConfig()
        val intent = Intent(this, FrpcService::class.java)
        intent.putExtra("action", "start")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        running = true
        btnToggle.text = "停止 frpc"
        Toast.makeText(this, "frpc 已启动", Toast.LENGTH_SHORT).show()
    }

    private fun stopService() {
        val intent = Intent(this, FrpcService::class.java)
        intent.putExtra("action", "stop")
        startService(intent)
        running = false
        btnToggle.text = "启动 frpc"
        Toast.makeText(this, "frpc 已停止", Toast.LENGTH_SHORT).show()
    }

    private fun requestNotifyPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100
                )
            }
        }
    }
}

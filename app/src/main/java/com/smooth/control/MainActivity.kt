package com.smooth.control

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.InputDevice
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        statusText = findViewById(R.id.statusText)
        findViewById<Button>(R.id.btnOverlayPermission).setOnClickListener {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        findViewById<Button>(R.id.btnAccessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        findViewById<Button>(R.id.btnStartOverlay).setOnClickListener {
            startService(Intent(this, OverlayService::class.java))
        }
        updateControllerStatus()
    }

    private fun updateControllerStatus() {
        val devices = InputDevice.getDeviceIds()
        var found = "None"
        for (id in devices) {
            val d = InputDevice.getDevice(id) ?: continue
            if (d.sources and InputDevice.SOURCE_GAMEPAD != 0) {
                found = d.name
                break
            }
        }
        statusText.text = getString(R.string.connection_status, found)
    }

    override fun onResume() {
        super.onResume()
        updateControllerStatus()
    }
}

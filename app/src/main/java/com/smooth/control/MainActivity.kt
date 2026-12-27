package com.smooth.control

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.InputDevice
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView
    private var selectedPkg: String? = null
    private var selectedName: String? = null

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

        val pm = packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { pm.getApplicationLabel(it).toString() }
        val names = apps.map { pm.getApplicationLabel(it).toString() }
        val list = findViewById<ListView>(R.id.appList)
        list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, names)
        list.onItemClickListener = AdapterView.OnItemClickListener { _, _, pos, _ ->
            selectedPkg = apps[pos].packageName
            selectedName = names[pos]
            Toast.makeText(this, getString(R.string.selected, names[pos]), Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnSaveProfile).setOnClickListener {
            val pkg = selectedPkg
            val name = selectedName
            if (pkg == null || name == null) {
                Toast.makeText(this, R.string.select_first, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val profile = GameProfile(name, pkg, listOf(
                ButtonMapping("Cross", android.view.KeyEvent.KEYCODE_BUTTON_A, 200, 400),
                ButtonMapping("Circle", android.view.KeyEvent.KEYCODE_BUTTON_B, 320, 400),
                ButtonMapping("Square", android.view.KeyEvent.KEYCODE_BUTTON_X, 200, 520),
                ButtonMapping("Triangle", android.view.KeyEvent.KEYCODE_BUTTON_Y, 320, 520)
            ))
            ProfileStore.save(this, profile)
            ProfileStore.select(this, profile.name)
            Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show()
        }

        updateControllerStatus()
    }

    private fun updateControllerStatus() {
        val devices = InputDevice.getDeviceIds()
        var found = "None"
        for (id in devices) {
            val d = InputDevice.getDevice(id) ?: continue
            if (d.sources and InputDevice.SOURCE_GAMEPAD != 0) { found = d.name; break }
        }
        statusText.text = getString(R.string.connection_status, found)
    }

    override fun onResume() {
        super.onResume()
        updateControllerStatus()
    }
}

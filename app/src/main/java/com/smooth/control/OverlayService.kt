package com.smooth.control

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.Toast

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private val views = mutableListOf<View>()

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val profile = ProfileStore.selected(this)
        if (profile == null) {
            Toast.makeText(this, R.string.overlay_no_profile, Toast.LENGTH_SHORT).show()
            return
        }
        profile.buttons.forEach { b ->
            val label = when (b.keyCode) {
                android.view.KeyEvent.KEYCODE_BUTTON_A -> "مسطرة"
                android.view.KeyEvent.KEYCODE_BUTTON_B -> "دائرة"
                android.view.KeyEvent.KEYCODE_BUTTON_X -> "مربع"
                android.view.KeyEvent.KEYCODE_BUTTON_Y -> "مثلث"
                else -> b.label
            }
            val btn = Button(this).apply { text = label }
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.TOP or Gravity.START; x = b.x; y = b.y }
            wm.addView(btn, params)
            views.add(btn)
            btn.setOnTouchListener { v, event ->
                if (event.action == MotionEvent.ACTION_DOWN) {
                    SmoothAccessibilityService.instance?.tap(b.x.toFloat(), b.y.toFloat())
                    true
                } else false
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        views.forEach { wm.removeView(it) }
        super.onDestroy()
    }
}

package com.smooth.control

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.PointF
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class SmoothAccessibilityService : AccessibilityService() {

    companion object {
        var instance: SmoothAccessibilityService? = null
            private set
    }

    private val handler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    fun tap(x: Float, y: Float, durationMs: Long = 50) {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0, durationMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }

    fun swipe(from: PointF, to: PointF, durationMs: Long = 100) {
        val path = Path().apply { moveTo(from.x, from.y); lineTo(to.x, to.y) }
        val stroke = GestureDescription.StrokeDescription(path, 0, durationMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }

    fun multiTouch(points: List<PointF>, durationMs: Long = 80) {
        val builder = GestureDescription.Builder()
        points.forEach { p ->
            val path = Path().apply { moveTo(p.x, p.y) }
            builder.addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
        }
        dispatchGesture(builder.build(), null, null)
    }
}

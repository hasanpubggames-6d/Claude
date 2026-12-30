package com.smooth.control

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent

class GamepadState {
    var lx = 0f; var ly = 0f; var rx = 0f; var ry = 0f
    var l2 = 0f; var r2 = 0f
    val buttons = mutableSetOf<Int>()
}

class GamepadManager(private val onState: (GamepadState) -> Unit) {
    val state = GamepadState()

    fun onKeyEvent(event: KeyEvent): Boolean {
        val dev = event.device ?: return false
        if ((dev.sources and InputDevice.SOURCE_GAMEPAD) == 0) return false
        val pressed = event.action == KeyEvent.ACTION_DOWN
        if (pressed) state.buttons.add(event.keyCode) else state.buttons.remove(event.keyCode)
        onState(state)
        return true
    }

    fun onMotionEvent(event: MotionEvent): Boolean {
        val dev = event.device ?: return false
        if ((dev.sources and InputDevice.SOURCE_JOYSTICK) == 0) return false
        state.lx = event.getAxisValue(MotionEvent.AXIS_X)
        state.ly = event.getAxisValue(MotionEvent.AXIS_Y)
        state.rx = event.getAxisValue(MotionEvent.AXIS_Z)
        state.ry = event.getAxisValue(MotionEvent.AXIS_RZ)
        state.l2 = event.getAxisValue(MotionEvent.AXIS_LTRIGGER)
        state.r2 = event.getAxisValue(MotionEvent.AXIS_RTRIGGER)
        onState(state)
        return true
    }

    companion object {
        val BUTTONS = mapOf(
            KeyEvent.KEYCODE_BUTTON_A to "Cross",
            KeyEvent.KEYCODE_BUTTON_B to "Circle",
            KeyEvent.KEYCODE_BUTTON_X to "Square",
            KeyEvent.KEYCODE_BUTTON_Y to "Triangle",
            KeyEvent.KEYCODE_BUTTON_L1 to "L1",
            KeyEvent.KEYCODE_BUTTON_R1 to "R1",
            KeyEvent.KEYCODE_BUTTON_L2 to "L2",
            KeyEvent.KEYCODE_BUTTON_R2 to "R2",
            KeyEvent.KEYCODE_BUTTON_THUMBL to "L3",
            KeyEvent.KEYCODE_BUTTON_THUMBR to "R3",
            KeyEvent.KEYCODE_BUTTON_START to "Options",
            KeyEvent.KEYCODE_BUTTON_SELECT to "Share",
            KeyEvent.KEYCODE_BUTTON_MODE to "PS",
            KeyEvent.KEYCODE_DPAD_UP to "D-Up",
            KeyEvent.KEYCODE_DPAD_DOWN to "D-Down",
            KeyEvent.KEYCODE_DPAD_LEFT to "D-Left",
            KeyEvent.KEYCODE_DPAD_RIGHT to "D-Right"
        )
    }
}

package com.smooth.control

data class StickConfig(
    val deadzone: Float = 0.12f,
    val sensitivity: Float = 1.0f,
    val exponential: Boolean = false
)

object InputMapper {
    fun applyDeadzone(value: Float, deadzone: Float): Float {
        val abs = kotlin.math.abs(value)
        if (abs < deadzone) return 0f
        val scaled = (abs - deadzone) / (1f - deadzone)
        return if (value < 0) -scaled else scaled
    }

    fun applySensitivity(value: Float, config: StickConfig): Float {
        val dz = applyDeadzone(value, config.deadzone)
        val curved = if (config.exponential) dz * dz * kotlin.math.sign(dz) else dz
        return (curved * config.sensitivity).coerceIn(-1f, 1f)
    }

    fun axisToScreenDelta(axisValue: Float, config: StickConfig, maxDelta: Float): Float {
        return applySensitivity(axisValue, config) * maxDelta
    }
}

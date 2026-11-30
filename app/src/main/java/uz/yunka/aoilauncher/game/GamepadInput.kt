package uz.yunka.aoilauncher.game

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.abs

/**
 * Controller kiritishi (Mapped rejim).
 * Tugma nomlari Zalith 2 GamepadMap (Xbox layout) bilan mos.
 * Hozircha holatni saqlaydi va ko'rsatadi; o'yin uchun xaritalash keyingi bosqichda.
 */
object GamepadInput {
    private const val DEADZONE = 0.15f
    private val HAT_NAMES = setOf("Chap", "O'ng", "Yuqori", "Past")

    /** Controller qo'llab-quvvatlashi yoqilganmi (Gamepad sozlamasi). */
    var isEnabled: () -> Boolean = { false }

    var pressed by mutableStateOf<Set<String>>(emptySet())
        private set
    var leftStick by mutableStateOf(0f to 0f)
        private set
    var rightStick by mutableStateOf(0f to 0f)
        private set
    var triggers by mutableStateOf(0f to 0f)
        private set

    private val buttonNames = mapOf(
        KeyEvent.KEYCODE_BUTTON_A to "A",
        KeyEvent.KEYCODE_BUTTON_B to "B",
        KeyEvent.KEYCODE_BUTTON_X to "X",
        KeyEvent.KEYCODE_BUTTON_Y to "Y",
        KeyEvent.KEYCODE_BUTTON_L1 to "LB",
        KeyEvent.KEYCODE_BUTTON_R1 to "RB",
        KeyEvent.KEYCODE_BUTTON_L2 to "LT",
        KeyEvent.KEYCODE_BUTTON_R2 to "RT",
        KeyEvent.KEYCODE_BUTTON_THUMBL to "L3",
        KeyEvent.KEYCODE_BUTTON_THUMBR to "R3",
        KeyEvent.KEYCODE_BUTTON_START to "Start",
        KeyEvent.KEYCODE_BUTTON_SELECT to "Select",
        KeyEvent.KEYCODE_DPAD_UP to "Yuqori",
        KeyEvent.KEYCODE_DPAD_DOWN to "Past",
        KeyEvent.KEYCODE_DPAD_LEFT to "Chap",
        KeyEvent.KEYCODE_DPAD_RIGHT to "O'ng"
    )

    private fun isGamepadSource(source: Int): Boolean =
        (source and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
            (source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK

    /** Tugma hodisasi. Ishlatilsa true qaytaradi. */
    fun onKey(event: KeyEvent): Boolean {
        if (!isEnabled() || !isGamepadSource(event.source)) return false
        val name = buttonNames[event.keyCode] ?: return false
        when (event.action) {
            KeyEvent.ACTION_DOWN -> if (event.repeatCount == 0) pressed = pressed + name
            KeyEvent.ACTION_UP -> pressed = pressed - name
            else -> return false
        }
        return true
    }

    /** Stick va trigger hodisasi. Ishlatilsa true qaytaradi. */
    fun onMotion(event: MotionEvent): Boolean {
        if (!isEnabled() || !isGamepadSource(event.source)) return false
        if (event.action != MotionEvent.ACTION_MOVE) return false

        leftStick = axis(event, MotionEvent.AXIS_X) to axis(event, MotionEvent.AXIS_Y)
        rightStick = axis(event, MotionEvent.AXIS_Z) to axis(event, MotionEvent.AXIS_RZ)
        triggers = axis(event, MotionEvent.AXIS_LTRIGGER) to axis(event, MotionEvent.AXIS_RTRIGGER)

        val hx = event.getAxisValue(MotionEvent.AXIS_HAT_X)
        val hy = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
        val hat = buildSet {
            if (hx < -0.5f) add("Chap")
            if (hx > 0.5f) add("O'ng")
            if (hy < -0.5f) add("Yuqori")
            if (hy > 0.5f) add("Past")
        }
        pressed = (pressed - HAT_NAMES) + hat
        return true
    }

    fun pressedLabels(): String =
        if (pressed.isEmpty()) "yo'q" else pressed.sorted().joinToString(", ")

    private fun axis(e: MotionEvent, axis: Int): Float {
        val v = e.getAxisValue(axis)
        return if (abs(v) < DEADZONE) 0f else v
    }
}

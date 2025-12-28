package com.echoesbetween.game.accessibility

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.echoesbetween.game.domain.model.RoomChange

/**
 * Provides accessibility features including haptic feedback and change descriptions.
 */
class AccessibilityManager(private val context: Context) {
    
    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }
    
    /**
     * Provides haptic feedback for correct guesses.
     */
    fun correctGuessHaptic() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(100)
        }
    }
    
    /**
     * Provides haptic feedback for incorrect guesses.
     */
    fun incorrectGuessHaptic() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 50, 50, 50), -1)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(longArrayOf(0, 50, 50, 50), -1)
        }
    }
    
    /**
     * Provides haptic feedback for level completion.
     */
    fun levelCompleteHaptic() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 100, 100, 200), -1)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(longArrayOf(0, 100, 100, 200), -1)
        }
    }
    
    /**
     * Provides haptic feedback for button press.
     */
    fun buttonPressHaptic() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }
    
    /**
     * Generates accessible descriptions for room changes.
     */
    fun getChangeDescriptions(changes: List<RoomChange>): List<String> {
        return changes.map { it.getDescription() }
    }
    
    /**
     * Generates a summary of all changes for screen readers.
     */
    fun getChangeSummary(changes: List<RoomChange>): String {
        if (changes.isEmpty()) {
            return "No changes detected in the room."
        }
        
        val descriptions = changes.mapIndexed { index, change ->
            "${index + 1}. ${change.getDescription()}"
        }
        
        return buildString {
            append("${changes.size} change${if (changes.size > 1) "s" else ""} detected:\n")
            append(descriptions.joinToString("\n"))
        }
    }
    
    /**
     * Generates a hint for the player about the type of change.
     */
    fun getChangeHint(change: RoomChange): String {
        return when (change) {
            is RoomChange.ObjectAdded -> "Something new appeared in the room."
            is RoomChange.ObjectRemoved -> "Something is missing from the room."
            is RoomChange.ObjectMoved -> "An object has moved to a different position."
            is RoomChange.ColorChanged -> "An object changed its color."
            is RoomChange.RotationChanged -> "An object has been rotated."
            is RoomChange.VisibilityChanged -> 
                if (change.isNowVisible) "Something became visible."
                else "Something faded away."
        }
    }
}

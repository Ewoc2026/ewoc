package io.github.ewoc2026.ewoc

import android.content.Context
import androidx.core.content.edit

/** Persists the general factor and the separate first-use states together. */
object DistanceCalibrationSettingsStorage {
    private const val PREFERENCES_NAME = "ergometer_app_settings"
    private const val KEY_MULTIPLIER = "distance_multiplier"
    private const val KEY_CALIBRATED = "distance_calibrated"
    private const val KEY_PROMPT_SHOWN = "distance_calibration_prompt_shown"

    fun load(context: Context): DistanceCalibrationSettings {
        val prefs = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        val multiplier = prefs.getString(KEY_MULTIPLIER, null)?.toDoubleOrNull()
            ?.let(DistanceCalibration::roundedMultiplier)
        return DistanceCalibrationSettings(
            multiplier = multiplier ?: 1.0,
            calibrated = multiplier != null && prefs.getBoolean(KEY_CALIBRATED, false),
            automaticPromptShown = prefs.getBoolean(KEY_PROMPT_SHOWN, false),
        )
    }

    fun save(context: Context, settings: DistanceCalibrationSettings) {
        require(DistanceCalibration.isValidMultiplier(settings.multiplier))
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_MULTIPLIER, settings.multiplier.toString())
            putBoolean(KEY_CALIBRATED, settings.calibrated)
            putBoolean(KEY_PROMPT_SHOWN, settings.automaticPromptShown)
        }
    }
}

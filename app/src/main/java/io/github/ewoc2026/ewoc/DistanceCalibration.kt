package io.github.ewoc2026.ewoc

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

/** One app-wide distance adjustment; it contains no trainer identity or model rules. */
data class DistanceCalibrationSettings(
    val multiplier: Double = 1.0,
    val calibrated: Boolean = false,
    val automaticPromptShown: Boolean = false,
)

/** Shared arithmetic for calibration previews, saved factors and ride output. */
object DistanceCalibration {
    const val MIN_MULTIPLIER = 0.001
    const val MAX_MULTIPLIER = 100.0

    fun isValidMultiplier(value: Double): Boolean =
        value.isFinite() && value in MIN_MULTIPLIER..MAX_MULTIPLIER

    /** Accept either decimal separator, without silently treating grouping as decimals. */
    fun positiveDecimal(input: String): Double? {
        val text = input.trim()
        if (!text.matches(Regex("[0-9]*[.,]?[0-9]+"))) return null
        return text.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
    }

    /** Distance entry uses whole metres; separators must not silently change its unit. */
    fun positiveWholeMeters(input: String): Long? {
        val text = input.trim()
        if (!text.matches(Regex("[0-9]+"))) return null
        return text.toLongOrNull()?.takeIf { it > 0 }
    }

    fun roundedMultiplier(value: Double): Double? {
        if (!isValidMultiplier(value)) return null
        return BigDecimal.valueOf(value).setScale(3, RoundingMode.HALF_UP).toDouble()
    }

    /** The comparison must retain the factor used by the source ride, not today's setting. */
    fun calculateMultiplier(ewocMeters: Double, referenceMeters: Double, rideMultiplier: Double): Double? {
        if (!ewocMeters.isFinite() || ewocMeters <= 0.0 ||
            !referenceMeters.isFinite() || referenceMeters <= 0.0 || !isValidMultiplier(rideMultiplier)
        ) return null
        return roundedMultiplier(rideMultiplier * referenceMeters / ewocMeters)
    }

    /** Round the cumulative total once; rounding individual distance increments would drift. */
    fun correctedMeters(trainerMeters: Int?, multiplier: Double): Int? =
        trainerMeters?.takeIf { it >= 0 }?.let {
            (it.toDouble() * multiplier).coerceIn(0.0, Int.MAX_VALUE.toDouble()).roundToInt()
        }

    fun formatMultiplier(value: Double, locale: Locale = Locale.getDefault()): String =
        String.format(locale, "%.3f", value)

    fun formatMeters(value: Int, locale: Locale = Locale.getDefault()): String =
        NumberFormat.getIntegerInstance(locale).format(value)
}

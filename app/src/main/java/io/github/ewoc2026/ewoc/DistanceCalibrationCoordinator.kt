package io.github.ewoc2026.ewoc

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.ewoc2026.ewoc.session.SessionSummary

enum class DistanceCalibrationDialog { CALIBRATE, EDIT }

enum class DistanceCalibrationError { INVALID_DISTANCES, COMPARISON_OUT_OF_RANGE, INVALID_MULTIPLIER }

/** Input drafts survive Activity recreation; only Save changes the persisted factor. */
data class DistanceCalibrationUiState(
    val settings: DistanceCalibrationSettings = DistanceCalibrationSettings(),
    val dialog: DistanceCalibrationDialog? = null,
    val ewocDistanceMetersInput: String = "",
    val referenceDistanceMetersInput: String = "",
    val multiplierInput: String = "",
    val comparisonRideMultiplier: Double = 1.0,
    val showValidationError: Boolean = false,
) {
    private val ewocMeters: Long?
        get() = DistanceCalibration.positiveWholeMeters(ewocDistanceMetersInput)
    private val referenceMeters: Long?
        get() = DistanceCalibration.positiveWholeMeters(referenceDistanceMetersInput)

    val proposedMultiplier: Double?
        get() = when (dialog) {
            DistanceCalibrationDialog.EDIT -> DistanceCalibration.positiveDecimal(multiplierInput)
                ?.let(DistanceCalibration::roundedMultiplier)
            DistanceCalibrationDialog.CALIBRATE -> {
                val ewoc = ewocMeters
                val reference = referenceMeters
                if (ewoc == null || reference == null) null else {
                    DistanceCalibration.calculateMultiplier(ewoc.toDouble(), reference.toDouble(), comparisonRideMultiplier)
                }
            }
            null -> null
        }

    val validationError: DistanceCalibrationError?
        get() = if (!showValidationError) null else when (dialog) {
            DistanceCalibrationDialog.CALIBRATE -> if (ewocMeters == null || referenceMeters == null) {
                DistanceCalibrationError.INVALID_DISTANCES
            } else {
                DistanceCalibrationError.COMPARISON_OUT_OF_RANGE
            }
            DistanceCalibrationDialog.EDIT -> DistanceCalibrationError.INVALID_MULTIPLIER
            null -> null
        }
}

sealed interface DistanceCalibrationAction {
    data object OpenSettings : DistanceCalibrationAction
    data object OpenMultiplierEditor : DistanceCalibrationAction
    data class SummaryPresented(val summary: SessionSummary) : DistanceCalibrationAction
    data class EwocDistanceChanged(val text: String) : DistanceCalibrationAction
    data class ReferenceDistanceChanged(val text: String) : DistanceCalibrationAction
    data class MultiplierChanged(val text: String) : DistanceCalibrationAction
    data object Save : DistanceCalibrationAction
    data object Dismiss : DistanceCalibrationAction
}

/** Owns the one-time offer independently of the factor value and finished ride data. */
class DistanceCalibrationCoordinator(
    initialSettings: DistanceCalibrationSettings,
    private val persist: (DistanceCalibrationSettings) -> Unit,
) {
    var state by mutableStateOf(DistanceCalibrationUiState(settings = initialSettings))
        private set
    private var latestComparisonRide: SessionSummary? = null

    fun onAction(action: DistanceCalibrationAction) {
        when (action) {
            DistanceCalibrationAction.OpenSettings -> openSettings()
            DistanceCalibrationAction.OpenMultiplierEditor -> {
                if (state.dialog == DistanceCalibrationDialog.CALIBRATE) {
                    state = state.copy(dialog = DistanceCalibrationDialog.EDIT, showValidationError = false)
                }
            }
            is DistanceCalibrationAction.SummaryPresented -> onSummaryPresented(action.summary)
            is DistanceCalibrationAction.EwocDistanceChanged -> state = state.copy(
                ewocDistanceMetersInput = action.text.take(16), showValidationError = false,
            )
            is DistanceCalibrationAction.ReferenceDistanceChanged -> state = state.copy(
                referenceDistanceMetersInput = action.text.take(16), showValidationError = false,
            )
            is DistanceCalibrationAction.MultiplierChanged -> state = state.copy(
                multiplierInput = action.text.take(16), showValidationError = false,
            )
            DistanceCalibrationAction.Dismiss -> state = state.copy(dialog = null, showValidationError = false)
            DistanceCalibrationAction.Save -> save()
        }
    }

    private fun onSummaryPresented(summary: SessionSummary) {
        // A transport cutover can briefly show a summary while the logical ride is still open.
        if (summary.isContinuationCheckpoint) return
        if (summary.durationSeconds <= 0 || (summary.distanceMeters ?: 0) <= 0) return
        latestComparisonRide = summary
        if (state.settings.calibrated || state.settings.automaticPromptShown) return
        val settings = state.settings.copy(automaticPromptShown = true)
        persist(settings)
        state = state.copy(settings = settings)
        openSettings()
    }

    private fun openSettings() {
        val ride = latestComparisonRide
        state = state.copy(
            dialog = if (state.settings.calibrated) DistanceCalibrationDialog.EDIT else DistanceCalibrationDialog.CALIBRATE,
            multiplierInput = DistanceCalibration.formatMultiplier(state.settings.multiplier),
            ewocDistanceMetersInput = ride?.distanceMeters?.toString().orEmpty(),
            referenceDistanceMetersInput = "",
            comparisonRideMultiplier = ride?.distanceMultiplier ?: 1.0,
            showValidationError = false,
        )
    }

    private fun save() {
        val multiplier = state.proposedMultiplier
        if (multiplier == null) {
            state = state.copy(showValidationError = true)
            return
        }
        val settings = state.settings.copy(multiplier = multiplier, calibrated = true)
        persist(settings)
        state = state.copy(settings = settings, dialog = null, showValidationError = false)
    }
}

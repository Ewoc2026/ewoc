package io.github.ewoc2026.ewoc

import io.github.ewoc2026.ewoc.session.SessionSummary
import org.junit.Assert.*
import org.junit.Test

class DistanceCalibrationCoordinatorTest {
    @Test fun waitsForFirstUsableRideThenPrefillsAndPersistsTheOneTimeOffer() {
        var saved = DistanceCalibrationSettings()
        val coordinator = DistanceCalibrationCoordinator(saved) { saved = it }
        for (ride in listOf(summary(null), summary(0), summary(100, duration = 0))) {
            coordinator.onAction(DistanceCalibrationAction.SummaryPresented(ride))
            assertNull(coordinator.state.dialog)
            assertFalse(saved.automaticPromptShown)
        }
        coordinator.onAction(DistanceCalibrationAction.SummaryPresented(summary(12000)))
        assertEquals(DistanceCalibrationDialog.CALIBRATE, coordinator.state.dialog)
        assertEquals("12000", coordinator.state.ewocDistanceMetersInput)
        assertTrue(saved.automaticPromptShown)
        assertFalse(saved.calibrated)
    }

    @Test fun deferralSurvivesRecreationAndSettingsStillOffersCalibration() {
        var saved = DistanceCalibrationSettings()
        val first = DistanceCalibrationCoordinator(saved) { saved = it }
        first.onAction(DistanceCalibrationAction.SummaryPresented(summary(12000)))
        first.onAction(DistanceCalibrationAction.Dismiss)
        val restored = DistanceCalibrationCoordinator(saved) { saved = it }
        restored.onAction(DistanceCalibrationAction.SummaryPresented(summary(15000)))
        assertNull(restored.state.dialog)
        restored.onAction(DistanceCalibrationAction.OpenSettings)
        assertEquals(DistanceCalibrationDialog.CALIBRATE, restored.state.dialog)
        assertEquals("15000", restored.state.ewocDistanceMetersInput)
    }

    @Test fun savingComparisonLeavesSourceRideUnchangedAndLaterOpensDirectEditing() {
        var saved = DistanceCalibrationSettings()
        val coordinator = DistanceCalibrationCoordinator(saved) { saved = it }
        val ride = summary(12000)
        coordinator.onAction(DistanceCalibrationAction.SummaryPresented(ride))
        coordinator.onAction(DistanceCalibrationAction.ReferenceDistanceChanged("10000"))
        assertEquals(0.833, coordinator.state.proposedMultiplier!!, 0.0)
        coordinator.onAction(DistanceCalibrationAction.Save)
        assertTrue(saved.calibrated)
        assertEquals(0.833, saved.multiplier, 0.0)
        assertEquals(12000, ride.distanceMeters)
        assertEquals(1.0, ride.distanceMultiplier, 0.0)
        val restored = DistanceCalibrationCoordinator(saved) { saved = it }
        restored.onAction(DistanceCalibrationAction.OpenSettings)
        assertEquals(DistanceCalibrationDialog.EDIT, restored.state.dialog)
        restored.onAction(DistanceCalibrationAction.MultiplierChanged("0,834"))
        restored.onAction(DistanceCalibrationAction.Save)
        assertEquals(0.834, saved.multiplier, 0.0)
    }

    @Test fun calibrationAtOneIsStillCompleteAndDoesNotTriggerAnAutomaticOffer() {
        var saved = DistanceCalibrationSettings()
        val coordinator = DistanceCalibrationCoordinator(saved) { saved = it }
        coordinator.onAction(DistanceCalibrationAction.OpenSettings)
        coordinator.onAction(DistanceCalibrationAction.EwocDistanceChanged("10000"))
        coordinator.onAction(DistanceCalibrationAction.ReferenceDistanceChanged("10000"))
        coordinator.onAction(DistanceCalibrationAction.Save)
        assertTrue(saved.calibrated)
        assertEquals(1.0, saved.multiplier, 0.0)
        coordinator.onAction(DistanceCalibrationAction.SummaryPresented(summary(10000)))
        assertNull(coordinator.state.dialog)
        coordinator.onAction(DistanceCalibrationAction.OpenSettings)
        assertEquals(DistanceCalibrationDialog.EDIT, coordinator.state.dialog)
    }

    @Test fun invalidOrCancelledDraftNeverChangesTheSetting() {
        var saved = DistanceCalibrationSettings(multiplier = 0.1, calibrated = true)
        val coordinator = DistanceCalibrationCoordinator(saved) { saved = it }
        coordinator.onAction(DistanceCalibrationAction.OpenSettings)
        coordinator.onAction(DistanceCalibrationAction.MultiplierChanged("0"))
        coordinator.onAction(DistanceCalibrationAction.Save)
        assertTrue(coordinator.state.showValidationError)
        assertEquals(0.1, saved.multiplier, 0.0)
        coordinator.onAction(DistanceCalibrationAction.MultiplierChanged("2"))
        coordinator.onAction(DistanceCalibrationAction.Dismiss)
        assertEquals(0.1, saved.multiplier, 0.0)
    }

    @Test fun firstUseDirectEntryDoesNotSaveInvalidOrCancelledDraft() {
        val persisted = mutableListOf<DistanceCalibrationSettings>()
        val coordinator = DistanceCalibrationCoordinator(DistanceCalibrationSettings()) { persisted += it }
        coordinator.onAction(DistanceCalibrationAction.OpenSettings)
        coordinator.onAction(DistanceCalibrationAction.Save)
        assertTrue(coordinator.state.showValidationError)
        coordinator.onAction(DistanceCalibrationAction.OpenMultiplierEditor)
        assertFalse(coordinator.state.showValidationError)
        assertEquals(1.0, coordinator.state.proposedMultiplier!!, 0.0)
        coordinator.onAction(DistanceCalibrationAction.MultiplierChanged("0"))
        coordinator.onAction(DistanceCalibrationAction.Save)
        assertTrue(coordinator.state.showValidationError)
        assertFalse(coordinator.state.settings.calibrated)
        coordinator.onAction(DistanceCalibrationAction.MultiplierChanged("0.100"))
        coordinator.onAction(DistanceCalibrationAction.Dismiss)
        assertTrue(persisted.isEmpty())
        assertEquals(DistanceCalibrationSettings(), coordinator.state.settings)
        coordinator.onAction(DistanceCalibrationAction.OpenSettings)
        assertEquals(DistanceCalibrationDialog.CALIBRATE, coordinator.state.dialog)
    }

    @Test fun firstAutomaticOfferCanSaveKnownFactorWithoutReferenceDistances() {
        var saved = DistanceCalibrationSettings()
        val coordinator = DistanceCalibrationCoordinator(saved) { saved = it }
        val ride = summary(12000)
        coordinator.onAction(DistanceCalibrationAction.SummaryPresented(ride))
        coordinator.onAction(DistanceCalibrationAction.OpenMultiplierEditor)
        coordinator.onAction(DistanceCalibrationAction.MultiplierChanged("0,100"))
        coordinator.onAction(DistanceCalibrationAction.Save)
        assertTrue(saved.calibrated)
        assertTrue(saved.automaticPromptShown)
        assertEquals(0.1, saved.multiplier, 0.0)
        assertEquals(12000, ride.distanceMeters)
        assertEquals(1.0, ride.distanceMultiplier, 0.0)
        val restored = DistanceCalibrationCoordinator(saved) { saved = it }
        restored.onAction(DistanceCalibrationAction.SummaryPresented(summary(5000)))
        assertNull(restored.state.dialog)
        restored.onAction(DistanceCalibrationAction.OpenSettings)
        assertEquals(DistanceCalibrationDialog.EDIT, restored.state.dialog)
    }

    @Test fun comparisonUsesTheFactorOfItsRide() {
        val coordinator = DistanceCalibrationCoordinator(DistanceCalibrationSettings()) {}
        coordinator.onAction(DistanceCalibrationAction.SummaryPresented(summary(12000).copy(distanceMultiplier = 0.12)))
        coordinator.onAction(DistanceCalibrationAction.ReferenceDistanceChanged("10000"))
        assertEquals(0.1, coordinator.state.proposedMultiplier!!, 0.0)
    }

    @Test fun wholeMetreErrorsDistinguishInputProblemsFromOutOfRangeComparisons() {
        val persisted = mutableListOf<DistanceCalibrationSettings>()
        val coordinator = DistanceCalibrationCoordinator(DistanceCalibrationSettings()) { persisted += it }
        coordinator.onAction(DistanceCalibrationAction.OpenSettings)
        assertEquals("", coordinator.state.ewocDistanceMetersInput)
        coordinator.onAction(DistanceCalibrationAction.EwocDistanceChanged("10000"))
        for (invalid in listOf("", "0", "-1", "12.5", "12,5", "1000.0", "abc")) {
            coordinator.onAction(DistanceCalibrationAction.ReferenceDistanceChanged(invalid))
            assertNull(coordinator.state.validationError)
            assertNull(coordinator.state.proposedMultiplier)
            coordinator.onAction(DistanceCalibrationAction.Save)
            assertEquals(DistanceCalibrationError.INVALID_DISTANCES, coordinator.state.validationError)
        }
        for (outsideRange in listOf("1", "1000001")) {
            coordinator.onAction(DistanceCalibrationAction.ReferenceDistanceChanged(outsideRange))
            assertNull(coordinator.state.validationError)
            coordinator.onAction(DistanceCalibrationAction.Save)
            assertEquals(DistanceCalibrationError.COMPARISON_OUT_OF_RANGE, coordinator.state.validationError)
        }
        assertTrue(persisted.isEmpty())
        coordinator.onAction(DistanceCalibrationAction.ReferenceDistanceChanged("10000"))
        assertNull(coordinator.state.validationError)
        coordinator.onAction(DistanceCalibrationAction.Save)
        assertEquals(1.0, persisted.single().multiplier, 0.0)
    }

    @Test fun directEntryPreviewAndSaveUseTheSameRoundedFactor() {
        var saved = DistanceCalibrationSettings()
        val coordinator = DistanceCalibrationCoordinator(saved) { saved = it }
        coordinator.onAction(DistanceCalibrationAction.OpenSettings)
        coordinator.onAction(DistanceCalibrationAction.OpenMultiplierEditor)
        coordinator.onAction(DistanceCalibrationAction.MultiplierChanged("0,10049"))
        assertEquals(0.1, coordinator.state.proposedMultiplier!!, 0.0)
        coordinator.onAction(DistanceCalibrationAction.Save)
        assertEquals(0.1, saved.multiplier, 0.0)
    }

    private fun summary(distance: Int?, duration: Int = 600) = SessionSummary(
        startTimestampMillis = 1000, stopTimestampMillis = 601000, durationSeconds = duration,
        actualTss = null, avgPower = null, maxPower = null, avgCadence = null, maxCadence = null,
        avgHeartRate = null, maxHeartRate = null, distanceMeters = distance, totalEnergyKcal = null,
    )
}

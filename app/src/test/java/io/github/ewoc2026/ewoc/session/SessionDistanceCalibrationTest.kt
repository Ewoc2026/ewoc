package io.github.ewoc2026.ewoc.session

import android.content.ContextWrapper
import io.github.ewoc2026.ewoc.DistanceCalibrationAction
import io.github.ewoc2026.ewoc.DistanceCalibrationCoordinator
import io.github.ewoc2026.ewoc.DistanceCalibrationDialog
import io.github.ewoc2026.ewoc.DistanceCalibrationSettings
import io.github.ewoc2026.ewoc.SessionState
import io.github.ewoc2026.ewoc.ftms.parseIndoorBikeData
import org.junit.Assert.*
import org.junit.Test

class SessionDistanceCalibrationTest {
    @Test fun liveSummaryAndExportUseTheFactorLatchedAtStart() {
        val fixture = Fixture()
        fixture.factor = 0.1
        fixture.manager.startSession(250)
        fixture.distance(10000)
        fixture.factor = 2.0
        fixture.time += 1000
        fixture.distance(12000)
        fixture.manager.stopSession()
        val snapshot = requireNotNull(fixture.manager.buildExportSnapshot())
        assertEquals(1200, fixture.state!!.logicalDistanceMeters)
        assertEquals(1200, snapshot.summary.distanceMeters)
        assertEquals(0.1, snapshot.summary.distanceMultiplier, 0.0)
        assertEquals(listOf(1000, 1200), snapshot.timeline.map { it.distanceMeters })
        fixture.manager.startSession(250)
        fixture.distance(1000)
        assertEquals(2000, fixture.state!!.logicalDistanceMeters)
        assertEquals(1200, snapshot.summary.distanceMeters)
    }

    @Test fun continuationBridgesUnscaledCountersWithoutRelatchingOrDoubleScaling() {
        val fixture = Fixture()
        fixture.factor = 0.1
        fixture.manager.startSession(250)
        fixture.distance(10000)
        val raw = fixture.manager.currentCumulativeTrainerMetrics()
        assertEquals(10000, raw.distanceMeters)
        fixture.time += 1000
        fixture.manager.armContinuationCheckpoint()
        fixture.manager.stopSession()
        fixture.manager.promoteStoppedSessionToContinuationCarryover()
        fixture.factor = 2.0
        fixture.manager.startContinuationSegment(250)
        fixture.manager.bridgeCumulativeTrainerMetrics(raw.distanceMeters, null)
        fixture.distance(0)
        fixture.time += 1000
        fixture.distance(500)
        fixture.manager.stopSession()
        val snapshot = fixture.manager.buildExportSnapshot()!!
        assertEquals(1050, fixture.state!!.logicalDistanceMeters)
        assertEquals(1050, snapshot.summary.distanceMeters)
        assertEquals(0.1, snapshot.summary.distanceMultiplier, 0.0)
        assertEquals(1050, snapshot.timeline.last().distanceMeters)
    }

    @Test fun armedContinuationKeepsUnscaledTotalsAcrossTheNextNormalStart() {
        val fixture = Fixture()
        fixture.factor = 0.833
        fixture.manager.startSession(250)
        fixture.distance(12001)
        fixture.time += 1000
        fixture.manager.armContinuationCheckpoint()
        fixture.manager.stopSession()
        fixture.manager.promoteStoppedSessionToContinuationCarryover()
        fixture.factor = 2.0
        fixture.manager.armNextStartAsContinuationSegment()
        fixture.manager.startSession(250)
        assertEquals(9997, fixture.state!!.logicalDistanceMeters)
        fixture.distance(0)
        assertEquals(12001, fixture.manager.currentCumulativeTrainerMetrics().distanceMeters)
        fixture.time += 1000
        fixture.distance(1000)
        fixture.manager.stopSession()
        val snapshot = fixture.manager.buildExportSnapshot()!!
        assertEquals(10830, snapshot.summary.distanceMeters)
        assertEquals(10830, snapshot.timeline.last().distanceMeters)
        assertEquals(0.833, snapshot.summary.distanceMultiplier, 0.0)
    }

    @Test fun continuationCheckpointDoesNotConsumeTheOfferBeforeTheLogicalRideEnds() {
        val fixture = Fixture()
        val calibration = DistanceCalibrationCoordinator(DistanceCalibrationSettings()) {}
        fixture.manager.startSession(250)
        fixture.distance(2000)
        fixture.time += 1000
        fixture.manager.armContinuationCheckpoint()
        fixture.manager.stopSession()
        calibration.onAction(DistanceCalibrationAction.SummaryPresented(fixture.manager.lastSummary!!))
        assertNull(calibration.state.dialog)
        assertFalse(calibration.state.settings.automaticPromptShown)
        fixture.manager.promoteStoppedSessionToContinuationCarryover()
        fixture.manager.armNextStartAsContinuationSegment()
        fixture.manager.startSession(250)
        fixture.distance(300)
        fixture.time += 1000
        fixture.manager.stopSession()
        calibration.onAction(DistanceCalibrationAction.SummaryPresented(fixture.manager.lastSummary!!))
        assertEquals(DistanceCalibrationDialog.CALIBRATE, calibration.state.dialog)
        assertEquals(2300, fixture.manager.lastSummary!!.distanceMeters)
        assertTrue(calibration.state.settings.automaticPromptShown)
    }

    @Test fun pausedOrInvalidFramesDoNotReplaceRecordedDistance() {
        val fixture = Fixture()
        fixture.factor = 0.833
        fixture.manager.startSession(250)
        fixture.distance(12000)
        fixture.manager.pauseSessionActivity()
        fixture.distance(24000)
        assertEquals(9996, fixture.state!!.logicalDistanceMeters)
        fixture.manager.resumeSessionActivity()
        fixture.manager.updateBikeData(parseIndoorBikeData(byteArrayOf(0x11, 0, 1)))
        fixture.time += 1000
        fixture.manager.stopSession()
        assertEquals(9996, fixture.manager.lastSummary!!.distanceMeters)
    }

    @Test fun absentDistanceStaysAbsentAndANewRideDoesNotReuseAnOldCounter() {
        val fixture = Fixture()
        fixture.manager.startSession(250)
        fixture.distance(100)
        fixture.manager.stopSession()
        fixture.manager.startSession(250)
        fixture.manager.updateBikeData(parseIndoorBikeData(byteArrayOf(0, 0, 0, 0)))
        fixture.time += 1000
        fixture.manager.stopSession()
        assertNull(fixture.state!!.logicalDistanceMeters)
        assertNull(fixture.manager.lastSummary!!.distanceMeters)
    }

    private class Fixture {
        var time = 1705000000000L
        var factor = 1.0
        var state: SessionState? = null
        val manager = SessionManager(
            context = ContextWrapper(null), onStateUpdated = { state = it },
            nowMillis = { time }, persistSummary = { _, _ -> },
            distanceMultiplierProvider = { factor },
        )
        fun distance(meters: Int) {
            manager.updateBikeData(parseIndoorBikeData(byteArrayOf(
                0x10, 0, 0, 0, meters.toByte(), (meters shr 8).toByte(), (meters shr 16).toByte(),
            )))
        }
    }
}

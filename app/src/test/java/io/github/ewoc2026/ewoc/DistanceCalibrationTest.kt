package io.github.ewoc2026.ewoc

import org.junit.Assert.*
import org.junit.Test

class DistanceCalibrationTest {
    @Test fun comparisonCorrectsTheExistingRideFactorAndRoundsToThreePlaces() {
        assertEquals(0.833, DistanceCalibration.calculateMultiplier(12000.0, 10000.0, 1.0)!!, 0.0)
        assertEquals(0.1, DistanceCalibration.calculateMultiplier(12000.0, 10000.0, 0.12)!!, 0.0)
        assertEquals(1.0, DistanceCalibration.calculateMultiplier(10000.0, 10000.0, 1.0)!!, 0.0)
    }

    @Test fun wholeMetresRejectDecimalsAndGroupingInsteadOfChangingTheDistance() {
        assertEquals(12000L, DistanceCalibration.positiveWholeMeters("12000"))
        assertEquals(1L, DistanceCalibration.positiveWholeMeters(" 001 "))
        for (input in listOf("", "0", "-1", "12.5", "12,5", "1.000", "1,000", "1 000", "1e3", "NaN", "9223372036854775808")) {
            assertNull(input, DistanceCalibration.positiveWholeMeters(input))
        }
        assertEquals(0.1, DistanceCalibration.positiveDecimal("0,100")!!, 0.0)
    }

    @Test fun bothExistingFactorLimitsRemainInclusive() {
        assertEquals(0.001, DistanceCalibration.roundedMultiplier(0.001)!!, 0.0)
        assertEquals(100.0, DistanceCalibration.roundedMultiplier(100.0)!!, 0.0)
        assertNull(DistanceCalibration.roundedMultiplier(1000.0))
    }

    @Test fun invalidInputsCannotBecomeFactors() {
        for (input in listOf("", "0", "-1", "NaN", "Infinity", "1e5", "1,000.5", "1.2.3", "abc")) {
            assertNull(input, DistanceCalibration.positiveDecimal(input))
        }
        for (factor in listOf(0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, 0.0009, 100.001)) {
            assertNull(DistanceCalibration.roundedMultiplier(factor))
        }
        assertNull(DistanceCalibration.calculateMultiplier(0.0, 10.0, 1.0))
        assertNull(DistanceCalibration.calculateMultiplier(10.0, Double.POSITIVE_INFINITY, 1.0))
    }

    @Test fun decimalCommaAndPointAreAcceptedWithoutDependingOnLocale() {
        assertEquals(0.101, DistanceCalibration.positiveDecimal(" 0,101 ")!!, 0.0)
        assertEquals(0.101, DistanceCalibration.positiveDecimal("0.101")!!, 0.0)
        assertEquals(0.5, DistanceCalibration.positiveDecimal(".5")!!, 0.0)
    }

    @Test fun scalingRoundsCumulativeMetersAndPreservesAbsence() {
        assertEquals(1235, DistanceCalibration.correctedMeters(12345, 0.1))
        assertEquals(9996, DistanceCalibration.correctedMeters(12000, 0.833))
        assertNull(DistanceCalibration.correctedMeters(null, 1.0))
        assertNull(DistanceCalibration.correctedMeters(-1, 1.0))
        assertEquals(0, DistanceCalibration.correctedMeters(0, 1.0))
    }
}

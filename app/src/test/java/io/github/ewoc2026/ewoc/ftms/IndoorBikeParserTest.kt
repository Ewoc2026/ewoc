package io.github.ewoc2026.ewoc.ftms

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IndoorBikeParserTest {
    @Test
    fun parsesTotalDistanceInStandardMetersWithoutTrainerSpecificScaling() {
        val payload = byteArrayOf(
            0x10, 0x00, // flags: bit 4 (Total Distance present)
            0x00, 0x00, // instantaneous speed (required field)
            0x10, 0x27, 0x00, // total distance = 10000 metres
        )

        val parsed = parseIndoorBikeData(payload)

        assertTrue(parsed.valid)
        assertEquals(10000, parsed.totalDistanceMeters)
    }

    @Test
    fun moreDataDistanceFrameDoesNotConsumeAnAbsentSpeedField() {
        val parsed = parseIndoorBikeData(byteArrayOf(0x11, 0, 0x10, 0x27, 0))
        assertTrue(parsed.valid)
        assertNull(parsed.instantaneousSpeedKmh)
        assertEquals(10000, parsed.totalDistanceMeters)
    }

    @Test
    fun distanceWithHeartRateDoesNotRequireTwoEnergyBytes() {
        val parsed = parseIndoorBikeData(byteArrayOf(0x10, 0x02, 0, 0, 0x10, 0x27, 0, 120))
        assertTrue(parsed.valid)
        assertEquals(10000, parsed.totalDistanceMeters)
        assertEquals(120, parsed.heartRateBpm)
        assertNull(parsed.energyPerHourKcal)
    }

    @Test
    fun groupedEnergyAndFollowingFieldsStayAlignedAfterDistance() {
        val parsed = parseIndoorBikeData(byteArrayOf(
            0x10, 0x1f, 0x10, 0x27, // flags and speed 100 km/h
            0x56, 0x34, 0x12, // full 24-bit distance
            0x2c, 0x01, 0x58, 0x02, 10, // 300 kcal, 600 kcal/h, 10 kcal/min
            120, 25, 0x10, 0x0e, 60, 0, // HR, MET, elapsed and remaining
        ))
        assertTrue(parsed.valid)
        assertEquals(0x123456, parsed.totalDistanceMeters)
        assertEquals(300, parsed.totalEnergyKcal)
        assertEquals(600, parsed.energyPerHourKcal)
        assertEquals(10, parsed.energyPerMinuteKcal)
        assertEquals(120, parsed.heartRateBpm)
        assertEquals(2.5, parsed.metabolicEquivalent!!, 0.0)
        assertEquals(3600, parsed.elapsedTimeSeconds)
        assertEquals(60, parsed.remainingTimeSeconds)
    }

    @Test
    fun truncatedDistanceOrGroupedEnergyRejectsTheWholeFrame() {
        for (payload in listOf(
            byteArrayOf(0x11, 0, 1, 2),
            byteArrayOf(0x10, 1, 0, 0, 1, 2, 3, 10, 0),
        )) {
            val parsed = parseIndoorBikeData(payload)
            assertFalse(parsed.valid)
            assertNull(parsed.totalDistanceMeters)
        }
    }

    @Test
    fun leavesTotalDistanceNullWhenFieldIsNotPresent() {
        val payload = byteArrayOf(
            0x00, 0x00, // flags: no optional fields
            0x00, 0x00, // instantaneous speed (required field)
        )

        val parsed = parseIndoorBikeData(payload)

        assertTrue(parsed.valid)
        assertNull(parsed.totalDistanceMeters)
    }

    @Test
    fun reportsTruncatedPayloadFailureWithStructuredContext() {
        val payload = byteArrayOf(
            0x04, 0x00, // flags: bit 2 (instantaneous cadence present)
            0x00, 0x00, // instantaneous speed (required field)
            0x01, // truncated cadence field: one byte instead of two
        )
        var failure: IndoorBikeParseFailure? = null

        val parsed = parseIndoorBikeData(payload) { parseFailure ->
            failure = parseFailure
        }

        assertFalse(parsed.valid)
        val recordedFailure = requireNotNull(failure)
        assertEquals(IndoorBikeParseFailureReason.TRUNCATED_PAYLOAD, recordedFailure.reason)
        assertEquals("IndexOutOfBoundsException", recordedFailure.exceptionType)
        assertEquals(payload.size, recordedFailure.payloadLength)
        assertEquals(0x0004, recordedFailure.flags)
        assertEquals("04 00 00 00 01", recordedFailure.payloadPreviewHex)
    }
}

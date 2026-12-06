package io.github.ewoc2026.ewoc.ftms

/**
 * Parses FTMS Indoor Bike Data (UUID 0x2AD2).
 *
 * Distance is in metres; the More Data and grouped energy flags determine
 * field boundaries. Calibration belongs to the logical ride, not this decoder.
 */
fun parseIndoorBikeData(
    bytes: ByteArray,
    onParseFailure: (IndoorBikeParseFailure) -> Unit = {},
): IndoorBikeData {
    var offset = 0

    fun require(n: Int) {
        if (offset + n > bytes.size) throw IndexOutOfBoundsException()
    }

    fun u8(): Int {
        require(1)
        return bytes[offset++].toInt() and 0xFF
    }

    fun u16(): Int {
        require(2)
        val v =
            (bytes[offset].toInt() and 0xFF) or
                    ((bytes[offset + 1].toInt() and 0xFF) shl 8)
        offset += 2
        return v
    }

    fun s16(): Int {
        val v = u16()
        return v.toShort().toInt()
    }

    fun u24(): Int {
        require(3)
        val v =
            (bytes[offset].toInt() and 0xFF) or
                    ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
                    ((bytes[offset + 2].toInt() and 0xFF) shl 16)
        offset += 3
        return v
    }

    return try {
        val flags = u16()
        fun flag(bit: Int) = (flags and (1 shl bit)) != 0

        // More Data suppresses speed; consuming it would shift every subsequent field.
        val instantaneousSpeedKmh = if (!flag(0)) u16() / 100.0 else null
        val averageSpeedKmh = if (flag(1)) u16() / 100.0 else null
        val instantaneousCadenceRpm = if (flag(2)) u16() / 2.0 else null
        val averageCadenceRpm = if (flag(3)) u16() / 2.0 else null
        val totalDistanceMeters = if (flag(4)) u24() else null

        // Retain the existing two-byte resistance wire layout in this distance correction.
        val resistanceLevel = if (flag(5)) u16() else null
        val instantaneousPowerW = if (flag(6)) s16() else null
        val averagePowerW = if (flag(7)) s16() else null

        // Expended Energy controls all three fields together, not three separate flags.
        val totalEnergyKcal = if (flag(8)) u16() else null
        val energyPerHourKcal = if (flag(8)) u16() else null
        val energyPerMinuteKcal = if (flag(8)) u8() else null
        val heartRateBpm = if (flag(9)) u8() else null
        val metabolicEquivalent = if (flag(10)) u8() / 10.0 else null
        val elapsedTimeSeconds = if (flag(11)) u16() else null
        val remainingTimeSeconds = if (flag(12)) u16() else null

        IndoorBikeData(
            valid = true,
            instantaneousSpeedKmh = instantaneousSpeedKmh,
            averageSpeedKmh = averageSpeedKmh,
            instantaneousCadenceRpm = instantaneousCadenceRpm,
            averageCadenceRpm = averageCadenceRpm,
            totalDistanceMeters = totalDistanceMeters,
            resistanceLevel = resistanceLevel,
            instantaneousPowerW = instantaneousPowerW,
            averagePowerW = averagePowerW,
            totalEnergyKcal = totalEnergyKcal,
            energyPerHourKcal = energyPerHourKcal,
            energyPerMinuteKcal = energyPerMinuteKcal,
            heartRateBpm = heartRateBpm,
            metabolicEquivalent = metabolicEquivalent,
            elapsedTimeSeconds = elapsedTimeSeconds,
            remainingTimeSeconds = remainingTimeSeconds
        )
    } catch (exception: Exception) {
        onParseFailure(
            IndoorBikeParseFailure(
                reason = classifyParseFailureReason(exception),
                exceptionType = exception.javaClass.simpleName.ifBlank { "Exception" },
                payloadLength = bytes.size,
                flags = extractFlagsOrNull(bytes),
                payloadPreviewHex = buildPayloadPreviewHex(bytes),
            ),
        )
        IndoorBikeData(
            valid = false,
            instantaneousSpeedKmh = null,
            averageSpeedKmh = null,
            instantaneousCadenceRpm = null,
            averageCadenceRpm = null,
            totalDistanceMeters = null,
            resistanceLevel = null,
            instantaneousPowerW = null,
            averagePowerW = null,
            totalEnergyKcal = null,
            energyPerHourKcal = null,
            energyPerMinuteKcal = null,
            heartRateBpm = null,
            metabolicEquivalent = null,
            elapsedTimeSeconds = null,
            remainingTimeSeconds = null
        )
    }
}

private fun classifyParseFailureReason(exception: Exception): IndoorBikeParseFailureReason {
    return when (exception) {
        is IndexOutOfBoundsException -> IndoorBikeParseFailureReason.TRUNCATED_PAYLOAD
        else -> IndoorBikeParseFailureReason.UNEXPECTED_EXCEPTION
    }
}

private fun extractFlagsOrNull(bytes: ByteArray): Int? {
    if (bytes.size < 2) return null
    return (bytes[0].toInt() and 0xFF) or ((bytes[1].toInt() and 0xFF) shl 8)
}

private fun buildPayloadPreviewHex(bytes: ByteArray, maxBytes: Int = 8): String {
    if (bytes.isEmpty()) return ""
    val preview = bytes.take(maxBytes).joinToString(separator = " ") { byte ->
        (byte.toInt() and 0xFF).toString(16).padStart(2, '0')
    }
    return if (bytes.size > maxBytes) "$preview ..." else preview
}

package io.github.ewoc2026.ewoc.session

/**
 * One timestamped telemetry sample captured during an active session.
 *
 * Samples are intentionally sparse and normalized to at most one sample per
 * wall-clock second to limit full-session storage growth. Live chart history is
 * bounded separately so rendering work does not grow with ride duration.
 */
data class SessionSample(
    val timestampMillis: Long,
    val powerWatts: Int?,
    val cadenceRpm: Int?,
    val heartRateBpm: Int?,
    val distanceMeters: Int?,
    val totalEnergyKcal: Int?,
)

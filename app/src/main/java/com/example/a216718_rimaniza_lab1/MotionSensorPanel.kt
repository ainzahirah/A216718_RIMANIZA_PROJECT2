package com.example.a216718_rimaniza_lab1

import kotlin.math.sqrt

// Raw accelerometer values, including gravity, in m/s².
internal data class MotionReading(val x: Float, val y: Float, val z: Float) {
    val magnitude: Float get() = sqrt(x * x + y * y + z * z)
    fun isFinite() = x.isFinite() && y.isFinite() && z.isFinite()
    fun distanceFrom(other: MotionReading): Float {
        val dx = x - other.x
        val dy = y - other.y
        val dz = z - other.z
        return sqrt(dx * dx + dy * dy + dz * dz)
    }
}

/**
 * Estimate one step per distinct acceleration-vector movement.
 * The full vector is used (not just magnitude), so emulator pitch/roll
 * changes count even when the magnitude stays close to gravity.
 * Hysteresis, settling and cooldown prevent a held pose from repeatedly
 * incrementing the counter. This is a simple motion-based estimate,
 * not a validated pedometer or a way to verify actual walking.
 */
internal class MotionStepDetector(
    private val threshold: Float = 2.0f,
    private val releaseThreshold: Float = 0.8f,
    private val cooldownMs: Long = 500L,
    private val settleMs: Long = 200L,
    private val stableRadius: Float = 0.35f
) {
    private var anchor: MotionReading? = null
    private var previous: MotionReading? = null
    private var previousMs: Long? = null
    private var quietReference: MotionReading? = null
    private var quietSinceMs: Long = 0L
    private var moving = false
    private var lastCountMs: Long? = null

    fun reset() {
        anchor = null
        previous = null
        previousMs = null
        quietReference = null
        quietSinceMs = 0L
        moving = false
        lastCountMs = null
    }

    fun onReading(reading: MotionReading, elapsedMs: Long): Boolean {
        if (!reading.isFinite()) return false
        val prior = previous
        val priorMs = previousMs
        if (prior == null || priorMs == null || elapsedMs < priorMs) {
            // First sample after starting/resuming establishes a baseline;
            // do not interpret the initial gravity vector as a step.
            reset()
            anchor = reading
            previous = reading
            previousMs = elapsedMs
            return false
        }

        previous = reading
        previousMs = elapsedMs
        if (moving) {
            if (elapsedMs - priorMs >= cooldownMs) {
                // Also support sparse emulator updates: use the last held pose
                // as the new baseline before considering the new movement.
                anchor = prior
                moving = false
                quietReference = null
            } else {
                val baseline = anchor ?: prior
                if (reading.distanceFrom(baseline) <= releaseThreshold) {
                    anchor = reading
                    moving = false
                    quietReference = null
                } else {
                    val quiet = quietReference
                    if (quiet == null || reading.distanceFrom(quiet) > stableRadius) {
                        quietReference = reading
                        quietSinceMs = elapsedMs
                    } else if (elapsedMs - quietSinceMs >= settleMs) {
                        // A new stationary orientation is the next baseline.
                        anchor = reading
                        moving = false
                        quietReference = null
                    }
                }
                return false
            }
        }

        if (reading.distanceFrom(anchor ?: prior) < threshold) return false
        moving = true
        quietReference = reading
        quietSinceMs = elapsedMs
        val last = lastCountMs
        if (last != null && elapsedMs - last < cooldownMs) return false
        lastCountMs = elapsedMs
        return true
    }
}

package com.hadirpro.app.core.location

import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class GeofenceTarget(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Int
)

data class GeofenceEvaluation(
    val isWithinRadius: Boolean,
    val distanceMeters: Int
)

@Singleton
class GeofenceValidator @Inject constructor() {

    fun evaluate(
        currentLat: Double,
        currentLng: Double,
        target: GeofenceTarget
    ): GeofenceEvaluation {
        val distance = haversineMeters(
            lat1 = currentLat,
            lng1 = currentLng,
            lat2 = target.latitude,
            lng2 = target.longitude
        )
        return GeofenceEvaluation(
            isWithinRadius = distance <= target.radiusMeters,
            distanceMeters = distance
        )
    }

    private fun haversineMeters(
        lat1: Double,
        lng1: Double,
        lat2: Double,
        lng2: Double
    ): Int {
        val earthRadiusMeters = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (earthRadiusMeters * c).roundToInt()
    }
}

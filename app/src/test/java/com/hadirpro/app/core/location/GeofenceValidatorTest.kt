package com.hadirpro.app.core.location

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GeofenceValidatorTest {

    private val validator = GeofenceValidator()
    private val office = GeofenceTarget(
        name = "Kantor Pusat",
        latitude = -6.2088,
        longitude = 106.8456,
        radiusMeters = 100
    )

    @Test
    fun `evaluate returns within radius when coordinates match target`() {
        val result = validator.evaluate(-6.2088, 106.8456, office)
        assertTrue(result.isWithinRadius)
        assertEquals(0, result.distanceMeters)
    }

    @Test
    fun `evaluate returns outside radius when coordinates are far from target`() {
        val result = validator.evaluate(-6.2200, 106.8456, office)
        assertFalse(result.isWithinRadius)
        assertTrue(result.distanceMeters > 100)
    }
}

package com.hadirpro.app.core.security

import android.location.Location
import androidx.core.location.LocationCompat
import javax.inject.Inject
import javax.inject.Singleton

interface MockLocationChecker {
    fun isMockLocation(location: Location): Boolean
}

@Singleton
class AndroidMockLocationChecker @Inject constructor() : MockLocationChecker {
    override fun isMockLocation(location: Location): Boolean {
        return LocationCompat.isMock(location)
    }
}

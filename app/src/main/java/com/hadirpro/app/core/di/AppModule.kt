package com.hadirpro.app.core.di

import android.content.Context
import androidx.room.Room
import com.hadirpro.app.core.database.AttendanceDao
import com.hadirpro.app.core.database.FieldVisitDao
import com.hadirpro.app.core.database.HadirProDatabase
import com.hadirpro.app.core.database.LeaveRequestDao
import com.hadirpro.app.core.location.FusedLocationTracker
import com.hadirpro.app.core.location.LocationTracker
import com.hadirpro.app.core.security.AndroidDeviceIntegrityChecker
import com.hadirpro.app.core.security.AndroidMockLocationChecker
import com.hadirpro.app.core.security.AndroidWifiBssidChecker
import com.hadirpro.app.core.security.DeviceIntegrityChecker
import com.hadirpro.app.core.security.MockLocationChecker
import com.hadirpro.app.core.security.WifiBssidChecker
import com.hadirpro.app.feature.attendance.data.AttendanceRepositoryImpl
import com.hadirpro.app.feature.attendance.domain.AttendanceRepository
import com.hadirpro.app.feature.auth.data.AuthRepositoryImpl
import com.hadirpro.app.feature.auth.domain.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): HadirProDatabase {
        return Room.databaseBuilder(
            context,
            HadirProDatabase::class.java,
            "hadirpro_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideAttendanceDao(database: HadirProDatabase): AttendanceDao {
        return database.attendanceDao()
    }

    @Provides
    fun provideLeaveRequestDao(database: HadirProDatabase): LeaveRequestDao {
        return database.leaveRequestDao()
    }

    @Provides
    fun provideFieldVisitDao(database: HadirProDatabase): FieldVisitDao {
        return database.fieldVisitDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class SecurityAndRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMockLocationChecker(
        impl: AndroidMockLocationChecker
    ): MockLocationChecker

    @Binds
    @Singleton
    abstract fun bindWifiBssidChecker(
        impl: AndroidWifiBssidChecker
    ): WifiBssidChecker

    @Binds
    @Singleton
    abstract fun bindDeviceIntegrityChecker(
        impl: AndroidDeviceIntegrityChecker
    ): DeviceIntegrityChecker

    @Binds
    @Singleton
    abstract fun bindLocationTracker(
        impl: FusedLocationTracker
    ): LocationTracker

    @Binds
    @Singleton
    abstract fun bindAttendanceRepository(
        impl: AttendanceRepositoryImpl
    ): AttendanceRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository
}

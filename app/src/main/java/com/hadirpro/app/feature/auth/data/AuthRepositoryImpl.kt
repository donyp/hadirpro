package com.hadirpro.app.feature.auth.data

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hadirpro.app.core.common.AppResult
import com.hadirpro.app.feature.auth.domain.AuthRepository
import com.hadirpro.app.feature.auth.domain.UserRole
import com.hadirpro.app.feature.auth.domain.UserSession
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "hadirpro_session")

@Singleton
class AuthRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : AuthRepository {

    private object Keys {
        val USER_ID = stringPreferencesKey("user_id")
        val EMPLOYEE_CODE = stringPreferencesKey("employee_code")
        val FULL_NAME = stringPreferencesKey("full_name")
        val DEPARTMENT = stringPreferencesKey("department")
        val ROLE = stringPreferencesKey("role")
        val BOUND_DEVICE_ID = stringPreferencesKey("bound_device_id")
    }

    override fun observeSession(): Flow<UserSession?> {
        return context.sessionDataStore.data.map { prefs ->
            val userId = prefs[Keys.USER_ID] ?: return@map null
            UserSession(
                userId = userId,
                employeeCode = prefs[Keys.EMPLOYEE_CODE].orEmpty(),
                fullName = prefs[Keys.FULL_NAME].orEmpty(),
                department = prefs[Keys.DEPARTMENT].orEmpty(),
                role = runCatching {
                    UserRole.valueOf(prefs[Keys.ROLE] ?: UserRole.EMPLOYEE.name)
                }.getOrDefault(UserRole.EMPLOYEE),
                boundDeviceId = prefs[Keys.BOUND_DEVICE_ID].orEmpty()
            )
        }
    }

    @SuppressLint("HardwareIds")
    override suspend fun login(identifier: String, password: String): AppResult<UserSession> {
        if (identifier.isBlank() || password.length < 6) {
            return AppResult.Error("Email/NIK wajib diisi dan kata sandi minimal 6 karakter")
        }

        val deviceId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "android-keystore-device"

        val role = if (identifier.contains("manager", ignoreCase = true)) {
            UserRole.MANAGER
        } else {
            UserRole.EMPLOYEE
        }

        val session = UserSession(
            userId = "usr_${identifier.trim().lowercase()}",
            employeeCode = identifier.trim().uppercase(),
            fullName = identifier.substringBefore("@").replaceFirstChar { it.uppercase() },
            department = "Divisi Operasional",
            role = role,
            boundDeviceId = deviceId
        )

        context.sessionDataStore.edit { prefs ->
            prefs[Keys.USER_ID] = session.userId
            prefs[Keys.EMPLOYEE_CODE] = session.employeeCode
            prefs[Keys.FULL_NAME] = session.fullName
            prefs[Keys.DEPARTMENT] = session.department
            prefs[Keys.ROLE] = session.role.name
            prefs[Keys.BOUND_DEVICE_ID] = session.boundDeviceId
        }
        return AppResult.Success(session)
    }

    override suspend fun switchRoleForPreview(role: UserRole) {
        context.sessionDataStore.edit { prefs ->
            if (prefs[Keys.USER_ID] != null) {
                prefs[Keys.ROLE] = role.name
            }
        }
    }

    override suspend fun logout() {
        context.sessionDataStore.edit { it.clear() }
    }
}

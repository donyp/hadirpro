package com.hadirpro.app.feature.auth.domain

import com.hadirpro.app.core.common.AppResult
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeSession(): Flow<UserSession?>
    suspend fun login(identifier: String, password: String): AppResult<UserSession>
    suspend fun switchRoleForPreview(role: UserRole)
    suspend fun logout()
}

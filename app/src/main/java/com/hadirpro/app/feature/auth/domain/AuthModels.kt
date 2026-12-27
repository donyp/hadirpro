package com.hadirpro.app.feature.auth.domain

enum class UserRole {
    EMPLOYEE,
    MANAGER
}

data class UserSession(
    val userId: String,
    val employeeCode: String,
    val fullName: String,
    val department: String,
    val role: UserRole,
    val boundDeviceId: String
)

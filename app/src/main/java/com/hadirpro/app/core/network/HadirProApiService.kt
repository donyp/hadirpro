package com.hadirpro.app.core.network

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

@Serializable
data class LoginRequestDto(
    val identifier: String,
    val password: String,
    val deviceId: String
)

@Serializable
data class LoginResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val employeeCode: String,
    val fullName: String,
    val department: String,
    val role: String
)

@Serializable
data class AttendanceSyncDto(
    val clientTransactionId: String,
    val type: String,
    val timestampEpochMillis: Long,
    val latitude: Double,
    val longitude: Double,
    val verificationMethod: String
)

@Serializable
data class ApprovalActionDto(
    val status: String,
    val note: String? = null
)

interface HadirProApiService {

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequestDto): LoginResponseDto

    @POST("api/v1/attendance/sync")
    suspend fun syncAttendance(@Body payload: AttendanceSyncDto)

    @GET("api/v1/approvals/pending")
    suspend fun getPendingApprovals(): List<Map<String, String>>

    @POST("api/v1/approvals/{id}")
    suspend fun submitApproval(
        @Path("id") id: String,
        @Body action: ApprovalActionDto
    )
}

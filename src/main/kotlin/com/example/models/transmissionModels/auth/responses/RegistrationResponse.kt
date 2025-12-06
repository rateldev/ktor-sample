package com.example.models.transmissionModels.auth.responses

import kotlinx.serialization.Serializable

@Serializable
data class RegistrationResponse(
    val success: Boolean,
    val message: String? = null,
    val userId: String? = null,
    val token: String? = null,
    val refreshToken: String? = null,
    val issuedAt: Long? = null,
    val expiresIn: Long? = null,
    val verificationRequired: Boolean = false
)
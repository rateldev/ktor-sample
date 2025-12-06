package com.example.models.transmissionModels.auth.tokens

data class TokenResult(
    val token: String,
    val issuedAt: Long,
    val expiresAt: Long
)
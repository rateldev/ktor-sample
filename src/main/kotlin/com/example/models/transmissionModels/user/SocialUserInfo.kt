package com.example.models.transmissionModels.user

import kotlinx.serialization.Serializable

@Serializable
data class SocialUserInfo(
    val openId: String,
    val nickname: String?,
    val avatarUrl: String?,
    val provider: String
)

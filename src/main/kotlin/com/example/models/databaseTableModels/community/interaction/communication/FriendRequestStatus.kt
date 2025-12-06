package com.example.models.databaseTableModels.community.interaction.communication

import kotlinx.serialization.Serializable

@Serializable
enum class FriendRequestStatus {
    PENDING,   // 待处理
    ACCEPTED,  // 已接受
    DECLINED   // 已拒绝
}
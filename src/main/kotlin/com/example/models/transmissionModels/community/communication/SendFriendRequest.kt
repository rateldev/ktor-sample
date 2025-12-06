package com.example.models.transmissionModels.community.communication

import kotlinx.serialization.Serializable

@Serializable
data class SendFriendRequest(
    val receiverId: String
)
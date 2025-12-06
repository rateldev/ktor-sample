package com.example.models.transmissionModels.community.communication

import kotlinx.serialization.Serializable

@Serializable
data class AcceptFriendRequest(
    val operation: String
)
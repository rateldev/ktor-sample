package com.example.models.transmissionModels.community.communication

import com.example.models.databaseTableModels.community.interaction.communication.FriendRequestStatus
import com.example.utils.serializer.LocalDateTimeSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class FriendRequest(
    val id: Int,
    val requesterId: String,
    val receiverId: String,
    val status: FriendRequestStatus,
    @Serializable(with = LocalDateTimeSerializer::class)
    val requestedAt: LocalDateTime,
    @Serializable(with = LocalDateTimeSerializer::class)
    val respondedAt: LocalDateTime? = null
)
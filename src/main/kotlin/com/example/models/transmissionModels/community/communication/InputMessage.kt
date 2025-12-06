package com.example.models.transmissionModels.community.communication

import kotlinx.serialization.Serializable

@Serializable
data class InputMessage(
    val senderId: String,   // 发送者的用户ID
    val receiverId: String, // 接收者的用户ID
    val content: String,    // 消息内容
    val messageType: MessageType // 消息类型（文本、图片、视频等）
)
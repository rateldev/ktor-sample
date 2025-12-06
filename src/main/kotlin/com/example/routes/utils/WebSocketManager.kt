package com.example.routes.utils

import com.example.models.transmissionModels.community.communication.InputMessage
import com.example.services.dataAccessServices.community.interfaces.IMessageService
import io.ktor.websocket.*
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

class WebSocketManager(private val messageService: IMessageService) {
    // 将每个用户的对话放入一个集合中
    private val connections = ConcurrentHashMap<String, MutableSet<WebSocketSession>>()

    fun connect(userId: String, session: WebSocketSession) {
        // 如果已存在集合，则添加；否则创建新集合
        connections.compute(userId) { _, sessions ->
            (sessions ?: mutableSetOf()).apply { add(session) }
        }
    }

    private fun disconnect(userId: String, session: WebSocketSession) {
        // 从对应集合中移除会话，如果集合为空则移除键
        connections.computeIfPresent(userId) { _, sessions ->
            sessions.apply { remove(session) }.takeIf { it.isNotEmpty() }
        }
    }

    private suspend fun handleMessage(message: String) {
        val messageData = Json.decodeFromString<InputMessage>(message)

        // 保存消息到数据库
        messageService.saveMessage(messageData)

        // 给接收者的所有会话发送消息
        connections[messageData.receiverId]?.forEach {
            it.send(Frame.Text(Json.encodeToString(messageData)))
        }
    }

    suspend fun handleIncomingFrames(userId: String, session: WebSocketSession) {
        try {
            for (frame in session.incoming) {
                if (frame is Frame.Text) {
                    val receivedText = frame.readText()
                    handleMessage(receivedText)
                }
            }
        } finally {
            disconnect(userId, session)
        }
    }
}


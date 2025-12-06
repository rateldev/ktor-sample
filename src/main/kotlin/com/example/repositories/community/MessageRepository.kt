package com.example.repositories.community

import com.example.models.databaseTableModels.community.interaction.communication.Messages
import com.example.models.transmissionModels.community.communication.InputMessage
import com.example.models.transmissionModels.community.communication.MessageType
import com.example.models.transmissionModels.community.communication.OutputMessage
import com.example.repositories.community.interfaces.IMessageRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.util.UUID

class MessageRepository : IMessageRepository {

    override fun saveMessage(message: InputMessage): Boolean {
        return transaction {
            Messages.insert {
                it[messageId] = UUID.randomUUID().toString()
                it[senderId] = message.senderId
                it[receiverId] = message.receiverId
                it[content] = message.content
                it[timestamp] = LocalDateTime.now()
                it[messageType] = message.messageType.name
            }.insertedCount > 0
        }
    }

    override fun findMessagesBetween(userId: String, friendId: String): List<OutputMessage> {
        return transaction {
            Messages.selectAll().where {
                (Messages.senderId eq userId and (Messages.receiverId eq friendId)) or
                        (Messages.senderId eq friendId and (Messages.receiverId eq userId))
            }.orderBy(Messages.timestamp to SortOrder.ASC)
                .map {
                    OutputMessage(
                        messageId = it[Messages.messageId],
                        senderId = it[Messages.senderId],
                        receiverId = it[Messages.receiverId],
                        content = it[Messages.content],
                        timestamp = it[Messages.timestamp],
                        messageType = MessageType.valueOf(it[Messages.messageType])
                    )
                }
        }
    }
}

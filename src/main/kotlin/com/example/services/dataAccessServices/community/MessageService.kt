package com.example.services.dataAccessServices.community

import com.example.models.transmissionModels.community.communication.InputMessage
import com.example.models.transmissionModels.community.communication.OutputMessage
import com.example.repositories.community.interfaces.IMessageRepository
import com.example.services.dataAccessServices.community.interfaces.IMessageService

class MessageService(
    private val messageRepository: IMessageRepository
) : IMessageService {

    override fun saveMessage(message: InputMessage): Boolean {
        return messageRepository.saveMessage(message)
    }

    override fun getMessages(userId: String, friendId: String): List<OutputMessage> {
        return messageRepository.findMessagesBetween(userId, friendId)
    }
}

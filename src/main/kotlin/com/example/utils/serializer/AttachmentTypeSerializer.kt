package com.example.utils.serializer

import com.example.models.transmissionModels.collection.attachment.AttachmentType
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*

object AttachmentTypeSerializer : KSerializer<AttachmentType> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("AttachmentType", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: AttachmentType) {
        encoder.encodeString(value.type)
    }

    override fun deserialize(decoder: Decoder): AttachmentType {
        return AttachmentType.fromString(decoder.decodeString()) ?: throw IllegalArgumentException("Invalid attachment type")
    }
}

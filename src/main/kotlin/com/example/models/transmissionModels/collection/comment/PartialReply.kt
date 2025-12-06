package com.example.models.transmissionModels.collection.comment

import kotlinx.serialization.Serializable

@Serializable
data class PartialReply(
    val content: String,
)
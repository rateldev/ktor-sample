package com.example.models.transmissionModels.collection.comment

import kotlinx.serialization.Serializable

@Serializable
data class PartialComment(
    val content: String,
)
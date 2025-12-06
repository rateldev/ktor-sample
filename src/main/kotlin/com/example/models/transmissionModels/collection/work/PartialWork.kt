package com.example.models.transmissionModels.collection.work

import kotlinx.serialization.Serializable

@Serializable
data class PartialWork(
    val title: String,
    val description: String,
    val categories: List<String>,
    val tags: List<String>,
)

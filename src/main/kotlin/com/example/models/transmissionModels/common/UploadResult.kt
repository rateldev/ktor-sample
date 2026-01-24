package com.example.models.transmissionModels.common

import kotlinx.serialization.Serializable

@Serializable
data class UploadResult(
    val fileUrl: String,
    val originalFileName: String,
    val uniqueFileName: String,
    val fileSize: Long
)
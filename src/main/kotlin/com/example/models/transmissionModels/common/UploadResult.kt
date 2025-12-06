package com.example.models.transmissionModels.common

data class UploadResult(
    val fileUrl: String,
    val originalFileName: String,
    val uniqueFileName: String,
    val fileSize: Long
)
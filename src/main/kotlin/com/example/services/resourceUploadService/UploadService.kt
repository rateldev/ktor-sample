package com.example.services.resourceUploadService

import com.example.models.transmissionModels.common.UploadResult
import io.ktor.http.content.PartData
import io.ktor.util.cio.writeChannel
import io.ktor.utils.io.ByteWriteChannel
import io.ktor.utils.io.copyTo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class UploadService : IUploadService {
    override suspend fun saveFile(part: PartData.FileItem, uploadDir: File): UploadResult? {
        // 如果原始文件名为空，则直接返回 null
        val fileName = part.originalFileName ?: return null
        // 使用 UUID 生成唯一文件名
        val uniqueFileName = "${UUID.randomUUID()}_$fileName"
        val file = File(uploadDir, uniqueFileName)

        withContext(Dispatchers.IO) {
            val channel: ByteWriteChannel = file.writeChannel()
            part.provider().copyTo(channel)
            channel.flushAndClose()
        }

        return UploadResult(
            fileUrl = "/uploads/${uploadDir.name}/$uniqueFileName",
            originalFileName = fileName,
            uniqueFileName = uniqueFileName,
            fileSize = file.length()
        )
    }
}
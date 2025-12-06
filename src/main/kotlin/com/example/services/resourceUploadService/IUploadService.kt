package com.example.services.resourceUploadService

import com.example.models.transmissionModels.common.UploadResult
import io.ktor.http.content.PartData
import java.io.File

interface IUploadService {
    /**
     * 保存上传的文件到指定目录，并返回保存结果。
     *
     * @param part 上传文件对应的 PartData.FileItem
     * @param uploadDir 目标保存目录
     * @return 上传结果 [com.example.models.transmissionModels.common.UploadResult] 或 null（当文件名不存在时）
     */
    suspend fun saveFile(part: PartData.FileItem, uploadDir: File): UploadResult?
}
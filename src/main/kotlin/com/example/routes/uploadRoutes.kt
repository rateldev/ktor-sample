package com.example.routes

import com.example.models.transmissionModels.collection.attachment.AttachmentType
import com.example.models.transmissionModels.common.UploadResult
import com.example.services.resourceUploadService.UploadService
import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.github.smiley4.ktoropenapi.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import java.io.File

fun Application.uploadRoutes(uploadService: UploadService) {

    val attachmentUploadDir = File("uploads/attachments")
    val communityUploadDir = File("uploads/community")
    val avatarUploadDir = File("uploads/avatars")

    listOf(attachmentUploadDir, communityUploadDir, avatarUploadDir).forEach { dir ->
        if (!dir.exists()) {
            dir.mkdirs()
        }
    }

    routing {

        // 只负责文件存储，返回完整的 UploadResult JSON
        // 前端 拿到 fileUrl、fileName、fileSize 后，组装成 AttachmentInput 数组。
        route("/upload") {

            post("/attachment", {
                summary = "上传作品附件"
                tags = listOf("Upload")
            }) {
                val multipart = call.receiveMultipart()
                var uploadResult: UploadResult? = null

                multipart.forEachPart { part ->
                    when (part) {
                        is PartData.FileItem -> {
                            uploadResult = uploadService.saveFile(part, attachmentUploadDir)
                        }

                        is PartData.FormItem -> {
                            // 可根据需求解析其它表单字段，如 attachmentName 等
                        }

                        else -> Unit
                    }
                    part.dispose()
                }

                if (uploadResult == null) {
                    return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "未上传附件文件"))
                }

                // 直接序列化 UploadResult 返回
                call.respond(HttpStatusCode.OK, uploadResult!!)
            }

            post("/community", {
                summary = "上传社区资源"
                tags = listOf("Upload")
            }) {
                val multipart = call.receiveMultipart()
                var uploadResult: UploadResult? = null
                var mediaType: AttachmentType? = null

                multipart.forEachPart { part ->
                    when (part) {
                        is PartData.FileItem -> {
                            uploadResult = uploadService.saveFile(part, communityUploadDir)
                        }

                        is PartData.FormItem -> {
                            if (part.name == "mediaType") {
                                mediaType = AttachmentType.fromString(part.value)
                            }
                        }

                        else -> Unit
                    }
                    part.dispose()
                }

                if (uploadResult == null || mediaType == null) {
                    return@post call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "文件或资源类型缺失")
                    )
                }

                // 可以把 mediaType 一并返回，以便客户端知道这是 Image 还是 Video
                val response = mapOf(
                    "uploadResult" to uploadResult,
                    "mediaType" to mediaType!!
                )

                call.respond(HttpStatusCode.OK, response)
            }

            post("/avatar", {
                summary = "上传用户头像"
                tags = listOf("Upload")
            }) {
                val multipart = call.receiveMultipart()
                var uploadResult: UploadResult? = null

                multipart.forEachPart { part ->
                    if (part is PartData.FileItem) {
                        uploadResult = uploadService.saveFile(part, avatarUploadDir)
                    }
                    part.dispose()
                }

                if (uploadResult == null) {
                    return@post call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "未上传头像文件")
                    )
                }

                call.respond(HttpStatusCode.OK, uploadResult!!)
            }
        }
    }
}

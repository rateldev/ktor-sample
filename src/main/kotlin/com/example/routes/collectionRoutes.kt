package com.example.routes

import com.example.models.transmissionModels.collection.comment.PartialComment
import com.example.models.transmissionModels.collection.comment.PartialReply
import com.example.models.transmissionModels.collection.interaction.RateRequest
import com.example.models.transmissionModels.collection.review.ReviewActionRequest
import com.example.models.transmissionModels.collection.work.WorkRequest
import com.example.models.transmissionModels.collection.work.output.OutputMyWork
import com.example.models.transmissionModels.user.Role
import com.example.routes.utils.getAuthenticatedUserId
import com.example.services.dataAccessServices.auth.interfaces.IUserService
import com.example.services.dataAccessServices.collection.interfaces.ICommentService
import com.example.services.dataAccessServices.collection.interfaces.IWorkService
import com.example.services.dataAccessServices.common.INotificationService
import io.github.smiley4.ktoropenapi.delete
import io.github.smiley4.ktoropenapi.get
import io.github.smiley4.ktoropenapi.post
import io.github.smiley4.ktoropenapi.put
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.SerializationException
import java.util.*


fun Application.collectionRoutes(
    workService: IWorkService,
    commentService: ICommentService,
    userService: IUserService,
    notificationService: INotificationService
) {
    routing {
        route("/collection") {
            authenticate {
                // 根据提供的关键词搜索作品、相同标签的作品和用户
                route("/search") {
                    get({
                        summary = "搜索作品或用户"
                        tags = listOf("Collection")
                    }) {
                        // 获取查询参数
                        val keyword = call.request.queryParameters["keyword"] ?: ""
                        val type = call.request.queryParameters["type"] // 搜索类型：work, tag, user

                        if (keyword.isBlank()) {
                            call.respond(HttpStatusCode.BadRequest, "搜索关键词不能为空")
                            return@get
                        }

                        val result = when (type) {
                            "work" -> workService.searchWorksByKeyword(keyword) // 搜索作品
                            "tag" -> workService.searchWorksByTag(keyword) // 搜索标签
                            "user" -> userService.searchUsersByKeyword(keyword) // 搜索用户
                            else -> {
                                call.respond(
                                    HttpStatusCode.BadRequest,
                                    "无效的搜索类型. 请使用 'work', 'tag', or 'user'"
                                )
                                return@get
                            }
                        }

                        // 返回搜索结果
                        call.respond(HttpStatusCode.OK, result)
                    }
                }

                // 审核用户已发布但处于审核状态的作品
                route("/admin/review") {
                    // 查看所有处于审核状态的作品
                    get({
                        summary = "获取待审核作品"
                        tags = listOf("Collection")
                    }) {
                        call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN))
                        val pendingWorks = workService.getPendingReviewWorks()
                        call.respond(HttpStatusCode.OK, pendingWorks)
                    }

                    // 审核作品，批准或拒绝
                    post("/{workId}", {
                        summary = "审核指定作品"
                        tags = listOf("Collection")
                    }) {

                        val workId = call.parameters["workId"]?.let { UUID.fromString(it) }
                        if (workId == null) {
                            call.respond(HttpStatusCode.BadRequest, "无效的 workId")
                            return@post
                        }

                        // 假设审核者的 ID 是通过身份认证上下文提供的
                        val reviewerId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN))

                        // 解析请求体为 ReviewActionRequest
                        val actionRequest = try {
                            call.receive<ReviewActionRequest>()
                        } catch (_: Exception) {
                            call.respond(HttpStatusCode.BadRequest, "无效的请求体")
                            return@post
                        }

                        // 调用服务层完成审核操作
                        try {
                            val success = reviewerId?.let { workService.reviewWork(workId, it, actionRequest) }
                            if (success == true) {
                                notificationService.notifyWorkReviewResult(
                                    userId = reviewerId,
                                    workId = workId,
                                    approved = success,
                                    remarks = actionRequest.comments
                                )
                                call.respond(HttpStatusCode.OK, "作品 ${actionRequest.action} 成功")
                            } else {
                                call.respond(HttpStatusCode.InternalServerError, "加载审核操作失败")
                            }
                        } catch (e: IllegalArgumentException) {
                            call.respond(HttpStatusCode.BadRequest, e.message ?: "无效的请求")
                        }
                    }

                    // 删除特定作品
                    delete("/{workId}") {
                        call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN))

                        val workId = call.parameters["workId"]?.let { UUID.fromString(it) }
                        if (workId != null) {
                            val deleted = workService.deleteWork(workId)
                            if (deleted) {
                                call.respond(HttpStatusCode.OK, "作品成功删除")
                            } else {
                                call.respond(HttpStatusCode.InternalServerError, "删除作品失败")
                            }
                        } else {
                            call.respond(HttpStatusCode.BadRequest, "无效的作品ID")
                        }
                    }

                    // 删除回复
                    delete("/comments/replies/{replyId}") {
                        call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN))

                        val replyId = call.parameters["replyId"]?.let { UUID.fromString(it) }

                        if (replyId != null) {
                            val deleted = commentService.deleteReply(replyId)
                            if (deleted) {
                                call.respond(HttpStatusCode.OK, "回复成功删除")
                            } else {
                                call.respond(HttpStatusCode.InternalServerError, "删除回复失败")
                            }
                        } else {
                            call.respond(HttpStatusCode.BadRequest, "无效的评论ID或回复ID")
                        }
                    }

                    // 删除特定评论
                    delete("/comments/{commentId}") {
                        call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN))

                        val commentId = call.parameters["commentId"]?.let { UUID.fromString(it) }

                        if (commentId != null) {
                            val deleted = commentService.deleteComment(commentId)
                            if (deleted) {
                                call.respond(HttpStatusCode.OK, "评论成功删除")
                            } else {
                                call.respond(HttpStatusCode.InternalServerError, "删除评论失败")
                            }
                        } else {
                            call.respond(HttpStatusCode.BadRequest, "无效的评论ID或作品ID")
                        }
                    }
                }

                // 获取用户点赞、收藏和发布的作品
                route("/user/works") {
                    get({
                        summary = "获取用户相关作品"
                        tags = listOf("Collection")
                    }) {
                        val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                        if (userId == null) {
                            // 如果必须是登录用户才能查询，那就直接返回 401 或者其他错误提示
                            call.respond(HttpStatusCode.Unauthorized, "需要先登录")
                            return@get
                        }

                        val type = call.request.queryParameters["type"]
                        if (type.isNullOrBlank() || type !in listOf("liked", "favorited", "published")) {
                            call.respond(
                                HttpStatusCode.BadRequest,
                                "无效类型. Use 'liked', 'favorited', or 'published'"
                            )
                            return@get
                        }

                        // userId 不会再是 null，这里直接调用
                        val works: List<OutputMyWork> = when (type) {
                            "liked" -> workService.getLikedWorksByUser(userId)
                            "favorited" -> workService.getFavoritedWorksByUser(userId)
                            "published" -> workService.getPublishedWorksByUser(userId)
                            else -> emptyList()
                        }

                        call.respond(HttpStatusCode.OK, works)
                    }
                }

                route("/works") {
                    // 提交作品
                    post({
                        summary = "提交作品"
                        tags = listOf("Collection")
                        request {
                            body<WorkRequest> {
                                description = "提交作品"
                            }
                        }
                        response {

                        }
                    }) {
                        // 提取 JWT 中的 authorId
                        val authorId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                        // 接收 WorkRequest 请求体
                        val workRequest = try {
                            call.receive<WorkRequest>()
                        } catch (_: SerializationException) {
                            // 捕获 JSON 序列化错误
                            call.respond(HttpStatusCode.BadRequest, "JSON 序列化时发生错误")
                            return@post
                        } catch (_: Exception) {
                            // 捕获其他未知异常
                            call.respond(HttpStatusCode.BadRequest, "请求体无效")
                            return@post
                        }

                        // 调用服务层处理完整 Work 对象
                        try {
                            authorId?.let { workService.createWork(it, workRequest) }
                        } catch (_: IllegalArgumentException) {
                            // 捕获非法参数错误，例如附件类型错误
                            call.respond(HttpStatusCode.BadRequest, "附件类型不符合标准")
                            return@post
                        } catch (_: Exception) {
                            // 捕获其他服务层处理的错误
                            call.respond(HttpStatusCode.InternalServerError, "提交作品失败")
                            return@post
                        }

                        // 返回成功结果
                        call.respond(HttpStatusCode.Created, "作品已经提交审核，请耐心等待")
                    }

                    // 获取已审核通过的作品列表
                    get({
                        summary = "获取审核通过的作品"
                        tags = listOf("Collection")
                    }) {
                        val works = workService.getApprovedWorks()
                        call.respond(HttpStatusCode.OK, works)
                    }

                    route("{workId}") {
                        // 获取特定作品的详情内容
                        get({
                            summary = "获取作品详情"
                            tags = listOf("Collection")
                        }) {
                            val workId = call.parameters["workId"]?.let { UUID.fromString(it) }
                            if (workId != null) {
                                val work = workService.getWorkById(workId)
                                if (work != null) {
                                    call.respond(HttpStatusCode.OK, work)
                                } else {
                                    call.respond(HttpStatusCode.NotFound, "未找到任何作品")
                                }
                            } else {
                                call.respond(HttpStatusCode.BadRequest, "无效的作品ID")
                            }
                        }

                        // 更新特定作品
                        put({
                            summary = "更新作品"
                            tags = listOf("Collection")
                        }) {
                            val workId = call.parameters["workId"]?.let { UUID.fromString(it) }
                            if (workId == null) {
                                call.respond(HttpStatusCode.BadRequest, "无效的作品ID")
                                return@put
                            }

                            val authorId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                            // 接收 WorkRequest 请求体
                            val workRequest = try {
                                call.receive<WorkRequest>()
                            } catch (_: Exception) {
                                call.respond(HttpStatusCode.BadRequest, "无效的请求体")
                                return@put
                            }

                            // 调用服务层更新作品
                            val updated = authorId?.let { workService.updateWork(it, workRequest, workId) }
                            if (updated == true) {
                                call.respond(HttpStatusCode.OK, "作品成功更新")
                            } else {
                                call.respond(HttpStatusCode.InternalServerError, "更新作品失败")
                            }
                        }

                        // 点赞特定作品
                        post("/like") {
                            try {
                                val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                                val workId = call.parameters["workId"]?.let { UUID.fromString(it) }

                                if (workId == null || userId == null) {
                                    call.respond(HttpStatusCode.BadRequest, "无效的作品ID和用户ID")
                                    return@post
                                }

                                val liked = workService.likeWork(userId, workId)
                                if (liked) {
                                    call.respond(HttpStatusCode.OK, "作品点赞成功")
                                } else {
                                    call.respond(HttpStatusCode.InternalServerError, "点赞作品失败")
                                }
                            } catch (_: IllegalArgumentException) {
                                call.respond(HttpStatusCode.BadRequest, "无效的传输模型")
                            } catch (_: Exception) {
                                call.respond(HttpStatusCode.InternalServerError, "未知的错误")
                            }
                        }

                        // 取消点赞特定作品
                        post("/unlike") {
                            try {
                                val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                                val workId = call.parameters["workId"]?.let { UUID.fromString(it) }

                                if (workId == null || userId == null) {
                                    call.respond(HttpStatusCode.BadRequest, "无效的作品ID和用户ID")
                                    return@post
                                }

                                val liked = workService.unlikeWork(userId, workId)
                                if (liked) {
                                    call.respond(HttpStatusCode.OK, "作品取消点赞成功")
                                } else {
                                    call.respond(HttpStatusCode.InternalServerError, "取消点赞作品失败")
                                }
                            } catch (_: IllegalArgumentException) {
                                call.respond(HttpStatusCode.BadRequest, "无效的传输模型")
                            } catch (_: Exception) {
                                call.respond(HttpStatusCode.InternalServerError, "未知的错误")
                            }
                        }

                        // 收藏特定作品
                        post("/favorite") {
                            val workId = call.parameters["workId"]?.let { UUID.fromString(it) }

                            val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                            if (workId != null && userId != null) {
                                val favorited = workService.favoriteWork(userId, workId)
                                if (favorited) {
                                    call.respond(HttpStatusCode.OK, "成功收藏作品")
                                } else {
                                    call.respond(HttpStatusCode.InternalServerError, "收藏作品失败")
                                }
                            } else {
                                call.respond(HttpStatusCode.BadRequest, "无效的作品ID 和 用户ID")
                            }
                        }

                        // 取消收藏特定作品
                        post("/unfavorite") {
                            val workId = call.parameters["workId"]?.let { UUID.fromString(it) }

                            val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                            if (workId != null && userId != null) {
                                val favorited = workService.unfavoriteWork(userId, workId)
                                if (favorited) {
                                    call.respond(HttpStatusCode.OK, "作品取消收藏成功")
                                } else {
                                    call.respond(HttpStatusCode.InternalServerError, "收藏作品失败")
                                }
                            } else {
                                call.respond(HttpStatusCode.BadRequest, "无效的作品ID和用户ID")
                            }
                        }

                        // 评分特定作品
                        post("/rate") {
                            val workId = call.parameters["workId"]?.let { UUID.fromString(it) }

                            val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                            val value = call.receive<RateRequest>()
                            if (workId != null && userId != null && value.ratingValue in 1..5) {
                                val rated = workService.rateWork(userId, workId, value.ratingValue)
                                if (rated) {
                                    call.respond(HttpStatusCode.OK, "作品评分成功")
                                } else {
                                    call.respond(HttpStatusCode.InternalServerError, "评分作品失败")
                                }
                            } else {
                                call.respond(HttpStatusCode.BadRequest, "无效的传输模型")
                            }
                        }

                        // 投票作品
                        post("/vote") {
                            val workId = call.parameters["workId"]?.let { UUID.fromString(it) }

                            val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                            val voteType = call.receive<String>()
                            if (workId != null && userId != null && (voteType == "support" || voteType == "oppose")) {
                                val voted = workService.voteWork(userId, workId, voteType)
                                if (voted) {
                                    call.respond(HttpStatusCode.OK, "作品投票成功")
                                } else {
                                    call.respond(HttpStatusCode.InternalServerError, "作品投票失败")
                                }
                            } else {
                                call.respond(HttpStatusCode.BadRequest, "无效的传输模型")
                            }
                        }

                        // 分享作品
                        post("/share") {
                            call.respond(HttpStatusCode.OK, "分享成功（Beta）")
                        }

                        // 评论
                        route("/comments") {
                            // 在特定作品下添加评论
                            post {
                                val authorId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                                val workId = call.parameters["workId"]?.let { UUID.fromString(it) }

                                if (workId != null) {
                                    val comment = call.receive<PartialComment>()
                                    val commentId = authorId?.let { commentService.addComment(comment, workId, it) }
                                    call.respond(HttpStatusCode.Created, "$commentId 评论已发布")
                                }
                            }

                            // 获取作品的评论列表
                            get {
                                call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                                val workId = call.parameters["workId"]?.let { UUID.fromString(it) }
                                if (workId != null) {
                                    val comments = commentService.getCommentsByWork(workId)
                                    call.respond(HttpStatusCode.OK, comments)
                                } else {
                                    call.respond(HttpStatusCode.BadRequest, "无效的作品ID")
                                }
                            }

                            // 回复
                            route("{commentId}") {

                                // 在特定评论下回复
                                get("/replies") {
                                    call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                                    val commentId = call.parameters["commentId"]?.let { UUID.fromString(it) }
                                    if (commentId != null) {
                                        val replies = commentService.getRepliesByComment(commentId)
                                        call.respond(HttpStatusCode.OK, replies)
                                    } else {
                                        call.respond(HttpStatusCode.BadRequest, "无效的评论ID")
                                    }
                                }

                                // 回复评论
                                post("/reply") {
                                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                                    val commentId = call.parameters["commentId"]?.let { UUID.fromString(it) }
                                    if (commentId != null) {
                                        val reply = call.receive<PartialReply>()
                                        userId?.let { commentService.addReply(reply, commentId, it) }
                                        call.respond(HttpStatusCode.Created, "回复创建成功")
                                    } else {
                                        call.respond(HttpStatusCode.BadRequest, "无效的评论ID")
                                    }
                                }

                                // 点赞评论
                                post("/like") {
                                    val commentId = call.parameters["commentId"]?.let { UUID.fromString(it) }

                                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                                    if (commentId != null && userId != null) {
                                        val liked = commentService.likeComment(userId, commentId)
                                        if (liked) {
                                            call.respond(HttpStatusCode.OK, "评论点赞成功")
                                        } else {
                                            call.respond(HttpStatusCode.InternalServerError, "点赞评论失败")
                                        }
                                    } else {
                                        call.respond(HttpStatusCode.BadRequest, "无效的评论ID和用户ID")
                                    }
                                }

                                // 取消点赞评论
                                post("/unlike") {
                                    val commentId = call.parameters["commentId"]?.let { UUID.fromString(it) }

                                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                                    if (commentId != null && userId != null) {
                                        val unliked = commentService.unlikeComment(userId, commentId)
                                        if (unliked) {
                                            call.respond(HttpStatusCode.OK, "取消点赞评论成功")
                                        } else {
                                            call.respond(HttpStatusCode.InternalServerError, "取消点赞评论失败")
                                        }
                                    } else {
                                        call.respond(HttpStatusCode.BadRequest, "无效的 commentId 或 userId")
                                    }
                                }

                                route("replies/{replyId}") {

                                    // 点赞回复
                                    post("/like") {
                                        val replyId = call.parameters["replyId"]?.let { UUID.fromString(it) }

                                        val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                                        if (replyId != null && userId != null) {
                                            val liked = commentService.likeReply(userId, replyId)
                                            if (liked) {
                                                call.respond(HttpStatusCode.OK, "回复点赞成功")
                                            } else {
                                                call.respond(HttpStatusCode.InternalServerError, "点赞回复失败")
                                            }
                                        } else {
                                            call.respond(HttpStatusCode.BadRequest, "无效的回复ID和用户ID")
                                        }
                                    }

                                    // 取消点赞回复
                                    post("/unlike") {
                                        val replyId = call.parameters["replyId"]?.let { UUID.fromString(it) }

                                        val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                                        if (replyId != null && userId != null) {
                                            val unliked = commentService.unlikeReply(userId, replyId)
                                            if (unliked) {
                                                call.respond(HttpStatusCode.OK, "回复点赞成功")
                                            } else {
                                                call.respond(HttpStatusCode.InternalServerError, "取消点赞回复失败")
                                            }
                                        } else {
                                            call.respond(HttpStatusCode.BadRequest, "无效的回复Id或UserID")
                                        }
                                    }

                                    // 回复特定回复
                                    post("/reply") {
                                        val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                                        val replyId = call.parameters["replyId"]?.let { UUID.fromString(it) }

                                        if (userId == null || replyId == null) {
                                            call.respond(HttpStatusCode.BadRequest, "无效的用户ID或回复ID")
                                            return@post
                                        }

                                        // 获取原回复以找到其所属的评论ID
                                        val originalReply = commentService.getRepliesByComment(replyId)
                                            .find { it.replyId == replyId }

                                        if (originalReply == null) {
                                            call.respond(HttpStatusCode.NotFound, "原回复不存在")
                                            return@post
                                        }

                                        val commentId = originalReply.commentId

                                        val reply = call.receive<PartialReply>()

                                        commentService.addReply(reply, commentId, userId)

                                        call.respond(HttpStatusCode.Created, "回复成功创建")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
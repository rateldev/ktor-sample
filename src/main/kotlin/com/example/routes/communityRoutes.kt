package com.example.routes

import com.example.models.transmissionModels.community.interaction.input.PartialUserComment
import com.example.models.transmissionModels.community.interaction.input.UserCommentRequest
import com.example.models.transmissionModels.community.post.PartialPost
import com.example.models.transmissionModels.community.post.UpdatePostRequest
import com.example.models.transmissionModels.community.post.output.OutputMyPost
import com.example.models.transmissionModels.user.Role
import com.example.routes.utils.getAuthenticatedUserId
import com.example.services.dataAccessServices.community.interfaces.*
import io.github.smiley4.ktoropenapi.delete
import io.github.smiley4.ktoropenapi.get
import io.github.smiley4.ktoropenapi.post
import io.github.smiley4.ktoropenapi.put
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.SerializationException
import java.sql.SQLException
import java.util.*

fun Application.communityRoutes(
    postService: IPostService,
    commentService: IUserCommentService,
    likeService: IUserLikeService,
    favoriteService: IUserFavoriteService,
    postStatService: IPostStatService
) {
    routing {
        // 推送相关
        route("/community/posts") {

            authenticate {
                // 获取所有推送
                get({
                    summary = "获取所有推送"
                    tags = listOf("Community")
                }) {
                    call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                    try {
                        call.respond(HttpStatusCode.OK, postService.getAllPosts())
                    } catch (e: Exception) {
                        call.respond(
                            HttpStatusCode.InternalServerError,
                            "获取所有推送时发生错误: ${e.localizedMessage}"
                        )
                    }
                }

                // 在社区中发表推送
                post({
                    summary = "创建新的推送"
                    tags = listOf("Community")
                }) {

                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                    if (userId == null) {
                        call.respond(HttpStatusCode.Unauthorized, "缺少或无效的JWT令牌")
                        return@post
                    }

                    try {
                        val post = call.receive<PartialPost>()
                        postService.createPost(
                            userId,
                            post.title,
                            post.description,
                            post.contents,
                            post.categories,
                            post.tags
                        )
                        call.respond(HttpStatusCode.Created)
                    } catch (e: SerializationException) {
                        call.respond(HttpStatusCode.BadRequest, "JSON 解析错误: ${e.localizedMessage}")
                    } catch (e: SQLException) {
                        println("数据库异常: ${e.errorCode}, 消息: ${e.message}")
                        call.respond(HttpStatusCode.InternalServerError, "数据库错误: ${e.message}")
                    } catch (e: Exception) {
                        e.printStackTrace()
                        call.respond(HttpStatusCode.InternalServerError, "创建推送时发生错误: ${e.localizedMessage}")
                    }
                }

                // 获取用户点赞、收藏和发布的推送
                route("/user") {
                    get({
                        summary = "获取用户的推送列表"
                        tags = listOf("Community")
                    }) {
                        val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                        if (userId == null) {
                            // 如果必须是登录用户才能查询，那就直接返回 401 或其他错误提示
                            call.respond(HttpStatusCode.Unauthorized, "需要先登录")
                            return@get
                        }

                        val type = call.request.queryParameters["type"]
                        if (type.isNullOrBlank() || type !in listOf("liked", "favorited", "published")) {
                            call.respond(HttpStatusCode.BadRequest)
                            return@get
                        }

                        // 根据 type 获取对应的推送数据
                        val posts: List<OutputMyPost> = when (type) {
                            "liked" -> postService.getLikedPostsByUser(userId)
                            "favorited" -> postService.getFavoritedPostsByUser(userId)
                            "published" -> postService.getPublishedPostsByUser(userId)
                            else -> emptyList()
                        }

                        call.respond(HttpStatusCode.OK, posts)
                    }
                }

                route("/{postId}") {

                    // 获取特定推送详情
                    get({
                        summary = "获取指定推送详情"
                        tags = listOf("Community")
                    }) {
                        call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                        val postId = call.parameters["postId"]?.let { UUID.fromString(it) }
                            ?: return@get call.respond(HttpStatusCode.BadRequest, "无效的推送ID")
                        try {
                            val post = postService.findPostById(postId)
                            if (post != null) {
                                call.respond(HttpStatusCode.OK, post)
                            } else {
                                call.respond(HttpStatusCode.NotFound, "未找到推送")
                            }
                        } catch (e: Exception) {
                            call.respond(
                                HttpStatusCode.InternalServerError,
                                "获取推送详情时发生错误: ${e.localizedMessage}"
                            )
                        }
                    }

                    // 更新特定推送的内容
                    put({
                        summary = "更新指定推送"
                        tags = listOf("Community")
                    }) {

                        val postId = call.parameters["postId"]?.let { UUID.fromString(it) }
                            ?: return@put call.respond(HttpStatusCode.BadRequest, "无效的推送ID")

                        // 获取认证用户ID
                        call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                            ?: return@put call.respond(HttpStatusCode.Unauthorized, "缺少或无效的JWT令牌")

                        try {
                            // 接收更新请求
                            val updateRequest = call.receive<UpdatePostRequest>()

                            // 调用服务层进行更新操作
                            val updated = postService.updatePost(
                                postId,
                                updateRequest.title,
                                updateRequest.description,
                                updateRequest.tags,
                                updateRequest.contents,
                                updateRequest.categories
                            )

                            if (updated) {
                                call.respond(HttpStatusCode.OK, "推送已更新")
                            } else {
                                call.respond(HttpStatusCode.NotFound, "未找到推送")
                            }
                        } catch (e: Exception) {
                            call.respond(
                                HttpStatusCode.InternalServerError,
                                "更新推送时发生错误: ${e.localizedMessage}"
                            )
                        }
                    }

                    delete({
                        summary = "删除指定推送"
                        tags = listOf("Community")
                    }) {
                        call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN))
                            ?: return@delete call.respond(HttpStatusCode.Unauthorized, "用户身份认证失败")

                        val postId = call.parameters["postId"]?.let { UUID.fromString(it) }
                            ?: return@delete call.respond(HttpStatusCode.BadRequest, "无效的推送ID")

                        try {
                            val post = postService.findPostById(postId)

                            if (post == null) {
                                call.respond(HttpStatusCode.NotFound, "推送不存在")
                                return@delete
                            }

                            val role = call.principal<JWTPrincipal>()?.payload?.getClaim("role")?.asString()

                            val isAdmin = role == Role.SUPER_ADMIN.name

                            if (!isAdmin) {
                                call.respond(HttpStatusCode.Forbidden, "你没有权限删除此推送")
                                return@delete
                            }

                            if (postService.deletePost(postId)) {
                                call.respond(HttpStatusCode.OK, "推送已删除")
                            } else {
                                call.respond(HttpStatusCode.InternalServerError, "删除推送时发生错误")
                            }
                        } catch (e: Exception) {
                            call.respond(HttpStatusCode.InternalServerError, "删除推送失败: ${e.localizedMessage}")
                        }
                    }

                    // 点赞特定推送
                    post("/like", {
                        summary = "点赞推送"
                        tags = listOf("Community")
                    }) {
                        val postId = call.parameters["postId"]?.let { UUID.fromString(it) }
                            ?: return@post call.respond(HttpStatusCode.BadRequest, "无效的推送ID")

                        try {
                            val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                            val addedLike = userId?.let { likeService.addLike(it, postId) }
                            if (addedLike != null) {
                                // 更新统计信息
                                postStatService.incrementLikes(postId)
                                val updatedStats = postStatService.getPostStats(postId)
                                call.respond(
                                    HttpStatusCode.Created,
                                    updatedStats ?: "点赞成功，但无法获取更新后的统计信息"
                                )
                            } else {
                                call.respond(HttpStatusCode.Conflict, "用户已经点赞")
                            }
                        } catch (e: Exception) {
                            call.respond(HttpStatusCode.InternalServerError, "点赞时发生错误: ${e.localizedMessage}")
                        }
                    }

                    // 取消点赞特定推送
                    delete("/unlike", {
                        summary = "取消点赞推送"
                        tags = listOf("Community")
                    }) {
                        val postId = call.parameters["postId"]?.let { UUID.fromString(it) }
                            ?: return@delete call.respond(HttpStatusCode.BadRequest, "无效的推送ID")

                        try {
                            val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                            val removed = userId?.let { likeService.removeLike(it, postId) }
                            if (removed == true) {
                                // 更新统计信息
                                postStatService.decrementLikes(postId)
                                call.respond(HttpStatusCode.OK, "取消点赞成功")
                            } else {
                                call.respond(HttpStatusCode.NotFound, "未找到点赞记录")
                            }
                        } catch (e: Exception) {
                            call.respond(
                                HttpStatusCode.InternalServerError,
                                "取消点赞时发生错误: ${e.localizedMessage}"
                            )
                        }
                    }

                    // 收藏特定推送
                    post("/favorite", {
                        summary = "收藏推送"
                        tags = listOf("Community")
                    }) {
                        val postId = call.parameters["postId"]?.let { UUID.fromString(it) }
                            ?: return@post call.respond(HttpStatusCode.BadRequest, "无效的推送ID")

                        val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                        try {
                            val addedFavorite = userId?.let { favoriteService.addFavorite(it, postId) }
                            if (addedFavorite != null) {
                                // 更新统计信息
                                postStatService.incrementFavorites(postId)
                                val updatedStats = postStatService.getPostStats(postId)
                                call.respond(
                                    HttpStatusCode.Created,
                                    updatedStats ?: "收藏成功，但无法获取更新后的统计信息"
                                )
                            } else {
                                call.respond(HttpStatusCode.Conflict, "用户已经收藏")
                            }
                        } catch (e: Exception) {
                            call.respond(HttpStatusCode.InternalServerError, "收藏时发生错误: ${e.localizedMessage}")
                        }
                    }

                    // 取消对特定推送的收藏
                    delete("/unfavorite") {
                        val postId = call.parameters["postId"]?.let { UUID.fromString(it) }
                            ?: return@delete call.respond(HttpStatusCode.BadRequest, "无效的推送ID")

                        try {
                            val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                            val removed = userId?.let { favoriteService.removeFavorite(it, postId) }
                            if (removed == true) {
                                // 更新统计信息
                                postStatService.decrementFavorites(postId)
                                call.respond(HttpStatusCode.OK, "取消收藏成功")
                            } else {
                                call.respond(HttpStatusCode.NotFound, "未找到收藏记录")
                            }
                        } catch (e: Exception) {
                            call.respond(
                                HttpStatusCode.InternalServerError,
                                "取消收藏时发生错误: ${e.localizedMessage}"
                            )
                        }
                    }

                    // 获取特定推送的统计信息
                    get("/stats") {
                        call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                        val postId = call.parameters["postId"]?.let { UUID.fromString(it) }
                            ?: return@get call.respond(HttpStatusCode.BadRequest, "无效的推送ID")

                        try {
                            val stats = postStatService.getPostStats(postId)
                            if (stats != null) {
                                call.respond(HttpStatusCode.OK, stats)
                            } else {
                                call.respond(HttpStatusCode.NotFound, "未找到统计信息")
                            }
                        } catch (e: Exception) {
                            call.respond(
                                HttpStatusCode.InternalServerError,
                                "获取推送统计信息时发生错误: ${e.localizedMessage}"
                            )
                        }
                    }

                    // 分享特定的推送
                    post("/share") {
                        call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                        call.respond(HttpStatusCode.OK, "分享推送成功（Beta）")
                    }

                    // 评论事务
                    route("/comments") {
                        // 在特定推送下发表评论
                        post {
                            // 从路径参数中提取 postId
                            val postId = call.parameters["postId"]?.let { UUID.fromString(it) }

                            val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                            try {
                                // 接收评论请求
                                val request = call.receive<UserCommentRequest>()

                                val commentRequest = userId?.let {
                                    postId?.let { targetId ->
                                        PartialUserComment(
                                            targetId = targetId,
                                            content = request.content,
                                            parentId = request.parentId
                                        )
                                    }
                                }

                                // 调用 service 层将评论保存到数据库中
                                val added = commentRequest?.let { commentService.addComment(it, userId) }

                                if (added == true) {
                                    call.respond(HttpStatusCode.Created, "评论已添加")
                                } else {
                                    call.respond(HttpStatusCode.InternalServerError, "评论添加失败")
                                }
                            } catch (e: Exception) {
                                call.respond(
                                    HttpStatusCode.InternalServerError,
                                    "发表评论时发生错误: ${e.localizedMessage}"
                                )
                            }
                        }

                        // 获取特定推送下的所有评论
                        get {
                            call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                            val postId = call.parameters["postId"]?.let { UUID.fromString(it) }
                                ?: return@get call.respond(HttpStatusCode.BadRequest, "无效的推送ID")

                            try {
                                val comments = commentService.getCommentsByTargetId(postId)
                                call.respond(HttpStatusCode.OK, comments)
                            } catch (_: Exception) {
                                call.respond(HttpStatusCode.InternalServerError, "获取评论时发生错误")
                            }
                        }

                        // 对特定推送下的评论区的特定交互
                        route("{commentId}") {

                            // 删除特定推送下的特定评论
                            delete {
                                val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN))

                                val commentId = call.parameters["commentId"]?.let { UUID.fromString(it) }

                                try {
                                    val comment = commentId?.let { commentService.findCommentById(it) }
                                    if (comment != null && userId != null) {
                                        if (commentService.deleteComment(commentId)) {
                                            call.respond(HttpStatusCode.OK, "评论已删除")
                                        } else {
                                            call.respond(HttpStatusCode.InternalServerError, "删除评论时发生错误")
                                        }
                                    } else {
                                        call.respond(HttpStatusCode.Forbidden, "此评论不存在")
                                    }
                                } catch (e: Exception) {
                                    call.respond(
                                        HttpStatusCode.InternalServerError,
                                        "删除评论时发生错误: ${e.localizedMessage}"
                                    )
                                }
                            }

                            // 获取评论的回复列表
                            get("/replies") {
                                val commentId = call.parameters["commentId"]?.let { UUID.fromString(it) }
                                commentId?.let { commentService.getRepliesForComment(it) }
                                call.respond(HttpStatusCode.OK)
                            }

                            // 回复评论
                            post("/reply") {
                                val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                                val replyRequest = call.receive<UserCommentRequest>()

                                val parentId = replyRequest.parentId

                                if (userId == null || parentId == null) {
                                    call.respond(HttpStatusCode.BadRequest, "用户ID或父评论ID无效")
                                    return@post
                                }


                                val parentComment = commentService.findCommentById(parentId)
                                if (parentComment == null) {
                                    call.respond(HttpStatusCode.NotFound, "父评论不存在")
                                    return@post
                                }

                                val newComment = PartialUserComment(
                                    content = replyRequest.content,
                                    targetId = parentComment.targetId,
                                    parentId = parentId
                                )

                                val success = commentService.addComment(newComment, userId)
                                if (success) {
                                    call.respond(HttpStatusCode.Created, "回复创建成功")
                                } else {
                                    call.respond(HttpStatusCode.InternalServerError, "回复失败")
                                }
                            }

                            // 点赞评论
                            post("/like") {
                                val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                                val commentId = call.parameters["commentId"]
                                    ?: return@post call.respond(HttpStatusCode.BadRequest, "Invalid commentId")
                                val success = userId?.let { likeService.addLike(it, UUID.fromString(commentId)) }
                                if (success != null) {
                                    call.respond(HttpStatusCode.OK, "Comment liked successfully.")
                                } else {
                                    call.respond(HttpStatusCode.InternalServerError, "Failed to like comment.")
                                }
                            }

                            // 取消点赞评论
                            post("/unlike") {
                                val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                                val commentId = call.parameters["commentId"]
                                    ?: return@post call.respond(HttpStatusCode.BadRequest, "无效的 commentId")
                                val success = userId?.let { likeService.removeLike(it, UUID.fromString(commentId)) }
                                if (success == true) {
                                    call.respond(HttpStatusCode.OK, "成功取消该评论的点赞")
                                } else {
                                    call.respond(HttpStatusCode.InternalServerError, "取消该评论的点赞失败")
                                }
                            }

                            // 回复相关
                            route("replies/{replyId}") {

                                // 点赞回复
                                post("/like") {
                                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                                    val replyId = call.parameters["replyId"]
                                        ?: return@post call.respond(HttpStatusCode.BadRequest, "无效的回复ID")
                                    val success = userId?.let { likeService.addLike(it, UUID.fromString(replyId)) }
                                    if (success != null) {
                                        call.respond(HttpStatusCode.OK, "回复点赞成功")
                                    } else {
                                        call.respond(HttpStatusCode.InternalServerError, "回复点赞失败.")
                                    }
                                }

                                // 取消点赞回复
                                post("/unlike") {
                                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                                    val replyId = call.parameters["replyId"]
                                        ?: return@post call.respond(HttpStatusCode.BadRequest, "无效的回复ID")
                                    val success = userId?.let { likeService.removeLike(it, UUID.fromString(replyId)) }
                                    if (success == true) {
                                        call.respond(HttpStatusCode.OK, "回复取消点赞成功")
                                    } else {
                                        call.respond(HttpStatusCode.InternalServerError, "回复取消点赞失败")
                                    }
                                }

                                // 给回复回复
                                post("/reply") {
                                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                                    val replyId = call.parameters["replyId"]?.let { UUID.fromString(it) }
                                    val request = call.receive<UserCommentRequest>()

                                    if (userId == null || replyId == null) {
                                        call.respond(HttpStatusCode.BadRequest, "无效的用户ID或回复ID")
                                        return@post
                                    }

                                    // 获取父级回复作为 parentId，获取其 targetId
                                    val parentReply = commentService.findCommentById(replyId)
                                    if (parentReply == null) {
                                        call.respond(HttpStatusCode.NotFound, "目标回复不存在")
                                        return@post
                                    }

                                    val newReply = PartialUserComment(
                                        content = request.content,
                                        targetId = parentReply.targetId,
                                        parentId = replyId
                                    )

                                    val success = commentService.addComment(newReply, userId)

                                    if (success) {
                                        call.respond(HttpStatusCode.Created, "回复成功创建")
                                    } else {
                                        call.respond(HttpStatusCode.InternalServerError, "创建失败")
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
package com.example.routes

import com.example.models.transmissionModels.community.communication.SendFriendRequest
import com.example.routes.utils.WebSocketManager
import com.example.services.dataAccessServices.common.INotificationService
import com.example.services.dataAccessServices.community.interfaces.IFriendshipService
import com.example.services.dataAccessServices.community.interfaces.IMessageService
import io.github.smiley4.ktoropenapi.get
import io.github.smiley4.ktoropenapi.post
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*

/**
 * 配置与聊天相关的路由。
 *
 * 该函数为应用程序设置了一系列的WebSocket和HTTP路由，用于处理聊天功能，
 * 包括发送、接受和拒绝好友请求，解除好友关系，获取好友列表和好友请求列表等功能。
 *
 * @param messageService 消息服务接口，用于处理消息相关操作。
 * @param friendshipService 好友服务接口，用于处理好友关系相关操作。
 * @param notificationService 通知服务接口，用于处理通知相关操作。
 */
fun Application.chatRoutes(
    messageService: IMessageService,
    friendshipService: IFriendshipService,
    notificationService: INotificationService
) {
    val webSocketManager = WebSocketManager(messageService)

    routing {

        webSocket("/chat") {
            val userId = call.parameters["userId"] ?: return@webSocket close(
                CloseReason(
                    CloseReason.Codes.CANNOT_ACCEPT,
                    "Invalid User ID"
                )
            )

            // 用户连接，保存会话
            webSocketManager.connect(userId, this)

            // 处理用户的消息帧
            webSocketManager.handleIncomingFrames(userId, this)
        }
    }

    routing {
        authenticate {
            post("/send-friend-request", {
                summary = "发送好友请求"
                tags = listOf("Chat")
            }) {
                val principal = call.principal<JWTPrincipal>()
                    ?: return@post call.respond(HttpStatusCode.Unauthorized)

                val senderId = principal.payload.getClaim("userId").asString()
                val request = call.receive<SendFriendRequest>()

                try {
                    val result = friendshipService.sendFriendRequest(senderId, request.receiverId)
                    if (result) {
                        call.respond(HttpStatusCode.OK, "好友请求已发送")
                    } else {
                        call.respond(HttpStatusCode.BadRequest, "好友请求已存在或其他错误")
                    }
                } catch (e: IllegalArgumentException) {
                    call.respond(HttpStatusCode.BadRequest, e.message ?: "发送好友请求失败")
                }
            }

            post("/accept-friend-request", {
                summary = "接受好友请求"
                tags = listOf("Chat")
            }) {
                val principal = call.principal<JWTPrincipal>()
                    ?: return@post call.respond(HttpStatusCode.Unauthorized)
                val userId = principal.payload.getClaim("userId").asString()
                val friendId = call.receive<String>()

                try {
                    val result = friendshipService.acceptFriendRequest(userId, friendId)
                    if (result) {
                        call.respond(HttpStatusCode.OK, "好友请求已接受")
                    } else {
                        call.respond(HttpStatusCode.BadRequest, "接受好友请求失败")
                    }
                } catch (e: IllegalArgumentException) {
                    call.respond(HttpStatusCode.BadRequest, e.message ?: "接受好友请求失败")
                }
            }

            // 拒绝好友请求
            post("/reject-friend-request", {
                summary = "拒绝好友请求"
                tags = listOf("Chat")
            }) {
                val principal = call.principal<JWTPrincipal>()
                    ?: return@post call.respond(HttpStatusCode.Unauthorized, "未认证")
                val userId = principal.payload.getClaim("userId").asString()
                val friendId = call.receive<String>()
                try {
                    val result = friendshipService.rejectFriendRequest(userId, friendId)
                    if (result) {
                        call.respond(HttpStatusCode.OK, "好友请求已拒绝")
                    } else {
                        call.respond(HttpStatusCode.BadRequest, "拒绝好友请求失败")
                    }
                } catch (e: IllegalArgumentException) {
                    call.respond(HttpStatusCode.BadRequest, e.message ?: "拒绝好友请求失败")
                }
            }

            // 解除好友关系
            post("/terminate-friendship", {
                summary = "解除好友关系"
                tags = listOf("Chat")
            }) {
                val principal = call.principal<JWTPrincipal>()
                    ?: return@post call.respond(HttpStatusCode.Unauthorized, "未认证")
                val userId = principal.payload.getClaim("userId").asString()
                val friendId = call.receive<String>()
                try {
                    val result = friendshipService.terminateFriendship(userId, friendId)
                    if (result) {
                        call.respond(HttpStatusCode.OK, "好友关系已解除")
                    } else {
                        call.respond(HttpStatusCode.BadRequest, "解除好友关系失败")
                    }
                } catch (e: IllegalArgumentException) {
                    call.respond(HttpStatusCode.BadRequest, e.message ?: "解除好友关系失败")
                }
            }

            get("/friends", {
                summary = "获取好友列表"
                tags = listOf("Chat")
            }) {
                val principal = call.principal<JWTPrincipal>()
                    ?: return@get call.respond(HttpStatusCode.Unauthorized)
                val userId = principal.payload.getClaim("userId").asString()

                try {
                    val friends = friendshipService.getFriends(userId)
                    call.respond(HttpStatusCode.OK, friends)
                } catch (e: IllegalArgumentException) {
                    call.respond(HttpStatusCode.BadRequest, e.message ?: "获取好友列表失败")
                }
            }

            get("/friend-requests", {
                summary = "获取好友请求列表"
                tags = listOf("Chat")
            }) {
                val principal = call.principal<JWTPrincipal>()
                    ?: return@get call.respond(HttpStatusCode.Unauthorized, "未认证")
                val userId = principal.payload.getClaim("userId").asString()
                try {
                    val requests = friendshipService.getFriendRequests(userId)
                    call.respond(HttpStatusCode.OK, requests)
                } catch (e: IllegalArgumentException) {
                    call.respond(HttpStatusCode.BadRequest, e.message ?: "获取好友请求失败")
                }
            }
        }
    }
}
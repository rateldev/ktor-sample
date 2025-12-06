package com.example.routes

import com.example.models.transmissionModels.notification.NotificationUpdateRequest
import com.example.models.transmissionModels.user.Role
import com.example.routes.utils.getAuthenticatedUserId
import com.example.services.dataAccessServices.common.INotificationService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.github.smiley4.ktoropenapi.get
import io.github.smiley4.ktoropenapi.post
import io.github.smiley4.ktoropenapi.delete
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import java.util.*

fun Application.notificationRoutes(notificationService: INotificationService) {

    routing {
        authenticate {
            route("/users/notifications") {
                // 🔹 获取用户的所有通知
                get({
                    summary = "获取当前用户的通知"
                    tags = listOf("Notification")
                }) {
                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                    val isRead = call.request.queryParameters["isRead"]?.toBoolean()
                    val limit = call.request.queryParameters["limit"]?.toInt() ?: 20
                    val offset = call.request.queryParameters["offset"]?.toInt() ?: 0

                    // 如果 userId 为 null，则返回空列表
                    val notifications = userId?.let {
                        notificationService.getNotifications(it, isRead, limit, offset)
                    } ?: emptyList()

                    call.respond(notifications)
                }

                // 🔹 清除用户所有通知
                post("/clear", {
                    summary = "清理当前用户通知"
                    tags = listOf("Notification")
                }) {
                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER)) ?: return@post
                    val count = notificationService.clearUserNotifications(userId)
                    call.respond(HttpStatusCode.OK, "清理了 $count 条通知")
                }

                route("/{notificationId}") {
                    // 🔹 获取单个通知详情
                    get({
                        summary = "获取指定通知详情"
                        tags = listOf("Notification")
                    }) {
                        call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER)) ?: return@get
                        val notificationId = call.parameters["notificationId"]?.let { UUID.fromString(it) }
                            ?: return@get call.respond(HttpStatusCode.BadRequest, "需要提供通知ID")

                        val notification = notificationService.getNotificationById(notificationId)
                        if (notification != null) {
                            call.respond(notification)
                        } else {
                            call.respond(HttpStatusCode.NotFound, "未找到通知")
                        }
                    }

                    // 🔹 标记通知为已读
                    post("/read", {
                        summary = "更新通知已读状态"
                        tags = listOf("Notification")
                    }) {
                        call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER)) ?: return@post
                        val notificationId = call.parameters["notificationId"]?.let { UUID.fromString(it) }
                            ?: return@post call.respond(HttpStatusCode.BadRequest, "需要提供通知ID")

                        val isRead = call.receive<NotificationUpdateRequest>().isRead
                        val success = notificationService.updateNotificationStatus(notificationId, isRead)
                        if (success) {
                            call.respond(HttpStatusCode.OK, "通知状态已更新")
                        } else {
                            call.respond(HttpStatusCode.NotFound, "未找到通知")
                        }
                    }

                    // 🔹 删除通知
                    delete("/delete", {
                        summary = "删除指定通知"
                        tags = listOf("Notification")
                    }) {
                        call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER)) ?: return@delete
                        val notificationId = call.parameters["notificationId"]?.let { UUID.fromString(it) }
                            ?: return@delete call.respond(HttpStatusCode.BadRequest, "需要提供通知ID")

                        val success = notificationService.deleteNotification(notificationId)
                        if (success) {
                            call.respond(HttpStatusCode.OK, "通知已删除")
                        } else {
                            call.respond(HttpStatusCode.NotFound, "未找到通知")
                        }
                    }
                }
            }
        }
    }
}

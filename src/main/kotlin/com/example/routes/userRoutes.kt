package com.example.routes

import com.example.models.transmissionModels.auth.requests.UserInfoUpdateRequest
import com.example.models.transmissionModels.user.Role
import com.example.routes.utils.getAuthenticatedUserId
import com.example.services.dataAccessServices.auth.interfaces.IUserService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.auth.*
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.github.smiley4.ktoropenapi.get
import io.github.smiley4.ktoropenapi.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing

fun Application.userRoutes(
    userService: IUserService,
) {
    routing {
        route("/user") {
            authenticate {
                post("/update-user-info", {
                    summary = "更新当前用户信息"
                    tags = listOf("User")
                }) {
                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                    val updateRequest = call.receive<UserInfoUpdateRequest>()

                    try {
                        val result = userId?.let { userService.updateUserInfo(it, updateRequest) }
                        if (result == true) {
                            call.respond(HttpStatusCode.OK, "用户信息更新成功")
                        } else {
                            call.respond(HttpStatusCode.InternalServerError, "用户信息更新失败")
                        }
                    } catch (e: IllegalArgumentException) {
                        call.respond(HttpStatusCode.BadRequest, e.message ?: "请求无效")
                    }
                }

                get("/current-user", {
                    summary = "获取当前登录用户信息"
                    tags = listOf("User")
                }) {
                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                    try {
                        val currentUser = userId?.let { userService.findUserById(it) }
                        if (currentUser != null) {
                            call.respond(HttpStatusCode.OK, currentUser)
                        } else {
                            call.respond(HttpStatusCode.InternalServerError, "获取当前用户信息失败")
                        }
                    } catch (e: IllegalArgumentException) {
                        call.respond(HttpStatusCode.BadRequest, e.message ?: "请求无效")
                    }
                }

                get("/profile/{userId}", {
                    summary = "根据ID获取用户信息"
                    tags = listOf("User")
                }) {
                    val targetUserId = call.parameters["userId"]

                    if (targetUserId.isNullOrBlank()) {
                        call.respond(HttpStatusCode.BadRequest, "无效的用户ID")
                        return@get
                    }

                    try {
                        val user = userService.findUserById(targetUserId)
                        if (user != null) {
                            call.respond(HttpStatusCode.OK, user)
                        } else {
                            call.respond(HttpStatusCode.NotFound, "未找到该用户")
                        }
                    } catch (e: IllegalArgumentException) {
                        call.respond(HttpStatusCode.BadRequest, e.message ?: "请求无效")
                    }
                }

            }
        }
    }
}
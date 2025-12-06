package com.example.routes

import com.example.models.transmissionModels.auth.requests.*
import com.example.models.transmissionModels.auth.responses.LoginResponse
import com.example.models.transmissionModels.auth.responses.RegistrationResponse
import com.example.models.transmissionModels.auth.responses.ResetPasswordResponse
import com.example.models.transmissionModels.auth.responses.SendCodeResponse
import com.example.models.transmissionModels.user.Role
import com.example.routes.utils.getAuthenticatedUserId
import com.example.services.dataAccessServices.auth.interfaces.IAuthService
import io.github.smiley4.ktoropenapi.post
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.*

fun Application.authRoutes(
    authService: IAuthService,
) {

    routing {
        get("/") {
            call.respondText(
                """
                    <!DOCTYPE html>
                    <html lang="zh-CN">
                    <head>
                        <meta charset="UTF-8">
                        <meta name="viewport" content="width=device-width, initial-scale=1.0">
                        <title>PhysicistsCard 欢迎您</title>
                        <style>
                            body {
                                font-family: Arial, sans-serif;
                                background-color: #f4f4f4;
                                text-align: center;
                                padding-top: 50px;
                            }
                            h1 {
                                color: #333;
                            }
                            p {
                                color: #666;
                            }
                        </style>
                    </head>
                    <body>
                        <h1>欢迎来到 PhysicistsCard</h1>
                        <p>这是一个用于测试移动端连接的页面。</p>
                    </body>
                    </html>
                    """.trimIndent(),
                ContentType.Text.Html
            )
        }

        route("/user") {
            // **使用邮箱或手机注册账户**
            post("/register", {
                summary = "使用邮箱或手机号注册账户"
                description = "先校验验证码，再创建用户"
                tags = listOf("Auth")
                request {
                    body<RegistrationRequest> {
                        description = "邮箱或手机号 + 验证码 + 密码"
                        required = true
                    }
                }
                response {
                    code(HttpStatusCode.Created) {
                        description = "注册成功"
                        body<RegistrationResponse> {}
                    }
                    code(HttpStatusCode.BadRequest) {
                        description = "请求参数错误"
                        body<Map<String, String>> {
                            example("missing-id") {
                                value = mapOf("error" to "需要提供邮箱或手机号")
                            }
                            example("invalid-code") {
                                value = mapOf("error" to "验证码无效或已过期")
                            }
                        }
                    }
                    code(HttpStatusCode.InternalServerError) {
                        description = "服务器内部错误"
                    }
                }
            }) {
                try {
                    val regisRequest = call.receive<RegistrationRequest>()

                    val identifier = when {
                        !regisRequest.email.isNullOrBlank() -> regisRequest.email.trim().lowercase()
                        !regisRequest.phone.isNullOrBlank() -> regisRequest.phone.trim().replace("\\s|-".toRegex(), "")
                        else -> return@post call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "需要提供邮箱或手机号")
                        )
                    }

                    // 首先验证验证码是否有效
                    if (!authService.verifyCode(identifier, regisRequest.code)) {
                        call.respond(HttpStatusCode.BadRequest, mapOf("error" to "验证码无效或已过期"))
                        return@post
                    }

                    // 验证码有效，调用创建用户的服务模块
                    val regisResponse = authService.registerUser(regisRequest)

                    call.respond(HttpStatusCode.Created, regisResponse)
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError
                    )
                }
            }

            post("/phone-code-login", {
                summary = "手机验证码登录"
                description = "校验短信验证码并返回登录凭证"
                tags = listOf("Auth")
                request {
                    body<PhoneCodeLoginRequest> {
                        required = true
                        example("valid") {
                            value = PhoneCodeLoginRequest(
                                phone = "13800000000",
                                phoneCode = "000000"
                            )
                        }
                    }
                }
                response {
                    code(HttpStatusCode.OK) {
                        description = "登录成功"
                        body<LoginResponse> {
                            example("success") {
                                value = LoginResponse(
                                    success = true,
                                    token = UUID.randomUUID().toString(),
                                    refreshToken = UUID.randomUUID().toString(),
                                    errorMessage = null
                                )
                            }
                        }
                    }
                    code(HttpStatusCode.BadRequest) {
                        description = "验证码校验失败"
                        body<LoginResponse> {
                            example("invalid-code") {
                                value = LoginResponse(
                                    success = false,
                                    token = null,
                                    refreshToken = null,
                                    errorMessage = "验证码无效或已过期"
                                )
                            }
                        }
                    }
                }
            }) {
                try {
                    val loginRequest = call.receive<PhoneCodeLoginRequest>()

                    // 验证手机验证码并标记为已使用
                    val isValidCode = authService.verifyAndMarkCodeAsUsed(loginRequest.phone, loginRequest.phoneCode)
                    if (isValidCode) {
                        val response = authService.loginWithVerificationCode(loginRequest.phone)
                        call.respond(response)
                    } else {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            LoginResponse(
                                success = false,
                                token = null,
                                refreshToken = null,
                                errorMessage = "验证码无效或已过期"
                            )
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        LoginResponse(
                            success = false,
                            token = null,
                            refreshToken = null,
                            errorMessage = "登录失败"
                        )
                    )
                }
            }

            // 使用短信验证码登录（适用于密码遗忘且使用短信注册的用户）
            post("/email-code-login", {
                summary = "邮箱验证码登录"
                description = "根据获取得邮箱验证码来进行登录认证操作"
                tags = listOf("Auth")
            }) {
                try {
                    val loginRequest = call.receive<EmailCodeLoginRequest>()
                    // 验证邮箱验证码是否有效并标记为已使用
                    val isValidCode = authService.verifyAndMarkCodeAsUsed(loginRequest.email, loginRequest.emailCode)
                    if (isValidCode) {
                        val response = authService.loginWithVerificationCode(loginRequest.email)
                        call.respond(response)
                    } else {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            LoginResponse(
                                success = false,
                                token = null,
                                refreshToken = null,
                                errorMessage = "验证码无效或已过期"
                            )
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        LoginResponse(
                            success = false,
                            token = null,
                            refreshToken = null,
                            errorMessage = "登录失败: ${e.localizedMessage}"
                        )
                    )
                }
            }

            // 邮箱与手机号码共用的api接口
            post("/send-code", {
                summary = "发送验证码"
                description = "调取第三方短信/邮箱服务 验证码接口"
                tags = listOf("Auth")
                request {
                    body<SendCodeRequest>()
                }
                response {
                    HttpStatusCode.OK to {
                        body<SendCodeResponse>()
                        description = "返回六位验证码"
                    }
                    HttpStatusCode.InternalServerError to {
                        body<SendCodeResponse>()
                        description = "返回本地服务器内部错误详情"
                    }
                }
            }) {
                try {
                    val codeRequest = call.receive<SendCodeRequest>()
                    val identifier = codeRequest.identifier

                    val response = authService.sendVerificationCode(identifier, codeRequest)
                    call.respond(HttpStatusCode.OK, response)
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        SendCodeResponse(
                            success = false,
                            message = "发送失败: ${e.localizedMessage}",
                            errorCode = "INTERNAL_SERVER_ERROR"
                        )
                    )
                }
            }

            // 使用邮箱地址或手机号作为用户名的常规登录方式
            post("/login", {
                summary = "账号密码登录"
                description = "邮箱/手机 + 密码 登录接口"
                tags = listOf("Auth")
                request {
                    body<PasswordLoginRequest>()  // 自动用 KSP 生成 schema
                }
                response {
                    HttpStatusCode.OK to {
                        body<LoginResponse>()
                        description = "登录成功"
                    }
                    HttpStatusCode.BadRequest to {
                        body<LoginResponse>()
                        description = "用户名或密码错误"
                    }
                }
            }) {
                try {
                    val loginRequest = call.receive<PasswordLoginRequest>()
                    val response = authService.loginWithPassword(loginRequest.identifier, loginRequest.password)
                    call.respond(response)
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        LoginResponse(
                            success = false,
                            token = null,
                            refreshToken = null,
                            errorMessage = "登录失败: ${e.localizedMessage}"
                        )
                    )
                }
            }

            // 重置密码功能，通常涉及发送重置链接到用户邮箱
            post("/password/change-password", {
                summary = "重置密码"
                description = "邮箱 + 新密码 + 验证码 "
                tags = listOf("Auth")
            }) {
                try {
                    val request = call.receive<ResetPasswordRequest>()

                    if (authService.verifyCode(request.identifier, request.code)) {
                        if (authService.resetPassword(request.identifier, request.newPassword)) {
                            call.respond(
                                HttpStatusCode.OK,
                                ResetPasswordResponse(success = true, message = "重置密码成功")
                            )
                        } else {
                            call.respond(
                                HttpStatusCode.InternalServerError,
                                ResetPasswordResponse(success = false, message = "重置密码失败")
                            )
                        }
                    } else {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            ResetPasswordResponse(success = false, message = "验证码无效或已过期")
                        )
                    }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        ResetPasswordResponse(
                            success = false,
                            message = "重置密码失败: ${e.localizedMessage}",
                            errorCode = "INTERNAL_SERVER_ERROR"
                        )
                    )
                }
            }

            post("/refresh-token", {
                summary = "刷新令牌"
                tags = listOf("Auth")
            }) {
                try {
                    val refreshTokenRequest = call.receive<RefreshTokenRequest>() // 从请求中获取刷新令牌
                    val response = authService.refreshToken(refreshTokenRequest.refreshToken)
                    if (response.success) {
                        call.respond(HttpStatusCode.OK, response)
                    } else {
                        call.respond(HttpStatusCode.Unauthorized, response)
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, "刷新令牌失败: ${e.localizedMessage}")
                }
            }

            authenticate {
                // 用户登出
                post("/logout", {
                    summary = "用户登出"
                    tags = listOf("Auth")
                }) {
                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))

                    try {
                        val result = userId?.let { authService.logout(it) }
                        if (result == true) {
                            call.respond(HttpStatusCode.OK, "成功登出")
                        } else {
                            call.respond(HttpStatusCode.InternalServerError, "登出失败")
                        }
                    } catch (e: Exception) {
                        call.respond(HttpStatusCode.InternalServerError, "服务器错误: ${e.localizedMessage}")
                    }
                }

                post("/binding-phone", {
                    summary = "绑定手机"
                    tags = listOf("Auth")
                }) {

                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                    val bindPhoneRequest = call.receive<BindPhoneRequest>()

                    try {
                        val result = userId?.let {
                            authService.bindPhone(
                                it,
                                bindPhoneRequest.newPhone,
                                bindPhoneRequest.oldPhoneVerificationCode
                            )
                        }
                        if (result == true) {
                            call.respond(HttpStatusCode.OK, "绑定手机号成功")
                        } else {
                            call.respond(HttpStatusCode.InternalServerError, "绑定手机号失败")
                        }
                    } catch (e: IllegalArgumentException) {
                        call.respond(HttpStatusCode.BadRequest, e.message ?: "请求无效")
                    }
                }

                post("/binding-email", {
                    summary = "绑定邮箱"
                    tags = listOf("Auth")
                }) {
                    val userId = call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                    val bindEmailRequest = call.receive<BindEmailRequest>()

                    try {
                        val result = userId?.let {
                            authService.bindEmail(
                                it,
                                bindEmailRequest.newEmail,
                                bindEmailRequest.oldEmailVerificationCode
                            )
                        }
                        if (result == true) {
                            call.respond(HttpStatusCode.OK, "绑定邮箱成功")
                        } else {
                            call.respond(HttpStatusCode.InternalServerError, "绑定邮箱失败")
                        }
                    } catch (e: IllegalArgumentException) {
                        call.respond(HttpStatusCode.BadRequest, e.message ?: "请求无效")
                    }
                }

                post("/add-account", {
                    summary = "添加用户"
                    tags = listOf("Auth")
                }) {
                    // 1. 直接在这里调用你的扩展函数，传入必要的角色。如果校验失败，它会返回 null 并自动 respond Forbidden
                    call.getAuthenticatedUserId(setOf(Role.SUPER_ADMIN, Role.USER))
                        ?: return@post // 如果 userId == null，说明用户未通过校验（函数内部已返回 403，无需再处理）

                    // 2. 此时说明用户是 SUPER_ADMIN，接着获取请求体
                    val addAccountRequest = call.receive<AddAccountRequest>()

                    // 3. 如果你还需要获取角色、或 JWT 中的其他字段，可以继续拿 `principal`
                    //    但这时一定非空了，因为没有通过就不会走到这一步
                    val principal = call.principal<JWTPrincipal>()!!
                    val currentUserRole = Role.valueOf(principal.payload.getClaim("role").asString())

                    try {
                        val result = authService.addAccount(addAccountRequest, currentUserRole)
                        if (result) {
                            call.respond(HttpStatusCode.OK, "添加账户成功")
                        } else {
                            call.respond(HttpStatusCode.InternalServerError, "添加账户失败")
                        }
                    } catch (e: IllegalArgumentException) {
                        call.respond(HttpStatusCode.BadRequest, e.message ?: "请求无效")
                    }
                }
            }
        }
    }
}
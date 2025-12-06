package com.example.pluginsConfigure

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.example.services.dataAccessServices.auth.interfaces.IAuthService
import com.example.utils.etc.Env
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureSocialAuth(authService: IAuthService) {
    val cioClient = HttpClient(CIO)

    // 加载配置
    val jwtSecret = Env.get("JWT_SECRET")
    val jwtIssuer = Env.get("JWT_ISSUER")
    val jwtRealm = Env.get("JWT_REALM")

    val algorithm = Algorithm.HMAC256(jwtSecret)

    // 先读出来，避免在深层 lambda 里再去找隐式 receiver
    val wechatClientId     = Env.get("WECHAT_CLIENT_ID")
    val wechatClientSecret = Env.get("WECHAT_CLIENT_SECRET")
    val qqClientId         = Env.get("QQ_CLIENT_ID")
    val qqClientSecret     = Env.get("QQ_CLIENT_SECRET")
    val douyinClientKey    = Env.get("DOUYIN_CLIENT_ID")
    val douyinClientSecret = Env.get("DOUYIN_CLIENT_SECRET")


    install(Authentication) {

        // 1) 微信扫码登录
        oauth("wechat") {
            client = cioClient
            urlProvider    = { redirectUrl("/auth/wechat/callback") }
            providerLookup = {
                OAuthServerSettings.OAuth2ServerSettings(
                    name            = "wechat",
                    authorizeUrl    = "https://open.weixin.qq.com/connect/qrconnect",
                    accessTokenUrl  = "https://api.weixin.qq.com/sns/oauth2/access_token",
                    clientId        = wechatClientId,
                    clientSecret    = wechatClientSecret,
                    defaultScopes   = listOf("snsapi_login"),
                    requestMethod   = HttpMethod.Get,
                    extraAuthParameters = listOf(
                        "appid"          to wechatClientId,
                        "response_type"  to "code"
                    )
                )
            }
        }

        // 2) QQ 登录
        oauth("qq") {
            client = cioClient
            urlProvider    = { redirectUrl("/auth/qq/callback") }
            providerLookup = {
                OAuthServerSettings.OAuth2ServerSettings(
                    name           = "qq",
                    authorizeUrl   = "https://graph.qq.com/oauth2.0/authorize",
                    accessTokenUrl = "https://graph.qq.com/oauth2.0/token",
                    clientId       = qqClientId,
                    clientSecret   = qqClientSecret,
                    defaultScopes  = listOf("get_user_info"),
                    requestMethod  = HttpMethod.Get
                )
            }
        }

        // 3) 抖音(Douyin) 登录
        oauth("douyin") {
            client = cioClient
            urlProvider    = { redirectUrl("/auth/douyin/callback") }
            providerLookup = {
                OAuthServerSettings.OAuth2ServerSettings(
                    name           = "douyin",
                    authorizeUrl   = "https://open.douyin.com/platform/oauth/connect",
                    accessTokenUrl = "https://open.douyin.com/oauth/access_token",
                    clientId       = douyinClientKey,
                    clientSecret   = douyinClientSecret,
                    defaultScopes  = listOf("user_info"),
                    requestMethod  = HttpMethod.Post,
                    extraAuthParameters = listOf("response_type" to "code")
                )
            }
        }

        jwt {
            this.realm = jwtRealm
            verifier(
                JWT
                    .require(algorithm)
                    .withIssuer(jwtIssuer)
                    .build()
            )
            validate { credential ->
                val userId = credential.payload.getClaim("userId").asString()
                val rolesClaim = credential.payload.getClaim("roles")

                if (userId.isNotEmpty() && !rolesClaim.isNull && !rolesClaim.isMissing) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
            challenge { _, _ ->
                call.respond(HttpStatusCode.Unauthorized, "令牌无效或已过期")
            }
        }
    }

    // HTTP 客户端，用于向三方拉用户信息


    routing {
        // 发起授权
        authenticate("wechat") { get("/auth/wechat")  { /* 自动重定向 */ } }
        authenticate("qq")     { get("/auth/qq")      { } }
        authenticate("douyin") { get("/auth/douyin")  { } }

        // 回调：微信
        get("/auth/wechat/callback") {
            val creds = call.principal<OAuthAccessTokenResponse.OAuth2>()
                ?: return@get call.respond(HttpStatusCode.Unauthorized)
            val openid = creds.extraParameters["openid"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, "缺失 openid")
            val userInfoJson: String = cioClient.get("https://api.weixin.qq.com/sns/userinfo") {
                parameter("access_token", creds.accessToken)
                parameter("openid",        openid)
            }.bodyAsText()
            val token = authService.loginOrRegisterSocial("wechat", openid, userInfoJson)
            call.respond(mapOf("token" to token))
        }

        // 回调：QQ
        get("/auth/qq/callback") {
            val creds = call.principal<OAuthAccessTokenResponse.OAuth2>()
                ?: return@get call.respond(HttpStatusCode.Unauthorized)
            val meJson: String = cioClient.get("https://graph.qq.com/oauth2.0/me") {
                parameter("access_token", creds.accessToken)
            }.bodyAsText()
            val openid = """"openid"\s*:\s*"(.+?)"""".toRegex()
                .find(meJson)
                ?.groupValues
                ?.get(1)
                ?: return@get call.respond(HttpStatusCode.BadRequest, "缺失 openid")
            val userJson: String = cioClient.get("https://graph.qq.com/user/get_user_info") {
                parameter("access_token", creds.accessToken)
                parameter("oauth_consumer_key", environment.config.property("qq.clientId").getString())
                parameter("openid", openid)
            }.bodyAsText()
            val token = authService.loginOrRegisterSocial("qq", openid, userJson)
            call.respond(mapOf("token" to token))
        }

        // 回调：抖音
        get("/auth/douyin/callback") {
            val creds = call.principal<OAuthAccessTokenResponse.OAuth2>()
                ?: return@get call.respond(HttpStatusCode.Unauthorized)
            val openid = creds.extraParameters["open_id"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, "缺失 open_id")
            val userJson: String = cioClient.get("https://open.douyin.com/oauth/userinfo") {
                parameter("access_token", creds.accessToken)
            }.bodyAsText()
            val token = authService.loginOrRegisterSocial("douyin", openid, userJson)
            call.respond(mapOf("token" to token))
        }
    }
}


private fun ApplicationCall.redirectUrl(path: String): String {
    // `origin` 在安装了 ForwardedHeaders/XForwardedHeaders 插件时
    // 能反映出真实的外层 Host:Port，否则就是原始连接点
    val cp = request.origin

    return URLBuilder().apply {
        // 协议，http/https
        protocol = URLProtocol.createOrDefault(cp.scheme)

        // 用 “对外” 的 host:port
        host     = cp.serverHost   // 旧版 `host` 被弃用 → serverHost
        port     = cp.serverPort   // 旧版 `port` 被弃用 → serverPort

        // 或者固定某个域名： host = "api.example.com"
        encodedPath = path          // 比如 "/auth/wechat/callback"
    }.buildString()
}
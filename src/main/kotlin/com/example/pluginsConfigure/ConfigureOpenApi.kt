package com.example.pluginsConfigure

import io.github.smiley4.ktoropenapi.OpenApi
import io.github.smiley4.ktoropenapi.openApi
import io.github.smiley4.ktorswaggerui.routing.swaggerUI
import io.ktor.server.application.*
import io.ktor.server.routing.*

fun Application.configureApiDocs() {
    /** ① 全局 OpenAPI 信息 **/
    install(OpenApi) {
        info {
            title = "Open API"
            version = "1.0.1"
            description = "用户注册 / 登录 / 身份认证等接口"
        }
        server {
            url = "https://api.ratelsx.com"
            description = "调试"
        }
    }

    routing {
        // ③ 把生成的 JSON 暴露在 /openapi.json
        route("/openapi.json") {
            openApi()
        }
        // ③ 挂载 Swagger UI，指向 /openapi.json
        route("/swagger") {
            swaggerUI("/openapi.json")
        }
    }
}

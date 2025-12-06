package com.example.pluginsConfigure

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.plugins.statuspages.statusFile
import io.ktor.server.response.respondText

fun Application.configureStatusPages() {
    // 配置错误 HTML 响应文件
    install(StatusPages) {
        statusFile(HttpStatusCode.Unauthorized, filePattern = "error401.html")

        statusFile(HttpStatusCode.InternalServerError, filePattern = "error500.html")

        statusFile(HttpStatusCode.BadRequest, filePattern = "error400.html")

        statusFile(HttpStatusCode.PaymentRequired, filePattern = "error402.html")

        status(HttpStatusCode.InternalServerError) { call, status ->
            call.respondText(
                text = "Error ${status.value}: ${status.description}",
                status = status
            )
        }
    }
}
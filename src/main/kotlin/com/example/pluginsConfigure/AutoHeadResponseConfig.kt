package com.example.pluginsConfigure

import io.ktor.server.application.*
import io.ktor.server.plugins.autohead.*

fun Application.configureAutoHeadResponse() {
    // 自动处理HEAD请求
    install(AutoHeadResponse)
}

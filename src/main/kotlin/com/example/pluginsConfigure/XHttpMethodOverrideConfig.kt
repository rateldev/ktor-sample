package com.example.pluginsConfigure

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.methodoverride.XHttpMethodOverride

fun Application.configureXHttpMethodOverride() {
    install(XHttpMethodOverride) // 允许使用X-HTTP-Method-Override头字段来覆盖HTTP方法
}
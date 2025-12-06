package com.example.pluginsConfigure

import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.websocket.WebSockets
import io.ktor.server.websocket.pingPeriod
import io.ktor.server.websocket.timeout
import kotlinx.serialization.json.Json
import java.time.Duration

fun Application.configureWebSockets() {
    install(WebSockets) { // 配置WebSocket
        contentConverter = KotlinxWebsocketSerializationConverter(Json)
        maxFrameSize = Long.MAX_VALUE
        masking = false
    }
}
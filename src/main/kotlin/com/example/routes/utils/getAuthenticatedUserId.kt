package com.example.routes.utils

import com.example.models.transmissionModels.user.Role
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*

suspend fun ApplicationCall.getAuthenticatedUserId(requiredRoles: Set<Role>? = null): String? {
    val principal = this.principal<JWTPrincipal>()

    if (principal == null) {
        this.respond(HttpStatusCode.Forbidden, "你没有访问权限")
        return null
    }

    if (requiredRoles != null && requiredRoles.isNotEmpty()) {
        val userRoles = principal.getRoles()
        if (requiredRoles.intersect(userRoles).isEmpty()) {
            this.respond(HttpStatusCode.Forbidden, "你没有访问权限")
            return null
        }
    }

    return principal.payload.getClaim("userId").asString()
}

fun JWTPrincipal.getRoles(): Set<Role> {
    val rolesClaim = this.payload.getClaim("roles")
    if (rolesClaim.isMissing || rolesClaim.isNull) return emptySet()

    val roles = rolesClaim.asList(String::class.java)
    return roles.mapNotNull { runCatching { Role.valueOf(it) }.getOrNull() }.toSet()
}
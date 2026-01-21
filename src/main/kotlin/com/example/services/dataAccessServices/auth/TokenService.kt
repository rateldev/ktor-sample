package com.example.services.dataAccessServices.auth

import IRefreshTokenRepository
import com.example.repositories.auth.interfaces.IUserRepository
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.JWTVerificationException
import com.auth0.jwt.interfaces.JWTVerifier
import com.example.models.transmissionModels.auth.tokens.RefreshToken
import com.example.models.transmissionModels.auth.tokens.TokenResult
import com.example.models.transmissionModels.user.User
import com.example.services.dataAccessServices.auth.interfaces.ITokenService
import java.util.*

class TokenService(
    private val secret: String,
    private val issuer: String,
    private val accessTokenValidityMs: Long,
    private val refreshTokenValidityMs: Long,
    private val userRepository: IUserRepository,
    private val refreshTokenRepo: IRefreshTokenRepository
) : ITokenService {

    private val algorithm: Algorithm = Algorithm.HMAC256(secret)

    private val verifier: JWTVerifier = JWT.require(algorithm)
        .withIssuer(issuer)
        .build()

    override fun generateToken(user: User): TokenResult {
        val issuedAt = System.currentTimeMillis()
        val expiresAt = issuedAt + accessTokenValidityMs

        val token = JWT.create()
            .withSubject("Authentication")
            .withIssuer(issuer)
            .withClaim("userId", user.userId)
            .withArrayClaim("roles", arrayOf(user.role.name))
            .withIssuedAt(Date(issuedAt))
            .withExpiresAt(Date(expiresAt))
            .sign(algorithm)

        return TokenResult(
            token = token,
            issuedAt = issuedAt / 1000,
            expiresAt = expiresAt / 1000
        )
    }


    override fun generateRefreshToken(user: User): RefreshToken {
        return refreshTokenRepo.generate(user)
    }


    override fun verifyToken(token: String): Boolean {
        return try {
            val jwt = verifier.verify(token)
            jwt.expiresAt.after(Date())
        } catch (_: JWTVerificationException) {
            false
        }
    }

    override fun verifyRefreshToken(token: String): Boolean {
        return refreshTokenRepo.validate(token)
    }


    override fun refreshAccessToken(refreshToken: String): TokenResult? {
        if (!verifyRefreshToken(refreshToken)) return null

        val stored = refreshTokenRepo.find(refreshToken) ?: return null
        val user = userRepository.findUserById(stored.userId) ?: return null

        // 安全策略：旧的刷新令牌失效（单次使用），生成新令牌链
        refreshTokenRepo.delete(refreshToken)
        refreshTokenRepo.generate(user)

        return generateToken(user)
    }

    override fun revokeAllRefreshTokensForUser(userId: String): Boolean {
        return refreshTokenRepo.deleteByUserId(userId)
    }
}
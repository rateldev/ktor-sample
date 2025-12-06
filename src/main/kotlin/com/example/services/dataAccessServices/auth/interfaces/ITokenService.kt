package com.example.services.dataAccessServices.auth.interfaces

import com.example.models.transmissionModels.auth.tokens.RefreshToken
import com.example.models.transmissionModels.auth.tokens.TokenResult
import com.example.models.transmissionModels.user.User

interface ITokenService {
    /**
     * 为指定用户生成新的认证令牌
     *
     * @param user 用户对象
     * @return 生成的令牌
     */
    fun generateToken(user: User): TokenResult

    /**
     * 生成新的 Refresh Token（并持久化）
     */
    fun generateRefreshToken(user: User): RefreshToken

    /**
     * 验证给定的令牌的有效性
     *
     * @param token 令牌
     * @return 令牌是否有效
     */
    fun verifyToken(token: String): Boolean

    /**
     * 验证 Refresh Token 是否有效
     */
    fun verifyRefreshToken(token: String): Boolean

    /**
     * 给定一个合法的 Refresh Token，返回新的 Access Token
     */
    fun refreshAccessToken(refreshToken: String): TokenResult?

    /** 删除指定用户的所有刷新令牌（用于注销） */
    fun revokeAllRefreshTokensForUser(userId: String): Boolean
}
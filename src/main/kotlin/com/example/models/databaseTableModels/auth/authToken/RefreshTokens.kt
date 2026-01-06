package com.example.models.databaseTableModels.auth.authToken

import com.example.models.databaseTableModels.auth.authToken.RefreshTokens.expiryDate
import com.example.models.databaseTableModels.auth.authToken.RefreshTokens.issuedAt
import com.example.models.databaseTableModels.auth.authToken.RefreshTokens.token
import com.example.models.databaseTableModels.auth.authToken.RefreshTokens.tokenId
import com.example.models.databaseTableModels.auth.authToken.RefreshTokens.userId
import com.example.models.databaseTableModels.common.Users
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * 刷新Token
 * @param tokenId 令牌ID
 * @param userId 用户id
 * @param token 令牌
 * @param expiryDate 到期时间
 * @param issuedAt 创建时间
 */
object RefreshTokens : Table("RefreshTokens") {
    val tokenId = varchar("tokenId", 50)
    val userId = varchar("userId", 50).references(Users.userId)
    val token = varchar("token", 255).uniqueIndex() // 假设每个令牌都是唯一的
    val expiryDate = datetime("expiryDate")
    val issuedAt = datetime("issuedAt")

    override val primaryKey = PrimaryKey(tokenId, name = "PK_RefreshToken_ID") // 将令牌作为主键
}
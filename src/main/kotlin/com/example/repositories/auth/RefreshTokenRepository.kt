import com.example.models.databaseTableModels.auth.authToken.RefreshTokens
import com.example.models.transmissionModels.auth.tokens.RefreshToken
import com.example.models.transmissionModels.user.User
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.lessEq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.util.*

class RefreshTokenRepository : IRefreshTokenRepository {

    override fun save(refreshToken: RefreshToken): Boolean {
        return try {
            transaction {
                RefreshTokens.insert {
                    it[tokenId]     = UUID.randomUUID().toString()
                    it[userId]      = refreshToken.userId
                    it[token]       = refreshToken.token
                    it[issuedAt]    = refreshToken.createdAt
                    it[expiryDate]  = refreshToken.expiresAt
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    override fun find(token: String): RefreshToken? {
        return transaction {
            RefreshTokens.selectAll().where { RefreshTokens.token eq token }
                .mapNotNull {
                    RefreshToken(
                        userId    = it[RefreshTokens.userId],
                        token     = it[RefreshTokens.token],
                        createdAt = it[RefreshTokens.issuedAt],
                        expiresAt = it[RefreshTokens.expiryDate]
                    )
                }.singleOrNull()
        }
    }

    override fun delete(token: String): Boolean {
        return transaction {
            RefreshTokens.deleteWhere { RefreshTokens.token eq token } > 0
        }
    }

    override fun deleteExpired(): Boolean {
        return transaction {
            RefreshTokens.deleteWhere { expiryDate lessEq LocalDateTime.now() } > 0
        }
    }

    override fun deleteByUserId(userId: String): Boolean {
        return transaction {
            RefreshTokens.deleteWhere { RefreshTokens.userId eq userId } > 0
        }
    }

    override fun validate(token: String): Boolean {
        return find(token)?.expiresAt?.isAfter(LocalDateTime.now()) ?: false
    }

    override fun generate(user: User): RefreshToken {
        val issuedAt  = LocalDateTime.now()
        val expiresAt = issuedAt.plusDays(30)
        val token     = UUID.randomUUID().toString()

        val refresh = RefreshToken(
            userId    = user.userId,
            token     = token,
            createdAt = issuedAt,
            expiresAt = expiresAt
        )

        save(refresh)
        return refresh
    }

    override fun deleteExpiredTokens(): Boolean {
        val now = LocalDateTime.now()
        return transaction {
            RefreshTokens.deleteWhere { RefreshTokens.expiryDate lessEq now } > 0
        }
    }
}

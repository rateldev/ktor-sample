import com.example.models.transmissionModels.auth.tokens.RefreshToken
import com.example.models.transmissionModels.user.User

interface IRefreshTokenRepository {
    fun save(refreshToken: RefreshToken): Boolean
    fun find(token: String): RefreshToken?
    fun delete(token: String): Boolean
    fun deleteExpired(): Boolean
    fun deleteByUserId(userId: String): Boolean
    fun generate(user: User): RefreshToken
    fun validate(token: String): Boolean
    fun deleteExpiredTokens(): Boolean
}

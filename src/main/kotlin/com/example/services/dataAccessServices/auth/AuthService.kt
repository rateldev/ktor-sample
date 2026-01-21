package com.example.services.dataAccessServices.auth

import com.example.repositories.auth.interfaces.IUserRepository
import at.favre.lib.crypto.bcrypt.BCrypt
import com.example.models.transmissionModels.auth.requests.*
import com.example.models.transmissionModels.auth.responses.LoginResponse
import com.example.models.transmissionModels.auth.responses.RegistrationResponse
import com.example.models.transmissionModels.auth.responses.SendCodeResponse
import com.example.models.transmissionModels.auth.verificationCodes.VerificationType
import com.example.models.transmissionModels.user.Role
import com.example.models.transmissionModels.user.SocialUserInfo
import com.example.models.transmissionModels.user.User
import com.example.repositories.auth.interfaces.IVerificationCodeRepository
import com.example.services.dataAccessServices.auth.interfaces.IAuthService
import com.example.services.dataAccessServices.auth.interfaces.ITokenService
import com.example.services.thirdPartyProviderServices.AliyunEmailService
import com.example.services.thirdPartyProviderServices.AliyunSmsService
import com.example.utils.etc.hashPassword
import java.time.LocalDateTime
import java.util.*

class AuthService(
    private val tokenService: ITokenService, // 注入TokenService
    private val userRepository: IUserRepository,
    private val verificationCodeRepository: IVerificationCodeRepository,
    private val refreshTokenService: ITokenService,
) : IAuthService {

    override fun registerUser(registrationRequest: RegistrationRequest): RegistrationResponse {
        if (registrationRequest.email.isNullOrEmpty() && registrationRequest.phone.isNullOrEmpty()) {
            throw IllegalArgumentException("邮箱或手机号至少需要一个")
        }

        // 验证提供的邮箱或手机号格式
        if (!registrationRequest.email.isNullOrEmpty() && !registrationRequest.email.isEmail()) {
            throw IllegalArgumentException("无效的邮箱格式")
        }
        if (!registrationRequest.phone.isNullOrEmpty() && !registrationRequest.phone.isPhoneNumber()) {
            throw IllegalArgumentException("无效的手机号格式")
        }

        // 检查重复的邮箱或手机号
        if (userRepository.checkDuplicateEmailOrPhone(registrationRequest.email, registrationRequest.phone)) {
            throw IllegalArgumentException("邮箱或手机号已被使用")
        }

        // 根据提供的信息，判断是通过哪种方式注册的，并据此设置验证状态
        val isEmailVerified = !registrationRequest.email.isNullOrEmpty()
        val isPhoneVerified = !registrationRequest.phone.isNullOrEmpty()

        // 密码加密处理
        val passwordHash = hashPassword(registrationRequest.password)

        // 创建用户对象，未提供的字段可以设置为null或默认值
        val newUser = User(
            userId = UUID.randomUUID().toString(), // 随机生成或其他方式
            username = "User${System.currentTimeMillis()}", // 或让用户稍后设置
            email = registrationRequest.email,
            phone = registrationRequest.phone,
            passwordHash = passwordHash,
            avatarUrl = null,
            bio = null,
            registerDate = LocalDateTime.now(),
            isEmailVerified = isEmailVerified,
            isPhoneVerified = isPhoneVerified,
            role = registrationRequest.role // 设置角色
        )

        userRepository.createUser(newUser)

        // 生成JWT令牌
        val tokenResult = tokenService.generateToken(newUser)
        val refreshResult = refreshTokenService.generateRefreshToken(newUser)

        return RegistrationResponse(
            success = true,
            message = "注册成功",
            userId = newUser.userId,
            token = tokenResult.token,
            refreshToken = refreshResult.token,
            issuedAt = tokenResult.issuedAt,
            expiresIn = tokenResult.expiresAt,
            verificationRequired = !(isEmailVerified || isPhoneVerified)
        )
    }

    override fun sendVerificationCode(identifier: String, transData: SendCodeRequest): SendCodeResponse {
        val type = when(transData.operation) {
            "phone_register" -> VerificationType.PHONE_REGISTER
            "phone_login" -> VerificationType.PHONE_LOGIN
            "reset_password" -> VerificationType.RESET_PASSWORD
            "email_register" -> VerificationType.EMAIL_REGISTER
            "email_login" -> VerificationType.EMAIL_LOGIN
            "bind_email" -> VerificationType.BIND_EMAIL
            "bind_phone" -> VerificationType.BIND_PHONE
            else -> throw IllegalArgumentException("无效的操作类型")
        }

        // 根据identifier的类型决定调用短信服务还是邮件服务
        return if (identifier.isPhoneNumber()) {
            // 调用短信服务发送验证码
            val smsService = AliyunSmsService()
            smsService.generateAndSendAndSaveVerification(identifier, type) // 假设sendSMS返回SendCodeResponse对象
        } else if (identifier.isEmail()) {
            // 调用邮件服务发送验证码
            val emailService = AliyunEmailService()
            emailService.sendEmailViaAliyun(identifier, type) // 假设sendEmailViaAliyun返回SendCodeResponse对象
        } else {
            // 如果既不是电话号码也不是电子邮件地址，抛出异常或返回错误响应
            SendCodeResponse(
                success = false,
                message = "无效的邮箱地址或手机号码"
            )
        }
    }

    override fun loginWithPassword(identifier: String, password: String): LoginResponse {
        val user = userRepository.findUserByEmailOrPhone(identifier) ?: return LoginResponse(
            success = false,
            token = null,
            refreshToken = null,
            errorMessage = "用户名或密码错误"
        )

        if (!verifyPassword(password, user.passwordHash)) {
            return LoginResponse(
                success = false,
                token = null,
                refreshToken = null,
                errorMessage = "用户名或密码错误"
            )
        }

        val tokenResult = tokenService.generateToken(user)
        val refreshToken = refreshTokenService.generateRefreshToken(user)

        // notificationService.notifyLoginSuccess(user.userId)

        return LoginResponse(
            success = true,
            token = tokenResult.token,
            refreshToken = refreshToken.token,
            errorMessage = null,
            issuedAt = tokenResult.issuedAt,
            expiresIn = tokenResult.expiresAt
        )
    }

    override fun loginWithVerificationCode(identifier: String): LoginResponse {
        // 查找用户
        val user = userRepository.findUserByEmailOrPhone(identifier)
            ?: return LoginResponse(success = false, token = null, refreshToken = null, errorMessage = "用户不存在")

        // 生成 JWT 令牌
        val tokenResult = tokenService.generateToken(user)
        val refreshToken = refreshTokenService.generateRefreshToken(user)

        // 删除过期验证码（可选）
        verificationCodeRepository.deleteExpiredVerificationCodes()

        return LoginResponse(
            success = true,
            token = tokenResult.token,
            refreshToken = refreshToken.token,
            errorMessage = null,
            issuedAt = tokenResult.issuedAt,
            expiresIn = tokenResult.expiresAt
        )
    }

    override fun verifyAndMarkCodeAsUsed(identifier: String, code: String): Boolean {
        return verificationCodeRepository.verifyAndMarkCodeAsUsed(identifier, code)
    }

    override fun refreshToken(refreshToken: String): LoginResponse {
        val tokenResult = tokenService.refreshAccessToken(refreshToken)
            ?: return LoginResponse(
                success = false,
                token = null,
                refreshToken = null,
                errorMessage = "令牌无效或用户不存在"
            )

        return LoginResponse(
            success = true,
            token = tokenResult.token,
            refreshToken = tokenResult.token, // 此处若需要新 Refresh Token，可扩展 TokenResult
            issuedAt = tokenResult.issuedAt,
            expiresIn = tokenResult.expiresAt,
            errorMessage = null
        )
    }

    override fun verifyCode(identifier: String, code: String): Boolean {
        // 使用IVerificationCodeRepository的方法来验证验证码
        return verificationCodeRepository.verifyCode(identifier, code)
    }

    override fun resetPassword(identifier: String, newPassword: String): Boolean {
        val newPasswordHash = BCrypt.withDefaults().hashToString(12, newPassword.toCharArray())

        val user = userRepository.findUserByEmailOrPhone(identifier)
            ?: return false // 未找到用户，返回失败

        val result = userRepository.resetUserPassword(user.userId, newPasswordHash)
        return result
    }

    override fun logout(userId: String): Boolean {
        return try {
            tokenService.revokeAllRefreshTokensForUser(userId)
        } catch (e: Exception) {
            println("登出操作失败: ${e.localizedMessage}")
            false
        }
    }


    override fun bindPhone(userId: String, newPhone: String, oldPhoneVerificationCode: String?): Boolean {
        val user = userRepository.findUserById(userId)
            ?: throw IllegalArgumentException("用户不存在")

        // 检查新手机号是否已被使用
        if (userRepository.checkDuplicateEmailOrPhone(null, newPhone)) {
            throw IllegalArgumentException("该手机号已被使用")
        }

        // 验证旧手机号的验证码（如果有旧手机号）
        user.phone?.let { oldPhone ->
            if (oldPhoneVerificationCode == null || !verificationCodeRepository.verifyCode(oldPhone, oldPhoneVerificationCode)) {
                throw IllegalArgumentException("旧手机号验证码错误或已过期")
            }
        }

        // 更新手机号
        return userRepository.updateUserPhone(userId, newPhone)
    }

    override fun bindEmail(userId: String, newEmail: String, oldEmailVerificationCode: String?): Boolean {
        val user = userRepository.findUserById(userId)
            ?: throw IllegalArgumentException("用户不存在")

        // 检查新邮箱是否已被使用
        if (userRepository.checkDuplicateEmailOrPhone(newEmail, null)) {
            throw IllegalArgumentException("该邮箱已被使用")
        }

        // 验证旧邮箱的验证码（如果有旧邮箱）
        user.email?.let { oldEmail ->
            if (oldEmailVerificationCode == null || !verificationCodeRepository.verifyCode(oldEmail, oldEmailVerificationCode)) {
                throw IllegalArgumentException("旧邮箱验证码无效")
            }
        }

        // 更新邮箱
        return userRepository.updateUserEmail(userId, newEmail)
    }

    override fun addAccount(request: AddAccountRequest, currentUserRole: Role): Boolean {
        // 仅允许超级管理员添加用户
        if (currentUserRole != Role.SUPER_ADMIN) {
            throw IllegalArgumentException("权限不足，无法添加用户")
        }

        // 检查邮箱或手机号是否已被使用
        if (userRepository.checkDuplicateEmailOrPhone(request.email, request.phone)) {
            throw IllegalArgumentException("邮箱或手机号已被使用")
        }

        val newUser = User(
            userId = generateUUID(),
            username = request.username,
            email = request.email,
            phone = request.phone,
            passwordHash = hashPassword(request.password),
            avatarUrl = null,
            bio = null,
            registerDate = LocalDateTime.now(),
            isEmailVerified = false,
            isPhoneVerified = false,
            role = request.role
        )

        return userRepository.createUserAndReturnUser(newUser)
    }

    override fun loginOrRegisterSocial(
        provider: String,
        socialId: String,
        rawJson: String
    ): LoginResponse {
        return try {
            val user = userRepository.findBySocial(provider, socialId) ?: run {
                val info = parseSocialInfo(provider, rawJson)

                // 构建默认邮箱（某些平台不提供邮箱）
                val pseudoEmail = info.openId + "@${provider}.auth"

                userRepository.createSocialUser(
                    provider = provider,
                    socialId = socialId,
                    nickname = info.nickname,
                    avatarUrl = info.avatarUrl,
                    email = pseudoEmail
                )
            }

            val accessResult = tokenService.generateToken(user)
            val refreshModel = tokenService.generateRefreshToken(user)

            LoginResponse(
                success = true,
                token = accessResult.token,
                refreshToken = refreshModel.token,
                issuedAt = accessResult.issuedAt,
                expiresIn = accessResult.expiresAt,
                errorMessage = null
            )
        } catch (e: Exception) {
            LoginResponse(
                success = false,
                token = null,
                refreshToken = null,
                issuedAt = null,
                expiresIn = null,
                errorMessage = e.localizedMessage
            )
        }
    }


    private fun parseSocialInfo(provider: String, rawJson: String): SocialUserInfo {
        return when (provider.lowercase()) {
            "wechat" -> {
                val openId = """"openid"\s*:\s*"(.+?)"""".toRegex().find(rawJson)?.groupValues?.get(1)
                    ?: throw IllegalArgumentException("缺失 openid")
                val nickname = """"nickname"\s*:\s*"(.+?)"""".toRegex().find(rawJson)?.groupValues?.get(1)
                val avatarUrl = """"headimgurl"\s*:\s*"(.+?)"""".toRegex().find(rawJson)?.groupValues?.get(1)
                SocialUserInfo(openId, nickname, avatarUrl, provider)
            }
            "qq" -> {
                val openId = """"openid"\s*:\s*"(.+?)"""".toRegex().find(rawJson)?.groupValues?.get(1)
                    ?: throw IllegalArgumentException("缺失 openid")
                val nickname = """"nickname"\s*:\s*"(.+?)"""".toRegex().find(rawJson)?.groupValues?.get(1)
                val avatarUrl = """"figureurl_qq_1"\s*:\s*"(.+?)"""".toRegex().find(rawJson)?.groupValues?.get(1)
                SocialUserInfo(openId, nickname, avatarUrl, provider)
            }
            "douyin" -> {
                val openId = """"open_id"\s*:\s*"(.+?)"""".toRegex().find(rawJson)?.groupValues?.get(1)
                    ?: throw IllegalArgumentException("缺失 open_id")
                val nickname = """"nickname"\s*:\s*"(.+?)"""".toRegex().find(rawJson)?.groupValues?.get(1)
                val avatarUrl = """"avatar"\s*:\s*"(.+?)"""".toRegex().find(rawJson)?.groupValues?.get(1)
                SocialUserInfo(openId, nickname, avatarUrl, provider)
            }
            else -> throw IllegalArgumentException("不支持的授权平台类型: $provider")
        }
    }



    private fun String.isPhoneNumber(): Boolean {
        val regex = Regex("""^\d{11}$""")
        return regex.matches(this)
    }

    private fun String.isEmail(): Boolean {
        val regex = Regex("""^[^@]+@[^@]+\.[^@]+$""")
        return regex.matches(this)
    }

    private fun generateUUID(): String {
        return UUID.randomUUID().toString()
    }

    private fun verifyPassword(password: String, hashedPassword: String): Boolean {
        val result = BCrypt.verifyer().verify(password.toCharArray(), hashedPassword)
        return result.verified
    }
}
package com.example.services.thirdPartyProviderServices

import com.aliyuncs.DefaultAcsClient
import com.aliyuncs.IAcsClient
import com.aliyuncs.dm.model.v20151123.SingleSendMailRequest
import com.aliyuncs.exceptions.ClientException
import com.aliyuncs.exceptions.ServerException
import com.aliyuncs.profile.DefaultProfile
import com.example.models.transmissionModels.auth.verificationCodes.VerificationType
import com.example.models.transmissionModels.auth.responses.SendCodeResponse
import com.example.repositories.auth.VerificationCodeRepository
import com.example.utils.etc.Env
import java.util.concurrent.ThreadLocalRandom

class AliyunEmailService {
    val regionId = Env.get("ALIYUN_EMAIL_REGION_ID")
    val accessKeyId = Env.get("ALIYUN_EMAIL_ACCESS_KEY_ID")
    val secret = Env.get("ALIYUN_EMAIL_SECRET")
    val fromAddress = Env.get("ALIYUN_EMAIL_FROM_ADDRESS")
    val subject = Env.get("ALIYUN_EMAIL_SUBJECT")

    private val verificationCode = VerificationCodeRepository()

    private fun generateRandomCode(): String {
        return (1..6).joinToString("") { ThreadLocalRandom.current().nextInt(0, 10).toString() }
    }

    fun sendEmailViaAliyun(emailAddress: String, type: VerificationType): SendCodeResponse {
        val code = generateRandomCode()
        val content = """【Qing Yun】
            |您本次的 Qing Yun 验证代码为 $code，该验证码5分钟内有效。
            |祝您在 QingYun 世界中体验愉快！""".trimMargin()

        return try {
            val profile = DefaultProfile.getProfile(regionId, accessKeyId, secret)
            val client: IAcsClient = DefaultAcsClient(profile)

            val request = SingleSendMailRequest().apply {
                accountName = fromAddress
                toAddress = emailAddress
                subject = this@AliyunEmailService.subject
                htmlBody = content
                addressType = 1
                replyToAddress = true // 开启回信地址功能
                replyAddress = "1615908@qq.com"
            }

            // 保存验证码到仓库
            verificationCode.saveVerificationCode(code, emailAddress, 5, type)

            client.getAcsResponse(request)

            SendCodeResponse(success = true, message = "邮件发送成功")
        } catch (e: Exception) {
            when (e) {
                is ClientException -> {
                    e.printStackTrace()
                    SendCodeResponse(success = false, message = "客户端错误：${e.message}", errorCode = e.errCode)
                }
                is ServerException -> {
                    e.printStackTrace()
                    SendCodeResponse(success = false, message = "服务器错误：${e.message}", errorCode = e.errCode)
                }
                else -> {
                    e.printStackTrace()
                    SendCodeResponse(success = false, message = "邮件发送失败，错误：${e.message}", errorCode = "UnknownError")
                }
            }
        }
    }
}

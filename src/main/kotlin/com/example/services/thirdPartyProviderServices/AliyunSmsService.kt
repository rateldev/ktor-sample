package com.example.services.thirdPartyProviderServices

import com.aliyuncs.DefaultAcsClient
import com.aliyuncs.IAcsClient
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest
import com.aliyuncs.exceptions.ClientException
import com.aliyuncs.exceptions.ServerException
import com.aliyuncs.profile.DefaultProfile
import com.example.models.transmissionModels.auth.verificationCodes.VerificationType
import com.example.models.transmissionModels.auth.responses.SendCodeResponse
import com.example.repositories.auth.VerificationCodeRepository
import com.example.utils.etc.Env
import java.util.concurrent.ThreadLocalRandom

class AliyunSmsService {
    val regionId = Env.get("ALIYUN_SMS_REGION_ID")
    val accessKeyId = Env.get("ALIYUN_SMS_ACCESS_KEY_ID")
    val accessKeySecret = Env.get("ALIYUN_SMS_ACCESS_KEY_SECRET")
    val signName = Env.get("ALIYUN_SMS_SIGN_NAME")
    val templateCode = Env.get("ALIYUN_SMS_TEMPLATE_CODE")

    private val verificationCode = VerificationCodeRepository()

    private fun generateRandomCode(): String {
        return (1..6).joinToString("") { ThreadLocalRandom.current().nextInt(0, 10).toString() }
    }

    fun generateAndSendAndSaveVerification(phoneNumber: String, type: VerificationType): SendCodeResponse {
        val code = generateRandomCode()
        val templateParam = "{\"code\":\"$code\"}"
        val profile = DefaultProfile.getProfile(regionId, accessKeyId, accessKeySecret)
        val client: IAcsClient = DefaultAcsClient(profile)

        val request = SendSmsRequest().apply {
            this.phoneNumbers = phoneNumber
            this.signName = this@AliyunSmsService.signName
            this.templateCode = this@AliyunSmsService.templateCode
            this.templateParam = templateParam
        }

        verificationCode.saveVerificationCode(code, phoneNumber, 5, type)

        return try {
            val response = client.getAcsResponse(request)
            if (response.code == "OK") {
                SendCodeResponse(success = true, message = "验证码发送成功")
            } else {
                SendCodeResponse(success = false, message = "短信发送失败: ${response.message}", errorCode = response.code)
            }
        } catch (e: ClientException) {
            e.printStackTrace()
            SendCodeResponse(success = false, message = "客户端错误", errorCode = e.errCode)
        } catch (e: ServerException) {
            e.printStackTrace()
            SendCodeResponse(success = false, message = "服务器错误", errorCode = e.errCode)
        } catch (e: Exception) {
            e.printStackTrace()
            SendCodeResponse(success = false, message = "未知错误", errorCode = "UnknownError")
        }
    }
}

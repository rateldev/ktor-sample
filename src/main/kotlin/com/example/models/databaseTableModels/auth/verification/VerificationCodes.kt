package com.example.models.databaseTableModels.auth.verification

import com.example.models.databaseTableModels.auth.verification.VerificationCodes.code
import com.example.models.databaseTableModels.auth.verification.VerificationCodes.expiryDate
import com.example.models.databaseTableModels.auth.verification.VerificationCodes.isUsed
import com.example.models.databaseTableModels.auth.verification.VerificationCodes.target
import com.example.models.databaseTableModels.auth.verification.VerificationCodes.type
import com.example.models.transmissionModels.auth.verificationCodes.VerificationType
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.javatime.timestamp

// 假设每个验证码都是唯一的，我们可以使用自增的主键

/**
 * 验证码
 * @param code 验证码
 * @param target 创建者
 * @param type 验证码类型
 * @param expiryDate 到期时间
 * @param isUsed 是否使用
 */
object VerificationCodes : IntIdTable() {
    val code = varchar("code", 255)
    val target = varchar("target", 255)
    val expiryDate = timestamp("expiryDate") // 使用timestamp存储Instant类型
    val type = enumerationByName("type", 50, VerificationType::class)
    val isUsed = bool("isUsed").default(false) // 假设添加了这个字段
}
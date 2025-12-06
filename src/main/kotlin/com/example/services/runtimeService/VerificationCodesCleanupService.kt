package com.example.services.runtimeService

import com.example.repositories.auth.interfaces.IVerificationCodeRepository
import kotlinx.coroutines.*

class VerificationCodesCleanupService(private val repository: IVerificationCodeRepository) {
    private val job = Job()
    private val scope = CoroutineScope(job + Dispatchers.Default)

    fun startCleanupJob() = scope.launch {
        while (isActive) {
            try {
                if (repository.deleteExpiredVerificationCodes()) {
                    println("成功删除过期或已使用的验证码。")
                } else {
                    println("没有需要删除的过期或已使用的验证码。")
                }
            } catch (e: Exception) {
                println("清理过程中发生错误: ${e.message}")
            }
            delay(5 * 60 * 1000L) // 每5分钟检查一次
        }
    }

    fun stopCleanupJob() {
        job.cancel()
    }
}
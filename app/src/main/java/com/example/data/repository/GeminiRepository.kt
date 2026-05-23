package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.api.ContentPart
import com.example.data.api.GeminiRequest
import com.example.data.api.RetrofitClient
import com.example.data.api.TextPart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiRepository {

    suspend fun generateGoutAdvice(prompt: String, systemInstruction: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e("GeminiRepository", "Gemini API key is not configured.")
            return@withContext "Lưu ý: Chưa cấu hình GEMINI_API_KEY hoặc API Key chưa hợp lệ. Bạn hãy cấu hình khoá API trong bảng điều khiển Secrets của AI Studio để kích hoạt tính năng AI tư vấn."
        }

        val request = GeminiRequest(
            contents = listOf(ContentPart(parts = listOf(TextPart(text = prompt)))),
            systemInstruction = ContentPart(parts = listOf(TextPart(text = systemInstruction)))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val resultText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            resultText ?: "Không tìm thấy nội dung phản hồi từ AI."
        } catch (e: Exception) {
            Log.e("GeminiRepository", "Error generating advice: ${e.message}", e)
            "Đã xảy ra lỗi khi kết nối với AI: ${e.localizedMessage}. Vui lòng thử lại sau."
        }
    }
}

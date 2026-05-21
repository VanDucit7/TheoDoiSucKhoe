package com.example.data.remote

import com.example.BuildConfig
import com.example.domain.model.DailyProgress
import com.example.domain.model.HeartRateLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HealthAdvisorService {
    suspend fun getHealthAdvice(
        progress: DailyProgress,
        heartRates: List<HeartRateLog>
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }
        
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Chưa cấu hình API Key. Vui lòng cấu hình GEMINI_API_KEY trong bảng điều khiển Secrets của AI Studio."
        }

        val avgBpm = if (heartRates.isNotEmpty()) {
            heartRates.map { it.bpm }.average().toInt()
        } else {
            0
        }
        val minBpm = if (heartRates.isNotEmpty()) heartRates.minOf { it.bpm } else 0
        val maxBpm = if (heartRates.isNotEmpty()) heartRates.maxOf { it.bpm } else 0

        val sleepHours = progress.sleepMinutes / 60
        val sleepMins = progress.sleepMinutes % 60
        val sleepText = if (progress.sleepMinutes > 0) "${sleepHours}g ${sleepMins}p" else "Chưa ghi nhận"

        val prompt = """
            Dưới vai trò là một chuyên gia tư vấn sức khỏe thông minh bằng tiếng Việt, hãy phân tích nhanh chỉ số sức khỏe ngày hôm nay của tôi:
            - Nước uống: ${progress.waterMl} ml / 2000 ml (Mục tiêu)
            - Bước chân: ${progress.steps} bước / 10000 bước (Mục tiêu)
            - Giấc ngủ: $sleepText / 480 phút (~8g)
            - Cân nặng: ${if (progress.weightKg > 0.0) "${progress.weightKg} kg" else "Chưa ghi nhận"}
            - Nhịp tim: ${if (avgBpm > 0) "Trung bình: $avgBpm bpm (Thấp nhất: $minBpm, Cao nhất: $maxBpm)" else "Chưa có dữ liệu"}
            
            Hãy đưa ra phản hồi:
            1. Tóm tắt ngắn gọn trạng thái hiện tại (Đạt bao nhiêu % mục tiêu, có tốt không).
            2. Nhận xét nhịp tim (nếu có đo).
            3. Ba hành động thiết thực tiếp theo phù hợp nhất dựa trên chỉ số hôm nay.
            
            Phản hồi bằng tiếng Việt ngắn gọn, súc tích, mang tính động viên cao, sử dụng gạch đầu dòng rõ ràng, tránh hiển thị biệt ngữ kỹ thuật rườm rà.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = "Bạn là chuyên viên chăm sóc sức khỏe thông minh cá nhân của người dùng. Hãy viết bằng tiếng Việt tự nhiên, ấm áp, hữu ích.")))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Không nhận được phản hồi từ AI. Hãy thử lại."
        } catch (e: Exception) {
            "Lỗi kết nối AI: ${e.localizedMessage ?: "Cổng dịch vụ đang bận"}"
        }
    }
}

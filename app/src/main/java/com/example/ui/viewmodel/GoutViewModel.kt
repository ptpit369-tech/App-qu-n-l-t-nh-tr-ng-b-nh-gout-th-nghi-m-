package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.GoutFlareEntry
import com.example.data.model.UricAcidEntry
import com.example.data.model.WaterLog
import com.example.data.repository.GeminiRepository
import com.example.data.repository.GoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class GoutViewModel(
    private val goutRepository: GoutRepository,
    private val geminiRepository: GeminiRepository
) : ViewModel() {

    // --- Local DB Flows ---
    val uricAcidEntries: StateFlow<List<UricAcidEntry>> = goutRepository.uricAcidEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val goutFlareEntries: StateFlow<List<GoutFlareEntry>> = goutRepository.goutFlareEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val waterLogs: StateFlow<List<WaterLog>> = goutRepository.waterLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Derived Statistics ---
    val todayWaterMl: StateFlow<Int> = waterLogs
        .combine(uricAcidEntries) { logs, _ ->
            val todayStart = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            logs.filter { it.timestamp >= todayStart }.sumOf { it.amountMl }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val averageUricAcid: StateFlow<Double> = uricAcidEntries
        .combine(waterLogs) { entries, _ ->
            if (entries.isEmpty()) 0.0
            else entries.map { it.levelMgDl }.average()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    // --- AI Foods Consultation State ---
    private val _aiFoodQuery = MutableStateFlow("")
    val aiFoodQuery = _aiFoodQuery.asStateFlow()

    private val _aiOutput = MutableStateFlow<String?>(null)
    val aiOutput = _aiOutput.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading = _aiLoading.asStateFlow()

    // --- Actions ---
    fun addUricAcid(level: Double, notes: String) {
        viewModelScope.launch {
            goutRepository.insertUricAcid(UricAcidEntry(levelMgDl = level, notes = notes))
        }
    }

    fun deleteUricAcid(entry: UricAcidEntry) {
        viewModelScope.launch {
            goutRepository.deleteUricAcid(entry)
        }
    }

    fun addGoutFlare(painLevel: Int, jointLocation: String, triggers: String, notes: String) {
        viewModelScope.launch {
            goutRepository.insertGoutFlare(
                GoutFlareEntry(
                    painLevel = painLevel,
                    jointLocation = jointLocation,
                    triggers = triggers,
                    notes = notes,
                    isCompleted = false
                )
            )
        }
    }

    fun completeGoutFlare(entry: GoutFlareEntry) {
        viewModelScope.launch {
            goutRepository.insertGoutFlare(entry.copy(isCompleted = true))
        }
    }

    fun deleteGoutFlare(entry: GoutFlareEntry) {
        viewModelScope.launch {
            goutRepository.deleteGoutFlare(entry)
        }
    }

    fun addWaterLog(ml: Int) {
        viewModelScope.launch {
            goutRepository.insertWaterLog(WaterLog(amountMl = ml))
        }
    }

    fun deleteWaterLog(log: WaterLog) {
        viewModelScope.launch {
            goutRepository.deleteWaterLog(log)
        }
    }

    fun updateFoodQuery(query: String) {
        _aiFoodQuery.value = query
    }

    fun checkFoodPurine(foodName: String) {
        if (foodName.isBlank()) return
        _aiLoading.value = true
        _aiOutput.value = null
        _aiFoodQuery.value = foodName

        val p = foodName.trim()
        val systemInstruction = """
            Bạn là một bác sĩ dinh dưỡng chuyên khoa về bệnh gout (bệnh thống phong) tại Việt Nam. 
            Nhiệm vụ của bạn là nhận dạng và phân tích hàm lượng Purin trong thực phẩm người dùng cung cấp.
            Hãy đưa ra phản hồi rõ ràng theo cấu trúc phân loại sau bằng tiếng Việt:
            
            1. PHÂN LOẠI MỨC ĐỘ RỦI RO (Chọn 1 trong 3 nhóm):
               - [AN TOÀN] (Lượng purin thấp < 50mg/100g. Ăn uống bình thường hoặc rất khuyến nghị).
               - [CẦN HẠN CHẾ] (Lượng purin trung bình 50-150mg/100g. Hãy ăn ở mức vừa phải, tránh ăn liên tục hoặc khi đang đau).
               - [NGUY HIỂM] (Lượng purin rất cao > 150mg/100g. Nguy cơ kích hoạt cơn đau gout cấp tính rất cao, nên tránh xa hoàn toàn).

            2. CHI TIẾT HÀM LƯỢNG:
               Nêu rõ lượng Purin ước tính trong 100g thực phẩm này (nếu có dữ liệu khoa học).

            3. GIẢI THÍCH Y KHOA:
               Nêu lý do vì sao thực phẩm này nằm ở phân loại đó. Nó tác động thế nào đến nồng độ Axit Uric trong máu.

            4. LỜI KHUYÊN & THỰC PHẨM THAY THẾ:
               Đưa ra giải pháp thay thế an toàn hơn hoặc cách chế biến hạn chế tăng axit uric nhất có thể.

            Hãy trình bày súc tích, ngắn gọn, dùng các gạch đầu dòng trực quan, dễ hiểu đối với người bệnh.
        """.trimIndent()

        val prompt = "Hãy phân tích chi tiết lượng purin và rủi ro gout của thực phẩm: '$p'"

        viewModelScope.launch {
            try {
                val response = geminiRepository.generateGoutAdvice(prompt, systemInstruction)
                _aiOutput.value = response
            } catch (e: Exception) {
                _aiOutput.value = "Không thể kết nối với dịch vụ phân tích AI: ${e.message}"
            } finally {
                _aiLoading.value = false
            }
        }
    }

    // --- Helpers ---
    fun formatDateTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}

class GoutViewModelFactory(
    private val goutRepository: GoutRepository,
    private val geminiRepository: GeminiRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GoutViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GoutViewModel(goutRepository, geminiRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

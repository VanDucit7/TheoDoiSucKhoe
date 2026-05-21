package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.DailyProgress
import com.example.domain.model.HeartRateLog
import com.example.domain.usecase.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

sealed interface AiAdviceUiState {
    object Idle : AiAdviceUiState
    object Loading : AiAdviceUiState
    data class Success(val advice: String) : AiAdviceUiState
    data class Error(val message: String) : AiAdviceUiState
}

class HealthViewModel(
    private val getDailyProgressUseCase: GetDailyProgressUseCase,
    private val getAllDailyProgressUseCase: GetAllDailyProgressUseCase,
    private val updateWaterUseCase: UpdateWaterUseCase,
    private val updateStepsUseCase: UpdateStepsUseCase,
    private val updateSleepUseCase: UpdateSleepUseCase,
    private val updateWeightUseCase: UpdateWeightUseCase,
    private val getHeartRateLogsUseCase: GetHeartRateLogsUseCase,
    private val addHeartRateLogUseCase: AddHeartRateLogUseCase,
    private val deleteHeartRateLogUseCase: DeleteHeartRateLogUseCase,
    private val getAiHealthAdviceUseCase: GetAiHealthAdviceUseCase
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(getTodayDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _aiAdviceState = MutableStateFlow<AiAdviceUiState>(AiAdviceUiState.Idle)
    val aiAdviceState: StateFlow<AiAdviceUiState> = _aiAdviceState.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val dailyProgress: StateFlow<DailyProgress> = _selectedDate
        .flatMapLatest { date ->
            getDailyProgressUseCase(date).map { it ?: DailyProgress(date = date) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DailyProgress(date = getTodayDateString())
        )

    val progressHistory: StateFlow<List<DailyProgress>> = getAllDailyProgressUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val heartRateLogs: StateFlow<List<HeartRateLog>> = getHeartRateLogsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectDate(date: String) {
        _selectedDate.value = date
        // Reset advice when changing date
        _aiAdviceState.value = AiAdviceUiState.Idle
    }

    fun changeSelectedDate(offset: Int) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdf.parse(_selectedDate.value) ?: Date()
            val cal = Calendar.getInstance()
            cal.time = date
            cal.add(Calendar.DAY_OF_YEAR, offset)
            _selectedDate.value = sdf.format(cal.time)
            _aiAdviceState.value = AiAdviceUiState.Idle
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateWater(offsetMl: Int) {
        viewModelScope.launch {
            val current = dailyProgress.value
            updateWaterUseCase(current, offsetMl)
        }
    }

    fun updateSteps(offsetSteps: Int) {
        viewModelScope.launch {
            val current = dailyProgress.value
            updateStepsUseCase(current, offsetSteps)
        }
    }

    fun setStepsDirectly(steps: Int) {
        viewModelScope.launch {
            val current = dailyProgress.value
            updateStepsUseCase.setDirectly(current, steps)
        }
    }

    fun updateSleep(hours: Int, minutes: Int) {
        viewModelScope.launch {
            val current = dailyProgress.value
            updateSleepUseCase(current, hours, minutes)
        }
    }

    fun updateWeight(weight: Double) {
        viewModelScope.launch {
            val current = dailyProgress.value
            updateWeightUseCase(current, weight)
        }
    }

    fun addHeartRateLog(bpm: Int, category: String) {
        viewModelScope.launch {
            addHeartRateLogUseCase(bpm, category)
        }
    }

    fun deleteHeartRateLog(id: Int) {
        viewModelScope.launch {
            deleteHeartRateLogUseCase(id)
        }
    }

    fun getAiHealthAdvice() {
        viewModelScope.launch {
            _aiAdviceState.value = AiAdviceUiState.Loading
            val todayProgress = dailyProgress.value
            val recentHeartRates = heartRateLogs.value
            
            try {
                val advice = getAiHealthAdviceUseCase(todayProgress, recentHeartRates)
                _aiAdviceState.value = AiAdviceUiState.Success(advice)
            } catch (e: Exception) {
                _aiAdviceState.value = AiAdviceUiState.Error(e.localizedMessage ?: "Lỗi tải lời khuyên.")
            }
        }
    }

    fun clearAiAdvice() {
        _aiAdviceState.value = AiAdviceUiState.Idle
    }

    companion object {
        fun getTodayDateString(): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        }
    }
}

class HealthViewModelFactory(
    private val getDailyProgressUseCase: GetDailyProgressUseCase,
    private val getAllDailyProgressUseCase: GetAllDailyProgressUseCase,
    private val updateWaterUseCase: UpdateWaterUseCase,
    private val updateStepsUseCase: UpdateStepsUseCase,
    private val updateSleepUseCase: UpdateSleepUseCase,
    private val updateWeightUseCase: UpdateWeightUseCase,
    private val getHeartRateLogsUseCase: GetHeartRateLogsUseCase,
    private val addHeartRateLogUseCase: AddHeartRateLogUseCase,
    private val deleteHeartRateLogUseCase: DeleteHeartRateLogUseCase,
    private val getAiHealthAdviceUseCase: GetAiHealthAdviceUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HealthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HealthViewModel(
                getDailyProgressUseCase,
                getAllDailyProgressUseCase,
                updateWaterUseCase,
                updateStepsUseCase,
                updateSleepUseCase,
                updateWeightUseCase,
                getHeartRateLogsUseCase,
                addHeartRateLogUseCase,
                deleteHeartRateLogUseCase,
                getAiHealthAdviceUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

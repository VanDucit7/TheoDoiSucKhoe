package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.db.HealthDatabase
import com.example.data.remote.HealthAdvisorService
import com.example.data.repository.HealthRepositoryImpl
import com.example.domain.usecase.*
import com.example.presentation.screens.HealthDashboardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.presentation.viewmodel.HealthViewModel
import com.example.presentation.viewmodel.HealthViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize Local Database and Dao layers
        val database = HealthDatabase.getDatabase(applicationContext)
        val healthDao = database.healthDao()
        
        // 2. Initialize Remote Networks
        val healthAdvisorService = HealthAdvisorService()
        
        // 3. Connect as Repository Impl
        val repository = HealthRepositoryImpl(healthDao, healthAdvisorService)
        
        // 4. Instantiate individual UseCase interceptors
        val getDailyProgressUseCase = GetDailyProgressUseCase(repository)
        val getAllDailyProgressUseCase = GetAllDailyProgressUseCase(repository)
        val updateWaterUseCase = UpdateWaterUseCase(repository)
        val updateStepsUseCase = UpdateStepsUseCase(repository)
        val updateSleepUseCase = UpdateSleepUseCase(repository)
        val updateWeightUseCase = UpdateWeightUseCase(repository)
        val getHeartRateLogsUseCase = GetHeartRateLogsUseCase(repository)
        val addHeartRateLogUseCase = AddHeartRateLogUseCase(repository)
        val deleteHeartRateLogUseCase = DeleteHeartRateLogUseCase(repository)
        val getAiHealthAdviceUseCase = GetAiHealthAdviceUseCase(repository)
        
        // 5. Instantiate the Presentation ViewModel with factory usecases
        val viewModel: HealthViewModel by viewModels {
            HealthViewModelFactory(
                getDailyProgressUseCase = getDailyProgressUseCase,
                getAllDailyProgressUseCase = getAllDailyProgressUseCase,
                updateWaterUseCase = updateWaterUseCase,
                updateStepsUseCase = updateStepsUseCase,
                updateSleepUseCase = updateSleepUseCase,
                updateWeightUseCase = updateWeightUseCase,
                getHeartRateLogsUseCase = getHeartRateLogsUseCase,
                addHeartRateLogUseCase = addHeartRateLogUseCase,
                deleteHeartRateLogUseCase = deleteHeartRateLogUseCase,
                getAiHealthAdviceUseCase = getAiHealthAdviceUseCase
            )
        }

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HealthDashboardScreen(viewModel = viewModel)
                }
            }
        }
    }
}


package com.example

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.HealthDatabase
import com.example.data.remote.HealthAdvisorService
import com.example.data.repository.HealthRepositoryImpl
import com.example.domain.usecase.*
import com.example.presentation.screens.HealthDashboardScreen
import com.example.presentation.viewmodel.HealthViewModel
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AppLaunchTest {

    @get:Rule val composeTestRule = createComposeRule()

    private lateinit var database: HealthDatabase
    private lateinit var viewModel: HealthViewModel

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        
        // Use in-memory database for testing
        database = Room.inMemoryDatabaseBuilder(context, HealthDatabase::class.java).build()
        val healthDao = database.healthDao()
        val healthAdvisorService = HealthAdvisorService()
        val repository = HealthRepositoryImpl(healthDao, healthAdvisorService)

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

        viewModel = HealthViewModel(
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

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun testAppLaunchAndRender() {
        composeTestRule.setContent {
            MyApplicationTheme {
                HealthDashboardScreen(viewModel = viewModel)
            }
        }
        
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/health_dashboard_launch.png")
    }

    @Test
    fun testAddStepsAndWater() {
        composeTestRule.setContent {
            MyApplicationTheme {
                HealthDashboardScreen(viewModel = viewModel)
            }
        }
        
        composeTestRule.waitForIdle()
        
        // Print log
        composeTestRule.onRoot().printToLog("DEBUG_TREE")
        
        // Click "+1.000 bước" button
        composeTestRule.onNodeWithTag("add_1000_steps_button").performClick()
        composeTestRule.waitForIdle()
        
        composeTestRule.onRoot().printToLog("DEBUG_TREE_AFTER_CLICK")
    }
}

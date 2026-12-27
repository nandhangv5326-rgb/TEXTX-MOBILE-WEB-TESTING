package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ApkAnalysisResult
import com.example.data.model.ApkTestConfig
import com.example.data.model.LogEntry
import com.example.data.model.TestCaseEntity
import com.example.data.model.TestRunEntity
import com.example.data.model.TestStatus
import com.example.data.model.TestType
import com.example.data.model.UserSession
import com.example.data.model.WebTestConfig
import com.example.data.model.WebTestResult
import com.example.data.repository.EngineSettings
import com.example.data.repository.TestPilotRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardMetrics(
  val totalRuns: Int = 0,
  val passedRuns: Int = 0,
  val failedRuns: Int = 0,
  val passRatePercent: Int = 0,
  val avgDurationMs: Long = 0L,
  val webRunsCount: Int = 0,
  val apkRunsCount: Int = 0
)

data class WebExecutionState(
  val isRunning: Boolean = false,
  val logs: List<LogEntry> = emptyList(),
  val lastResult: WebTestResult? = null,
  val lastRunEntity: TestRunEntity? = null,
  val errorMessage: String? = null
)

data class ApkExecutionState(
  val isAnalyzing: Boolean = false,
  val logs: List<LogEntry> = emptyList(),
  val lastResult: ApkAnalysisResult? = null,
  val lastRunEntity: TestRunEntity? = null,
  val errorMessage: String? = null
)

class TestPilotViewModel(application: Application) : AndroidViewModel(application) {

  val repository = TestPilotRepository(application)

  val userSession: StateFlow<UserSession> = repository.userSessionFlow
  val themeMode: StateFlow<String> = repository.themeModeFlow

  fun setThemeMode(mode: String) {
    repository.saveThemeMode(mode)
  }

  val testRuns: StateFlow<List<TestRunEntity>> = repository.testRunsFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val testCases: StateFlow<List<TestCaseEntity>> = repository.testCasesFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val settings: StateFlow<EngineSettings> = repository.settingsFlow

  // Real Dashboard Metrics derived directly from stored test runs in Room
  val dashboardMetrics: StateFlow<DashboardMetrics> = testRuns.combine(settings) { runs, _ ->
    if (runs.isEmpty()) {
      DashboardMetrics()
    } else {
      val total = runs.size
      val passed = runs.count { it.status == TestStatus.PASSED.name }
      val failed = runs.count { it.status == TestStatus.FAILED.name }
      val passRate = if (total > 0) ((passed.toDouble() / total) * 100).toInt() else 0
      val avgDuration = if (total > 0) runs.map { it.durationMs }.average().toLong() else 0L
      val webRuns = runs.count { it.testType == TestType.WEBSITE.code }
      val apkRuns = runs.count { it.testType == TestType.ANDROID_APK.code }
      DashboardMetrics(
        totalRuns = total,
        passedRuns = passed,
        failedRuns = failed,
        passRatePercent = passRate,
        avgDurationMs = avgDuration,
        webRunsCount = webRuns,
        apkRunsCount = apkRuns
      )
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

  // Web execution state
  private val _webState = MutableStateFlow(WebExecutionState())
  val webState: StateFlow<WebExecutionState> = _webState.asStateFlow()

  // APK execution state
  private val _apkState = MutableStateFlow(ApkExecutionState())
  val apkState: StateFlow<ApkExecutionState> = _apkState.asStateFlow()

  // History filters
  val historySearch = MutableStateFlow("")
  val historyStatusFilter = MutableStateFlow("ALL")
  val historyTypeFilter = MutableStateFlow("ALL")

  init {
    viewModelScope.launch {
      testCases.collect { cases ->
        if (cases.isEmpty()) {
          repository.seedDefaultTestCases()
        }
      }
    }
  }

  fun authenticateUser(session: UserSession) {
    repository.saveUserSession(session)
  }

  fun saveUserSession(session: UserSession) {
    repository.saveUserSession(session)
  }

  fun getSavedAccount(email: String): UserSession? {
    return repository.getSavedAccount(email)
  }

  fun logoutUser() {
    repository.logout()
  }

  fun executeWebTest(config: WebTestConfig) {
    viewModelScope.launch {
      _webState.value = WebExecutionState(isRunning = true, logs = emptyList())
      try {
        val (runEntity, result) = repository.runWebsiteTest(config) { currentLogs ->
          _webState.value = _webState.value.copy(logs = currentLogs)
        }
        _webState.value = _webState.value.copy(
          isRunning = false,
          lastResult = result,
          lastRunEntity = runEntity,
          errorMessage = if (!result.success) result.errorMessage else null
        )
      } catch (e: Exception) {
        _webState.value = _webState.value.copy(
          isRunning = false,
          errorMessage = "Test execution failed: ${e.message}"
        )
      }
    }
  }

  fun executeApkTest(uri: Uri, fileName: String, config: ApkTestConfig = ApkTestConfig()) {
    viewModelScope.launch {
      _apkState.value = ApkExecutionState(isAnalyzing = true, logs = emptyList())
      try {
        val (runEntity, result) = repository.runApkAnalysis(uri, fileName, config) { currentLogs ->
          _apkState.value = _apkState.value.copy(logs = currentLogs)
        }
        _apkState.value = _apkState.value.copy(
          isAnalyzing = false,
          lastResult = result,
          lastRunEntity = runEntity,
          errorMessage = if (!result.isValidApk) result.errorMessage else null
        )
      } catch (e: Exception) {
        _apkState.value = _apkState.value.copy(
          isAnalyzing = false,
          errorMessage = "APK analysis error: ${e.message}"
        )
      }
    }
  }

  fun deleteTestRun(id: String) {
    viewModelScope.launch {
      repository.deleteTestRun(id)
    }
  }

  fun clearAllHistory() {
    viewModelScope.launch {
      repository.clearAllTestRuns()
    }
  }

  fun addTestCase(testCase: TestCaseEntity) {
    viewModelScope.launch {
      repository.insertTestCase(testCase)
    }
  }

  fun deleteTestCase(id: String) {
    viewModelScope.launch {
      repository.deleteTestCase(id)
    }
  }

  fun seedTestSuites() {
    viewModelScope.launch {
      repository.seedDefaultTestCases()
    }
  }

  fun saveSettings(settings: EngineSettings) {
    repository.updateSettings(settings)
  }
}

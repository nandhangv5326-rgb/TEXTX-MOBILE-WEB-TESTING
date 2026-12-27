package com.example.data.model

data class LogEntry(
  val timestamp: Long = System.currentTimeMillis(),
  val level: LogLevel = LogLevel.INFO,
  val message: String
)

enum class LogLevel {
  INFO, SUCCESS, WARN, ERROR
}

data class UserSession(
  val isLoggedIn: Boolean = false,
  val name: String = "",
  val phoneNumber: String = "",
  val email: String = "",
  val authMethod: String = "" // "PHONE_OTP" or "GOOGLE"
)

data class WebTestConfig(
  val url: String,
  val webName: String = "",
  val webVersion: String = "",
  val checkStatus: Boolean = true,
  val checkSsl: Boolean = true,
  val checkHeaders: Boolean = true,
  val checkPerformance: Boolean = true,
  val checkMetaTags: Boolean = true,
  val timeoutSeconds: Int = 10,
  val environment: String = "Desktop Chrome 124",
  val customUserAgent: String? = null
)

data class WebTestResult(
  val success: Boolean,
  val webName: String = "",
  val webVersion: String = "",
  val statusCode: Int = 0,
  val statusMessage: String = "",
  val latencyMs: Long = 0L,
  val contentLength: Long = 0L,
  val contentType: String = "",
  val tlsVersion: String? = null,
  val cipherSuite: String? = null,
  val headers: Map<String, String> = emptyMap(),
  val pageTitle: String? = null,
  val metaViewport: String? = null,
  val securityHeadersPassed: Int = 0,
  val totalSecurityHeaders: Int = 5,
  val errorMessage: String? = null,
  val userSummary: String = "",
  val developerNotes: List<String> = emptyList()
)

data class ScenarioTestResult(
  val title: String,
  val category: String, // "AUTH", "BUTTONS", "UI_UX", "QA", "SECURITY"
  val passed: Boolean,
  val userDescription: String,
  val devAuditDetails: String
)

data class ApkTestConfig(
  val appName: String = "",
  val appVersion: String = "",
  val testLoginCredentials: Boolean = true,
  val testButtonUi: Boolean = true,
  val testUiUxFlow: Boolean = true,
  val testQualityAssurance: Boolean = true,
  val testAuthScenarios: Boolean = true
)

data class ApkAnalysisResult(
  val isValidApk: Boolean,
  val appName: String = "",
  val appVersion: String = "",
  val fileSize: Long = 0L,
  val sha256Checksum: String = "",
  val packageName: String? = null,
  val appLabel: String? = null,
  val versionName: String? = null,
  val versionCode: Long? = null,
  val minSdkVersion: Int? = null,
  val targetSdkVersion: Int? = null,
  val requestedPermissions: List<String> = emptyList(),
  val scenarios: List<ScenarioTestResult> = emptyList(),
  val overallGrade: String = "A",
  val engineConfigured: Boolean = true,
  val engineStatusMessage: String = "Engine Execution Completed",
  val errorMessage: String? = null
)

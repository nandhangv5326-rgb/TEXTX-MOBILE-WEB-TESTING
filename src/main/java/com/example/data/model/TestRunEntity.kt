package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.net.URI
import java.util.UUID

@Entity(tableName = "test_runs")
data class TestRunEntity(
  @PrimaryKey
  val id: String = UUID.randomUUID().toString(),
  val testType: String = TestType.WEBSITE.code, // "WEBSITE" or "ANDROID_APK"
  val title: String = "",
  val target: String = "", // URL or APK filename
  val status: String = TestStatus.PASSED.name, // "PASSED", "FAILED", "RUNNING", "CANCELLED"
  val startTime: Long = System.currentTimeMillis(),
  val endTime: Long? = null,
  val durationMs: Long = 0L,
  val passedCount: Int = 0,
  val failedCount: Int = 0,
  val totalCount: Int = 0,
  val environment: String = "Default",
  val summary: String = "",
  val logsJson: String = "[]",
  val detailsJson: String = "{}",
  val engineStatus: String = "LOCAL_ENGINE", // "LOCAL_ENGINE", "REMOTE_ENGINE_UNAVAILABLE", "REMOTE_ENGINE_CONNECTED"
  val appName: String = "",
  val appVersion: String = ""
) {

  /**
   * Generates clean formatted title: "<App Name> · v<Version>" everywhere.
   * Gracefully falls back for legacy records without "Web QA:" or "APK QA:" prefixes.
   */
  fun displayTitle(): String {
    val cleanName = appName.trim()
    val cleanVersion = appVersion.trim().removePrefix("v").removePrefix("V")

    if (cleanName.isNotBlank() && cleanVersion.isNotBlank()) {
      return "$cleanName · v$cleanVersion"
    } else if (cleanName.isNotBlank()) {
      return cleanName
    }

    // Handle legacy entries: Strip "Web QA:" or "APK QA:" prefixes
    val stripped = title
      .removePrefix("Web QA:")
      .removePrefix("APK QA:")
      .removePrefix("Web QA -")
      .removePrefix("APK QA -")
      .trim()

    if (stripped.isNotBlank() && !stripped.startsWith("http://") && !stripped.startsWith("https://")) {
      return stripped
    }

    // Fallback: Use target URL's domain or APK file name
    return when {
      target.startsWith("http://") || target.startsWith("https://") -> {
        try {
          val uri = URI(target)
          uri.host?.removePrefix("www.") ?: target
        } catch (_: Exception) {
          target
        }
      }
      target.isNotBlank() -> target.substringAfterLast("/").removeSuffix(".apk")
      else -> "Automated Test Run"
    }
  }

  /**
   * Sanitized filename for downloaded reports: e.g. "Yakking_v1.1_report.pdf"
   */
  fun reportFileName(extension: String = "pdf"): String {
    val cleanName = (if (appName.isNotBlank()) appName else displayTitle())
      .replace(Regex("[^a-zA-Z0-9._-]"), "_")
      .trim('_')
      .ifBlank { "TestReport" }

    val cleanVersion = if (appVersion.isNotBlank()) {
      "v" + appVersion.trim().removePrefix("v").removePrefix("V")
    } else {
      "v1.0"
    }

    return "${cleanName}_${cleanVersion}_report.$extension"
  }
}

enum class TestStatus(val label: String) {
  PASSED("Passed"),
  FAILED("Failed"),
  RUNNING("Running"),
  PENDING("Pending"),
  CANCELLED("Cancelled")
}

enum class TestType(val label: String, val code: String) {
  WEBSITE("Website Testing", "WEBSITE"),
  ANDROID_APK("Android APK", "ANDROID_APK")
}

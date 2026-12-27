package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "test_cases")
data class TestCaseEntity(
  @PrimaryKey
  val id: String = UUID.randomUUID().toString(),
  val title: String,
  val suite: String, // e.g. "Smoke Tests", "Regression", "SSL & Headers", "APK Sanity"
  val type: String, // "WEBSITE" or "ANDROID_APK"
  val priority: String = "MEDIUM", // "CRITICAL", "HIGH", "MEDIUM", "LOW"
  val description: String = "",
  val steps: String = "",
  val expectedResult: String = "",
  val status: String = "ACTIVE", // "ACTIVE", "DRAFT", "ARCHIVED"
  val lastRunStatus: String? = null,
  val createdAt: Long = System.currentTimeMillis()
)

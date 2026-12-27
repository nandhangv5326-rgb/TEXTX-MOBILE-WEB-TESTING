package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.TestCaseEntity
import com.example.data.model.TestRunEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TestPilotDao {

  @Query("SELECT * FROM test_runs ORDER BY startTime DESC")
  fun getAllTestRunsFlow(): Flow<List<TestRunEntity>>

  @Query("SELECT * FROM test_runs WHERE id = :id LIMIT 1")
  suspend fun getTestRunById(id: String): TestRunEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTestRun(testRun: TestRunEntity)

  @Update
  suspend fun updateTestRun(testRun: TestRunEntity)

  @Delete
  suspend fun deleteTestRun(testRun: TestRunEntity)

  @Query("DELETE FROM test_runs WHERE id = :id")
  suspend fun deleteTestRunById(id: String)

  @Query("DELETE FROM test_runs")
  suspend fun clearAllTestRuns()

  @Query("SELECT COUNT(*) FROM test_runs")
  fun getTestRunCountFlow(): Flow<Int>

  // Test Cases
  @Query("SELECT * FROM test_cases ORDER BY createdAt DESC")
  fun getAllTestCasesFlow(): Flow<List<TestCaseEntity>>

  @Query("SELECT * FROM test_cases WHERE id = :id LIMIT 1")
  suspend fun getTestCaseById(id: String): TestCaseEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTestCase(testCase: TestCaseEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTestCases(testCases: List<TestCaseEntity>)

  @Update
  suspend fun updateTestCase(testCase: TestCaseEntity)

  @Delete
  suspend fun deleteTestCase(testCase: TestCaseEntity)

  @Query("DELETE FROM test_cases WHERE id = :id")
  suspend fun deleteTestCaseById(id: String)

  @Query("DELETE FROM test_cases")
  suspend fun clearAllTestCases()
}

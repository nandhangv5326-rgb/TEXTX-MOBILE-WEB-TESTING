package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.TestCaseEntity
import com.example.data.model.TestRunEntity
import com.example.data.model.TestStatus
import com.example.data.model.TestType
import com.example.data.model.UserSession
import com.example.data.repository.TestPilotRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var context: Context
  private lateinit var db: AppDatabase
  private lateinit var repo: TestPilotRepository

  @Before
  fun setup() {
    context = ApplicationProvider.getApplicationContext<Context>()
    db = AppDatabase.getDatabase(context)
    repo = TestPilotRepository(context)
  }

  @Test
  fun `verify app name resource is TestPilot QA`() {
    val appName = context.getString(R.string.app_name)
    assertEquals("TestPilot QA", appName)
  }

  @Test
  fun `verify test run display title formatting and report filename`() {
    val run = TestRunEntity(
      id = "r-1",
      title = "Yakking · v1.1",
      appName = "Yakking",
      appVersion = "1.1",
      target = "https://yakking.io"
    )
    assertEquals("Yakking · v1.1", run.displayTitle())
    assertEquals("Yakking_v1.1_report.pdf", run.reportFileName("pdf"))
  }

  @Test
  fun `verify user authentication session persistence and logout`() {
    val session = UserSession(
      isLoggedIn = true,
      name = "Alex Rivera",
      phoneNumber = "+1 555-0199",
      email = "alex@testpilotqa.io",
      authMethod = "GOOGLE"
    )
    repo.saveUserSession(session)
    val current = repo.userSessionFlow.value
    assertTrue(current.isLoggedIn)
    assertEquals("Alex Rivera", current.name)
    assertEquals("+1 555-0199", current.phoneNumber)
    assertEquals("alex@testpilotqa.io", current.email)

    repo.logout()
    assertFalse(repo.userSessionFlow.value.isLoggedIn)
  }

  @Test
  fun `verify room database persists test run and retrieves it`() = runBlocking {
    val dao = db.testPilotDao()
    val run = TestRunEntity(
      id = "test-run-123",
      testType = TestType.WEBSITE.code,
      title = "Web QA: https://example.com",
      target = "https://example.com",
      status = TestStatus.PASSED.name,
      durationMs = 245L,
      summary = "HTTP 200 OK"
    )

    dao.insertTestRun(run)
    val fetched = dao.getTestRunById("test-run-123")
    assertNotNull(fetched)
    assertEquals(TestStatus.PASSED.name, fetched?.status)
    assertEquals(245L, fetched?.durationMs)

    // Cleanup
    dao.deleteTestRunById("test-run-123")
  }

  @Test
  fun `verify test cases can be inserted and retrieved`() = runBlocking {
    val dao = db.testPilotDao()
    val testCase = TestCaseEntity(
      id = "tc-001",
      title = "SSL Handshake Check",
      suite = "Security",
      type = "WEBSITE",
      priority = "CRITICAL",
      description = "Verify TLS 1.3 handshake",
      steps = "Send GET request",
      expectedResult = "Valid TLS handshake"
    )
    dao.insertTestCase(testCase)
    val cases = dao.getAllTestCasesFlow().first()
    assertTrue(cases.any { it.id == "tc-001" })

    // Cleanup
    dao.deleteTestCaseById("tc-001")
  }
}

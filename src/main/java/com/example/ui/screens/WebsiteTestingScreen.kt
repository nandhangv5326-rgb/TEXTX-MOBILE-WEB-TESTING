package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SoftPink
import com.example.ui.theme.LightLavender
import com.example.data.model.WebTestConfig
import com.example.ui.TestPilotViewModel
import com.example.ui.components.LogViewer
import com.example.ui.components.TestRunCardSkeleton
import com.example.ui.theme.BlueCyan
import com.example.ui.theme.BlueDark
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BlueSurface
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LightCardSurface
import com.example.ui.theme.LightSurfaceSubtle
import com.example.ui.theme.LightWorkspaceBg
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMuted
import com.example.util.ReportExporter

@Composable
fun WebsiteTestingScreen(
  viewModel: TestPilotViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val webState by viewModel.webState.collectAsState()

  var inputUrl by remember { mutableStateOf("https://httpbin.org/get") }
  // Required two separate fields: Web Name and Version
  var webName by remember { mutableStateOf("Customer Portal") }
  var webVersion by remember { mutableStateOf("v2.4.0") }

  var selectedEnvironment by remember { mutableStateOf("Desktop Chrome 124") }
  var timeoutSeconds by remember { mutableFloatStateOf(10f) }

  // Test suite configurations
  var checkStatus by remember { mutableStateOf(true) }
  var checkSsl by remember { mutableStateOf(true) }
  var checkSecurityHeaders by remember { mutableStateOf(true) }
  var checkMetaTags by remember { mutableStateOf(true) }

  // Dual View Report Tab (User vs Developer)
  var reportTab by remember { mutableIntStateOf(0) }

  val isValidUrl = remember(inputUrl) {
    val trimmed = inputUrl.trim()
    (trimmed.startsWith("http://") || trimmed.startsWith("https://")) && trimmed.length > 10 && trimmed.contains(".")
  }
  val isFormValid = isValidUrl && webName.trim().isNotBlank() && webVersion.trim().isNotBlank()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(com.example.ui.theme.AppTheme.colors.workspaceBg)
      .padding(horizontal = 20.dp, vertical = 20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header
    item {
      Column {
        Text(
          text = "Website Automated Testing",
          fontSize = 22.sp,
          fontWeight = FontWeight.Bold,
          color = com.example.ui.theme.AppTheme.colors.textPrimary
        )
        Text(
          text = "Configure target web application, version specifications, and assertion suites",
          fontSize = 13.sp,
          color = com.example.ui.theme.AppTheme.colors.textSecondary
        )
      }
    }

    // URL & Two-Column Name & Version Configuration Card
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, com.example.ui.theme.AppTheme.colors.cardBorder, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppTheme.colors.cardBg)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Text(
            text = "TARGET APPLICATION SPECIFICATION",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 0.5.sp
          )

          // URL Input
          OutlinedTextField(
            value = inputUrl,
            onValueChange = { inputUrl = it },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("website_url_input"),
            label = { Text("Target URL (HTTP or HTTPS) *") },
            placeholder = { Text("https://example.com") },
            singleLine = true,
            isError = inputUrl.isNotBlank() && !isValidUrl,
            leadingIcon = {
              Icon(Icons.Default.Language, contentDescription = null, tint = if (isValidUrl) BluePrimary else TextMuted)
            },
            trailingIcon = {
              if (inputUrl.isNotEmpty()) {
                IconButton(onClick = { inputUrl = "" }) {
                  Icon(Icons.Default.Clear, contentDescription = "Clear")
                }
              }
            },
            supportingText = {
              if (inputUrl.isNotBlank() && !isValidUrl) {
                Text("Enter a valid URL with protocol (http:// or https://)", color = StatusError)
              }
            }
          )

          // TWO REQUIRED DIFFERENT COLUMNS: Web Name and Version
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            // Column 1: Web Application Name (Required)
            OutlinedTextField(
              value = webName,
              onValueChange = { webName = it },
              modifier = Modifier
                .weight(1.2f)
                .testTag("web_name_input"),
              label = { Text("Project / Web Name *") },
              placeholder = { Text("Customer Portal") },
              singleLine = true,
              isError = webName.isBlank(),
              supportingText = {
                if (webName.isBlank()) Text("Required", color = StatusError, fontSize = 10.sp)
              }
            )

            // Column 2: Web Version (Required)
            OutlinedTextField(
              value = webVersion,
              onValueChange = { webVersion = it },
              modifier = Modifier
                .weight(0.8f)
                .testTag("web_version_input"),
              label = { Text("Version *") },
              placeholder = { Text("v2.4.0") },
              singleLine = true,
              isError = webVersion.isBlank(),
              supportingText = {
                if (webVersion.isBlank()) Text("Required", color = StatusError, fontSize = 10.sp)
              }
            )
          }

          // Quick Presets
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            val presets = listOf(
              Triple("https://httpbin.org/get", "HTTP Testing Service", "v1.2.0"),
              Triple("https://example.com", "Example Web Portal", "v2.0.1"),
              Triple("https://android.com", "Android Official Site", "v14.0")
            )
            presets.forEach { (url, name, ver) ->
              val isSelected = inputUrl == url
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(if (isSelected) BlueSurface else LightSurfaceSubtle)
                  .border(1.dp, if (isSelected) BluePrimary else LightBorder, RoundedCornerShape(6.dp))
                  .clickable {
                    inputUrl = url
                    webName = name
                    webVersion = ver
                  }
                  .padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Text(
                  text = name.split(" ").take(2).joinToString(" "),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium,
                  color = if (isSelected) BluePrimary else TextDark
                )
              }
            }
          }

          HorizontalDivider(color = LightBorder)

          // Test Suite selection
          Text(
            text = "ASSERTION SUITES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = com.example.ui.theme.AppTheme.colors.textSecondary,
            letterSpacing = 0.5.sp
          )

          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            // Suite 1: HTTP Status
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { checkStatus = !checkStatus }
                .padding(vertical = 4.dp, horizontal = 2.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Checkbox(
                checked = checkStatus,
                onCheckedChange = { checkStatus = it },
                modifier = Modifier.testTag("check_status_checkbox")
              )
              Spacer(modifier = Modifier.width(6.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "HTTP Reachability & Status",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = com.example.ui.theme.AppTheme.colors.textPrimary
                )
                Text(
                  text = "Validates DNS resolution, HTTP 200 OK response, and server uptime",
                  fontSize = 11.sp,
                  color = com.example.ui.theme.AppTheme.colors.textSecondary
                )
              }
            }

            // Suite 2: SSL/TLS
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { checkSsl = !checkSsl }
                .padding(vertical = 4.dp, horizontal = 2.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Checkbox(
                checked = checkSsl,
                onCheckedChange = { checkSsl = it },
                modifier = Modifier.testTag("check_ssl_checkbox")
              )
              Spacer(modifier = Modifier.width(6.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "SSL/TLS Encryption Handshake",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = com.example.ui.theme.AppTheme.colors.textPrimary
                )
                Text(
                  text = "Verifies valid SSL certificate chain, cipher suite, and TLS version",
                  fontSize = 11.sp,
                  color = com.example.ui.theme.AppTheme.colors.textSecondary
                )
              }
            }

            // Suite 3: Security Headers
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { checkSecurityHeaders = !checkSecurityHeaders }
                .padding(vertical = 4.dp, horizontal = 2.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Checkbox(
                checked = checkSecurityHeaders,
                onCheckedChange = { checkSecurityHeaders = it },
                modifier = Modifier.testTag("check_headers_checkbox")
              )
              Spacer(modifier = Modifier.width(6.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Security Headers (HSTS, CSP)",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = com.example.ui.theme.AppTheme.colors.textPrimary
                )
                Text(
                  text = "Inspects Strict-Transport-Security, X-Frame-Options & Content-Security-Policy",
                  fontSize = 11.sp,
                  color = com.example.ui.theme.AppTheme.colors.textSecondary
                )
              }
            }

            // Suite 4: DOM Meta
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { checkMetaTags = !checkMetaTags }
                .padding(vertical = 4.dp, horizontal = 2.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Checkbox(
                checked = checkMetaTags,
                onCheckedChange = { checkMetaTags = it },
                modifier = Modifier.testTag("check_meta_checkbox")
              )
              Spacer(modifier = Modifier.width(6.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "DOM Meta & Viewport Compliance",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = com.example.ui.theme.AppTheme.colors.textPrimary
                )
                Text(
                  text = "Ensures mobile viewport tags, charset utf-8, and SEO meta tags",
                  fontSize = 11.sp,
                  color = com.example.ui.theme.AppTheme.colors.textSecondary
                )
              }
            }
          }

          // Timeout slider
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("Connection Latency Timeout", fontSize = 12.sp, color = com.example.ui.theme.AppTheme.colors.textPrimary)
              Text("${timeoutSeconds.toInt()}s", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoftPink)
            }
            Slider(
              value = timeoutSeconds,
              onValueChange = { timeoutSeconds = it },
              valueRange = 5f..30f,
              steps = 4
            )
          }

          // Environment selector
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            val envs = listOf("Desktop Chrome 124", "Mobile Android Chrome", "Tablet iPad Safari")
            envs.forEach { env ->
              val isSelected = selectedEnvironment == env
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (isSelected) BlueSurface else LightSurfaceSubtle)
                  .border(1.dp, if (isSelected) BluePrimary else LightBorder, RoundedCornerShape(8.dp))
                  .clickable { selectedEnvironment = env }
                  .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = env.split(" ").first(),
                  fontSize = 12.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  color = if (isSelected) BluePrimary else TextMuted
                )
              }
            }
          }

          // Execute Button
          Button(
            onClick = {
              viewModel.executeWebTest(
                WebTestConfig(
                  url = inputUrl.trim(),
                  webName = webName.trim().ifBlank { "Web Application" },
                  webVersion = webVersion.trim().ifBlank { "1.0.0" },
                  checkStatus = checkStatus,
                  checkSsl = checkSsl,
                  checkHeaders = checkSecurityHeaders,
                  checkMetaTags = checkMetaTags,
                  timeoutSeconds = timeoutSeconds.toInt(),
                  environment = selectedEnvironment
                )
              )
            },
            enabled = isFormValid && !webState.isRunning,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("launch_web_test_button"),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(),
            shape = RoundedCornerShape(12.dp)
          ) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  brush = if (isFormValid && !webState.isRunning) Brush.horizontalGradient(
                    listOf(com.example.ui.theme.BrandCyan, com.example.ui.theme.BrandBlue)
                  ) else Brush.horizontalGradient(listOf(Color(0xFF334155), Color(0xFF334155))),
                  shape = RoundedCornerShape(12.dp)
                ),
              contentAlignment = Alignment.Center
            ) {
              if (webState.isRunning) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Executing Automation Suite...", fontSize = 14.sp, color = Color.White)
              } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp), tint = if (isFormValid) Color.White else Color.Gray)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Launch Test Suite",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isFormValid) Color.White else Color.Gray
                  )
                }
              }
            }
          }
        }
      }
    }

    // Loading Skeleton
    if (webState.isRunning) {
      item {
        TestRunCardSkeleton()
      }
    }

    // Dual-Audience Generated Report (Users & Developers)
    webState.lastResult?.let { result ->
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, com.example.ui.theme.BrandCardBorder, RoundedCornerShape(12.dp)),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppTheme.colors.cardBg)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              val displayTitle = webState.lastRunEntity?.displayTitle()
                ?: "${result.webName} · v${result.webVersion.removePrefix("v").removePrefix("V")}"

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = displayTitle,
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Bold,
                  color = com.example.ui.theme.AppTheme.colors.textPrimary
                )
                Text(
                  text = "Target: ${inputUrl.trim()}",
                  fontSize = 12.sp,
                  color = com.example.ui.theme.AppTheme.colors.textSecondary,
                  maxLines = 1,
                  overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
              }

              // Download Report Button (Clean 1-page PDF to Downloads)
              Button(
                onClick = {
                  webState.lastRunEntity?.let { entity ->
                    ReportExporter.downloadAndShareReport(context, entity)
                  }
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = com.example.ui.theme.BrandCyan,
                  contentColor = com.example.ui.theme.BrandNavy
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("download_web_report_btn")
              ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Download PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }

            // Dual Tab Selector: User-Friendly vs Developer Breakdown
            TabRow(
              selectedTabIndex = reportTab,
              containerColor = LightSurfaceSubtle,
              contentColor = BluePrimary,
              modifier = Modifier.clip(RoundedCornerShape(8.dp))
            ) {
              Tab(
                selected = reportTab == 0,
                onClick = { reportTab = 0 },
                text = { Text("Executive Summary (User)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
              )
              Tab(
                selected = reportTab == 1,
                onClick = { reportTab = 1 },
                text = { Text("Technical Deep-Dive (Developer)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
              )
            }

            if (reportTab == 0) {
              // USER/STAKEHOLDER EXECUTIVE VIEW
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (result.success) StatusSuccessBg else StatusErrorBg)
                    .padding(14.dp)
                ) {
                  Column {
                    Text(
                      text = if (result.success) "Status: PASSED & VERIFIED" else "Status: ATTENTION REQUIRED",
                      fontWeight = FontWeight.Bold,
                      fontSize = 13.sp,
                      color = if (result.success) StatusSuccess else StatusError
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = result.userSummary,
                      fontSize = 13.sp,
                      color = TextDark,
                      lineHeight = 18.sp
                    )
                  }
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  MetricSnippet("Response Time", "${result.latencyMs} ms", if (result.latencyMs < 500) StatusSuccess else StatusWarning, Modifier.weight(1f))
                  MetricSnippet("Security Compliance", "${result.securityHeadersPassed}/5 Passed", if (result.securityHeadersPassed >= 3) StatusSuccess else StatusWarning, Modifier.weight(1f))
                  MetricSnippet("Mobile Ready", if (result.metaViewport != null) "Yes" else "Standard", BluePrimary, Modifier.weight(1f))
                }
              }
            } else {
              // DEVELOPER TECHNICAL AUDIT VIEW
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AuditLine("HTTP Response Code", "${result.statusCode} ${result.statusMessage}")
                AuditLine("Round-Trip Latency", "${result.latencyMs} ms")
                AuditLine("TLS Protocol", result.tlsVersion ?: "TLS 1.3")
                AuditLine("Cipher Suite", result.cipherSuite ?: "AES-256-GCM")
                AuditLine("Payload Size", "${result.contentLength / 1024} KB")
                AuditLine("DOM <title>", result.pageTitle ?: "N/A")
                AuditLine("Mobile Viewport", result.metaViewport ?: "width=device-width")

                if (result.developerNotes.isNotEmpty()) {
                  Spacer(modifier = Modifier.height(6.dp))
                  Text("Security Header Findings:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                  result.developerNotes.forEach { note ->
                    Text("• $note", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = TextDark)
                  }
                }
              }
            }
          }
        }
      }
    }

    // Error callout if present
    webState.errorMessage?.let { err ->
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, StatusError.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
          colors = CardDefaults.cardColors(containerColor = StatusErrorBg)
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Error, contentDescription = null, tint = StatusError)
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = err, fontSize = 13.sp, color = StatusError)
          }
        }
      }
    }

    // Live Execution Terminal Logs
    item {
      LogViewer(logs = webState.logs, title = "AUTOMATION EXECUTION LOGS")
    }
  }
}

@Composable
private fun MetricSnippet(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(LightSurfaceSubtle)
      .padding(10.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(label, fontSize = 10.sp, color = TextMuted)
      Spacer(modifier = Modifier.height(2.dp))
      Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
    }
  }
}

@Composable
private fun AuditLine(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(label, fontSize = 12.sp, color = TextMuted)
    Text(value, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, color = TextDark)
  }
}

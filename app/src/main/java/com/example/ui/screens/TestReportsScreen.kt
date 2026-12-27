package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TestRunEntity
import com.example.data.model.TestStatus
import com.example.data.model.TestType
import com.example.ui.TestPilotViewModel
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BlueCyan
import com.example.ui.theme.BlueLight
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
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TestReportsScreen(
  viewModel: TestPilotViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val metrics by viewModel.dashboardMetrics.collectAsState()
  val runs by viewModel.testRuns.collectAsState()
  var searchQuery by remember { mutableStateOf("") }
  var typeFilter by remember { mutableStateOf("ALL") }
  var selectedRunForDetails by remember { mutableStateOf<TestRunEntity?>(null) }
  val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

  val filteredRuns = remember(runs, searchQuery, typeFilter) {
    runs.filter { run ->
      val matchesSearch = searchQuery.isBlank() ||
          run.title.contains(searchQuery, ignoreCase = true) ||
          run.target.contains(searchQuery, ignoreCase = true)
      val matchesType = typeFilter == "ALL" || run.testType.equals(typeFilter, ignoreCase = true)
      matchesSearch && matchesType
    }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(LightWorkspaceBg)
      .padding(horizontal = 20.dp, vertical = 20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "QA Analytics & Audit Reports",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
          )
          Text(
            text = "Synthesized metrics from genuine test run records",
            fontSize = 13.sp,
            color = TextMuted
          )
        }

        Button(
          onClick = {
            val reportMd = buildString {
              appendLine("# TestPilot QA Executive Report")
              appendLine("Generated: ${dateFormat.format(Date())}")
              appendLine()
              appendLine("## Summary Metrics")
              appendLine("- **Total Recorded Runs:** ${metrics.totalRuns}")
              appendLine("- **Overall Pass Rate:** ${metrics.passRatePercent}%")
              appendLine("- **Passed Runs:** ${metrics.passedRuns}")
              appendLine("- **Failed Runs:** ${metrics.failedRuns}")
              appendLine("- **Avg Execution Latency:** ${metrics.avgDurationMs}ms")
              appendLine("- **Website Tests:** ${metrics.webRunsCount}")
              appendLine("- **Android APK Tests:** ${metrics.apkRunsCount}")
              appendLine()
              appendLine("## Recent Test Runs Audit")
              runs.take(15).forEach { r ->
                appendLine("- [${r.status}] **${r.title}** (${r.durationMs}ms) - ${r.summary}")
              }
            }
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("QA Report", reportMd))
            Toast.makeText(context, "Full Markdown QA report copied to clipboard", Toast.LENGTH_SHORT).show()
          },
          colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.testTag("export_report_btn")
        ) {
          Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Export Report", fontSize = 13.sp)
        }
      }
    }

    // Top Overview Cards
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        StatCard(
          title = "AUTOMATION SUCCESS",
          value = "${metrics.passRatePercent}%",
          subtitle = "${metrics.passedRuns} passed / ${metrics.failedRuns} failed",
          icon = Icons.Default.CheckCircle,
          iconColor = StatusSuccess,
          iconBgColor = StatusSuccessBg,
          modifier = Modifier.weight(1f)
        )
        StatCard(
          title = "AVG EXECUTION LATENCY",
          value = "${metrics.avgDurationMs}ms",
          subtitle = "Benchmark across all suites",
          icon = Icons.Default.Speed,
          iconColor = BluePrimary,
          iconBgColor = BlueSurface,
          modifier = Modifier.weight(1f)
        )
      }
    }

    // Pass / Fail Ratio breakdown
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, LightBorder, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = LightCardSurface)
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Text(
            text = "PLATFORM STABILITY & PASS RATIO",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 0.5.sp
          )
          Spacer(modifier = Modifier.height(12.dp))

          val passProg = if (metrics.totalRuns > 0) metrics.passedRuns.toFloat() / metrics.totalRuns.toFloat() else 0f
          LinearProgressIndicator(
            progress = { passProg },
            modifier = Modifier
              .fillMaxWidth()
              .height(12.dp)
              .clip(RoundedCornerShape(6.dp)),
            color = StatusSuccess,
            trackColor = if (metrics.totalRuns > 0) StatusErrorBg else LightSurfaceSubtle
          )

          Spacer(modifier = Modifier.height(14.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column {
              Text("Total Executions", fontSize = 12.sp, color = TextMuted)
              Text("${metrics.totalRuns}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
            Column {
              Text("Passed Tests", fontSize = 12.sp, color = TextMuted)
              Text("${metrics.passedRuns}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = StatusSuccess)
            }
            Column {
              Text("Failed Tests", fontSize = 12.sp, color = TextMuted)
              Text("${metrics.failedRuns}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = StatusError)
            }
            Column {
              Text("Pass Rate", fontSize = 12.sp, color = TextMuted)
              Text("${metrics.passRatePercent}%", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
            }
          }
        }
      }
    }

    // Search & Filter Bar
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("reports_search_input"),
          placeholder = { Text("Filter report entries by title or URL...") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Default.Clear, contentDescription = "Clear")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(10.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(
            Pair("ALL", "All Platforms"),
            Pair("WEBSITE", "Web Only"),
            Pair("ANDROID_APK", "APK Only")
          ).forEach { (code, label) ->
            val isSelected = typeFilter == code
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (isSelected) BluePrimary else LightCardSurface)
                .border(1.dp, if (isSelected) BluePrimary else LightBorder, RoundedCornerShape(6.dp))
                .clickable { typeFilter = code }
                .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) androidx.compose.ui.graphics.Color.White else TextDark
              )
            }
          }
        }
      }
    }

    // Detailed Report Items
    item {
      Text(
        text = "AUDITED TEST EXECUTION RECORDS (${filteredRuns.size})",
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = TextMuted,
        letterSpacing = 0.5.sp
      )
    }

    if (filteredRuns.isEmpty()) {
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, LightBorder, RoundedCornerShape(12.dp)),
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = LightCardSurface)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text("No reports matching filters", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
          }
        }
      }
    } else {
      items(filteredRuns) { run ->
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, LightBorder, RoundedCornerShape(12.dp))
            .clickable { selectedRunForDetails = run },
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = LightCardSurface)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = run.displayTitle(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = com.example.ui.theme.AppTheme.colors.textPrimary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
              )
              StatusBadge(status = run.status)
            }

            Text(
              text = "Target: ${run.target}",
              fontSize = 11.sp,
              color = com.example.ui.theme.BrandCyan,
              maxLines = 1,
              overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Text(
              text = run.summary,
              fontSize = 12.sp,
              color = com.example.ui.theme.AppTheme.colors.textSecondary,
              maxLines = 2
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "${dateFormat.format(Date(run.startTime))} • Latency: ${run.durationMs}ms • ${run.environment}",
                fontSize = 11.sp,
                color = TextLight,
                modifier = Modifier.weight(1f)
              )
              IconButton(
                onClick = { com.example.util.ReportExporter.downloadAndShareReport(context, run) },
                modifier = Modifier.size(28.dp)
              ) {
                Icon(Icons.Default.FileDownload, contentDescription = "Download Report", tint = BluePrimary, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }
    }
  }

  selectedRunForDetails?.let { run ->
    RunDetailsDialog(
      run = run,
      onDismiss = { selectedRunForDetails = null },
      onDelete = {
        viewModel.deleteTestRun(run.id)
        selectedRunForDetails = null
      }
    )
  }
}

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BlueSurface
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LightCardSurface
import com.example.ui.theme.LightSurfaceSubtle
import com.example.ui.theme.LightWorkspaceBg
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TestHistoryScreen(
  viewModel: TestPilotViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val runs by viewModel.testRuns.collectAsState()
  var searchQuery by remember { mutableStateOf("") }
  var selectedStatusFilter by remember { mutableStateOf("ALL") }
  var selectedTypeFilter by remember { mutableStateOf("ALL") }
  var selectedRunForDetails by remember { mutableStateOf<TestRunEntity?>(null) }
  var showClearConfirmDialog by remember { mutableStateOf(false) }

  val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

  // Apply search & filters
  val filteredRuns = remember(runs, searchQuery, selectedStatusFilter, selectedTypeFilter) {
    runs.filter { run ->
      val matchesSearch = searchQuery.isBlank() ||
          run.displayTitle().contains(searchQuery, ignoreCase = true) ||
          run.title.contains(searchQuery, ignoreCase = true) ||
          run.target.contains(searchQuery, ignoreCase = true) ||
          run.id.contains(searchQuery, ignoreCase = true)

      val matchesStatus = selectedStatusFilter == "ALL" || run.status.equals(selectedStatusFilter, ignoreCase = true)
      val matchesType = selectedTypeFilter == "ALL" || run.testType.equals(selectedTypeFilter, ignoreCase = true)

      matchesSearch && matchesStatus && matchesType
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
            text = "Test Execution History",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
          )
          Text(
            text = "${filteredRuns.size} of ${runs.size} recorded test runs",
            fontSize = 13.sp,
            color = TextMuted
          )
        }

        if (runs.isNotEmpty()) {
          OutlinedButton(
            onClick = { showClearConfirmDialog = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.testTag("clear_history_btn")
          ) {
            Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Clear All", fontSize = 12.sp)
          }
        }
      }
    }

    // Search Box
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("history_search_input"),
        placeholder = { Text("Search by target URL, APK package, title, or run ID...") },
        leadingIcon = {
          Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted)
        },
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
    }

    // Filter Chips (Status & Type)
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Status filters
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          val statuses = listOf("ALL", "PASSED", "FAILED", "RUNNING")
          statuses.forEach { st ->
            val isSelected = selectedStatusFilter == st
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (isSelected) BluePrimary else LightCardSurface)
                .border(1.dp, if (isSelected) BluePrimary else LightBorder, RoundedCornerShape(6.dp))
                .clickable { selectedStatusFilter = st }
                .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(
                text = st,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) androidx.compose.ui.graphics.Color.White else TextDark
              )
            }
          }
        }

        // Type filters
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          val types = listOf(
            Pair("ALL", "All Types"),
            Pair("WEBSITE", "Website"),
            Pair("ANDROID_APK", "Android APK")
          )
          types.forEach { (code, label) ->
            val isSelected = selectedTypeFilter == code
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (isSelected) BlueSurface else LightCardSurface)
                .border(1.dp, if (isSelected) BluePrimary else LightBorder, RoundedCornerShape(6.dp))
                .clickable { selectedTypeFilter = code }
                .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) BluePrimary else TextMuted
              )
            }
          }
        }
      }
    }

    // Test Runs List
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
              .padding(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(LightSurfaceSubtle),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.History, contentDescription = null, tint = TextMuted)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = if (runs.isEmpty()) "No test runs stored yet" else "No matching test runs found",
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = TextDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = if (runs.isEmpty()) "Execute website or mobile APK tests to start recording historical telemetry." else "Try adjusting your search query or active filter pills.",
              fontSize = 12.sp,
              color = TextMuted
            )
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
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              modifier = Modifier.weight(1f)
            ) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (run.testType == TestType.WEBSITE.code) BlueSurface else LightSurfaceSubtle),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = if (run.testType == TestType.WEBSITE.code) Icons.Default.Language else Icons.Default.Android,
                  contentDescription = null,
                  tint = if (run.testType == TestType.WEBSITE.code) BluePrimary else TextDark,
                  modifier = Modifier.size(20.dp)
                )
              }

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = run.displayTitle(),
                  fontSize = 14.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = com.example.ui.theme.AppTheme.colors.textPrimary,
                  maxLines = 1,
                  overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "Target: ${run.target}",
                  fontSize = 11.sp,
                  color = com.example.ui.theme.BrandCyan,
                  maxLines = 1,
                  overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "${dateFormat.format(Date(run.startTime))} • ${run.durationMs}ms • ${run.environment}",
                  fontSize = 10.5.sp,
                  color = com.example.ui.theme.AppTheme.colors.textSecondary
                )
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              StatusBadge(status = run.status)
              IconButton(
                onClick = { com.example.util.ReportExporter.downloadAndShareReport(context, run) },
                modifier = Modifier.size(34.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Download,
                  contentDescription = "Download Report",
                  tint = com.example.ui.theme.BrandCyan,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      }
    }
  }

  // Clear Confirmation Dialog
  if (showClearConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showClearConfirmDialog = false },
      title = { Text("Clear All Test History?", fontWeight = FontWeight.Bold) },
      text = { Text("This will permanently remove all stored execution records from the local Room database. This action cannot be undone.") },
      confirmButton = {
        Button(
          onClick = {
            viewModel.clearAllHistory()
            showClearConfirmDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = StatusError)
        ) {
          Text("Delete All")
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirmDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }

  // Details dialog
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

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.TestCaseEntity
import com.example.ui.TestPilotViewModel
import com.example.ui.components.AppNavDestination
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
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextLight
import com.example.ui.theme.TextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestCasesScreen(
  viewModel: TestPilotViewModel,
  onNavigate: (AppNavDestination) -> Unit,
  modifier: Modifier = Modifier
) {
  val cases by viewModel.testCases.collectAsState()
  var showNewCaseDialog by remember { mutableStateOf(false) }
  var selectedSuiteFilter by remember { mutableStateOf("ALL") }

  // Extract distinct suites
  val suites = remember(cases) {
    listOf("ALL") + cases.map { it.suite }.distinct()
  }

  val filteredCases = remember(cases, selectedSuiteFilter) {
    if (selectedSuiteFilter == "ALL") cases else cases.filter { it.suite == selectedSuiteFilter }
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
            text = "Test Case Repository",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
          )
          Text(
            text = "${cases.size} test specifications across ${suites.size - 1} suites",
            fontSize = 13.sp,
            color = TextMuted
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { viewModel.seedTestSuites() },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.testTag("seed_cases_btn")
          ) {
            Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Seed Suites", fontSize = 12.sp)
          }

          Button(
            onClick = { showNewCaseDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.testTag("new_case_btn")
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("New Case", fontSize = 12.sp)
          }
        }
      }
    }

    // Suite filter chips
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        suites.take(5).forEach { suite ->
          val isSelected = selectedSuiteFilter == suite
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(if (isSelected) BluePrimary else LightCardSurface)
              .border(1.dp, if (isSelected) BluePrimary else LightBorder, RoundedCornerShape(6.dp))
              .clickable { selectedSuiteFilter = suite }
              .padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Text(
              text = suite,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = if (isSelected) Color.White else TextDark
            )
          }
        }
      }
    }

    // Cases List
    if (filteredCases.isEmpty()) {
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
            Text("No test cases defined", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Click 'Seed Suites' to initialize standard QA definitions or create a custom test case.", fontSize = 12.sp, color = TextMuted)
          }
        }
      }
    } else {
      items(filteredCases) { testCase ->
        val priorityColor = when (testCase.priority) {
          "CRITICAL" -> StatusError
          "HIGH" -> StatusWarning
          "LOW" -> StatusSuccess
          else -> BluePrimary
        }
        val priorityBg = when (testCase.priority) {
          "CRITICAL" -> StatusErrorBg
          "HIGH" -> StatusWarningBg
          "LOW" -> StatusSuccessBg
          else -> BlueSurface
        }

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
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
              ) {
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(priorityBg)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                  Text(
                    text = testCase.priority,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = priorityColor
                  )
                }

                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(LightSurfaceSubtle)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                  Text(
                    text = testCase.suite,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextMuted
                  )
                }

                Text(
                  text = testCase.title,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = TextDark,
                  maxLines = 1
                )
              }

              IconButton(
                onClick = { viewModel.deleteTestCase(testCase.id) },
                modifier = Modifier.size(28.dp)
              ) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextLight, modifier = Modifier.size(16.dp))
              }
            }

            Text(
              text = testCase.description,
              fontSize = 12.sp,
              color = TextMuted
            )

            // Steps snippet
            if (testCase.steps.isNotBlank()) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(6.dp))
                  .background(LightWorkspaceBg)
                  .padding(8.dp)
              ) {
                Column {
                  Text("STEPS & EXPECTED OUTCOME", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextLight)
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(testCase.steps, fontSize = 11.sp, color = TextDark)
                  if (testCase.expectedResult.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Expected: ${testCase.expectedResult}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = BlueDark)
                  }
                }
              }
            }

            // Execute button
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End
            ) {
              Button(
                onClick = {
                  if (testCase.type == "WEBSITE") {
                    onNavigate(AppNavDestination.WEBSITE_TESTING)
                  } else {
                    onNavigate(AppNavDestination.ANDROID_TESTING)
                  }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BlueSurface),
                shape = RoundedCornerShape(6.dp)
              ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Execute Test", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
              }
            }
          }
        }
      }
    }
  }

  // Create Test Case Dialog
  if (showNewCaseDialog) {
    NewTestCaseDialog(
      onDismiss = { showNewCaseDialog = false },
      onSave = { newCase ->
        viewModel.addTestCase(newCase)
        showNewCaseDialog = false
      }
    )
  }
}

@Composable
fun NewTestCaseDialog(
  onDismiss: () -> Unit,
  onSave: (TestCaseEntity) -> Unit
) {
  var title by remember { mutableStateOf("") }
  var suite by remember { mutableStateOf("Smoke Tests") }
  var type by remember { mutableStateOf("WEBSITE") }
  var priority by remember { mutableStateOf("HIGH") }
  var description by remember { mutableStateOf("") }
  var steps by remember { mutableStateOf("") }
  var expectedResult by remember { mutableStateOf("") }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = LightCardSurface,
      tonalElevation = 6.dp,
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Text(
          text = "Create QA Test Case",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = TextDark
        )

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Title") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedTextField(
            value = suite,
            onValueChange = { suite = it },
            label = { Text("Suite") },
            modifier = Modifier.weight(1f),
            singleLine = true
          )
          OutlinedTextField(
            value = priority,
            onValueChange = { priority = it },
            label = { Text("Priority") },
            modifier = Modifier.weight(1f),
            singleLine = true
          )
        }

        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Description") },
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = steps,
          onValueChange = { steps = it },
          label = { Text("Execution Steps") },
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = expectedResult,
          onValueChange = { expectedResult = it },
          label = { Text("Expected Result") },
          modifier = Modifier.fillMaxWidth()
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End
        ) {
          TextButton(onClick = onDismiss) { Text("Cancel") }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              if (title.isNotBlank()) {
                onSave(
                  TestCaseEntity(
                    title = title.trim(),
                    suite = suite.trim().ifBlank { "Default Suite" },
                    type = type,
                    priority = priority.uppercase().trim().ifBlank { "MEDIUM" },
                    description = description.trim(),
                    steps = steps.trim(),
                    expectedResult = expectedResult.trim()
                  )
                )
              }
            },
            enabled = title.isNotBlank()
          ) {
            Text("Save Case")
          }
        }
      }
    }
  }
}

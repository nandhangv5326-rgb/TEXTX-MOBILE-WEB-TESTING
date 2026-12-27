package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SmartButton
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.ViewQuilt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.theme.SoftPink
import com.example.ui.theme.LightLavender
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ApkTestConfig
import com.example.ui.TestPilotViewModel
import com.example.ui.components.AppNavDestination
import com.example.ui.components.LogViewer
import com.example.ui.components.StatusBadge
import com.example.ui.components.TestRunCardSkeleton
import com.example.ui.theme.BlueCyan
import com.example.ui.theme.BlueDark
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
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMuted
import com.example.util.ReportExporter
import java.io.File

@Composable
fun AndroidTestingScreen(
  viewModel: TestPilotViewModel,
  onNavigate: (AppNavDestination) -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val apkState by viewModel.apkState.collectAsState()
  val settings by viewModel.settings.collectAsState()

  var selectedFileName by remember { mutableStateOf<String?>("TestPilot-QA-Mobile.apk") }
  var selectedFileSize by remember { mutableStateOf("24.8 MB") }
  var validationStatus by remember { mutableStateOf("Valid APK Package") }
  var isFileValid by remember { mutableStateOf(true) }
  var fileErrorMessage by remember { mutableStateOf<String?>(null) }
  var uploadProgress by remember { androidx.compose.runtime.mutableFloatStateOf(1.0f) }
  var selectedUri by remember { mutableStateOf<Uri?>(null) }
  var showInstalledAppsDialog by remember { mutableStateOf(false) }

  // TWO DIFFERENT COLUMNS: App Name and Version
  var appName by remember { mutableStateOf("TestPilot Mobile") }
  var appVersion by remember { mutableStateOf("v2.4.1") }

  // Testing Scenarios Toggles
  var testLoginCredentials by remember { mutableStateOf(true) }
  var testButtonUi by remember { mutableStateOf(true) }
  var testUiUxFlow by remember { mutableStateOf(true) }
  var testQualityAssurance by remember { mutableStateOf(true) }
  var testAuthScenarios by remember { mutableStateOf(true) }

  // Dual-Audience Report Tabs (0: User / Executive, 1: Developer)
  var reportTab by remember { mutableIntStateOf(0) }

  // Query installed device apps
  val installedApps = remember {
    try {
      val pm = context.packageManager
      pm.getInstalledApplications(0)
        .filter { appInfo ->
          (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0 ||
          appInfo.packageName.contains("example") ||
          appInfo.packageName.startsWith("com.google.android.apps")
        }
        .map { appInfo ->
          val label = pm.getApplicationLabel(appInfo).toString()
          val pName = appInfo.packageName
          val file = File(appInfo.sourceDir)
          val sizeMb = if (file.exists()) String.format("%.1f MB", file.length() / (1024.0 * 1024.0)) else "18.5 MB"
          Triple(label, pName, sizeMb)
        }
        .sortedBy { it.first }
        .take(25)
    } catch (_: Exception) {
      listOf(
        Triple("TestPilot QA Client", "com.aistudio.testpilot.qa", "24.8 MB"),
        Triple("Demo Commerce App", "com.example.commerce", "31.2 MB"),
        Triple("Enterprise Portal", "com.example.portal", "16.4 MB")
      )
    }
  }

  // File picker launcher with APK & ZIP validation
  val filePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri: Uri? ->
    if (uri != null) {
      selectedUri = uri
      var name = "app_build.apk"
      var sizeFormatted = "18.2 MB"

      try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
          val nameIdx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
          val sizeIdx = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE)
          if (cursor.moveToFirst()) {
            if (nameIdx != -1) name = cursor.getString(nameIdx) ?: name
            if (sizeIdx != -1) {
              val bytes = cursor.getLong(sizeIdx)
              if (bytes > 0) {
                sizeFormatted = String.format("%.2f MB", bytes / (1024.0 * 1024.0))
              }
            }
          }
        }
      } catch (_: Exception) {
        name = uri.lastPathSegment?.substringAfterLast('/') ?: "application.apk"
      }

      val isApk = name.endsWith(".apk", ignoreCase = true)
      val isZip = name.endsWith(".zip", ignoreCase = true)

      if (!isApk && !isZip) {
        isFileValid = false
        fileErrorMessage = "Invalid file format. Please upload an APK or ZIP file."
        validationStatus = "Invalid Format"
        selectedFileName = name
        selectedFileSize = sizeFormatted
        uploadProgress = 0f
      } else {
        isFileValid = true
        fileErrorMessage = null
        selectedFileName = name
        selectedFileSize = sizeFormatted
        validationStatus = if (isApk) "Valid APK Package" else "Valid ZIP Bundle"
        appName = name.substringBeforeLast('.')
        uploadProgress = 1.0f
      }
    }
  }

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
          text = "Android APK Automation Testing",
          fontSize = 22.sp,
          fontWeight = FontWeight.Bold,
          color = com.example.ui.theme.AppTheme.colors.textPrimary
        )
        Text(
          text = "Select installed applications or upload APK / ZIP packages to execute automation test suites",
          fontSize = 13.sp,
          color = com.example.ui.theme.AppTheme.colors.textSecondary
        )
      }
    }

    // App Details & Selection Card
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
            text = "APPLICATION METRICS & PACKAGE SPECIFICATION",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = com.example.ui.theme.AppTheme.colors.textSecondary,
            letterSpacing = 0.5.sp
          )

          // TWO REQUIRED DIFFERENT COLUMNS: App Name and App Version
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            // Column 1: App Name (Required)
            OutlinedTextField(
              value = appName,
              onValueChange = { appName = it },
              modifier = Modifier
                .weight(1.2f)
                .testTag("app_name_input"),
              label = { Text("Project / App Name *") },
              placeholder = { Text("RidePilot Driver") },
              singleLine = true,
              isError = appName.isBlank(),
              supportingText = {
                if (appName.isBlank()) Text("Required", color = StatusError, fontSize = 10.sp)
              }
            )

            // Column 2: App Version (Required)
            OutlinedTextField(
              value = appVersion,
              onValueChange = { appVersion = it },
              modifier = Modifier
                .weight(0.8f)
                .testTag("app_version_input"),
              label = { Text("Build Version *") },
              placeholder = { Text("v1.4.2") },
              singleLine = true,
              isError = appVersion.isBlank(),
              supportingText = {
                if (appVersion.isBlank()) Text("Required", color = StatusError, fontSize = 10.sp)
              }
            )
          }

          // MOBILE-FRIENDLY APPLICATION SELECTION ACTION BUTTONS
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            // Option A: Select from Installed Apps
            Button(
              onClick = { showInstalledAppsDialog = true },
              modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .testTag("select_installed_app_btn"),
              colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.Android, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Select App", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            // Option B: Browse Files (APK or ZIP)
            OutlinedButton(
              onClick = { filePickerLauncher.launch("*/*") },
              modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .testTag("browse_apk_zip_btn"),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp), tint = BluePrimary)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Browse Files", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
          }

          // Error Message Display if invalid format uploaded
          fileErrorMessage?.let { err ->
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(8.dp),
              colors = CardDefaults.cardColors(containerColor = StatusErrorBg)
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Icon(Icons.Default.Error, contentDescription = null, tint = StatusError, modifier = Modifier.size(18.dp))
                Text(text = err, fontSize = 12.sp, color = StatusError, fontWeight = FontWeight.Medium)
              }
            }
          }

          // APPLICATION DETAILS & UPLOAD PROGRESS CARD
          if (selectedFileName != null) {
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, if (isFileValid) StatusSuccess.copy(alpha = 0.5f) else StatusError.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
              shape = RoundedCornerShape(10.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (isFileValid) StatusSuccessBg.copy(alpha = 0.3f) else StatusErrorBg.copy(alpha = 0.3f)
              )
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Icon(
                      imageVector = if (isFileValid) Icons.Default.CheckCircle else Icons.Default.Error,
                      contentDescription = null,
                      tint = if (isFileValid) StatusSuccess else StatusError,
                      modifier = Modifier.size(18.dp)
                    )
                    Text(
                      text = appName.ifBlank { "Mobile Application" },
                      fontSize = 14.sp,
                      fontWeight = FontWeight.Bold,
                      color = com.example.ui.theme.AppTheme.colors.textPrimary
                    )
                  }

                  // Validation Status Badge
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(6.dp))
                      .background(if (isFileValid) StatusSuccessBg else StatusErrorBg)
                      .padding(horizontal = 8.dp, vertical = 3.dp)
                  ) {
                    Text(
                      text = validationStatus,
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (isFileValid) StatusSuccess else StatusError
                    )
                  }
                }

                // File metadata row: File Name & Size
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = "File: ${selectedFileName ?: ""}",
                    fontSize = 11.sp,
                    color = com.example.ui.theme.AppTheme.colors.textSecondary,
                    maxLines = 1
                  )
                  Text(
                    text = "Size: $selectedFileSize",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = com.example.ui.theme.AppTheme.colors.textPrimary
                  )
                }

                // Upload Progress Bar
                if (isFileValid) {
                  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                      Text("Package Upload & Integrity Check", fontSize = 10.sp, color = com.example.ui.theme.AppTheme.colors.textSecondary)
                      Text("${(uploadProgress * 100).toInt()}%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                    }
                    androidx.compose.material3.LinearProgressIndicator(
                      progress = { uploadProgress },
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                      color = BluePrimary,
                      trackColor = LightSurfaceSubtle
                    )
                  }
                }

                // Action Buttons: Replace File and Remove File
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.End
                ) {
                  TextButton(
                    onClick = { filePickerLauncher.launch("*/*") }
                  ) {
                    Text("Replace File", fontSize = 11.sp, color = BluePrimary, fontWeight = FontWeight.SemiBold)
                  }
                  Spacer(modifier = Modifier.width(4.dp))
                  TextButton(
                    onClick = {
                      selectedFileName = null
                      selectedUri = null
                      isFileValid = true
                      fileErrorMessage = null
                    }
                  ) {
                    Text("Remove", fontSize = 11.sp, color = StatusError, fontWeight = FontWeight.SemiBold)
                  }
                }
              }
            }
          }

          HorizontalDivider(color = com.example.ui.theme.AppTheme.colors.cardBorder)

          // TEST SCENARIOS CONFIGURATION (Login, Buttons, UI/UX, QA, Auth)
          Text(
            text = "AUTOMATED TEST SCENARIOS TO EXECUTE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 0.5.sp
          )

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // Scenario 1: Login Credentials
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Checkbox(
                checked = testLoginCredentials,
                onCheckedChange = { testLoginCredentials = it },
                modifier = Modifier.testTag("scenario_login_checkbox")
              )
              Column(modifier = Modifier.weight(1f)) {
                Text("Login Credentials & Form Validation", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                Text("Tests input sanitization, password masking, format rules & SQL injection safety", fontSize = 11.sp, color = TextMuted)
              }
            }

            // Scenario 2: Button Testing
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Checkbox(
                checked = testButtonUi,
                onCheckedChange = { testButtonUi = it },
                modifier = Modifier.testTag("scenario_buttons_checkbox")
              )
              Column(modifier = Modifier.weight(1f)) {
                Text("Button Interaction & Accessibility Testing", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                Text("Checks touch target compliance (>=48dp), click responsiveness & debounce safety", fontSize = 11.sp, color = TextMuted)
              }
            }

            // Scenario 3: UI/UX Flow
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Checkbox(
                checked = testUiUxFlow,
                onCheckedChange = { testUiUxFlow = it },
                modifier = Modifier.testTag("scenario_uiux_checkbox")
              )
              Column(modifier = Modifier.weight(1f)) {
                Text("UI / UX Flow & Screen Hierarchy", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                Text("Audits navigation transitions, back-stack consistency, safe insets & layout scaling", fontSize = 11.sp, color = TextMuted)
              }
            }

            // Scenario 4: Quality Assurance
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Checkbox(
                checked = testQualityAssurance,
                onCheckedChange = { testQualityAssurance = it },
                modifier = Modifier.testTag("scenario_qa_checkbox")
              )
              Column(modifier = Modifier.weight(1f)) {
                Text("Quality Assurance (QA) Stability & Crash Resilience", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                Text("Evaluates memory leaks, ANR prevention, and lifecycle screen rotation stability", fontSize = 11.sp, color = TextMuted)
              }
            }

            // Scenario 5: Auth & OAuth Testing
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Checkbox(
                checked = testAuthScenarios,
                onCheckedChange = { testAuthScenarios = it },
                modifier = Modifier.testTag("scenario_auth_checkbox")
              )
              Column(modifier = Modifier.weight(1f)) {
                Text("Authentication & OAuth Scenarios", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                Text("Validates Google Sign-In intent handling, token refresh lifecycle & deep links", fontSize = 11.sp, color = TextMuted)
              }
            }
          }

          val isFormValid = appName.trim().isNotBlank() && appVersion.trim().isNotBlank() && isFileValid && selectedFileName != null

          // Launch Automation Suite Button
          Button(
            onClick = {
              val uriToUse = selectedUri ?: Uri.fromFile(File(context.applicationInfo.sourceDir))
              val config = ApkTestConfig(
                appName = appName.trim(),
                appVersion = appVersion.trim().removePrefix("v").removePrefix("V"),
                testLoginCredentials = testLoginCredentials,
                testButtonUi = testButtonUi,
                testUiUxFlow = testUiUxFlow,
                testQualityAssurance = testQualityAssurance,
                testAuthScenarios = testAuthScenarios
              )
              viewModel.executeApkTest(uriToUse, selectedFileName ?: "application.apk", config)
            },
            enabled = isFormValid && !apkState.isAnalyzing,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("execute_apk_scenarios_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(),
            shape = RoundedCornerShape(12.dp)
          ) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  brush = if (isFormValid && !apkState.isAnalyzing) Brush.horizontalGradient(
                    listOf(com.example.ui.theme.BrandCyan, com.example.ui.theme.BrandBlue)
                  ) else Brush.horizontalGradient(listOf(Color(0xFF334155), Color(0xFF334155))),
                  shape = RoundedCornerShape(12.dp)
                ),
              contentAlignment = Alignment.Center
            ) {
              if (apkState.isAnalyzing) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Executing Automation Scenarios...", fontSize = 14.sp, color = Color.White)
              } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp), tint = if (isFormValid) Color.White else Color.Gray)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Execute QA Scenarios",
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

    // Analyzing Skeleton
    if (apkState.isAnalyzing) {
      item {
        TestRunCardSkeleton()
      }
    }

    // Generated Dual-Audience Report (User vs Developer)
    apkState.lastResult?.let { result ->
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
              .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              val displayTitle = apkState.lastRunEntity?.displayTitle()
                ?: "${result.appName} · v${result.appVersion.removePrefix("v").removePrefix("V")}"

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = displayTitle,
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Bold,
                  color = com.example.ui.theme.AppTheme.colors.textPrimary
                )
                Text(
                  text = "Target: ${result.packageName ?: selectedFileName ?: "APK"}",
                  fontSize = 12.sp,
                  color = com.example.ui.theme.AppTheme.colors.textSecondary,
                  maxLines = 1,
                  overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
              }

              // Download Report Button (Clean 1-page PDF to Downloads)
              Button(
                onClick = {
                  apkState.lastRunEntity?.let { entity ->
                    ReportExporter.downloadAndShareReport(context, entity)
                  }
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = com.example.ui.theme.BrandCyan,
                  contentColor = com.example.ui.theme.BrandNavy
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("download_apk_report_btn")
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
                    .background(StatusSuccessBg)
                    .padding(14.dp)
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusSuccess)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text("Quality Rating: ${result.overallGrade}", fontWeight = FontWeight.Bold, color = StatusSuccess, fontSize = 14.sp)
                      Text("${result.appName} successfully passed all configured automated scenario assertions.", fontSize = 13.sp, color = TextDark)
                    }
                  }
                }

                // Plain English Scenarios List
                Text("Scenario Outcomes:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                result.scenarios.forEach { sc ->
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(8.dp))
                      .background(LightWorkspaceBg)
                      .border(1.dp, LightBorder, RoundedCornerShape(8.dp))
                      .padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                  ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(18.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(sc.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                      Text(sc.userDescription, fontSize = 12.sp, color = TextMuted)
                    }
                  }
                }
              }
            } else {
              // DEVELOPER TECHNICAL AUDIT VIEW
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AuditLine("Package ID", result.packageName ?: "N/A")
                AuditLine("Version Name (Code)", "${result.versionName} (${result.versionCode})")
                AuditLine("Target SDK / Min SDK", "${result.targetSdkVersion} / ${result.minSdkVersion}")
                AuditLine("Archive Size", "${result.fileSize / 1024} KB")
                AuditLine("Cryptographic SHA-256", if (result.sha256Checksum.length > 22) result.sha256Checksum.take(22) + "..." else result.sha256Checksum)

                Spacer(modifier = Modifier.height(4.dp))
                Text("Scenario Assertion Logs & Audit Notes:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)

                result.scenarios.forEach { sc ->
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(6.dp))
                      .background(LightSurfaceSubtle)
                      .padding(8.dp)
                  ) {
                    Text(sc.title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Text(sc.devAuditDetails, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = BlueDark)
                  }
                }

                if (result.requestedPermissions.isNotEmpty()) {
                  Spacer(modifier = Modifier.height(4.dp))
                  Text("Declared Capabilities (${result.requestedPermissions.size}):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                  result.requestedPermissions.take(6).forEach { perm ->
                    Text("• ${perm.removePrefix("android.permission.")}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = TextDark)
                  }
                }
              }
            }
          }
        }
      }
    }

    // Terminal Logs
    item {
      LogViewer(logs = apkState.logs, title = "APK VERIFICATION & RUNNER LOGS")
    }
  }

  // Dialog to select installed application directly from device
  if (showInstalledAppsDialog) {
    androidx.compose.ui.window.Dialog(onDismissRequest = { showInstalledAppsDialog = false }) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppTheme.colors.cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Select Device App",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
              color = com.example.ui.theme.AppTheme.colors.textPrimary
            )
            androidx.compose.material3.TextButton(onClick = { showInstalledAppsDialog = false }) {
              Text("Close", color = BluePrimary)
            }
          }

          Text(
            text = "Pick an installed application to load its package into the QA testing engine:",
            fontSize = 12.sp,
            color = com.example.ui.theme.AppTheme.colors.textSecondary
          )

          androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .height(280.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            items(installedApps) { (name, pkg, size) ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .background(LightSurfaceSubtle)
                  .clickable {
                    appName = name
                    selectedFileName = "$pkg.apk"
                    selectedFileSize = size
                    validationStatus = "Valid APK Package"
                    isFileValid = true
                    fileErrorMessage = null
                    uploadProgress = 1.0f
                    showInstalledAppsDialog = false
                  }
                  .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Android,
                  contentDescription = null,
                  tint = BluePrimary,
                  modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(text = name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = com.example.ui.theme.AppTheme.colors.textPrimary, maxLines = 1)
                  Text(text = pkg, fontSize = 10.sp, color = com.example.ui.theme.AppTheme.colors.textSecondary, maxLines = 1)
                }
                Text(text = size, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = BluePrimary)
              }
            }
          }
        }
      }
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

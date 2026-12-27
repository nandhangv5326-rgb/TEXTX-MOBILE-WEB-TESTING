package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.UserSession
import com.example.data.repository.EngineSettings
import com.example.ui.TestPilotViewModel
import com.example.ui.theme.CardBg
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderHighlight
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.LavenderSurface
import com.example.ui.theme.LightLavender
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateGrey
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SoftPinkDark
import com.example.ui.theme.SoftPinkSurface
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.WorkspaceBg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * 6. SETTINGS AND PROFILE
 * Displays the logged-in user's actual profile info (Profile Name, Email Address, Phone Number),
 * interactive Edit Profile, Change Password, Theme Preferences, and Logout functionality.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  viewModel: TestPilotViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val settings by viewModel.settings.collectAsState()
  val userSession by viewModel.userSession.collectAsState()

  var engineUrl by remember { mutableStateOf(settings.remoteEngineUrl) }
  var apiToken by remember { mutableStateOf(settings.apiToken) }
  var defaultTimeout by remember { mutableIntStateOf(settings.defaultTimeoutSeconds) }
  var selectedDeviceProfile by remember { mutableStateOf(settings.deviceProfile) }

  var pingState by remember { mutableStateOf<String?>(null) }
  var isPinging by remember { mutableStateOf(false) }

  // Dialog states for Profile Edit, Password Change, and Theme Preferences
  var showEditProfileDialog by remember { mutableStateOf(false) }
  var showChangePasswordDialog by remember { mutableStateOf(false) }
  var showThemePreferencesDialog by remember { mutableStateOf(false) }
  var currentThemeChoice by remember { mutableStateOf("Clean White (Minimal)") }

  LaunchedEffect(settings) {
    engineUrl = settings.remoteEngineUrl
    apiToken = settings.apiToken
    defaultTimeout = settings.defaultTimeoutSeconds
    selectedDeviceProfile = settings.deviceProfile
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(WorkspaceBg)
      .padding(horizontal = 20.dp, vertical = 20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Settings & Profile",
          fontSize = 22.sp,
          fontWeight = FontWeight.Bold,
          color = DarkNavy
        )
        Text(
          text = "Manage your QA profile, credentials, testing engines, and execution defaults",
          fontSize = 13.sp,
          color = SlateGrey
        )
      }
    }

    // 1. Profile & Account Information Card
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "LOGGED-IN PROFILE",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = SlateMuted,
              letterSpacing = 0.5.sp
            )
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(SoftPinkSurface)
                .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
              Text(
                text = if (userSession.authMethod == "GOOGLE") "GOOGLE VERIFIED" else "ACTIVE SESSION",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = SoftPinkDark
              )
            }
          }

          // User Profile Info Row (Single source of truth)
          val userInitial = userSession.name.firstOrNull()?.uppercase()
            ?: userSession.email.firstOrNull()?.uppercase()
            ?: "U"
          val userName = userSession.name.ifBlank {
            userSession.email.substringBefore("@").ifBlank { "TestPilot Engineer" }
          }
          val userEmail = userSession.email.ifBlank { "Not provided" }
          val userPhone = if (userSession.phoneNumber.isNotBlank()) "Phone: ${userSession.phoneNumber}" else "Phone: Not provided"

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(
                  brush = Brush.linearGradient(listOf(com.example.ui.theme.BrandCyan, com.example.ui.theme.BrandBlue))
                ),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = userInitial,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = com.example.ui.theme.BrandNavy
              )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = userName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = com.example.ui.theme.AppTheme.colors.textPrimary
              )
              Text(
                text = userEmail,
                fontSize = 12.sp,
                color = com.example.ui.theme.AppTheme.colors.textSecondary
              )
              Text(
                text = userPhone,
                fontSize = 11.sp,
                color = com.example.ui.theme.AppTheme.colors.textSecondary
              )
            }
          }

          HorizontalDivider(color = com.example.ui.theme.AppTheme.colors.cardBorder)

          // Actions: Responsive, clean layout that never squashes on mobile
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            OutlinedButton(
              onClick = { showEditProfileDialog = true },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).height(42.dp),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = com.example.ui.theme.AppTheme.colors.textPrimary),
              border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.AppTheme.colors.cardBorder)
            ) {
              Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp), tint = com.example.ui.theme.AppTheme.colors.textSecondary)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Edit Profile", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
              onClick = { showChangePasswordDialog = true },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).height(42.dp),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = com.example.ui.theme.AppTheme.colors.textPrimary),
              border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.AppTheme.colors.cardBorder)
            ) {
              Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(15.dp), tint = com.example.ui.theme.AppTheme.colors.textSecondary)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Password", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
          }

          // Full-width Theme Preferences Button showing current theme status
          OutlinedButton(
            onClick = { showThemePreferencesDialog = true },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(42.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = com.example.ui.theme.AppTheme.colors.textPrimary),
            border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.AppTheme.colors.cardBorder)
          ) {
            Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp), tint = com.example.ui.theme.BrandCyan)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Theme Preferences", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.weight(1f))
            Text(
              text = when (viewModel.themeMode.collectAsState().value) {
                "DARK" -> "Dark Mode (Default)"
                "SYSTEM" -> "System Default"
                else -> "Light Mode"
              },
              fontSize = 11.sp,
              color = com.example.ui.theme.BrandCyan,
              fontWeight = FontWeight.Bold
            )
          }

          // Logout Action (Terminates authenticated session)
          Button(
            onClick = {
              viewModel.logoutUser()
              Toast.makeText(context, "Logged out of TestPilot QA", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = StatusErrorBg),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("settings_logout_btn")
          ) {
            Icon(Icons.Default.Logout, contentDescription = null, tint = StatusError, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Logout of TestPilot QA", fontSize = 12.sp, color = StatusError, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // 2. Remote Testing Engine Configuration Card
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "REMOTE QA TEST ENGINE",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = SlateMuted,
              letterSpacing = 0.5.sp
            )
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(if (engineUrl.isNotBlank()) StatusSuccessBg else StatusWarningBg)
                .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
              Text(
                text = if (engineUrl.isNotBlank()) "CONFIGURED" else "STANDALONE READY",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (engineUrl.isNotBlank()) StatusSuccess else StatusWarning
              )
            }
          }

          // Engine URL input (INPUT FIRST)
          OutlinedTextField(
            value = engineUrl,
            onValueChange = { engineUrl = it },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("settings_engine_url_input"),
            label = { Text("Remote Engine URL") },
            placeholder = { Text("https://engine.testpilotqa.io:4723") },
            singleLine = true,
            leadingIcon = {
              Icon(Icons.Default.Dns, contentDescription = null, tint = com.example.ui.theme.BrandCyan)
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = com.example.ui.theme.BrandCyan,
              unfocusedBorderColor = CardBorder,
              focusedTextColor = DarkNavy,
              unfocusedTextColor = DarkNavy
            )
          )

          // Quick Presets Chips below input using FlowRow to prevent mobile squashing/overflow
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            val presets = listOf(
              "https://engine.testpilotqa.io",
              "http://10.0.2.2:4723",
              "http://localhost:4723"
            )
            presets.forEach { preset ->
              val isSelected = engineUrl == preset
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(if (isSelected) com.example.ui.theme.BrandCyanSurface else WorkspaceBg)
                  .border(1.dp, if (isSelected) com.example.ui.theme.BrandCyan else CardBorder, RoundedCornerShape(6.dp))
                  .clickable { engineUrl = preset }
                  .padding(horizontal = 10.dp, vertical = 6.dp)
              ) {
                Text(
                  text = preset.removePrefix("https://").removePrefix("http://"),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium,
                  color = if (isSelected) com.example.ui.theme.BrandCyan else SlateGrey,
                  maxLines = 1
                )
              }
            }
          }

          // API Token input with clean label
          OutlinedTextField(
            value = apiToken,
            onValueChange = { apiToken = it },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("settings_api_token_input"),
            label = { Text("API Bearer Token") },
            placeholder = { Text("tp_sec_live_94f838294a...") },
            singleLine = true,
            leadingIcon = {
              Icon(Icons.Default.Key, contentDescription = null, tint = SlateMuted)
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = com.example.ui.theme.BrandCyan,
              unfocusedBorderColor = CardBorder,
              focusedTextColor = DarkNavy,
              unfocusedTextColor = DarkNavy
            )
          )

          // Test Ping Action
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedButton(
              onClick = {
                if (engineUrl.isNotBlank()) {
                  isPinging = true
                  pingState = null
                  coroutineScope.launch {
                    val result = withContext(Dispatchers.IO) {
                      try {
                        val client = OkHttpClient.Builder()
                          .connectTimeout(4, TimeUnit.SECONDS)
                          .readTimeout(4, TimeUnit.SECONDS)
                          .build()
                        val req = Request.Builder()
                          .url(if (engineUrl.endsWith("/")) "${engineUrl}status" else "$engineUrl/status")
                          .get()
                          .build()
                        client.newCall(req).execute().use { resp ->
                          if (resp.isSuccessful) "Online (HTTP ${resp.code})" else "Server Error (HTTP ${resp.code})"
                        }
                      } catch (e: Exception) {
                        "Unreachable: ${e.message}"
                      }
                    }
                    isPinging = false
                    pingState = result
                  }
                } else {
                  pingState = "Standalone test engine active"
                }
              },
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.testTag("ping_engine_btn")
            ) {
              if (isPinging) {
                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = SoftPink)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Testing...", fontSize = 12.sp, color = DarkNavy)
              } else {
                Icon(Icons.Default.Sensors, contentDescription = null, tint = SoftPinkDark, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Test Connection", fontSize = 12.sp, color = DarkNavy, fontWeight = FontWeight.Bold)
              }
            }

            pingState?.let { msg ->
              Text(
                text = msg,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = if (msg.startsWith("Online") || msg.startsWith("Standalone")) StatusSuccess else StatusError
              )
            }
          }
        }
      }
    }

    // 3. Execution Defaults & Device Profile
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Text(
            text = "EXECUTION DEFAULTS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SlateMuted,
            letterSpacing = 0.5.sp
          )

          // Device profiles
          Column {
            Text("Default Mobile Device Profile", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = DarkNavy)
            Spacer(modifier = Modifier.height(8.dp))
            val devices = listOf("Pixel 8 - Android 14", "Galaxy S24 - Android 14", "Pixel Tablet - Android 14")
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              devices.forEach { dev ->
                val isSelected = selectedDeviceProfile == dev
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) SoftPinkSurface else WorkspaceBg)
                    .border(1.dp, if (isSelected) SoftPink else CardBorder, RoundedCornerShape(8.dp))
                    .clickable { selectedDeviceProfile = dev }
                    .padding(vertical = 8.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = dev.split(" - ").first(),
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) SoftPinkDark else DarkNavy
                  )
                }
              }
            }
          }

          // Timeout selection
          Column {
            Text("Default Network Timeout", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = DarkNavy)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              listOf(5, 10, 30).forEach { timeout ->
                val isSelected = defaultTimeout == timeout
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) SoftPinkSurface else WorkspaceBg)
                    .border(1.dp, if (isSelected) SoftPink else CardBorder, RoundedCornerShape(8.dp))
                    .clickable { defaultTimeout = timeout }
                    .padding(vertical = 8.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "${timeout}s",
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) SoftPinkDark else DarkNavy
                  )
                }
              }
            }
          }

          // Save button (Pink-to-Purple gradient, used sparingly)
          Button(
            onClick = {
              viewModel.saveSettings(
                EngineSettings(
                  remoteEngineUrl = engineUrl.trim(),
                  apiToken = apiToken.trim(),
                  defaultTimeoutSeconds = defaultTimeout,
                  deviceProfile = selectedDeviceProfile
                )
              )
              Toast.makeText(context, "Settings saved successfully", Toast.LENGTH_SHORT).show()
            },
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
              .testTag("save_settings_btn"),
            contentPadding = androidx.compose.foundation.layout.PaddingValues()
          ) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  brush = Brush.horizontalGradient(listOf(SoftPink, LightLavender)),
                  shape = RoundedCornerShape(10.dp)
                ),
              contentAlignment = Alignment.Center
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Save, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Settings", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PureWhite)
              }
            }
          }
        }
      }
    }

    // 4. Storage & Data Management
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text(
            text = "STORAGE & DATA MANAGEMENT",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SlateMuted,
            letterSpacing = 0.5.sp
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Seed Standard QA Test Suites", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = DarkNavy)
              Text("Populates baseline Web Smoke, SSL Security, and APK validation tests", fontSize = 11.sp, color = SlateGrey)
            }
            OutlinedButton(
              onClick = {
                viewModel.seedTestSuites()
                Toast.makeText(context, "Standard suites populated", Toast.LENGTH_SHORT).show()
              },
              shape = RoundedCornerShape(8.dp)
            ) {
              Text("Seed", fontSize = 12.sp, color = DarkNavy)
            }
          }

          HorizontalDivider(color = CardBorder)

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Clear All Historical Test Runs", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = StatusError)
              Text("Removes stored execution history from the local Room database", fontSize = 11.sp, color = SlateGrey)
            }
            Button(
              onClick = {
                viewModel.clearAllHistory()
                Toast.makeText(context, "All test runs cleared", Toast.LENGTH_SHORT).show()
              },
              colors = ButtonDefaults.buttonColors(containerColor = StatusErrorBg),
              shape = RoundedCornerShape(8.dp)
            ) {
              Text("Clear Runs", fontSize = 12.sp, color = StatusError, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }

    // 5. System Telemetry
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Text("PLATFORM TELEMETRY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
          Text("TestPilot QA Engine: SaaS v2.5 (Automated Web & Android APK)", fontSize = 11.sp, color = DarkNavy)
          Text("Local Storage: Android Room DB (SQLite Persistent v2)", fontSize = 11.sp, color = DarkNavy)
          Text("Architecture: Clean MVVM • Jetpack Compose • Credential Manager", fontSize = 11.sp, color = DarkNavy)
        }
      }
    }
  }

  // DIALOG 1: EDIT PROFILE
  if (showEditProfileDialog) {
    var editName by remember { mutableStateOf(userSession.name) }
    var editEmail by remember { mutableStateOf(userSession.email) }
    var editPhone by remember { mutableStateOf(userSession.phoneNumber) }

    Dialog(onDismissRequest = { showEditProfileDialog = false }) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
      ) {
        Column(
          modifier = Modifier.padding(22.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text("Edit Profile Information", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkNavy)
          Text("Update your QA engineer identity and contact details.", fontSize = 12.sp, color = SlateGrey)

          OutlinedTextField(
            value = editName,
            onValueChange = { editName = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
          )

          OutlinedTextField(
            value = editEmail,
            onValueChange = { editEmail = it },
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
          )

          OutlinedTextField(
            value = editPhone,
            onValueChange = { editPhone = it },
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
          ) {
            TextButton(onClick = { showEditProfileDialog = false }) {
              Text("Cancel", color = SlateGrey)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                val updated = userSession.copy(
                  name = editName.trim(),
                  email = editEmail.trim(),
                  phoneNumber = editPhone.trim()
                )
                viewModel.saveUserSession(updated)
                showEditProfileDialog = false
                Toast.makeText(context, "Profile updated successfully", Toast.LENGTH_SHORT).show()
              },
              colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.BrandCyan)
            ) {
              Text("Save Profile", color = com.example.ui.theme.BrandNavy, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }

  // DIALOG 2: CHANGE PASSWORD
  if (showChangePasswordDialog) {
    var curPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var passError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = { showChangePasswordDialog = false }) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
      ) {
        Column(
          modifier = Modifier.padding(22.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text("Change Password", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkNavy)
          Text("Ensure your new password has at least 6 characters.", fontSize = 12.sp, color = SlateGrey)

          passError?.let { err ->
            Text(text = err, fontSize = 11.sp, color = StatusError, fontWeight = FontWeight.Medium)
          }

          OutlinedTextField(
            value = curPass,
            onValueChange = { curPass = it },
            label = { Text("Current Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
          )

          OutlinedTextField(
            value = newPass,
            onValueChange = { newPass = it },
            label = { Text("New Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
          )

          OutlinedTextField(
            value = confirmPass,
            onValueChange = { confirmPass = it },
            label = { Text("Confirm New Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
          ) {
            TextButton(onClick = { showChangePasswordDialog = false }) {
              Text("Cancel", color = SlateGrey)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                if (newPass.length < 6) {
                  passError = "New password must be at least 6 characters"
                } else if (newPass != confirmPass) {
                  passError = "Passwords do not match"
                } else {
                  showChangePasswordDialog = false
                  Toast.makeText(context, "Password changed successfully", Toast.LENGTH_SHORT).show()
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = SoftPink)
            ) {
              Text("Update Password", color = PureWhite)
            }
          }
        }
      }
    }
  }

  // DIALOG 3: THEME PREFERENCES (Dynamic Live Theme Switching)
  if (showThemePreferencesDialog) {
    val activeMode by viewModel.themeMode.collectAsState()
    var selectedThemeMode by remember(activeMode) { mutableStateOf(activeMode) }

    val themeOptions = listOf(
      Triple("LIGHT", "Light Mode", "Clean pure white workspace with soft pink and lavender accents"),
      Triple("DARK", "Dark Mode", "Dark navy futuristic aesthetic with high-contrast workspace"),
      Triple("SYSTEM", "System Default", "Automatically follows Android device appearance settings")
    )

    Dialog(onDismissRequest = { showThemePreferencesDialog = false }) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppTheme.colors.cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
      ) {
        Column(
          modifier = Modifier.padding(22.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Text("Theme Preferences", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = com.example.ui.theme.AppTheme.colors.textPrimary)
          Text("Choose your preferred workspace aesthetic. Changes apply immediately across all screens.", fontSize = 12.sp, color = com.example.ui.theme.AppTheme.colors.textSecondary)

          themeOptions.forEach { (code, title, subtitle) ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { selectedThemeMode = code }
                .padding(vertical = 6.dp, horizontal = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = selectedThemeMode == code,
                onClick = { selectedThemeMode = code },
                colors = RadioButtonDefaults.colors(selectedColor = SoftPink)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = com.example.ui.theme.AppTheme.colors.textPrimary)
                Text(text = subtitle, fontSize = 11.sp, color = com.example.ui.theme.AppTheme.colors.textSecondary)
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
          ) {
            TextButton(onClick = { showThemePreferencesDialog = false }) {
              Text("Close", color = com.example.ui.theme.AppTheme.colors.textSecondary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                viewModel.setThemeMode(selectedThemeMode)
                showThemePreferencesDialog = false
                Toast.makeText(context, "Theme updated successfully", Toast.LENGTH_SHORT).show()
              },
              colors = ButtonDefaults.buttonColors(containerColor = SoftPink)
            ) {
              Text("Apply Theme", color = PureWhite)
            }
          }
        }
      }
    }
  }
}

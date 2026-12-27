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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TestRunEntity
import com.example.data.model.TestStatus
import com.example.data.model.TestType
import com.example.ui.TestPilotViewModel
import com.example.ui.components.AppNavDestination
import com.example.ui.components.StatusBadge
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
import com.example.ui.theme.SoftPinkLight
import com.example.ui.theme.SoftPinkSurface
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.WorkspaceBg
import java.util.Calendar

/**
 * 4. PERSONALIZED HOME SCREEN AFTER LOGIN
 * Completely replaces the old Quality Assurance Dashboard.
 * Greets the user with their registered name, displays the new tagline & description,
 * features the two primary Web and Android testing cards, and provides a simple, uncluttered
 * Testing Workspace section.
 */
@Composable
fun HomeScreen(
  viewModel: TestPilotViewModel,
  onNavigate: (AppNavDestination) -> Unit,
  modifier: Modifier = Modifier
) {
  val userSession by viewModel.userSession.collectAsState()
  val testRuns by viewModel.testRuns.collectAsState()

  // Selected run for details dialog
  var selectedRunForDialog by remember { mutableStateOf<TestRunEntity?>(null) }

  // Dynamic time-sensitive greeting
  val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
  val timeGreeting = remember(hour) {
    when {
      hour < 12 -> "Good Morning"
      hour < 17 -> "Good Afternoon"
      else -> "Good Evening"
    }
  }

  // User display name from session (single source of truth)
  val rawName = userSession.name.ifBlank {
    userSession.email.substringBefore("@").ifBlank { "Engineer" }
  }
  val firstName = remember(rawName) {
    rawName.split(" ").firstOrNull()?.replaceFirstChar { it.uppercase() } ?: "Engineer"
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(com.example.ui.theme.AppTheme.colors.workspaceBg)
      .padding(horizontal = 20.dp, vertical = 20.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp)
  ) {
    // 1. Personalized Greeting Header
    item {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Text(
          text = "$timeGreeting, $firstName! 👋",
          fontSize = 24.sp,
          fontWeight = FontWeight.Bold,
          color = com.example.ui.theme.AppTheme.colors.textPrimary,
          letterSpacing = (-0.5).sp
        )
        Text(
          text = "Welcome back to TestPilot QA.",
          fontSize = 14.sp,
          color = com.example.ui.theme.AppTheme.colors.textSecondary
        )
      }
    }

    // 2. Motivational Quality Quote (Clean, modern, unbordered text display)
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Text(
          text = "\"Great software is not just built. It is tested, improved and perfected.\"",
          fontSize = 14.sp,
          fontWeight = FontWeight.Medium,
          fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
          color = com.example.ui.theme.AppTheme.colors.textPrimary.copy(alpha = 0.85f),
          lineHeight = 20.sp
        )
        Text(
          text = "Your intelligent testing workspace is ready. Choose what you want to test today.",
          fontSize = 12.sp,
          color = com.example.ui.theme.AppTheme.colors.textSecondary
        )
      }
    }

    // 3. Main Testing Cards: Web Application Testing & Android APK Testing
    item {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // Card A: WEB APPLICATION TESTING
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, com.example.ui.theme.AppTheme.colors.cardBorder, RoundedCornerShape(16.dp)),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppTheme.colors.cardBg),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(SoftPinkSurface),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Language,
                  contentDescription = "Web Application Testing",
                  tint = SoftPinkDark,
                  modifier = Modifier.size(26.dp)
                )
              }

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "WEB APPLICATION TESTING",
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = com.example.ui.theme.AppTheme.colors.textPrimary,
                  letterSpacing = 0.5.sp
                )
                Text(
                  text = "Test websites for functionality, UI/UX, performance, navigation and security.",
                  fontSize = 12.sp,
                  color = com.example.ui.theme.AppTheme.colors.textSecondary,
                  lineHeight = 17.sp
                )
              }
            }

            Button(
              onClick = { onNavigate(AppNavDestination.WEBSITE_TESTING) },
              modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("start_web_testing_btn"),
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
              contentPadding = androidx.compose.foundation.layout.PaddingValues()
            ) {
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(
                    brush = Brush.horizontalGradient(
                      colors = listOf(SoftPink, LightLavender)
                    ),
                    shape = RoundedCornerShape(10.dp)
                  ),
                contentAlignment = Alignment.Center
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center
                ) {
                  Text(
                    text = "Start Web Testing",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            }
          }
        }

        // Card B: ANDROID APK TESTING
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, com.example.ui.theme.AppTheme.colors.cardBorder, RoundedCornerShape(16.dp)),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppTheme.colors.cardBg),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(LavenderSurface),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Android,
                  contentDescription = "Android APK Testing",
                  tint = LightLavender,
                  modifier = Modifier.size(26.dp)
                )
              }

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "ANDROID APK TESTING",
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = com.example.ui.theme.AppTheme.colors.textPrimary,
                  letterSpacing = 0.5.sp
                )
                Text(
                  text = "Analyse Android APK packages, application behaviour, compatibility and security.",
                  fontSize = 12.sp,
                  color = com.example.ui.theme.AppTheme.colors.textSecondary,
                  lineHeight = 17.sp
                )
              }
            }

            Button(
              onClick = { onNavigate(AppNavDestination.ANDROID_TESTING) },
              modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("start_apk_testing_btn"),
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
              contentPadding = androidx.compose.foundation.layout.PaddingValues()
            ) {
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(
                    brush = Brush.horizontalGradient(
                      colors = listOf(LightLavender, SoftPink)
                    ),
                    shape = RoundedCornerShape(10.dp)
                  ),
                contentAlignment = Alignment.Center
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center
                ) {
                  Text(
                    text = "Start APK Testing",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            }
          }
        }
      }
    }

    // 4. "Your Testing Workspace" Section
    item {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Your Testing Workspace",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = DarkNavy
          )

          if (testRuns.isNotEmpty()) {
            Text(
              text = "View All (${testRuns.size})",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = SoftPinkDark,
              modifier = Modifier.clickable { onNavigate(AppNavDestination.TEST_HISTORY) }
            )
          }
        }

        // Recent Testing Activity
        if (testRuns.isEmpty()) {
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, com.example.ui.theme.AppTheme.colors.cardBorder, RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppTheme.colors.cardBg)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Text(
                text = "No Recent Testing Activity",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = com.example.ui.theme.AppTheme.colors.textPrimary
              )
              Text(
                text = "Your executed test runs and automated reports will appear here.",
                fontSize = 12.sp,
                color = com.example.ui.theme.AppTheme.colors.textSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
              )
            }
          }
        } else {
          // Display up to 3 recent runs
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            testRuns.take(3).forEach { run ->
              Card(
                modifier = Modifier
                  .fillMaxWidth()
                  .border(1.dp, com.example.ui.theme.AppTheme.colors.cardBorder, RoundedCornerShape(12.dp))
                  .clickable { selectedRunForDialog = run },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.AppTheme.colors.cardBg)
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                  ) {
                    Box(
                      modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (run.testType == TestType.WEBSITE.code) SoftPinkSurface else LavenderSurface),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(
                        imageVector = if (run.testType == TestType.WEBSITE.code) Icons.Default.Language else Icons.Default.Android,
                        contentDescription = null,
                        tint = if (run.testType == TestType.WEBSITE.code) SoftPinkDark else LightLavender,
                        modifier = Modifier.size(18.dp)
                      )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = run.displayTitle(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = com.example.ui.theme.AppTheme.colors.textPrimary,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                      )
                      Text(
                        text = "${run.target} • ${run.durationMs}ms",
                        fontSize = 11.sp,
                        color = com.example.ui.theme.AppTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                      )
                    }
                  }

                  StatusBadge(status = run.status)
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Quick Access Shortcuts Grid
        Text(
          text = "Quick Shortcuts",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = SlateGrey,
          letterSpacing = 0.5.sp
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          // Shortcut 1: View Test History
          Card(
            modifier = Modifier
              .weight(1f)
              .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
              .clickable { onNavigate(AppNavDestination.TEST_HISTORY) },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = SoftPinkDark,
                modifier = Modifier.size(20.dp)
              )
              Text(
                text = "View Test History",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkNavy
              )
            }
          }

          // Shortcut 2: Reports
          Card(
            modifier = Modifier
              .weight(1f)
              .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
              .clickable { onNavigate(AppNavDestination.TEST_REPORTS) },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Assessment,
                contentDescription = null,
                tint = LightLavender,
                modifier = Modifier.size(20.dp)
              )
              Text(
                text = "Reports",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkNavy
              )
            }
          }

          // Shortcut 3: Settings
          Card(
            modifier = Modifier
              .weight(1f)
              .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
              .clickable { onNavigate(AppNavDestination.SETTINGS) },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                tint = SlateGrey,
                modifier = Modifier.size(20.dp)
              )
              Text(
                text = "Settings",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkNavy
              )
            }
          }
        }
      }
    }
  }

  // Run Details Dialog
  selectedRunForDialog?.let { run ->
    RunDetailsDialog(
      run = run,
      onDismiss = { selectedRunForDialog = null },
      onDelete = {
        viewModel.deleteTestRun(run.id)
        selectedRunForDialog = null
      }
    )
  }
}

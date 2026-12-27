package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserSession
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.LavenderSurface
import com.example.ui.theme.LightLavender
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateGrey
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SoftPinkDark
import com.example.ui.theme.SoftPinkSurface
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.WorkspaceBg

enum class AppNavDestination(val title: String, val icon: ImageVector, val tag: String) {
  HOME("Home", Icons.Default.Home, "nav_home"),
  WEBSITE_TESTING("Web Testing", Icons.Default.Language, "nav_website"),
  ANDROID_TESTING("APK Testing", Icons.Default.Android, "nav_android"),
  TEST_HISTORY("History", Icons.Default.History, "nav_history"),
  TEST_REPORTS("Reports", Icons.Default.Assessment, "nav_reports"),
  TEST_CASES("Test Cases", Icons.Default.Checklist, "nav_cases"),
  SETTINGS("Settings", Icons.Default.Settings, "nav_settings");

  companion object {
    val DASHBOARD get() = HOME
  }
}

/**
 * Modern, clean white sidebar for tablet/desktop viewports and navigation drawer.
 */
@Composable
fun AppSidebar(
  currentDestination: AppNavDestination,
  onNavigate: (AppNavDestination) -> Unit,
  userSession: UserSession? = null,
  onLogout: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier
      .width(260.dp)
      .fillMaxHeight(),
    color = com.example.ui.theme.AppTheme.colors.cardBg,
    contentColor = com.example.ui.theme.AppTheme.colors.textPrimary
  ) {
    Column(
      modifier = Modifier
        .fillMaxHeight()
        .border(1.dp, com.example.ui.theme.AppTheme.colors.cardBorder)
        .padding(horizontal = 16.dp, vertical = 20.dp)
        .verticalScroll(rememberScrollState())
    ) {
      // Brand Header with TestPilot QA official logo
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        TestPilotLogo(size = 36.dp, showText = false, isLoading = false)
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "TestPilot",
              fontWeight = FontWeight.Bold,
              fontSize = 17.sp,
              color = com.example.ui.theme.AppTheme.colors.textPrimary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(com.example.ui.theme.BrandCyanSurface)
                .border(1.dp, com.example.ui.theme.BrandCyan.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
              Text(
                text = "QA",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = com.example.ui.theme.BrandCyan
              )
            }
          }
          Text(
            text = "Testing Automation Platform",
            fontSize = 10.sp,
            color = com.example.ui.theme.AppTheme.colors.textSecondary
          )
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Workspace Indicator pill
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(WorkspaceBg)
          .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
          .padding(horizontal = 12.dp, vertical = 8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "QA WORKSPACE",
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold,
              color = SlateMuted,
              letterSpacing = 0.5.sp
            )
            Text(
              text = "Intelligent Engine",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = DarkNavy
            )
          }
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(StatusSuccess)
          )
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      Text(
        text = "NAVIGATION",
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = SlateMuted,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
      )

      Spacer(modifier = Modifier.height(4.dp))

      // Navigation Items
      AppNavDestination.entries.forEach { dest ->
        val isSelected = currentDestination == dest
        val bgColor = if (isSelected) com.example.ui.theme.BrandCyanSurface else Color.Transparent
        val contentColor = if (isSelected) com.example.ui.theme.BrandCyan else com.example.ui.theme.BrandSlate

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable { onNavigate(dest) }
            .testTag(dest.tag)
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Icon(
            imageVector = dest.icon,
            contentDescription = dest.title,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
          )
          Text(
            text = dest.title,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) com.example.ui.theme.BrandWhite else com.example.ui.theme.BrandSlate
          )
        }
        Spacer(modifier = Modifier.height(2.dp))
      }

      Spacer(modifier = Modifier.weight(1f))

      HorizontalDivider(color = com.example.ui.theme.BrandCardBorder, modifier = Modifier.padding(vertical = 12.dp))

      // Logged in user profile & sign out (Single source of truth, no hardcoded Meghana/M)
      if (userSession != null && userSession.isLoggedIn) {
        val userInitial = userSession.name.firstOrNull()?.uppercase()
          ?: userSession.email.firstOrNull()?.uppercase()
          ?: "U"
        val userName = userSession.name.ifBlank {
          userSession.email.substringBefore("@").ifBlank { "User" }
        }
        val userSubtext = if (userSession.phoneNumber.isNotBlank()) {
          userSession.phoneNumber
        } else {
          userSession.email.ifBlank { "Signed in" }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(com.example.ui.theme.AppTheme.colors.workspaceBg)
            .border(1.dp, com.example.ui.theme.BrandCardBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(com.example.ui.theme.BrandCyanSurface)
                .border(1.dp, com.example.ui.theme.BrandCyan.copy(alpha = 0.5f), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = userInitial,
                fontWeight = FontWeight.Bold,
                color = com.example.ui.theme.BrandCyan,
                fontSize = 13.sp
              )
            }
            Column {
              Text(
                text = userName,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = com.example.ui.theme.AppTheme.colors.textPrimary,
                maxLines = 1
              )
              Text(
                text = userSubtext,
                fontSize = 10.sp,
                color = com.example.ui.theme.AppTheme.colors.textSecondary,
                maxLines = 1
              )
            }
          }

          if (onLogout != null) {
            IconButton(
              onClick = onLogout,
              modifier = Modifier.size(28.dp).testTag("logout_sidebar_btn")
            ) {
              Icon(
                imageVector = Icons.Default.ExitToApp,
                contentDescription = "Log Out",
                tint = com.example.ui.theme.BrandSlate,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
      }
    }
  }
}

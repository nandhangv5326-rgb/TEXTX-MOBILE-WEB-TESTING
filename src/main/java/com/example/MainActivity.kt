package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserSession
import com.example.ui.TestPilotViewModel
import com.example.ui.components.AppNavDestination
import com.example.ui.components.AppSidebar
import com.example.ui.components.TextploitLogo
import com.example.ui.screens.AndroidTestingScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TestCasesScreen
import com.example.ui.screens.TestHistoryScreen
import com.example.ui.screens.TestReportsScreen
import com.example.ui.screens.WebsiteTestingScreen
import com.example.ui.theme.AppTheme
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateGrey
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SoftPinkDark
import com.example.ui.theme.SoftPinkSurface
import com.example.ui.theme.TestPilotQATheme
import com.example.ui.theme.WorkspaceBg
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

  private val viewModel: TestPilotViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val themeMode by viewModel.themeMode.collectAsState()
      val userSession by viewModel.userSession.collectAsState()

      TestPilotQATheme(themeMode = themeMode) {
        if (!userSession.isLoggedIn) {
          AuthScreen(
            viewModel = viewModel,
            onLoginSuccess = { }
          )
        } else {
          TestPilotApp(viewModel = viewModel, userSession = userSession)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestPilotApp(viewModel: TestPilotViewModel, userSession: UserSession) {
  var currentDestination by remember { mutableStateOf(AppNavDestination.HOME) }
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val scope = rememberCoroutineScope()

  // Hardware Back button returns to Home if on a sub-screen
  if (currentDestination != AppNavDestination.HOME) {
    BackHandler {
      currentDestination = AppNavDestination.HOME
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isWideScreen = maxWidth >= 700.dp

    if (isWideScreen) {
      // Tablet / Desktop layout: Clean white sidebar on the left, light workspace on the right
      Row(modifier = Modifier.fillMaxSize()) {
        AppSidebar(
          currentDestination = currentDestination,
          onNavigate = { dest -> currentDestination = dest },
          userSession = userSession,
          onLogout = { viewModel.logoutUser() }
        )
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .background(AppTheme.colors.workspaceBg)
        ) {
          ScreenContent(
            destination = currentDestination,
            viewModel = viewModel,
            onNavigate = { dest -> currentDestination = dest }
          )
        }
      }
    } else {
      // Mobile compact layout: Clean drawer + Modern Bottom Navigation Bar
      ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
          ModalDrawerSheet(
            drawerContainerColor = AppTheme.colors.cardBg,
            modifier = Modifier.fillMaxHeight()
          ) {
            AppSidebar(
              currentDestination = currentDestination,
              onNavigate = { dest ->
                currentDestination = dest
                scope.launch { drawerState.close() }
              },
              userSession = userSession,
              onLogout = {
                viewModel.logoutUser()
                scope.launch { drawerState.close() }
              }
            )
          }
        }
      ) {
        Scaffold(
          topBar = {
            TopAppBar(
              title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  com.example.ui.components.TestPilotLogo(size = 30.dp, showText = false, isLoading = false)
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = "TestPilot",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = com.example.ui.theme.BrandWhite
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(4.dp))
                      .background(com.example.ui.theme.BrandCyanSurface)
                      .border(1.dp, com.example.ui.theme.BrandCyan.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                      .padding(horizontal = 6.dp, vertical = 2.dp)
                  ) {
                    Text(
                      text = "QA",
                      fontWeight = FontWeight.Bold,
                      fontSize = 11.sp,
                      color = com.example.ui.theme.BrandCyan
                    )
                  }
                }
              },
              navigationIcon = {
                IconButton(
                  onClick = { scope.launch { drawerState.open() } },
                  modifier = Modifier.testTag("mobile_menu_button")
                ) {
                  Icon(Icons.Default.Menu, contentDescription = "Menu", tint = com.example.ui.theme.BrandWhite)
                }
              },
              actions = {
                // User Chip & Logout action in TopAppBar (single source of truth)
                val userInitial = userSession.name.firstOrNull()?.uppercase()
                  ?: userSession.email.firstOrNull()?.uppercase()
                  ?: "U"

                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(end = 6.dp)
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
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      color = com.example.ui.theme.BrandCyan
                    )
                  }
                  Spacer(modifier = Modifier.width(4.dp))
                  IconButton(
                    onClick = { viewModel.logoutUser() },
                    modifier = Modifier.testTag("appbar_logout_btn")
                  ) {
                    Icon(
                      imageVector = Icons.Default.ExitToApp,
                      contentDescription = "Log out",
                      tint = com.example.ui.theme.BrandSlate,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                }
              },
              colors = TopAppBarDefaults.topAppBarColors(
                containerColor = com.example.ui.theme.BrandNavy,
                titleContentColor = com.example.ui.theme.BrandWhite
              )
            )
          },
          bottomBar = {
            // 5. BOTTOM NAVIGATION: Dark Navy bar, Cyan active pill, Slate inactive, equal weights
            val primaryBottomTabs = listOf(
              AppNavDestination.HOME,
              AppNavDestination.WEBSITE_TESTING,
              AppNavDestination.ANDROID_TESTING,
              AppNavDestination.TEST_HISTORY,
              AppNavDestination.SETTINGS
            )

            Column(modifier = Modifier.navigationBarsPadding()) {
              HorizontalDivider(color = com.example.ui.theme.BrandCardBorder, thickness = 1.dp)
              NavigationBar(
                containerColor = com.example.ui.theme.BrandNavy,
                contentColor = com.example.ui.theme.BrandSlate,
                tonalElevation = 0.dp,
                modifier = Modifier.height(64.dp)
              ) {
                primaryBottomTabs.forEach { dest ->
                  val isSelected = currentDestination == dest
                  NavigationBarItem(
                    icon = {
                      Icon(
                        imageVector = dest.icon,
                        contentDescription = dest.title,
                        tint = if (isSelected) com.example.ui.theme.BrandCyan else com.example.ui.theme.BrandSlate,
                        modifier = Modifier.size(22.dp)
                      )
                    },
                    label = {
                      Text(
                        text = when (dest) {
                          AppNavDestination.HOME -> "Home"
                          AppNavDestination.WEBSITE_TESTING -> "Web"
                          AppNavDestination.ANDROID_TESTING -> "APK"
                          AppNavDestination.TEST_HISTORY -> "History"
                          AppNavDestination.SETTINGS -> "Settings"
                          else -> dest.title
                        },
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) com.example.ui.theme.BrandCyan else com.example.ui.theme.BrandSlate
                      )
                    },
                    selected = isSelected,
                    onClick = { currentDestination = dest },
                    colors = NavigationBarItemDefaults.colors(
                      indicatorColor = com.example.ui.theme.BrandCyanSurface,
                      selectedIconColor = com.example.ui.theme.BrandCyan,
                      unselectedIconColor = com.example.ui.theme.BrandSlate,
                      selectedTextColor = com.example.ui.theme.BrandCyan,
                      unselectedTextColor = com.example.ui.theme.BrandSlate
                    )
                  )
                }
              }
            }
          }
        ) { paddingValues ->
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(paddingValues)
              .background(AppTheme.colors.workspaceBg)
          ) {
            ScreenContent(
              destination = currentDestination,
              viewModel = viewModel,
              onNavigate = { dest -> currentDestination = dest }
            )
          }
        }
      }
    }
  }
}

@Composable
fun ScreenContent(
  destination: AppNavDestination,
  viewModel: TestPilotViewModel,
  onNavigate: (AppNavDestination) -> Unit
) {
  when (destination) {
    AppNavDestination.HOME -> HomeScreen(viewModel = viewModel, onNavigate = onNavigate)
    AppNavDestination.WEBSITE_TESTING -> WebsiteTestingScreen(viewModel = viewModel)
    AppNavDestination.ANDROID_TESTING -> AndroidTestingScreen(viewModel = viewModel, onNavigate = onNavigate)
    AppNavDestination.TEST_HISTORY -> TestHistoryScreen(viewModel = viewModel)
    AppNavDestination.TEST_REPORTS -> TestReportsScreen(viewModel = viewModel)
    AppNavDestination.TEST_CASES -> TestCasesScreen(viewModel = viewModel, onNavigate = onNavigate)
    AppNavDestination.SETTINGS -> SettingsScreen(viewModel = viewModel)
  }
}

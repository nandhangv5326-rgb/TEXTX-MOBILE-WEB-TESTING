package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.ui.TestPilotViewModel
import com.example.ui.components.AppNavDestination

/**
 * Legacy Dashboard screen alias: Now points directly to the personalized HomeScreen
 * per the user requirement: "Remove the existing 'Quality Assurance Dashboard' completely."
 */
@Composable
fun DashboardScreen(
  viewModel: TestPilotViewModel,
  onNavigate: (AppNavDestination) -> Unit,
  modifier: Modifier = Modifier
) {
  HomeScreen(
    viewModel = viewModel,
    onNavigate = onNavigate,
    modifier = modifier
  )
}

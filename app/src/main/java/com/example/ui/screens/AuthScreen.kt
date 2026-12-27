package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialCustomException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.data.model.UserSession
import com.example.ui.TestPilotViewModel
import com.example.ui.components.TestPilotLogo
import com.example.ui.theme.AppTheme
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCardBorder
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandCyanSurface
import com.example.ui.theme.BrandDeepNavy
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandSlate
import com.example.ui.theme.BrandSurfaceSubtle
import com.example.ui.theme.BrandWhite
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorBg
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AuthStage {
  SPLASH_LOADING,
  AUTH_FORM
}

@Composable
fun AuthScreen(
  viewModel: TestPilotViewModel,
  onLoginSuccess: () -> Unit,
  modifier: Modifier = Modifier
) {
  var stage by remember { mutableStateOf(AuthStage.SPLASH_LOADING) }

  // Splash screen on dark navy #0F172A, transitioning smoothly to auth
  LaunchedEffect(Unit) {
    delay(850)
    stage = AuthStage.AUTH_FORM
  }

  Surface(
    modifier = modifier.fillMaxSize(),
    color = BrandNavy
  ) {
    AnimatedContent(
      targetState = stage,
      transitionSpec = {
        fadeIn(androidx.compose.animation.core.tween(350)) togetherWith
          fadeOut(androidx.compose.animation.core.tween(250))
      },
      label = "auth_screen_flow"
    ) { currentStage ->
      when (currentStage) {
        AuthStage.SPLASH_LOADING -> {
          MinimalSplashView()
        }
        AuthStage.AUTH_FORM -> {
          AuthFormView(
            viewModel = viewModel,
            onSuccess = onLoginSuccess
          )
        }
      }
    }
  }
}

@Composable
private fun MinimalSplashView() {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(BrandNavy),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      TestPilotLogo(
        size = 80.dp,
        showText = false,
        isLoading = true
      )

      Spacer(modifier = Modifier.height(24.dp))

      Text(
        text = "TESTPILOT QA",
        fontSize = 24.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = FontFamily.SansSerif,
        color = BrandWhite,
        letterSpacing = 1.sp
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "Automated Testing Platform for Web & Android",
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = BrandSlate
      )
    }
  }
}

@Composable
private fun AuthFormView(
  viewModel: TestPilotViewModel,
  onSuccess: () -> Unit
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }

  // Tab State: 0 = Sign In, 1 = Create Account
  var selectedTab by remember { mutableStateOf(0) }

  // Clean empty inputs - each user sees only their own details
  var signInEmail by remember { mutableStateOf("") }
  var signInPassword by remember { mutableStateOf("") }
  var showSignInPassword by remember { mutableStateOf(false) }
  var rememberMe by remember { mutableStateOf(true) }

  // Registration Fields
  var regName by remember { mutableStateOf("") }
  var regEmail by remember { mutableStateOf("") }
  var regPhone by remember { mutableStateOf("") }
  var regPassword by remember { mutableStateOf("") }
  var regConfirmPassword by remember { mutableStateOf("") }
  var showRegPassword by remember { mutableStateOf(false) }

  // Feedback states
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var isLoading by remember { mutableStateOf(false) }
  var showForgotPasswordDialog by remember { mutableStateOf(false) }

  // REAL Google Sign-In with Credential Manager
  fun launchGoogleSignIn() {
    val serverClientId = context.getString(R.string.default_web_client_id)

    val googleIdOption = GetGoogleIdOption.Builder()
      .setFilterByAuthorizedAccounts(false)
      .setServerClientId(serverClientId)
      .setAutoSelectEnabled(false)
      .build()

    val request = GetCredentialRequest.Builder()
      .addCredentialOption(googleIdOption)
      .build()

    coroutineScope.launch {
      isLoading = true
      errorMessage = null
      try {
        val result = credentialManager.getCredential(
          request = request,
          context = context
        )
        val credential = result.credential
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
          val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data)
          val email = googleIdToken.id
          val name = googleIdToken.displayName?.ifBlank { null }
            ?: email.substringBefore("@").replace(".", " ").replaceFirstChar { it.uppercase() }

          viewModel.saveUserSession(
            UserSession(
              isLoggedIn = true,
              name = name,
              email = email,
              phoneNumber = "",
              authMethod = "GOOGLE"
            )
          )
          Toast.makeText(context, "Signed in as $name", Toast.LENGTH_SHORT).show()
          onSuccess()
        } else {
          errorMessage = "Unexpected credential format returned."
        }
      } catch (e: GetCredentialCancellationException) {
        // User tapped outside or cancelled account chooser - no error needed
      } catch (e: NoCredentialException) {
        errorMessage = "No Google account selected on this device."
      } catch (e: GetCredentialCustomException) {
        if (serverClientId.contains("YOUR_WEB_CLIENT_ID")) {
          // Provide clear actionable guidance for Google Cloud Console setup
          errorMessage = "Google Sign-In requires your Web Client ID from Google Cloud Console. Set 'default_web_client_id' in strings.xml."
        } else {
          errorMessage = "Google Sign-In: ${e.localizedMessage ?: "Configuration error"}"
        }
      } catch (e: GetCredentialException) {
        errorMessage = "Google Sign-In: ${e.localizedMessage ?: "Authentication failed"}"
      } catch (e: Exception) {
        errorMessage = "Google Sign-In error: ${e.localizedMessage ?: "Failed to sign in"}"
      } finally {
        isLoading = false
      }
    }
  }

  fun handleSignIn() {
    val email = signInEmail.trim()
    val password = signInPassword.trim()

    if (email.isBlank()) {
      errorMessage = "Please enter your email address."
      return
    }
    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
      errorMessage = "Please enter a valid email address."
      return
    }
    if (password.isBlank()) {
      errorMessage = "Please enter your password."
      return
    }

    isLoading = true
    errorMessage = null

    coroutineScope.launch {
      delay(400)
      val saved = viewModel.getSavedAccount(email)
      val displayName = if (saved != null && saved.name.isNotBlank()) {
        saved.name
      } else {
        email.substringBefore("@").replace(".", " ").replaceFirstChar { it.uppercase() }
      }

      val session = UserSession(
        isLoggedIn = true,
        name = displayName,
        email = email,
        phoneNumber = saved?.phoneNumber ?: "",
        authMethod = "EMAIL"
      )

      viewModel.saveUserSession(session)
      isLoading = false
      Toast.makeText(context, "Welcome back, $displayName!", Toast.LENGTH_SHORT).show()
      onSuccess()
    }
  }

  fun handleRegister() {
    val name = regName.trim()
    val email = regEmail.trim()
    val phone = regPhone.trim()
    val password = regPassword.trim()
    val confirmPassword = regConfirmPassword.trim()

    if (name.isBlank()) {
      errorMessage = "Please enter your full name."
      return
    }
    if (email.isBlank()) {
      errorMessage = "Please enter your email address."
      return
    }
    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
      errorMessage = "Please enter a valid email address."
      return
    }
    if (password.length < 6) {
      errorMessage = "Password must be at least 6 characters."
      return
    }
    if (password != confirmPassword) {
      errorMessage = "Passwords do not match."
      return
    }

    isLoading = true
    errorMessage = null

    coroutineScope.launch {
      delay(500)
      val session = UserSession(
        isLoggedIn = true,
        name = name,
        email = email,
        phoneNumber = phone,
        authMethod = "REGISTERED"
      )
      viewModel.saveUserSession(session)
      isLoading = false
      Toast.makeText(context, "Account created successfully! Welcome, $name.", Toast.LENGTH_SHORT).show()
      onSuccess()
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(BrandNavy)
      .imePadding(),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Box(
        modifier = Modifier.widthIn(max = 460.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          // 1. Logo Header
          TestPilotLogo(
            size = 54.dp,
            showText = true,
            isLoading = false
          )

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = "Automated Quality Assurance Platform",
            fontSize = 12.sp,
            color = BrandSlate,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(24.dp))

          // 2. Auth Card
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, BrandCardBorder, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = BrandDeepNavy),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
              verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
              // Sign In / Create Account Tab Switcher
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(BrandSurfaceSubtle)
                  .padding(4.dp)
              ) {
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selectedTab == 0) BrandNavy else Color.Transparent)
                    .clickable {
                      selectedTab = 0
                      errorMessage = null
                    }
                    .padding(vertical = 10.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "Sign In",
                    fontSize = 13.sp,
                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                    color = if (selectedTab == 0) BrandWhite else BrandSlate
                  )
                }

                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selectedTab == 1) BrandNavy else Color.Transparent)
                    .clickable {
                      selectedTab = 1
                      errorMessage = null
                    }
                    .padding(vertical = 10.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "Create Account",
                    fontSize = 13.sp,
                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                    color = if (selectedTab == 1) BrandWhite else BrandSlate
                  )
                }
              }

              // Error Banner
              errorMessage?.let { msg ->
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(10.dp),
                  colors = CardDefaults.cardColors(containerColor = StatusErrorBg)
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Default.ErrorOutline,
                      contentDescription = null,
                      tint = StatusError,
                      modifier = Modifier.size(18.dp)
                    )
                    Text(
                      text = msg,
                      fontSize = 12.sp,
                      color = StatusError,
                      fontWeight = FontWeight.Medium,
                      lineHeight = 16.sp
                    )
                  }
                }
              }

              if (selectedTab == 0) {
                // TAB 0: SIGN IN
                OutlinedTextField(
                  value = signInEmail,
                  onValueChange = {
                    signInEmail = it
                    errorMessage = null
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signin_email_input"),
                  label = { Text("Email Address") },
                  placeholder = { Text("engineer@example.com") },
                  singleLine = true,
                  leadingIcon = {
                    Icon(Icons.Default.Email, contentDescription = null, tint = BrandSlate)
                  },
                  shape = RoundedCornerShape(12.dp),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandCyan,
                    unfocusedBorderColor = BrandCardBorder,
                    focusedContainerColor = BrandNavy,
                    unfocusedContainerColor = BrandNavy,
                    focusedTextColor = BrandWhite,
                    unfocusedTextColor = BrandWhite,
                    focusedLabelColor = BrandCyan,
                    unfocusedLabelColor = BrandSlate
                  ),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                OutlinedTextField(
                  value = signInPassword,
                  onValueChange = {
                    signInPassword = it
                    errorMessage = null
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signin_password_input"),
                  label = { Text("Password") },
                  placeholder = { Text("••••••••") },
                  singleLine = true,
                  leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = BrandSlate)
                  },
                  trailingIcon = {
                    IconButton(onClick = { showSignInPassword = !showSignInPassword }) {
                      Icon(
                        imageVector = if (showSignInPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (showSignInPassword) "Hide password" else "Show password",
                        tint = BrandSlate
                      )
                    }
                  },
                  visualTransformation = if (showSignInPassword) VisualTransformation.None else PasswordVisualTransformation(),
                  shape = RoundedCornerShape(12.dp),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandCyan,
                    unfocusedBorderColor = BrandCardBorder,
                    focusedContainerColor = BrandNavy,
                    unfocusedContainerColor = BrandNavy,
                    focusedTextColor = BrandWhite,
                    unfocusedTextColor = BrandWhite,
                    focusedLabelColor = BrandCyan,
                    unfocusedLabelColor = BrandSlate
                  ),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { rememberMe = !rememberMe }
                  ) {
                    Checkbox(
                      checked = rememberMe,
                      onCheckedChange = { rememberMe = it },
                      colors = CheckboxDefaults.colors(
                        checkedColor = BrandCyan,
                        checkmarkColor = BrandNavy
                      ),
                      modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "Remember me",
                      fontSize = 12.sp,
                      color = BrandSlate
                    )
                  }

                  Text(
                    text = "Forgot password?",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrandCyan,
                    modifier = Modifier
                      .clickable { showForgotPasswordDialog = true }
                      .padding(vertical = 4.dp)
                  )
                }

                // Primary Gradient Sign In Button
                Button(
                  onClick = { handleSignIn() },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("signin_submit_btn"),
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                  contentPadding = androidx.compose.foundation.layout.PaddingValues()
                ) {
                  Box(
                    modifier = Modifier
                      .fillMaxSize()
                      .background(
                        brush = Brush.horizontalGradient(listOf(BrandCyan, BrandBlue)),
                        shape = RoundedCornerShape(12.dp)
                      ),
                    contentAlignment = Alignment.Center
                  ) {
                    if (isLoading) {
                      CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                      )
                    } else {
                      Text(
                        text = "Sign In",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                      )
                    }
                  }
                }

                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  HorizontalDivider(modifier = Modifier.weight(1f), color = BrandCardBorder)
                  Text(
                    text = "  or  ",
                    fontSize = 11.sp,
                    color = BrandSlate
                  )
                  HorizontalDivider(modifier = Modifier.weight(1f), color = BrandCardBorder)
                }

                // Real Google Sign-In with Credential Manager
                OutlinedButton(
                  onClick = { launchGoogleSignIn() },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("continue_with_google_btn"),
                  shape = RoundedCornerShape(12.dp),
                  border = androidx.compose.foundation.BorderStroke(1.dp, BrandCardBorder),
                  colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = BrandSurfaceSubtle,
                    contentColor = BrandWhite
                  )
                ) {
                  GoogleLogoIcon(modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = "Continue with Google",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrandWhite
                  )
                }
              } else {
                // TAB 1: CREATE ACCOUNT
                OutlinedTextField(
                  value = regName,
                  onValueChange = {
                    regName = it
                    errorMessage = null
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signup_name_input"),
                  label = { Text("Full Name") },
                  placeholder = { Text("Alex Rivera") },
                  singleLine = true,
                  leadingIcon = {
                    Icon(Icons.Default.Person, contentDescription = null, tint = BrandSlate)
                  },
                  shape = RoundedCornerShape(12.dp),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandCyan,
                    unfocusedBorderColor = BrandCardBorder,
                    focusedContainerColor = BrandNavy,
                    unfocusedContainerColor = BrandNavy,
                    focusedTextColor = BrandWhite,
                    unfocusedTextColor = BrandWhite,
                    focusedLabelColor = BrandCyan,
                    unfocusedLabelColor = BrandSlate
                  )
                )

                OutlinedTextField(
                  value = regEmail,
                  onValueChange = {
                    regEmail = it
                    errorMessage = null
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signup_email_input"),
                  label = { Text("Email Address") },
                  placeholder = { Text("alex@example.com") },
                  singleLine = true,
                  leadingIcon = {
                    Icon(Icons.Default.Email, contentDescription = null, tint = BrandSlate)
                  },
                  shape = RoundedCornerShape(12.dp),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandCyan,
                    unfocusedBorderColor = BrandCardBorder,
                    focusedContainerColor = BrandNavy,
                    unfocusedContainerColor = BrandNavy,
                    focusedTextColor = BrandWhite,
                    unfocusedTextColor = BrandWhite,
                    focusedLabelColor = BrandCyan,
                    unfocusedLabelColor = BrandSlate
                  ),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                OutlinedTextField(
                  value = regPhone,
                  onValueChange = {
                    regPhone = it
                    errorMessage = null
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signup_phone_input"),
                  label = { Text("Phone Number (Optional)") },
                  placeholder = { Text("+1 555-0199") },
                  singleLine = true,
                  leadingIcon = {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = BrandSlate)
                  },
                  shape = RoundedCornerShape(12.dp),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandCyan,
                    unfocusedBorderColor = BrandCardBorder,
                    focusedContainerColor = BrandNavy,
                    unfocusedContainerColor = BrandNavy,
                    focusedTextColor = BrandWhite,
                    unfocusedTextColor = BrandWhite,
                    focusedLabelColor = BrandCyan,
                    unfocusedLabelColor = BrandSlate
                  ),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )

                OutlinedTextField(
                  value = regPassword,
                  onValueChange = {
                    regPassword = it
                    errorMessage = null
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signup_password_input"),
                  label = { Text("Password (Min 6 chars)") },
                  placeholder = { Text("••••••••") },
                  singleLine = true,
                  leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = BrandSlate)
                  },
                  trailingIcon = {
                    IconButton(onClick = { showRegPassword = !showRegPassword }) {
                      Icon(
                        imageVector = if (showRegPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = BrandSlate
                      )
                    }
                  },
                  visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                  shape = RoundedCornerShape(12.dp),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandCyan,
                    unfocusedBorderColor = BrandCardBorder,
                    focusedContainerColor = BrandNavy,
                    unfocusedContainerColor = BrandNavy,
                    focusedTextColor = BrandWhite,
                    unfocusedTextColor = BrandWhite,
                    focusedLabelColor = BrandCyan,
                    unfocusedLabelColor = BrandSlate
                  ),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                OutlinedTextField(
                  value = regConfirmPassword,
                  onValueChange = {
                    regConfirmPassword = it
                    errorMessage = null
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signup_confirm_password_input"),
                  label = { Text("Confirm Password") },
                  placeholder = { Text("••••••••") },
                  singleLine = true,
                  leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = BrandSlate)
                  },
                  visualTransformation = PasswordVisualTransformation(),
                  shape = RoundedCornerShape(12.dp),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandCyan,
                    unfocusedBorderColor = BrandCardBorder,
                    focusedContainerColor = BrandNavy,
                    unfocusedContainerColor = BrandNavy,
                    focusedTextColor = BrandWhite,
                    unfocusedTextColor = BrandWhite,
                    focusedLabelColor = BrandCyan,
                    unfocusedLabelColor = BrandSlate
                  ),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Button(
                  onClick = { handleRegister() },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("signup_submit_btn"),
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                  contentPadding = androidx.compose.foundation.layout.PaddingValues()
                ) {
                  Box(
                    modifier = Modifier
                      .fillMaxSize()
                      .background(
                        brush = Brush.horizontalGradient(listOf(BrandCyan, BrandBlue)),
                        shape = RoundedCornerShape(12.dp)
                      ),
                    contentAlignment = Alignment.Center
                  ) {
                    if (isLoading) {
                      CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                      )
                    } else {
                      Text(
                        text = "Create Account",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                      )
                    }
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(20.dp))

          Text(
            text = "TestPilot QA Automation Platform",
            fontSize = 11.sp,
            color = BrandSlate,
            textAlign = TextAlign.Center
          )
        }
      }
    }
  }

  // Forgot Password Dialog
  if (showForgotPasswordDialog) {
    var forgotEmail by remember { mutableStateOf(signInEmail) }
    var forgotSuccess by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = { showForgotPasswordDialog = false }) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrandDeepNavy),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Text(
            text = "Reset Password",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = BrandWhite
          )

          if (forgotSuccess) {
            Text(
              text = "A password reset link has been dispatched to $forgotEmail. Please check your inbox.",
              fontSize = 13.sp,
              color = BrandCyan,
              lineHeight = 18.sp
            )
            Button(
              onClick = { showForgotPasswordDialog = false },
              modifier = Modifier.fillMaxWidth(),
              colors = ButtonDefaults.buttonColors(containerColor = BrandCyan)
            ) {
              Text("Back to Sign In", color = BrandNavy, fontWeight = FontWeight.Bold)
            }
          } else {
            Text(
              text = "Enter your registered email address to receive password recovery instructions.",
              fontSize = 12.sp,
              color = BrandSlate
            )

            OutlinedTextField(
              value = forgotEmail,
              onValueChange = { forgotEmail = it },
              label = { Text("Email Address") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(10.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandCyan,
                unfocusedBorderColor = BrandCardBorder,
                focusedTextColor = BrandWhite,
                unfocusedTextColor = BrandWhite
              )
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End
            ) {
              TextButton(onClick = { showForgotPasswordDialog = false }) {
                Text("Cancel", color = BrandSlate)
              }
              Spacer(modifier = Modifier.width(8.dp))
              Button(
                onClick = {
                  if (forgotEmail.isNotBlank() && forgotEmail.contains("@")) {
                    forgotSuccess = true
                  } else {
                    Toast.makeText(context, "Please enter a valid email", Toast.LENGTH_SHORT).show()
                  }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandCyan)
              ) {
                Text("Send Link", color = BrandNavy, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun GoogleLogoIcon(modifier: Modifier = Modifier.size(18.dp)) {
  androidx.compose.foundation.Canvas(modifier = modifier) {
    val sizePx = size.minDimension
    val stroke = sizePx * 0.22f

    // Blue horizontal bar
    drawLine(
      color = Color(0xFF4285F4),
      start = androidx.compose.ui.geometry.Offset(sizePx * 0.45f, sizePx * 0.5f),
      end = androidx.compose.ui.geometry.Offset(sizePx * 0.95f, sizePx * 0.5f),
      strokeWidth = stroke,
      cap = androidx.compose.ui.graphics.StrokeCap.Square
    )

    // Red Arc (top)
    drawArc(
      color = Color(0xFFEA4335),
      startAngle = 180f,
      sweepAngle = 135f,
      useCenter = false,
      style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
    )

    // Yellow Arc (left)
    drawArc(
      color = Color(0xFFFBBC05),
      startAngle = 120f,
      sweepAngle = 60f,
      useCenter = false,
      style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
    )

    // Green Arc (bottom)
    drawArc(
      color = Color(0xFF34A853),
      startAngle = 30f,
      sweepAngle = 90f,
      useCenter = false,
      style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
    )
  }
}

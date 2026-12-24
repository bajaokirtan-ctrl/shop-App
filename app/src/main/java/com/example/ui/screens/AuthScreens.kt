package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.BrandLogoImage
import com.example.ui.theme.*

@Composable
fun SignInScreen(
    isLoading: Boolean,
    serverError: String?,
    initialRole: String = "",
    onClearError: () -> Unit,
    onSignIn: (email: String, password: String) -> Unit,
    onNavigateToSignUp: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onContinueGuest: () -> Unit,
    onOpenPanditLogin: () -> Unit = {},
    onOpenPanditRegister: () -> Unit = {}
) {
    // "" = Welcome Back role chooser | "user" = User Sign In / Sign Up view
    var selectedRole by remember(initialRole) { mutableStateOf(initialRole) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val displayedError = localError ?: serverError

    Scaffold(containerColor = IvoryWhite) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            BrandLogoImage(height = 108.dp, showCardFrame = true)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.app_tagline),
                fontFamily = DevanagariFontFamily,
                fontSize = 13.sp,
                color = DeepMaroon,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Welcome Back",
                style = MaterialTheme.typography.headlineLarge,
                color = DarkText
            )
            Text(
                text = if (selectedRole == "user") {
                    "User Account • Sign in or create a new user registration for instant shopping & Puja booking"
                } else {
                    "Choose your login type below to continue to The Spiritual Shop"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MutedText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (selectedRole != "user") {
                // ==================== WELCOME BACK: TWO ROLE BUTTONS ====================
                // 1. User Login Button Card
                Card(
                    onClick = {
                        onClearError()
                        localError = null
                        selectedRole = "user"
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("welcome_user_login_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepMaroon),
                    border = BorderStroke(1.5.dp, GoldenAccent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PureWhite.copy(alpha = 0.16f),
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "User Login",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Sign In or Create User Registration • Shop Puja Samagri & Book Pandit Ji",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmCream
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = "Open User Login",
                            tint = GoldenAccent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. Pandit Ji Login Button Card
                Card(
                    onClick = {
                        onClearError()
                        localError = null
                        onOpenPanditLogin()
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("signin_pandit_login_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmCream),
                    border = BorderStroke(1.5.dp, PremiumSaffron),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PremiumSaffron.copy(alpha = 0.16f),
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.SelfImprovement,
                                    contentDescription = null,
                                    tint = DeepMaroon,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Pandit Ji Login",
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepMaroon,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Sign In, Sign Up & New Pandit Ji Registration • Go LIVE for Puja Bookings",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedText
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = "Open Pandit Ji Login",
                            tint = DeepMaroon,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                TextButton(
                    onClick = onContinueGuest,
                    enabled = !isLoading,
                    modifier = Modifier.testTag("signin_guest_button")
                ) {
                    Text(
                        text = "Browse Store as Guest",
                        style = MaterialTheme.typography.labelLarge,
                        color = PremiumSaffron
                    )
                }
            } else {
                // ==================== USER LOGIN FLOW (STRICTLY USER ONLY — ZERO PANDIT OPTIONS) ====================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            onClearError()
                            localError = null
                            selectedRole = ""
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("user_login_back_role_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Role Selection",
                            tint = DeepMaroon,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Back", color = DeepMaroon, style = MaterialTheme.typography.labelLarge)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SaffronSoft,
                        border = BorderStroke(1.dp, GoldenAccent)
                    ) {
                        Text(
                            text = "User Login",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepMaroon,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Sign In / Sign Up Action Switcher for User
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { /* Already on Sign In */ },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("user_mode_signin_tab"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                    ) {
                        Text("Sign In", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            onClearError()
                            onNavigateToSignUp()
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("signin_create_account_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, GoldenAccent)
                    ) {
                        Text("Sign Up", color = DeepMaroon, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        localError = null
                        if (serverError != null) onClearError()
                    },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = DeepMaroon) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("signin_identifier_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        localError = null
                        if (serverError != null) onClearError()
                    },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = DeepMaroon) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("signin_password_input")
                )

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    TextButton(
                        onClick = {
                            onClearError()
                            onNavigateToForgotPassword()
                        },
                        enabled = !isLoading,
                        modifier = Modifier.testTag("signin_forgot_password_button")
                    ) {
                        Text("Forgot Password?", color = DeepMaroon, style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (displayedError != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WishlistRed.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, WishlistRed.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = displayedError,
                            color = WishlistRed,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val trimmedEmail = email.trim()
                        when {
                            trimmedEmail.isBlank() || !trimmedEmail.contains("@") ->
                                localError = "Please enter a valid email address."
                            password.length < 6 ->
                                localError = "Please enter your password (minimum 6 characters)."
                            else -> onSignIn(trimmedEmail, password)
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("signin_submit_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = PureWhite,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Text("User Sign In", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        onClearError()
                        onNavigateToSignUp()
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("user_create_registration_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, GoldenAccent)
                ) {
                    Icon(Icons.Outlined.PersonAdd, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Create User Registration (Sign Up)", style = MaterialTheme.typography.labelLarge, color = DeepMaroon)
                }

                Spacer(modifier = Modifier.height(14.dp))

                TextButton(
                    onClick = onContinueGuest,
                    enabled = !isLoading,
                    modifier = Modifier.testTag("signin_guest_button")
                ) {
                    Text(
                        text = "Browse Store as Guest",
                        style = MaterialTheme.typography.labelLarge,
                        color = PremiumSaffron
                    )
                }
            }
        }
    }
}

@Composable
fun SignUpScreen(
    isLoading: Boolean,
    serverError: String?,
    onClearError: () -> Unit,
    onSignUp: (fullName: String, mobile: String, email: String, password: String) -> Unit,
    onNavigateToSignIn: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val displayedError = localError ?: serverError

    Scaffold(containerColor = IvoryWhite) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BrandLogoImage(height = 96.dp, showCardFrame = true)
            Spacer(modifier = Modifier.height(18.dp))

            Text("Create User Registration", style = MaterialTheme.typography.headlineMedium, color = DarkText, textAlign = TextAlign.Center)
            Text(
                "Instant approval • Shop Puja Samagri, Sacred Products & book verified Pandit Ji right away",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = {
                    fullName = it
                    localError = null
                    if (serverError != null) onClearError()
                },
                label = { Text("Full Name *") },
                leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null, tint = DeepMaroon) },
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signup_name_input")
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = mobile,
                onValueChange = {
                    if (it.length <= 10 && it.all(Char::isDigit)) mobile = it
                    localError = null
                    if (serverError != null) onClearError()
                },
                label = { Text("Mobile Number *") },
                leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null, tint = DeepMaroon) },
                prefix = { Text("+91 ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signup_mobile_input")
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    localError = null
                    if (serverError != null) onClearError()
                },
                label = { Text("Email Address *") },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = DeepMaroon) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signup_email_input")
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    localError = null
                    if (serverError != null) onClearError()
                },
                label = { Text("Password *") },
                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = DeepMaroon) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = "Toggle password"
                        )
                    }
                },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signup_password_input")
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    localError = null
                    if (serverError != null) onClearError()
                },
                label = { Text("Confirm Password *") },
                leadingIcon = { Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = DeepMaroon) },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signup_confirm_password_input")
            )

            if (displayedError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WishlistRed.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, WishlistRed.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = displayedError,
                        color = WishlistRed,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val trimmedEmail = email.trim()
                    when {
                        fullName.isBlank() -> localError = "Please enter your full name."
                        mobile.length != 10 -> localError = "Please enter a valid 10-digit mobile number."
                        !trimmedEmail.contains("@") -> localError = "Please enter a valid email address."
                        password.length < 6 -> localError = "Password must be at least 6 characters."
                        password != confirmPassword -> localError = "Passwords do not match."
                        else -> onSignUp(fullName.trim(), mobile, trimmedEmail, password)
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("signup_submit_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = PureWhite,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text("Create Account", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            TextButton(
                onClick = {
                    onClearError()
                    onNavigateToSignIn()
                },
                enabled = !isLoading,
                modifier = Modifier.testTag("signup_already_have_account_button")
            ) {
                Text("Already Have an Account? Sign In", color = DeepMaroon, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    isLoading: Boolean,
    serverError: String?,
    onClearError: () -> Unit,
    onSendResetEmail: (email: String, onSent: () -> Unit) -> Unit,
    onBack: () -> Unit,
    onResetSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    var successDialog by remember { mutableStateOf(false) }

    val displayedError = localError ?: serverError

    Scaffold(
        containerColor = IvoryWhite,
        topBar = {
            TopAppBar(
                title = { Text("Reset Password", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = {
                        onClearError()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DeepMaroon)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IvoryWhite)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BrandLogoImage(height = 84.dp, showCardFrame = true)
            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Enter your registered email address and we will send you a password reset link.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    localError = null
                    if (serverError != null) onClearError()
                },
                label = { Text("Registered Email Address *") },
                leadingIcon = { Icon(Icons.Outlined.MarkEmailRead, contentDescription = null, tint = DeepMaroon) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("forgot_password_email_input")
            )

            if (displayedError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WishlistRed.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, WishlistRed.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = displayedError,
                        color = WishlistRed,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    val trimmed = email.trim()
                    if (trimmed.isBlank() || !trimmed.contains("@")) {
                        localError = "Please enter a valid registered email address."
                    } else {
                        onSendResetEmail(trimmed) { successDialog = true }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("forgot_password_submit_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = PureWhite,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text("Send Reset Link", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                }
            }
        }
    }

    if (successDialog) {
        AlertDialog(
            onDismissRequest = { successDialog = false },
            containerColor = IvoryWhite,
            title = { Text("Reset Email Sent", color = DeepMaroon, fontWeight = FontWeight.Bold) },
            text = {
                Text("We have sent a password reset link to ${email.trim()}. Please check your inbox and follow the instructions to set a new password.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        successDialog = false
                        onResetSuccess()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                ) {
                    Text("Back to Sign In", color = PureWhite)
                }
            }
        )
    }
}

package com.pulse.app.presentation.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulse.app.notifications.OtpNotification
import com.pulse.app.presentation.auth.AuthUiState
import com.pulse.app.presentation.auth.AuthViewModel

@Composable
fun LoginScreen(state: AuthUiState, vm: AuthViewModel, onContinue: () -> Unit) {
    PulsePage {
        BrandMark()
        Spacer(Modifier.height(34.dp))
        Text("Welcome to Pulse", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(
            "Sign in to connect with your listener.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(30.dp))
        Text("PHONE NUMBER", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = state.phone,
            onValueChange = vm::updatePhone,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("10-digit mobile number") },
            leadingIcon = { Text("+91", fontWeight = FontWeight.SemiBold) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            isError = state.error != null
        )
        ErrorText(state.error)
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onContinue,
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (state.loading) CircularProgressIndicator(
                modifier = Modifier.size(20.dp), strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            ) else Text("Continue")
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "A verification code will be generated for this demo. No SMS is sent.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(30.dp))
        SecurityNote()
    }
}

@Composable
fun OtpScreen(state: AuthUiState, vm: AuthViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && !state.devOtp.isNullOrBlank()) {
            OtpNotification.show(context, state.devOtp)
        }
    }

    LaunchedEffect(state.devOtp) {
        val otp = state.devOtp
        if (!otp.isNullOrBlank()) {
            if (OtpNotification.hasPermission(context)) {
                OtpNotification.show(context, otp)
            } else if (Build.VERSION.SDK_INT >= 33) {
                permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    PulsePage {
        TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
            Text("‹  Back")
        }
        Spacer(Modifier.height(24.dp))
        BrandMark()
        Spacer(Modifier.height(28.dp))
        Text("Verify your number", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(
            "Enter the 6-digit code generated for ${state.phone}.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(28.dp))
        OutlinedTextField(
            value = state.otp,
            onValueChange = vm::updateOtp,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("000000") },
            label = { Text("Verification code") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            isError = state.error != null
        )
        ErrorText(state.error)

        if (!state.devOtp.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        "DEMO CODE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        state.devOtp.chunked(3).joinToString(" "),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        "Also shown in your local notification.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        TextButton(
            onClick = vm::resendOtp,
            enabled = !state.loading && state.otpRequested &&
                state.resendCooldownSeconds == 0,
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
        ) {
            when {
                state.loading -> Text("Please wait…")
                state.resendCooldownSeconds > 0 ->
                    Text("Resend code in ${state.resendCooldownSeconds}s")
                else -> Text("Resend OTP")
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = vm::verifyOtp,
            enabled = !state.loading && state.otp.length == 6,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (state.loading) CircularProgressIndicator(
                modifier = Modifier.size(20.dp), strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            ) else Text("Verify and continue")
        }
    }
}

@Composable
private fun BrandMark() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp)) {
            Text("P", modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp), color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
        }
        Text("PULSE", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
    }
}

@Composable
private fun SecurityNote() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("●", color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(10.dp))
            Text("Your account is protected with one-time verification.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun PulsePage(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start,
            content = content
        )
    }
}

@Composable
private fun ErrorText(message: String?) {
    if (!message.isNullOrBlank()) {
        Spacer(Modifier.height(8.dp))
        Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
}

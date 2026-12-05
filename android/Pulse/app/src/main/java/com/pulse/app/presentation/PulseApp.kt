package com.pulse.app.presentation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.*
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pulse.app.PulseApplication
import com.pulse.app.presentation.auth.AuthViewModel
import com.pulse.app.presentation.call.CallViewModel
import com.pulse.app.presentation.wallet.WalletViewModel
import com.pulse.app.presentation.screens.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

private enum class Route { LOGIN, OTP, WALLET, LISTENER, CALL }

@Composable
fun PulseApp() {
    val context = LocalContext.current
    val activity = context.findActivity()
    val coroutineScope = rememberCoroutineScope()
    val app = context.applicationContext as PulseApplication

    val authVm: AuthViewModel = viewModel(
        factory = PulseVmFactory { AuthViewModel(app.repository) }
    )
    val walletVm: WalletViewModel = viewModel(
        factory = PulseVmFactory { WalletViewModel(app.repository) }
    )
    val callVm: CallViewModel = viewModel(
        factory = PulseVmFactory { CallViewModel(app.repository) }
    )

    val auth by authVm.state.collectAsState()
    val wallet by walletVm.state.collectAsState()
    val call by callVm.state.collectAsState()

    // A real back stack: pushing a screen preserves the previous screen.
    val backStack = remember { mutableStateListOf(Route.LOGIN) }
    val route = backStack.last()
    var startupResolved by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showActiveCallBackDialog by remember { mutableStateOf(false) }
    var returnToPreviousAfterCall by remember { mutableStateOf(false) }

    fun navigate(destination: Route) {
        if (backStack.lastOrNull() != destination) backStack.add(destination)
    }

    fun popRoute() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    fun resetTo(destination: Route) {
        backStack.clear()
        backStack.add(destination)
    }

    // Restore an existing login session when the app is reopened.
    LaunchedEffect(Unit) {
        val savedToken = app.sessionStore.token.first()
        if (savedToken.isNullOrBlank()) {
            resetTo(Route.LOGIN)
        } else {
            resetTo(Route.WALLET)
            walletVm.load()
        }
        startupResolved = true
    }

    // OTP screen is shown only after the backend confirms an OTP was generated.
    LaunchedEffect(auth.otpRequested) {
        if (startupResolved && auth.otpRequested && route == Route.LOGIN) {
            navigate(Route.OTP)
        }
    }

    // Successful verification replaces the auth flow; Back must not return to OTP.
    LaunchedEffect(auth.authenticated) {
        if (startupResolved && auth.authenticated) {
            walletVm.load()
            resetTo(Route.WALLET)
        }
    }

    // Normal call completion returns to the wallet. If the user pressed Back
    // during a call, return to the listener list after the server confirms ending.
    LaunchedEffect(call.status) {
        if (call.status == "ended") {
            walletVm.load()
            if (returnToPreviousAfterCall) {
                returnToPreviousAfterCall = false
                if (backStack.lastOrNull() == Route.CALL) popRoute()
            } else if (route == Route.CALL) {
                resetTo(Route.WALLET)
            }
        }
    }

    // Handle Android system Back and predictive-back invocation consistently.
    BackHandler(enabled = startupResolved) {
        when {
            route == Route.CALL && call.status == "active" -> {
                if (!call.loading) showActiveCallBackDialog = true
            }
            route == Route.CALL && call.loading -> {
                // Consume Back while a call operation is in progress.
            }
            backStack.size > 1 -> popRoute()
            else -> showExitDialog = true
        }
    }

    if (showActiveCallBackDialog) {
        AlertDialog(
            onDismissRequest = { showActiveCallBackDialog = false },
            title = { Text("End your call?") },
            text = { Text("Your call is still active and billing may continue. End the call before going back?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showActiveCallBackDialog = false
                        returnToPreviousAfterCall = true
                        callVm.endCall()
                    }
                ) { Text("End call and go back") }
            },
            dismissButton = {
                TextButton(onClick = { showActiveCallBackDialog = false }) {
                    Text("Stay on call")
                }
            }
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Exit Pulse?") },
            text = { Text("Do you want to close Pulse?") },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    activity?.finish()
                }) { Text("Exit") }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text("Stay") }
            }
        )
    }

    if (!startupResolved) {
        // Keep the launch surface stable while DataStore restores the session.
        androidx.compose.material3.Surface {
            Box(
                modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        }
        return
    }

    when (route) {
        Route.LOGIN -> LoginScreen(
            state = auth,
            vm = authVm,
            onContinue = { authVm.requestOtp() }
        )
        Route.OTP -> OtpScreen(
            state = auth,
            vm = authVm,
            onBack = { popRoute() }
        )
        Route.WALLET -> WalletScreen(
            state = wallet,
            onTopUp = { walletVm.topUp() },
            onContinue = { navigate(Route.LISTENER) },
            onLogout = {
                // Clear local credentials before showing Login.
                coroutineScope.launch {
                    app.sessionStore.clear()
                    authVm.resetAfterLogout()
                    walletVm.resetForLogout()
                    resetTo(Route.LOGIN)
                }
            }
        )
        Route.LISTENER -> ListenerScreen(
            onStartCall = {
                callVm.startCall("listener-asha")
                navigate(Route.CALL)
            }
        )
        Route.CALL -> ActiveCallScreen(
            state = call,
            onEndCall = { callVm.endCall() },
            onBackToListeners = { popRoute() }
        )
    }
}

class PulseVmFactory<T : androidx.lifecycle.ViewModel>(
    private val creator: () -> T
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <VM : androidx.lifecycle.ViewModel> create(modelClass: Class<VM>): VM =
        creator() as VM
}


private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

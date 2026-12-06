package com.pulse.app.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulse.app.R
import com.pulse.app.presentation.wallet.WalletUiState

@Composable
fun WalletScreen(state: WalletUiState, onTopUp: () -> Unit, onContinue: () -> Unit, onLogout: () -> Unit) {
    // Prevent repeated taps while the logout operation clears the saved session.
    val logoutStarted = remember { mutableStateOf(false) }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 22.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("〰", color = MaterialTheme.colorScheme.primary, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("Pulse", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                }
                Button(
                    onClick = {
                        if (!logoutStarted.value) {
                            logoutStarted.value = true
                            onLogout()
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp).widthIn(min = 104.dp),
                    enabled = !logoutStarted.value,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Text(if (logoutStarted.value) "Logging out…" else "Logout", fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("Hi there 👋", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Welcome to Pulse", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(22.dp))
            Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Row(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, Color(0xFF7667F0)))).padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("WALLET BALANCE", color = MaterialTheme.colorScheme.onPrimary.copy(alpha=.82f), style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(7.dp))
                        Text(state.balance?.let { "₹ $it.00" } ?: "—", color = MaterialTheme.colorScheme.onPrimary, fontSize = 31.sp, fontWeight = FontWeight.Bold)
                        Text("Your conversation credits", color = MaterialTheme.colorScheme.onPrimary.copy(alpha=.82f), style = MaterialTheme.typography.bodySmall)
                    }
                    FilledTonalButton(onClick = onTopUp, enabled = !state.loading, colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color.White, contentColor = MaterialTheme.colorScheme.primary), shape = RoundedCornerShape(24.dp)) { Text("+ Add Money") }
                }
            }
            Spacer(Modifier.height(28.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Talk to a listener", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("1 min · ₹1", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(13.dp))
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.asha_avatar), contentDescription = "Asha profile photo", modifier = Modifier.size(92.dp).clip(CircleShape))
                        Spacer(Modifier.width(15.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Asha", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(8.dp))
                                Surface(color = Color(0xFFE1F8EC), shape = RoundedCornerShape(20.dp)) { Text("● Online", color = Color(0xFF168451), modifier = Modifier.padding(horizontal=9.dp, vertical=5.dp), style = MaterialTheme.typography.labelSmall) }
                            }
                            Text("A friendly listener, here to talk and support.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onContinue, enabled = !state.loading && (state.balance ?: 0) > 0, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) { Text("☎  Talk to Asha", fontWeight = FontWeight.SemiBold) }
                }
            }
            if (state.loading) { Spacer(Modifier.height(12.dp)); LinearProgressIndicator(Modifier.fillMaxWidth()) }
            state.error?.let { Spacer(Modifier.height(8.dp)); InlineError(it) }
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
internal fun InlineError(message: String) {
    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Text(message, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
    }
}

package com.pulse.app.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulse.app.presentation.wallet.WalletUiState

@Composable
fun WalletScreen(state: WalletUiState, onTopUp: () -> Unit, onContinue: () -> Unit, onLogout: () -> Unit) {
    ScreenColumn {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text("PULSE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, letterSpacing = 2.sp)
            TextButton(onClick = onLogout) { Text("Log out") }
        }
        Spacer(Modifier.height(24.dp))
        Text("Your wallet", style = MaterialTheme.typography.headlineLarge)
        Text("Manage your call credits", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(Modifier.padding(22.dp)) {
                Text("AVAILABLE BALANCE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .78f))
                Spacer(Modifier.height(8.dp))
                Text(state.balance?.let { "₹$it" } ?: "—", fontSize = 42.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                Text("Credits for your conversations", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f))
            }
        }
        Spacer(Modifier.height(20.dp))
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        state.error?.let { InlineError(it) }
        OutlinedButton(
            onClick = onTopUp,
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text("Add ₹5 demo credits") }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onContinue,
            enabled = !state.loading && (state.balance ?: 0) > 0,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text("Choose a listener") }
        Spacer(Modifier.height(20.dp))
        Text("Calls are billed at ₹1 per started minute.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center,
            content = content
        )
    }
}

@Composable
internal fun InlineError(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            message,
            modifier = Modifier.padding(12.dp),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

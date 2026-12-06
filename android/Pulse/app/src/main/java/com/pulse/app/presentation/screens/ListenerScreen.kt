package com.pulse.app.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulse.app.R

@Composable
fun ListenerScreen(onStartCall: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color=MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(22.dp)) {
            Text("Pulse", fontSize=25.sp, fontWeight=FontWeight.Bold, color=MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(25.dp))
            Text("Choose a listener", style=MaterialTheme.typography.headlineMedium, fontWeight=FontWeight.Bold)
            Text("Someone is here to listen.", color=MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(22.dp))
            Card(shape=RoundedCornerShape(24.dp), colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(18.dp)) {
                    Image(painterResource(R.drawable.asha_avatar), contentDescription="Asha profile photo", modifier=Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(18.dp)))
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Asha", style=MaterialTheme.typography.headlineSmall, fontWeight=FontWeight.Bold)
                            Text("Friendly listener · Available now", color=MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(color=androidx.compose.ui.graphics.Color(0xFFE1F8EC), shape=CircleShape) { Text("● Online", modifier=Modifier.padding(horizontal=11.dp, vertical=7.dp), color=androidx.compose.ui.graphics.Color(0xFF168451), style=MaterialTheme.typography.labelMedium) }
                    }
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color=MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.height(14.dp))
                    Text("₹1 per started minute", fontWeight=FontWeight.SemiBold)
                    Text("Audio is simulated for this assessment.", style=MaterialTheme.typography.bodySmall, color=MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick=onStartCall, modifier=Modifier.fillMaxWidth().height(54.dp), shape=RoundedCornerShape(15.dp)) { Text("☎  Call Asha") }
                }
            }
        }
    }
}

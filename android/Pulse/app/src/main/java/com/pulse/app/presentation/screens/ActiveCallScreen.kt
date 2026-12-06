package com.pulse.app.presentation.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulse.app.R
import com.pulse.app.presentation.call.CallUiState

@Composable
fun ActiveCallScreen(state: CallUiState, onEndCall: () -> Unit, onBackToListeners: () -> Unit, onCallAgain: () -> Unit) {
    val ended = state.status == "ended"
    val infinite = rememberInfiniteTransition(label="callPulse")
    val pulse by infinite.animateFloat(initialValue=1f, targetValue=1.13f, animationSpec=infiniteRepeatable(tween(1100, easing=FastOutSlowInEasing), RepeatMode.Reverse), label="pulse")
    val bars = listOf(12f,22f,35f,18f,29f,45f,24f,38f,17f,31f,43f,20f,34f,14f,25f)
    Surface(Modifier.fillMaxSize(), color=Color(0xFF29265F)) {
        Column(Modifier.fillMaxSize().padding(horizontal=26.dp, vertical=24.dp), horizontalAlignment=Alignment.CenterHorizontally) {
            Text(if(ended) "CALL SUMMARY" else "PULSE CALL", color=Color.White.copy(alpha=.78f), style=MaterialTheme.typography.labelLarge, letterSpacing=2.sp)
            Spacer(Modifier.height(ended.then(32.dp, 56.dp)))
            if (ended) {
                Surface(color=Color(0xFFDCF8E9), shape=CircleShape, modifier=Modifier.size(76.dp)) { Box(contentAlignment=Alignment.Center) { Text("✓", color=Color(0xFF15945B), fontSize=42.sp, fontWeight=FontWeight.Bold) } }
                Spacer(Modifier.height(18.dp))
                Text("Call Ended", color=Color.White, fontSize=28.sp, fontWeight=FontWeight.Bold)
                Text("You talked to Asha", color=Color.White.copy(alpha=.72f))
                Spacer(Modifier.height(28.dp))
                Card(shape=RoundedCornerShape(18.dp), colors=CardDefaults.cardColors(containerColor=Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        SummaryRow("Duration", formatElapsed(state.elapsedSeconds))
                        HorizontalDivider(Modifier.padding(vertical=12.dp), color=Color(0xFFE8E7F1))
                        SummaryRow("Amount charged", "₹${maxOf(1, (state.elapsedSeconds + 59) / 60)}.00")
                        Spacer(Modifier.height(12.dp))
                        Surface(color=Color(0xFFE3F8ED), shape=RoundedCornerShape(12.dp)) {
                            Row(Modifier.fillMaxWidth().padding(13.dp), horizontalArrangement=Arrangement.SpaceBetween) {
                                Text("Wallet balance", color=Color(0xFF176A45)); Text(state.balance?.let { "₹$it.00" } ?: "—", color=Color(0xFF176A45), fontWeight=FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                Button(onClick=onCallAgain, enabled=!state.loading && (state.balance ?: 0)>0, modifier=Modifier.fillMaxWidth().height(54.dp), shape=RoundedCornerShape(15.dp)) { Text("☎  Call Again") }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick=onBackToListeners, modifier=Modifier.fillMaxWidth().height(52.dp), shape=RoundedCornerShape(15.dp), colors=ButtonDefaults.outlinedButtonColors(contentColor=Color.White)) { Text("⌂  Back to Home") }
            } else {
                Spacer(Modifier.height(8.dp))
                Box(contentAlignment=Alignment.Center, modifier=Modifier.size(230.dp)) {
                    repeat(3) { index ->
                        Box(Modifier.size((160 + index*30).dp).scale(pulse).clip(CircleShape).background(Color(0xFF8E83FF).copy(alpha=.10f + index*.035f)))
                    }
                    Image(painterResource(R.drawable.asha_avatar), contentDescription="Asha", modifier=Modifier.size(132.dp).clip(CircleShape))
                }
                Spacer(Modifier.height(14.dp))
                Text("Asha", color=Color.White, fontSize=27.sp, fontWeight=FontWeight.Bold)
                Text(if(state.status=="active") "Connected · Demo audio" else "Connecting…", color=Color.White.copy(alpha=.72f))
                Spacer(Modifier.height(28.dp))
                Canvas(Modifier.fillMaxWidth().height(54.dp)) {
                    val gap=size.width/(bars.size*2f)
                    bars.forEachIndexed { i, h ->
                        val wave=(h*(.65f + .35f*kotlin.math.abs(kotlin.math.sin((i+System.currentTimeMillis()/180.0).toFloat())))).dp.toPx()
                        drawRoundRect(Color(0xFF9A8FFF), topLeft=androidx.compose.ui.geometry.Offset(i*gap*2+gap/2, (size.height-wave)/2), size=androidx.compose.ui.geometry.Size(gap, wave), cornerRadius=androidx.compose.ui.geometry.CornerRadius(gap/2))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(formatElapsed(state.elapsedSeconds), color=Color.White, fontSize=34.sp, fontWeight=FontWeight.Light)
                Spacer(Modifier.height(12.dp))
                Surface(color=Color.White.copy(alpha=.13f), shape=RoundedCornerShape(24.dp)) { Row(Modifier.padding(horizontal=15.dp, vertical=8.dp), verticalAlignment=Alignment.CenterVertically) { Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFF6262))); Spacer(Modifier.width(8.dp)); Text("DEMO · Not recording", color=Color.White, style=MaterialTheme.typography.labelMedium) } }
                Spacer(Modifier.height(24.dp))
                Card(shape=RoundedCornerShape(16.dp), colors=CardDefaults.cardColors(containerColor=Color.White.copy(alpha=.12f))) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement=Arrangement.SpaceBetween) {
                        Column { Text("WALLET BALANCE", color=Color.White.copy(alpha=.68f), style=MaterialTheme.typography.labelSmall); Text(state.balance?.let { "₹$it.00" } ?: "—", color=Color.White, fontWeight=FontWeight.Bold, fontSize=21.sp) }
                        Column(horizontalAlignment=Alignment.End) { Text("RATE", color=Color.White.copy(alpha=.68f), style=MaterialTheme.typography.labelSmall); Text("₹1 / min", color=Color.White, fontWeight=FontWeight.Bold, fontSize=21.sp) }
                    }
                }
                state.error?.let { Spacer(Modifier.height(10.dp)); Text(it, color=Color(0xFFFFD3D3), textAlign=TextAlign.Center) }
                Spacer(Modifier.weight(1f))
                Button(onClick=onEndCall, enabled=state.status=="active" && !state.loading, modifier=Modifier.fillMaxWidth().height(58.dp), shape=RoundedCornerShape(30.dp), colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFFF555B))) { Text(if(state.loading) "Ending…" else "☎   End Call", fontWeight=FontWeight.Bold) }
            }
        }
    }
}

@Composable private fun SummaryRow(label:String, value:String) { Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) { Text(label, color=Color(0xFF666783)); Text(value, color=Color(0xFF17172F), fontWeight=FontWeight.Bold) } }
private fun formatElapsed(seconds:Int):String { val safe=seconds.coerceAtLeast(0); return "%02d:%02d".format(safe/60,safe%60) }
private fun Boolean.then(a: androidx.compose.ui.unit.Dp, b: androidx.compose.ui.unit.Dp)=if(this)a else b

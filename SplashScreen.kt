package com.imranalam.kharchabook

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Gradient = Brush.linearGradient(listOf(Color(0xFF6A3DE8), Color(0xFFE8468A), Color(0xFFFF9F45)))

@Composable
fun SplashScreen() {
    val size = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        size.animateTo(1f, spring(Spring.DampingRatioHighBouncy, Spring.StiffnessLow))
    }
    Box(Modifier.fillMaxSize().background(Gradient)) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(130.dp).scale(size.value).background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("₹", fontSize = 72.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6A3DE8))
            }
            Text(
                "Kharcha Book", Modifier.padding(top = 20.dp),
                fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White
            )
        }
        Text(
            "Made by Imran Alam",
            Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp),
            color = Color.White, fontSize = 16.sp
        )
    }
}

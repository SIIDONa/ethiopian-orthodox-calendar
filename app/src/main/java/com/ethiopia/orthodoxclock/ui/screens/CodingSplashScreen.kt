package com.ethiopia.orthodoxclock.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun CodingSplashScreen(onFinished: () -> Unit) {
    val targetText = "MELAX DIGITALS"
    var visibleChars by remember { mutableIntStateOf(0) }
    var showSubtitle by remember { mutableStateOf(false) }

    val cursorTransition = rememberInfiniteTransition(label = "cursorBlink")
    val cursorAlpha by cursorTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 420),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursorAlpha"
    )

    LaunchedEffect(Unit) {
        delay(180L)
        for (i in 1..targetText.length) {
            visibleChars = i
            delay(if (targetText[i - 1] == ' ') 110L else 62L)
        }
        showSubtitle = true
        delay(680L)
        onFinished()
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D100F))
            .clickable(interactionSource = interactionSource, indication = null) { onFinished() }
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Terminal prompt hint
            Text(
                text = "> init --native",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = Color(0xFF5D6B63),
                letterSpacing = 0.8.sp
            )

            Spacer(Modifier.height(10.dp))

            // Typing MELAX DIGITALS with blinking coding cursor
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = targetText.take(visibleChars),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF1F5F2),
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.width(3.dp))
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(28.dp)
                        .alpha(cursorAlpha)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF34B383))
                )
            }

            Spacer(Modifier.height(16.dp))

            AnimatedVisibility(visible = showSubtitle, enter = fadeIn(tween(300))) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Subtle Ethiopian tricolor line
                    Row(
                        modifier = Modifier
                            .width(120.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(999.dp))
                    ) {
                        Box(Modifier.weight(1f).height(3.dp).background(Color(0xFF078930)))
                        Box(Modifier.weight(1f).height(3.dp).background(Color(0xFFFCDD09)))
                        Box(Modifier.weight(1f).height(3.dp).background(Color(0xFFDA121A)))
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "የኢትዮጵያ ሰዓት · ሆሣዕና",
                        fontSize = 13.sp,
                        color = Color(0xFF9AA8A0),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

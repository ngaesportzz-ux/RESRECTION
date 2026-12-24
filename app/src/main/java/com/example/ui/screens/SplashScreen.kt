package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonCore
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextTertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
) {
    val logoScale = remember { Animatable(0.68f) }
    val logoAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }
    val barProgress = remember { Animatable(0f) }

    val ambientTransition = rememberInfiniteTransition(label = "splashAmbient")
    val emberPhase by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "emberPhase",
    )
    val glowPulse by ambientTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowPulse",
    )

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 210f))
        }
        launch {
            delay(280)
            titleAlpha.animateTo(1f, tween(450))
        }
        launch {
            delay(520)
            taglineAlpha.animateTo(1f, tween(500))
        }
        launch {
            delay(240)
            barProgress.animateTo(1f, tween(1750, easing = FastOutSlowInEasing))
        }
        delay(2250)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished,
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center,
    ) {
        // Volumetric crimson & gold lighting + subtle rising embers
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CrimsonCore.copy(alpha = 0.28f * glowPulse),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.44f, h * 0.42f),
                    radius = w * 0.85f,
                ),
                center = Offset(w * 0.44f, h * 0.42f),
                radius = w * 0.85f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldMetallic.copy(alpha = 0.18f * glowPulse),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.62f, h * 0.54f),
                    radius = w * 0.68f,
                ),
                center = Offset(w * 0.62f, h * 0.54f),
                radius = w * 0.68f,
            )

            // Diagonal esports accent beams
            drawLine(
                brush = Brush.linearGradient(
                    listOf(Color.Transparent, CrimsonBright.copy(alpha = 0.18f), Color.Transparent)
                ),
                start = Offset(0f, h * 0.15f),
                end = Offset(w, h * 0.45f),
                strokeWidth = 3f,
            )
            drawLine(
                brush = Brush.linearGradient(
                    listOf(Color.Transparent, GoldBright.copy(alpha = 0.14f), Color.Transparent)
                ),
                start = Offset(w, h * 0.58f),
                end = Offset(0f, h * 0.86f),
                strokeWidth = 2f,
            )

            // Rising embers
            val seeds = listOf(0.14f, 0.26f, 0.37f, 0.52f, 0.66f, 0.74f, 0.84f, 0.91f)
            seeds.forEachIndexed { i, xFrac ->
                val yOffset = ((emberPhase + i * 0.13f) % 1f)
                val y = h * (0.95f - yOffset * 0.85f)
                val x = w * xFrac + kotlin.math.sin((emberPhase + i) * 6.28f) * 18f
                val alpha = (1f - kotlin.math.abs(yOffset - 0.5f) * 2f).coerceIn(0f, 1f) * 0.65f
                drawCircle(
                    color = if (i % 2 == 0) CrimsonBright.copy(alpha = alpha) else GoldBright.copy(alpha = alpha),
                    radius = if (i % 3 == 0) 4.5f else 3f,
                    center = Offset(x, y),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value),
            ) {
                Box(
                    modifier = Modifier
                        .size(196.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    CrimsonCore.copy(alpha = 0.45f * glowPulse),
                                    GoldMetallic.copy(alpha = 0.15f),
                                    Color.Transparent,
                                )
                            )
                        )
                )
                Image(
                    painter = painterResource(R.drawable.img_resrection_custom_logo),
                    contentDescription = "RESRECTION logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(188.dp)
                        .clip(RoundedCornerShape(32.dp)),
                )
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = "RESRECTION",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                letterSpacing = 6.sp,
                color = TextPrimary,
                modifier = Modifier.alpha(titleAlpha.value),
            )

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .width(128.dp)
                    .height(2.dp)
                    .alpha(titleAlpha.value)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, CrimsonBright, GoldBright, Color.Transparent)
                        )
                    )
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "RISE. COMPETE. CONQUER.",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                letterSpacing = 3.2.sp,
                color = GoldBright,
                modifier = Modifier.alpha(taglineAlpha.value),
            )
        }

        // Bottom minimal cinematic load bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 52.dp, start = 48.dp, end = 48.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.62f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF1F1F2B)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barProgress.value)
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(listOf(CrimsonCore, CrimsonBright, GoldBright))
                        ),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "TAP TO ENTER ARENA",
                fontFamily = DisplayFontFamily,
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                color = TextTertiary,
                modifier = Modifier.alpha(taglineAlpha.value),
            )
        }
    }
}

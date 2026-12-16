package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BrandDeepBgEnd
import com.example.ui.theme.BrandDeepBgMid
import com.example.ui.theme.BrandDeepBgStart
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InkSecondary

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val progress = remember { Animatable(0.08f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1750, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BrandDeepBgStart, BrandDeepBgMid, BrandDeepBgEnd)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val hillTopY = h * 0.77f
            val path = Path().apply {
                moveTo(0f, hillTopY + h * 0.04f)
                quadraticTo(w * 0.5f, hillTopY - h * 0.06f, w, hillTopY + h * 0.04f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = path, color = Color.White)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(34.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp),
                contentAlignment = Alignment.Center
            ) {
                SplashWaveformCanvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .padding(horizontal = 24.dp)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Accent Voice Microphone",
                        tint = Color.White,
                        modifier = Modifier.size(74.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Accent Voice",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 31.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Generator",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 31.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Speak in Any Accent,\nAnywhere!",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = Color(0xFFE7DFFF),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(1f))

            Image(
                painter = painterResource(id = R.drawable.img_splash_robot),
                contentDescription = "Friendly AI voice robot with headphones",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(width = 210.dp, height = 175.dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            )

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .width(210.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFE6DEFF))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(listOf(BrandPurple, BrandViolet))
                        )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Loading amazing voices...",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = InkSecondary
            )

            Spacer(modifier = Modifier.height(26.dp))
        }
    }
}

@Composable
private fun SplashWaveformCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val leftBars = listOf(0.18f, 0.32f, 0.55f, 0.40f, 0.78f, 0.62f, 0.88f, 0.45f)
        val rightBars = listOf(0.45f, 0.88f, 0.62f, 0.78f, 0.40f, 0.55f, 0.32f, 0.18f)
        val w = size.width
        val h = size.height
        val barW = 5.dp.toPx()
        val gap = 6.dp.toPx()
        val corner = CornerRadius(barW / 2f, barW / 2f)

        val leftColors = listOf(Color(0xFF9C4DFF), Color(0xFFFF3DA8), Color(0xFF4CC9F0))
        leftBars.forEachIndexed { idx, amp ->
            val x = idx * (barW + gap)
            val barH = h * amp
            drawRoundRect(
                color = leftColors[idx % leftColors.size].copy(alpha = 0.88f),
                topLeft = Offset(x, (h - barH) / 2f),
                size = Size(barW, barH),
                cornerRadius = corner
            )
        }

        val rightStart = w - rightBars.size * (barW + gap)
        rightBars.forEachIndexed { idx, amp ->
            val x = rightStart + idx * (barW + gap)
            val barH = h * amp
            drawRoundRect(
                color = leftColors[idx % leftColors.size].copy(alpha = 0.88f),
                topLeft = Offset(x, (h - barH) / 2f),
                size = Size(barW, barH),
                cornerRadius = corner
            )
        }
    }
}

package com.pancoast.monstermath.ui.monster

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

enum class MonsterMood {
    HUNGRY,
    CHEWING,
    CELEBRATING,
    TRY_AGAIN
}

@Composable
fun MonsterView(
    modifier: Modifier = Modifier,
    mood: MonsterMood = MonsterMood.HUNGRY
) {
    // Breathing & bounce animation
    val infiniteTransition = rememberInfiniteTransition(label = "monster_idle")
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    val antennaSway by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )

    // Chewing animation for when feeding
    val chewProgress = remember { Animatable(0f) }
    LaunchedEffect(mood) {
        if (mood == MonsterMood.CHEWING) {
            repeat(4) {
                chewProgress.animateTo(1f, animationSpec = tween(120, easing = LinearEasing))
                chewProgress.animateTo(0f, animationSpec = tween(120, easing = LinearEasing))
            }
        } else {
            chewProgress.snapTo(0f)
        }
    }

    Box(
        modifier = modifier.size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasW = size.width
            val canvasH = size.height

            // Colors
            val monsterTeal = Color(0xFF00C9A7)
            val monsterDarkTeal = Color(0xFF008E76)
            val bellyColor = Color(0xFFE0F7FA)
            val starYellow = Color(0xFFFFD700)
            val mouthDark = Color(0xFF263238)
            val tonguePink = Color(0xFFFF4081)

            // Draw Antenna with Starlight Star on top
            val headCenterX = canvasW / 2f
            val headTopY = canvasH * 0.28f

            val antennaPath = Path().apply {
                moveTo(headCenterX, headTopY)
                cubicTo(
                    headCenterX + antennaSway,
                    headTopY - 40f,
                    headCenterX + antennaSway * 1.5f,
                    headTopY - 60f,
                    headCenterX + antennaSway,
                    headTopY - 70f
                )
            }
            drawPath(
                path = antennaPath,
                color = monsterDarkTeal,
                style = Stroke(width = 8f)
            )

            // Star on antenna tip
            val starTip = Offset(headCenterX + antennaSway, headTopY - 72f)
            drawCircle(
                color = starYellow,
                radius = 18f * breathingScale,
                center = starTip
            )
            // Star glow
            drawCircle(
                color = starYellow.copy(alpha = 0.4f),
                radius = 26f * breathingScale,
                center = starTip
            )

            // Monster Body
            val bodyLeft = canvasW * 0.15f
            val bodyTop = canvasH * 0.25f
            val bodyWidth = canvasW * 0.70f * breathingScale
            val bodyHeight = canvasH * 0.65f * breathingScale
            val bodyRect = Rect(
                offset = Offset((canvasW - bodyWidth) / 2f, bodyTop),
                size = Size(bodyWidth, bodyHeight)
            )

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(monsterTeal, monsterDarkTeal)
                ),
                topLeft = bodyRect.topLeft,
                size = bodyRect.size,
                cornerRadius = CornerRadius(bodyWidth * 0.45f, bodyHeight * 0.45f)
            )

            // Belly patch
            val bellyW = bodyWidth * 0.65f
            val bellyH = bodyHeight * 0.45f
            drawRoundRect(
                color = bellyColor.copy(alpha = 0.85f),
                topLeft = Offset((canvasW - bellyW) / 2f, canvasH * 0.52f),
                size = Size(bellyW, bellyH),
                cornerRadius = CornerRadius(bellyW * 0.4f, bellyH * 0.4f)
            )

            // Cute little feet
            drawCircle(
                color = monsterDarkTeal,
                radius = 22f,
                center = Offset(canvasW * 0.32f, canvasH * 0.88f)
            )
            drawCircle(
                color = monsterDarkTeal,
                radius = 22f,
                center = Offset(canvasW * 0.68f, canvasH * 0.88f)
            )

            // Big Googly Eyes
            val eyeRadius = 24f
            val leftEyeCenter = Offset(canvasW * 0.36f, canvasH * 0.38f)
            val rightEyeCenter = Offset(canvasW * 0.64f, canvasH * 0.38f)

            // White sclera
            drawCircle(color = Color.White, radius = eyeRadius, center = leftEyeCenter)
            drawCircle(color = Color.White, radius = eyeRadius, center = rightEyeCenter)

            // Eye outline
            drawCircle(color = monsterDarkTeal, radius = eyeRadius, center = leftEyeCenter, style = Stroke(4f))
            drawCircle(color = monsterDarkTeal, radius = eyeRadius, center = rightEyeCenter, style = Stroke(4f))

            // Pupils
            val pupilOffset = when (mood) {
                MonsterMood.HUNGRY -> Offset(0f, 6f) // looking down at food choices
                MonsterMood.CHEWING -> Offset(0f, -4f)
                MonsterMood.CELEBRATING -> Offset(0f, -6f)
                MonsterMood.TRY_AGAIN -> Offset(4f, 0f)
            }
            drawCircle(color = Color.Black, radius = 10f, center = leftEyeCenter + pupilOffset)
            drawCircle(color = Color.Black, radius = 10f, center = rightEyeCenter + pupilOffset)

            // Pupil sparkle highlight
            drawCircle(color = Color.White, radius = 3f, center = leftEyeCenter + pupilOffset - Offset(3f, 3f))
            drawCircle(color = Color.White, radius = 3f, center = rightEyeCenter + pupilOffset - Offset(3f, 3f))

            // Mouth
            when (mood) {
                MonsterMood.HUNGRY -> {
                    // Friendly big open smile ready to eat
                    val mouthRect = Rect(
                        Offset(canvasW * 0.32f, canvasH * 0.45f),
                        Size(canvasW * 0.36f, canvasH * 0.16f)
                    )
                    drawArc(
                        color = mouthDark,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = mouthRect.topLeft,
                        size = mouthRect.size
                    )
                    // Tongue
                    drawCircle(
                        color = tonguePink,
                        radius = 16f,
                        center = Offset(canvasW / 2f, canvasH * 0.58f)
                    )
                    // Two cute little teeth at the top
                    drawTooth(canvasW * 0.42f, canvasH * 0.45f)
                    drawTooth(canvasW * 0.58f, canvasH * 0.45f)
                }

                MonsterMood.CHEWING -> {
                    // Animated chomping mouth
                    val openH = (canvasH * 0.16f) * (1f - chewProgress.value * 0.8f)
                    val mouthRect = Rect(
                        Offset(canvasW * 0.32f, canvasH * 0.45f),
                        Size(canvasW * 0.36f, openH.coerceAtLeast(10f))
                    )
                    drawArc(
                        color = mouthDark,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = mouthRect.topLeft,
                        size = mouthRect.size
                    )
                }

                MonsterMood.CELEBRATING -> {
                    // Huge ecstatic open smile
                    val mouthRect = Rect(
                        Offset(canvasW * 0.28f, canvasH * 0.44f),
                        Size(canvasW * 0.44f, canvasH * 0.20f)
                    )
                    drawArc(
                        color = mouthDark,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = mouthRect.topLeft,
                        size = mouthRect.size
                    )
                    drawCircle(
                        color = tonguePink,
                        radius = 22f,
                        center = Offset(canvasW / 2f, canvasH * 0.60f)
                    )
                    drawTooth(canvasW * 0.40f, canvasH * 0.44f)
                    drawTooth(canvasW * 0.60f, canvasH * 0.44f)
                }

                MonsterMood.TRY_AGAIN -> {
                    // Goofy wiggly mouth
                    val wigPath = Path().apply {
                        moveTo(canvasW * 0.34f, canvasH * 0.52f)
                        quadraticTo(canvasW * 0.42f, canvasH * 0.48f, canvasW * 0.50f, canvasH * 0.52f)
                        quadraticTo(canvasW * 0.58f, canvasH * 0.56f, canvasW * 0.66f, canvasH * 0.52f)
                    }
                    drawPath(
                        path = wigPath,
                        color = mouthDark,
                        style = Stroke(width = 8f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawTooth(x: Float, y: Float) {
    val toothPath = Path().apply {
        moveTo(x - 8f, y)
        lineTo(x + 8f, y)
        lineTo(x, y + 14f)
        close()
    }
    drawPath(toothPath, color = Color.White)
}

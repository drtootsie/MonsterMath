package com.pancoast.monstermath.ui.monster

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pancoast.monstermath.model.CharacterTheme

@Composable
fun BuddyAvatarView(
    modifier: Modifier = Modifier,
    theme: CharacterTheme = CharacterTheme.DOG_MAN,
    mood: MonsterMood = MonsterMood.HUNGRY
) {
    val infiniteTransition = rememberInfiniteTransition(label = "buddy_anim")

    // Breathing / Bounce scale
    val bounceScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    // Wiggle / Chewing
    val wiggleAngle by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wiggle"
    )

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            when (theme) {
                CharacterTheme.DOG_MAN -> {
                    drawDogMan(cx, cy, bounceScale, mood)
                }
                CharacterTheme.NUMBERBLOCKS -> {
                    drawNumberblockOne(cx, cy, bounceScale, mood)
                }
                CharacterTheme.ALPHABLOCKS -> {
                    drawAlphablockA(cx, cy, bounceScale, mood)
                }
                CharacterTheme.COLORBLOCKS -> {
                    drawColorblocks(cx, cy, bounceScale, mood)
                }
                CharacterTheme.MONSTER -> {
                    drawMonsterBody(cx, cy, bounceScale, mood, wiggleAngle)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// DOG MAN & BARK KNIGHT (Police cap, floppy ears, stitched smile)
// -------------------------------------------------------------
private fun DrawScope.drawDogMan(cx: Float, cy: Float, scale: Float, mood: MonsterMood) {
    val headRadius = size.minDimension * 0.32f * scale
    val dogFurColor = Color(0xFFF6C88D) // Warm golden dog fur
    val policeBlue = Color(0xFF1E3A8A) // Dark police blue
    val policeGold = Color(0xFFFFD700) // Badge gold

    // 1. Floppy Dog Ears (Left & Right)
    val earWidth = headRadius * 0.55f
    val earHeight = headRadius * 0.9f
    // Left ear
    drawOval(
        color = Color(0xFFD97706),
        topLeft = Offset(cx - headRadius * 1.15f, cy - headRadius * 0.6f),
        size = Size(earWidth, earHeight)
    )
    // Right ear
    drawOval(
        color = Color(0xFFD97706),
        topLeft = Offset(cx + headRadius * 0.6f, cy - headRadius * 0.6f),
        size = Size(earWidth, earHeight)
    )

    // 2. Head Shape
    drawCircle(
        color = dogFurColor,
        radius = headRadius,
        center = Offset(cx, cy + headRadius * 0.1f)
    )
    drawCircle(
        color = Color(0xFF78350F),
        radius = headRadius,
        center = Offset(cx, cy + headRadius * 0.1f),
        style = Stroke(width = 6f)
    )

    // 3. Police Hat (Dog Man's signature Officer Cap!)
    val hatY = cy - headRadius * 0.85f
    val hatWidth = headRadius * 1.5f
    val hatHeight = headRadius * 0.6f

    // Hat Crown
    val hatPath = Path().apply {
        moveTo(cx - hatWidth * 0.45f, hatY + hatHeight * 0.3f)
        cubicTo(
            cx - hatWidth * 0.5f, hatY - hatHeight * 0.4f,
            cx + hatWidth * 0.5f, hatY - hatHeight * 0.4f,
            cx + hatWidth * 0.45f, hatY + hatHeight * 0.3f
        )
        close()
    }
    drawPath(hatPath, color = policeBlue)
    drawPath(hatPath, color = Color.Black, style = Stroke(width = 5f))

    // Hat Visor / Brim
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(cx - hatWidth * 0.52f, hatY + hatHeight * 0.15f),
        size = Size(hatWidth * 1.04f, hatHeight * 0.35f),
        cornerRadius = CornerRadius(16f, 16f)
    )

    // Gold Police Badge ⭐ on Hat
    drawCircle(
        color = policeGold,
        radius = headRadius * 0.2f,
        center = Offset(cx, hatY)
    )
    drawCircle(
        color = Color(0xFFB45309),
        radius = headRadius * 0.2f,
        center = Offset(cx, hatY),
        style = Stroke(width = 4f)
    )

    // 4. Eyes (Curious, wide cartoon eyes)
    val eyeY = cy - headRadius * 0.05f
    val eyeSpacing = headRadius * 0.38f

    // White eyes
    drawCircle(color = Color.White, radius = headRadius * 0.16f, center = Offset(cx - eyeSpacing, eyeY))
    drawCircle(color = Color.White, radius = headRadius * 0.16f, center = Offset(cx + eyeSpacing, eyeY))
    drawCircle(color = Color.Black, radius = headRadius * 0.16f, center = Offset(cx - eyeSpacing, eyeY), style = Stroke(width = 4f))
    drawCircle(color = Color.Black, radius = headRadius * 0.16f, center = Offset(cx + eyeSpacing, eyeY), style = Stroke(width = 4f))

    // Pupils
    drawCircle(color = Color.Black, radius = headRadius * 0.08f, center = Offset(cx - eyeSpacing, eyeY))
    drawCircle(color = Color.Black, radius = headRadius * 0.08f, center = Offset(cx + eyeSpacing, eyeY))
    // Glint
    drawCircle(color = Color.White, radius = headRadius * 0.03f, center = Offset(cx - eyeSpacing - 4f, eyeY - 4f))
    drawCircle(color = Color.White, radius = headRadius * 0.03f, center = Offset(cx + eyeSpacing - 4f, eyeY - 4f))

    // 5. Snout & Black Nose
    val noseY = cy + headRadius * 0.25f
    drawOval(
        color = Color(0xFF1E293B),
        topLeft = Offset(cx - headRadius * 0.16f, noseY - headRadius * 0.1f),
        size = Size(headRadius * 0.32f, headRadius * 0.22f)
    )

    // 6. Signature Dav Pilkey stitched smile!
    val mouthPath = Path().apply {
        moveTo(cx - headRadius * 0.45f, noseY + headRadius * 0.25f)
        cubicTo(
            cx - headRadius * 0.2f, noseY + headRadius * 0.55f,
            cx + headRadius * 0.2f, noseY + headRadius * 0.55f,
            cx + headRadius * 0.45f, noseY + headRadius * 0.25f
        )
    }
    drawPath(mouthPath, color = Color.Black, style = Stroke(width = 6f, cap = StrokeCap.Round))

    // Stitched hatch marks (Dav Pilkey comic style)
    drawLine(Color.Black, Offset(cx - headRadius * 0.2f, noseY + headRadius * 0.28f), Offset(cx - headRadius * 0.2f, noseY + headRadius * 0.45f), strokeWidth = 4f)
    drawLine(Color.Black, Offset(cx, noseY + headRadius * 0.32f), Offset(cx, noseY + headRadius * 0.5f), strokeWidth = 4f)
    drawLine(Color.Black, Offset(cx + headRadius * 0.2f, noseY + headRadius * 0.28f), Offset(cx + headRadius * 0.2f, noseY + headRadius * 0.45f), strokeWidth = 4f)

    // Tongue if celebrating or chewing!
    if (mood == MonsterMood.CHEWING || mood == MonsterMood.CELEBRATING) {
        drawOval(
            color = Color(0xFFF43F5E),
            topLeft = Offset(cx - headRadius * 0.15f, noseY + headRadius * 0.42f),
            size = Size(headRadius * 0.3f, headRadius * 0.3f)
        )
    }
}

// -------------------------------------------------------------
// NUMBERBLOCKS (Numberblock One: Bright red block, one big eye & star)
// -------------------------------------------------------------
private fun DrawScope.drawNumberblockOne(cx: Float, cy: Float, scale: Float, mood: MonsterMood) {
    val blockSize = size.minDimension * 0.56f * scale
    val blockColor = Color(0xFFEF4444) // Iconic bright Numberblock red
    val outlineColor = Color(0xFFB91C1C)

    // Red Body Block
    drawRoundRect(
        color = blockColor,
        topLeft = Offset(cx - blockSize / 2f, cy - blockSize / 2f),
        size = Size(blockSize, blockSize),
        cornerRadius = CornerRadius(24f, 24f)
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(cx - blockSize / 2f, cy - blockSize / 2f),
        size = Size(blockSize, blockSize),
        cornerRadius = CornerRadius(24f, 24f),
        style = Stroke(width = 8f)
    )

    // Top Red Star (One's Star)
    val starY = cy - blockSize / 2f - 18f
    drawCircle(color = Color(0xFFFFD700), radius = 18f, center = Offset(cx, starY))
    drawCircle(color = Color(0xFFD97706), radius = 18f, center = Offset(cx, starY), style = Stroke(width = 3f))

    // Iconic Giant Single Eye in Center!
    val eyeRadius = blockSize * 0.26f
    drawCircle(color = Color.White, radius = eyeRadius, center = Offset(cx, cy - blockSize * 0.05f))
    drawCircle(color = Color.Black, radius = eyeRadius, center = Offset(cx, cy - blockSize * 0.05f), style = Stroke(width = 6f))

    // Pupil
    val pupilRadius = eyeRadius * 0.5f
    drawCircle(color = Color(0xFF1E293B), radius = pupilRadius, center = Offset(cx, cy - blockSize * 0.05f))
    drawCircle(color = Color.White, radius = pupilRadius * 0.35f, center = Offset(cx - 6f, cy - blockSize * 0.05f - 6f))

    // Friendly Smile
    val mouthY = cy + blockSize * 0.25f
    drawArc(
        color = Color.Black,
        startAngle = 10f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(cx - blockSize * 0.2f, mouthY),
        size = Size(blockSize * 0.4f, blockSize * 0.16f),
        style = Stroke(width = 6f, cap = StrokeCap.Round)
    )

    // Little Red Limbs (Arms & Legs)
    drawLine(outlineColor, Offset(cx - blockSize / 2f, cy), Offset(cx - blockSize / 2f - 24f, cy - 10f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawLine(outlineColor, Offset(cx + blockSize / 2f, cy), Offset(cx + blockSize / 2f + 24f, cy - 10f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawLine(outlineColor, Offset(cx - blockSize * 0.25f, cy + blockSize / 2f), Offset(cx - blockSize * 0.25f, cy + blockSize / 2f + 20f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawLine(outlineColor, Offset(cx + blockSize * 0.25f, cy + blockSize / 2f), Offset(cx + blockSize * 0.25f, cy + blockSize / 2f + 20f), strokeWidth = 8f, cap = StrokeCap.Round)
}

// -------------------------------------------------------------
// ALPHABLOCKS (Letter Block A with friendly face)
// -------------------------------------------------------------
private fun DrawScope.drawAlphablockA(cx: Float, cy: Float, scale: Float, mood: MonsterMood) {
    val blockSize = size.minDimension * 0.56f * scale
    val blockColor = Color(0xFFDC2626) // Red Alphablock A
    val outlineColor = Color(0xFF7F1D1D)

    // Block
    drawRoundRect(
        color = blockColor,
        topLeft = Offset(cx - blockSize / 2f, cy - blockSize / 2f),
        size = Size(blockSize, blockSize),
        cornerRadius = CornerRadius(24f, 24f)
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(cx - blockSize / 2f, cy - blockSize / 2f),
        size = Size(blockSize, blockSize),
        cornerRadius = CornerRadius(24f, 24f),
        style = Stroke(width = 8f)
    )

    // Big Letter "A" on top / forehead
    val eyeY = cy + blockSize * 0.05f
    // Two bright eyes
    drawCircle(color = Color.White, radius = blockSize * 0.14f, center = Offset(cx - blockSize * 0.2f, eyeY))
    drawCircle(color = Color.White, radius = blockSize * 0.14f, center = Offset(cx + blockSize * 0.2f, eyeY))
    drawCircle(color = Color.Black, radius = blockSize * 0.14f, center = Offset(cx - blockSize * 0.2f, eyeY), style = Stroke(width = 4f))
    drawCircle(color = Color.Black, radius = blockSize * 0.14f, center = Offset(cx + blockSize * 0.2f, eyeY), style = Stroke(width = 4f))

    // Pupils
    drawCircle(color = Color.Black, radius = blockSize * 0.06f, center = Offset(cx - blockSize * 0.2f, eyeY))
    drawCircle(color = Color.Black, radius = blockSize * 0.06f, center = Offset(cx + blockSize * 0.2f, eyeY))

    // Smile
    drawArc(
        color = Color.Black,
        startAngle = 10f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(cx - blockSize * 0.18f, cy + blockSize * 0.24f),
        size = Size(blockSize * 0.36f, blockSize * 0.14f),
        style = Stroke(width = 6f, cap = StrokeCap.Round)
    )

    // Apple / Star antenna on top
    drawCircle(color = Color(0xFF10B981), radius = 14f, center = Offset(cx, cy - blockSize / 2f - 14f))
}

// -------------------------------------------------------------
// COLORBLOCKS (Blue + Yellow mixing into Green)
// -------------------------------------------------------------
private fun DrawScope.drawColorblocks(cx: Float, cy: Float, scale: Float, mood: MonsterMood) {
    val width = size.minDimension * 0.62f * scale
    val height = size.minDimension * 0.52f * scale

    // Left Half: Blue
    drawRoundRect(
        color = Color(0xFF3B82F6),
        topLeft = Offset(cx - width / 2f, cy - height / 2f),
        size = Size(width / 2f + 10f, height),
        cornerRadius = CornerRadius(24f, 24f)
    )

    // Right Half: Yellow
    drawRoundRect(
        color = Color(0xFFFACC15),
        topLeft = Offset(cx - 10f, cy - height / 2f),
        size = Size(width / 2f + 10f, height),
        cornerRadius = CornerRadius(24f, 24f)
    )

    // Center Magic Mix: Green pill
    drawRoundRect(
        color = Color(0xFF10B981),
        topLeft = Offset(cx - width * 0.16f, cy - height / 2f),
        size = Size(width * 0.32f, height),
        cornerRadius = CornerRadius(16f, 16f)
    )

    // Eyes
    drawCircle(color = Color.White, radius = height * 0.18f, center = Offset(cx - width * 0.25f, cy - height * 0.05f))
    drawCircle(color = Color.White, radius = height * 0.18f, center = Offset(cx + width * 0.25f, cy - height * 0.05f))
    drawCircle(color = Color.Black, radius = height * 0.08f, center = Offset(cx - width * 0.25f, cy - height * 0.05f))
    drawCircle(color = Color.Black, radius = height * 0.08f, center = Offset(cx + width * 0.25f, cy - height * 0.05f))

    // Smile
    drawArc(
        color = Color.Black,
        startAngle = 10f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(cx - width * 0.2f, cy + height * 0.16f),
        size = Size(width * 0.4f, height * 0.2f),
        style = Stroke(width = 6f, cap = StrokeCap.Round)
    )
}

// -------------------------------------------------------------
// ORIGINAL NUMBER MONSTER
// -------------------------------------------------------------
private fun DrawScope.drawMonsterBody(cx: Float, cy: Float, scale: Float, mood: MonsterMood, wiggle: Float) {
    val monsterRadius = size.minDimension * 0.38f * scale
    val monsterColor = Color(0xFF00C9A7)

    // Antenna & Star
    drawLine(Color(0xFF008B74), Offset(cx, cy - monsterRadius), Offset(cx, cy - monsterRadius - 28f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFFD700), radius = 18f, center = Offset(cx, cy - monsterRadius - 32f))

    // Body
    drawCircle(monsterColor, radius = monsterRadius, center = Offset(cx, cy))
    // Belly
    drawRoundRect(
        color = Color(0xFFC7F9EB),
        topLeft = Offset(cx - monsterRadius * 0.65f, cy - monsterRadius * 0.1f),
        size = Size(monsterRadius * 1.3f, monsterRadius * 0.9f),
        cornerRadius = CornerRadius(40f, 40f)
    )

    // Eyes
    val eyeSpacing = monsterRadius * 0.38f
    val eyeY = cy - monsterRadius * 0.3f
    drawCircle(Color.White, radius = monsterRadius * 0.16f, center = Offset(cx - eyeSpacing, eyeY))
    drawCircle(Color.White, radius = monsterRadius * 0.16f, center = Offset(cx + eyeSpacing, eyeY))
    drawCircle(Color.Black, radius = monsterRadius * 0.07f, center = Offset(cx - eyeSpacing, eyeY))
    drawCircle(Color.Black, radius = monsterRadius * 0.07f, center = Offset(cx + eyeSpacing, eyeY))

    // Mouth
    drawArc(
        color = Color(0xFF1E293B),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - monsterRadius * 0.45f, cy - monsterRadius * 0.1f),
        size = Size(monsterRadius * 0.9f, monsterRadius * 0.6f)
    )
}

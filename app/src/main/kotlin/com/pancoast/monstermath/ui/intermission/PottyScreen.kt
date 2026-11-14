package com.pancoast.monstermath.ui.intermission

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pancoast.monstermath.data.PreferencesManager
import com.pancoast.monstermath.service.ScreenIntermissionService
import com.pancoast.monstermath.ui.monster.BuddyAvatarView
import com.pancoast.monstermath.ui.monster.MonsterMood
import com.pancoast.monstermath.ui.sound.SoundSpeechManager

@Composable
fun PottyIntermissionScreen(
    prefs: PreferencesManager,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator }
    val speechManager = remember { SoundSpeechManager(context) }

    var monsterMood by remember { mutableStateOf(MonsterMood.HUNGRY) }
    var celebrationMessage by remember { mutableStateOf<String?>(null) }
    var isActionTaken by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            speechManager.shutdown()
        }
    }

    LaunchedEffect(Unit) {
        speechManager.speak("Potty time is up! Great job sitting nicely! Are you all done, or do you need one more minute?")
    }

    fun triggerVibration(isCheer: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = if (isCheer) {
                VibrationEffect.createWaveform(longArrayOf(0, 100, 80, 100, 80, 150), -1)
            } else {
                VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE)
            }
            vibrator?.vibrate(effect)
        } else {
            vibrator?.vibrate(200)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE60A0E1A)) // 90% dark overlay
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Badge
            Surface(
                color = Color(0xFF1E293B),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF38BDF8))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🚽", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "POTTY TIME CHECK-IN",
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Buddy Character (Dog Man, Numberblock, etc.)
            BuddyAvatarView(
                modifier = Modifier.size(200.dp),
                theme = prefs.selectedTheme,
                mood = monsterMood
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Animated Celebration banner if clicked
            AnimatedVisibility(
                visible = celebrationMessage != null,
                enter = fadeIn() + scaleIn()
            ) {
                Surface(
                    color = Color(0xFF10B981),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Text(
                        text = celebrationMessage ?: "",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Title & Instruction
            Text(
                text = "Potty Time is Up! 🚽✨",
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Did you try your best on the potty?\nIf you're sitting nicely, you can extend 1 more minute!",
                fontSize = 14.sp,
                color = Color(0xFFCBD5E1),
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Primary Action 1: Extend 1 Minute (If he's good!)
            Button(
                onClick = {
                    if (isActionTaken) return@Button
                    isActionTaken = true
                    prefs.extendPottyTimer(1)
                    ScreenIntermissionService.extendPotty(context)
                    monsterMood = MonsterMood.CHEWING
                    celebrationMessage = "➕ 1 BONUS MINUTE! Good job! ⏱️"
                    triggerVibration(false)
                    speechManager.speak("Awesome! You got one more minute! Keep trying your best!")

                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        onFinish()
                    }, 1200)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .shadow(10.dp, RoundedCornerShape(22.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)), // Emerald Green
                shape = RoundedCornerShape(22.dp),
                enabled = !isActionTaken
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "➕ Extend 1 More Minute",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = "Because you're sitting nicely! 👍",
                        fontSize = 12.sp,
                        color = Color(0xFFD1FAE5)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary Action 2: All Done! Wash Hands & Collect Star ⭐
            Button(
                onClick = {
                    if (isActionTaken) return@Button
                    isActionTaken = true
                    prefs.cancelPottyTimer()
                    prefs.addStar()
                    ScreenIntermissionService.stopPotty(context)
                    monsterMood = MonsterMood.CELEBRATING
                    celebrationMessage = "WOOHOO! ⭐ +1 STAR! WASH HANDS! 🧼🫧"
                    triggerVibration(true)
                    speechManager.speak("Woohoo! Super Potty Star! High five! Time to wash your hands with soap and water!")

                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        // Minimize to home so child puts down the phone and washes hands!
                        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_HOME)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        context.startActivity(homeIntent)
                        onFinish()
                    }, 1800)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(22.dp))
                    .shadow(10.dp, RoundedCornerShape(22.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)), // Royal Blue
                shape = RoundedCornerShape(22.dp),
                enabled = !isActionTaken
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "🧼 All Done! Wash Hands (⭐ +1)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFFD54F)
                    )
                    Text(
                        text = "Put phone down & wash with soap! 🫧",
                        fontSize = 12.sp,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Secondary: Dismiss/Parent Back
            OutlinedButton(
                onClick = {
                    prefs.cancelPottyTimer()
                    ScreenIntermissionService.stopPotty(context)
                    onFinish()
                },
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Close / Parent Dismiss",
                    fontSize = 13.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}

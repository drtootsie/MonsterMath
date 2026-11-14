package com.pancoast.monstermath.ui.intermission

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pancoast.monstermath.data.PreferencesManager
import com.pancoast.monstermath.data.QuestionGenerator
import com.pancoast.monstermath.model.Question
import com.pancoast.monstermath.ui.monster.BuddyAvatarView
import com.pancoast.monstermath.ui.monster.MonsterMood
import com.pancoast.monstermath.ui.sound.SoundSpeechManager
import kotlinx.coroutines.delay

@Composable
fun IntermissionScreen(
    prefs: PreferencesManager,
    isFreePlay: Boolean = false,
    onCompleted: () -> Unit
) {
    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator }

    val totalRequired = if (isFreePlay) 999 else prefs.questionsPerIntermission
    val speechManager = remember { SoundSpeechManager(context) }
    var currentQuestionNumber by remember { mutableIntStateOf(1) }
    var currentQuestion by remember {
        mutableStateOf(QuestionGenerator.generateQuestion(prefs.allowedSubjects, prefs.selectedTheme))
    }

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            speechManager.shutdown()
        }
    }

    var monsterMood by remember { mutableStateOf(MonsterMood.HUNGRY) }
    var celebrationText by remember { mutableStateOf<String?>(null) }
    var starsToday by remember { mutableIntStateOf(prefs.getStarsToday()) }
    var selectedWrongChoice by remember { mutableStateOf<Int?>(null) }
    var isAnsweringLocked by remember { mutableStateOf(false) }

    fun triggerVibration(isCorrect: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = if (isCorrect) {
                VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE)
            } else {
                VibrationEffect.createWaveform(longArrayOf(0, 50, 50, 50), -1)
            }
            vibrator?.vibrate(effect)
        } else {
            vibrator?.vibrate(100)
        }
    }

    LaunchedEffect(currentQuestion) {
        selectedWrongChoice = null
        isAnsweringLocked = false
        celebrationText = null
        monsterMood = MonsterMood.HUNGRY
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E293B),
                        Color(0xFF0A0F1D)
                    )
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar: Progress & Starlight Stars
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 8.dp, end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Progress Pill
                Surface(
                    color = Color(0xFF334155),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = if (isFreePlay) "🎮 Free Play" else "Snack $currentQuestionNumber of $totalRequired",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                // Starlight Star Counter
                Surface(
                    color = Color(0xFFFFB300),
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(text = "⭐", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$starsToday Stars",
                            color = Color(0xFF3E2723),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // The Buddy Character (Dog Man, Numberblocks, Alphablocks, etc.)
            Box(contentAlignment = Alignment.Center) {
                BuddyAvatarView(
                    modifier = Modifier.size(200.dp),
                    theme = prefs.selectedTheme,
                    mood = monsterMood
                )

                // Celebration Overlay Bubble
                androidx.compose.animation.AnimatedVisibility(
                    visible = celebrationText != null,
                    enter = scaleIn() + fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        color = Color(0xFF4CAF50),
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = 8.dp,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = celebrationText.orEmpty(),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Question Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .border(2.dp, Color(0xFF00C9A7), RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Prompt
                    Text(
                        text = currentQuestion.prompt,
                        color = Color(0xFFFFD54F),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )

                    // Visual Aid (Counting dots, fruits, or rhymes)
                    currentQuestion.visualAid?.let { aid ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = aid,
                            color = Color(0xFFE2E8F0),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            lineHeight = 24.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Answer Choices (Big Bouncy Buttons)
            Text(
                text = "Tap a snack to feed the monster!",
                color = Color(0xFF94A3B8),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                currentQuestion.choices.forEachIndexed { index, choiceText ->
                    val isCorrect = index == currentQuestion.correctIndex
                    val isWrongSelected = selectedWrongChoice == index

                    val btnColor = when {
                        isWrongSelected -> Color(0xFFE53935)
                        else -> Color(0xFF2563EB)
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(84.dp)
                            .shadow(8.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(enabled = !isAnsweringLocked) {
                                if (isCorrect) {
                                    isAnsweringLocked = true
                                    monsterMood = MonsterMood.CHEWING
                                    triggerVibration(true)
                                    val winPhrase = prefs.selectedTheme.victoryPhrase
                                    celebrationText = "$winPhrase ⭐ +1"
                                    starsToday = prefs.addStar()
                                    speechManager.speak(winPhrase)

                                    // Launch delayed advance
                                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                        monsterMood = MonsterMood.CELEBRATING
                                    }, 600)

                                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                        if (currentQuestionNumber >= totalRequired) {
                                            onCompleted()
                                        } else {
                                            currentQuestionNumber++
                                            currentQuestion = QuestionGenerator.generateQuestion(
                                                prefs.allowedSubjects,
                                                prefs.selectedTheme
                                            )
                                        }
                                    }, 1400)
                                } else {
                                    selectedWrongChoice = index
                                    monsterMood = MonsterMood.TRY_AGAIN
                                    triggerVibration(false)
                                    celebrationText = "Burp! Try another snack!"
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = btnColor),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = choiceText,
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

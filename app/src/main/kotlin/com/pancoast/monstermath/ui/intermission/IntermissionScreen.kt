package com.pancoast.monstermath.ui.intermission

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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

@OptIn(ExperimentalLayoutApi::class)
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
        mutableStateOf(
            QuestionGenerator.generateQuestion(
                allowedSubjects = prefs.allowedSubjects,
                theme = prefs.selectedTheme,
                maxLimit = prefs.mathMaxLimit,
                allowWordProblems = prefs.allowWordProblems
            )
        )
    }

    // Keep track of which count items have been tapped by Theo
    val tappedCountItems = remember { mutableStateListOf<Int>() }

    DisposableEffect(Unit) {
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
        tappedCountItems.clear()
        selectedWrongChoice = null
        isAnsweringLocked = false
        celebrationText = null
        monsterMood = MonsterMood.HUNGRY

        // Speak the prompt aloud clearly for 4yo Theo!
        val speechText = if (currentQuestion.spokenPrompt.isNotEmpty()) {
            currentQuestion.spokenPrompt
        } else {
            currentQuestion.prompt
        }
        speechManager.speak(speechText)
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
            // Top Bar: Progress & Stars
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, start = 8.dp, end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFF334155),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = if (isFreePlay) "🎮 Free Play" else "⭐ Quick Math Break!",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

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

            // The Buddy Avatar (Dog Man, Numberblock, etc.)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                BuddyAvatarView(
                    modifier = Modifier.size(170.dp),
                    theme = prefs.selectedTheme,
                    mood = monsterMood
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = celebrationText != null,
                    enter = scaleIn() + fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        color = Color(0xFF10B981),
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = 8.dp,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = celebrationText.orEmpty(),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Big Equation & Touch-to-Count Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
                    .border(2.dp, Color(0xFF00C9A7), RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Big chunky equation
                    Text(
                        text = currentQuestion.prompt,
                        color = Color(0xFFFFD54F),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Touch-to-Count Interactive Items
                    if (currentQuestion.countItems.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.Center,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            currentQuestion.countItems.forEachIndexed { itemIdx, emoji ->
                                val isTapped = tappedCountItems.contains(itemIdx)
                                val itemScale by animateFloatAsState(
                                    targetValue = if (isTapped) 1.25f else 1.0f,
                                    animationSpec = spring(),
                                    label = "scale_$itemIdx"
                                )

                                Box(
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .scale(itemScale)
                                        .clip(CircleShape)
                                        .background(if (isTapped) Color(0x4D38BDF8) else Color.Transparent)
                                        .clickable {
                                            if (!isTapped) {
                                                tappedCountItems.add(itemIdx)
                                                val countSoFar = tappedCountItems.size
                                                speechManager.speak("$countSoFar")
                                                triggerVibration(true)
                                            }
                                        }
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = emoji,
                                        fontSize = 32.sp
                                    )
                                }
                            }
                        }
                    } else if (currentQuestion.visualAid != null) {
                        Text(
                            text = currentQuestion.visualAid.orEmpty(),
                            color = Color(0xFFE2E8F0),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tap hint
            Text(
                text = "Tap the answer to keep watching!",
                color = Color(0xFF94A3B8),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )

            // Giant Answer Buttons (3 choices)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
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
                            .height(88.dp)
                            .shadow(8.dp, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(enabled = !isAnsweringLocked) {
                                if (isCorrect) {
                                    isAnsweringLocked = true
                                    monsterMood = MonsterMood.CHEWING
                                    triggerVibration(true)
                                    val winPhrase = prefs.selectedTheme.victoryPhrase
                                    celebrationText = "$winPhrase ⭐ +1"
                                    starsToday = prefs.addStar()
                                    speechManager.speak("Awesome Theo! $choiceText is correct!")

                                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                        monsterMood = MonsterMood.CELEBRATING
                                    }, 400)

                                    // Finish and return to video!
                                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                        if (currentQuestionNumber >= totalRequired) {
                                            onCompleted()
                                        } else {
                                            currentQuestionNumber++
                                            currentQuestion = QuestionGenerator.generateQuestion(
                                                allowedSubjects = prefs.allowedSubjects,
                                                theme = prefs.selectedTheme,
                                                maxLimit = prefs.mathMaxLimit,
                                                allowWordProblems = prefs.allowWordProblems
                                            )
                                        }
                                    }, 1200)
                                } else {
                                    selectedWrongChoice = index
                                    monsterMood = MonsterMood.TRY_AGAIN
                                    triggerVibration(false)
                                    celebrationText = "Oops! Try another number!"
                                    speechManager.speak("Try another one, Theo!")
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = btnColor),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = choiceText,
                                color = Color.White,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

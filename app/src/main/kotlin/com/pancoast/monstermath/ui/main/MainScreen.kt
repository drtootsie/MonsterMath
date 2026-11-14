package com.pancoast.monstermath.ui.main

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.pancoast.monstermath.model.CharacterTheme
import com.pancoast.monstermath.service.ScreenIntermissionService
import com.pancoast.monstermath.ui.intermission.IntermissionActivity
import com.pancoast.monstermath.ui.monster.BuddyAvatarView
import com.pancoast.monstermath.ui.monster.MonsterMood
import com.pancoast.monstermath.ui.settings.SettingsDialog

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val prefs = remember { PreferencesManager(context) }

    var starsToday by remember { mutableIntStateOf(prefs.getStarsToday()) }
    var totalStars by remember { mutableIntStateOf(prefs.totalStars) }
    var hasUsagePermission by remember { mutableStateOf(checkUsageAccess(context)) }
    var hasOverlayPerm by remember { mutableStateOf(checkOverlayAccess(context)) }

    var showParentGate by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    var isPottyActive by remember { mutableStateOf(prefs.isPottyActive) }
    var pottyRemainingSeconds by remember { mutableIntStateOf(prefs.getPottyRemainingSeconds()) }
    var currentTheme by remember { mutableStateOf(prefs.selectedTheme) }

    // Start background screen monitoring service & poll timer state
    LaunchedEffect(Unit) {
        ScreenIntermissionService.start(context)
        while (true) {
            kotlinx.coroutines.delay(1000L)
            isPottyActive = prefs.isPottyActive
            pottyRemainingSeconds = prefs.getPottyRemainingSeconds()
            starsToday = prefs.getStarsToday()
            totalStars = prefs.totalStars
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E293B),
                        Color(0xFF0B132B)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Header: App Title & Parent Gate Gear
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MonsterMath 👾",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF00C9A7)
                    )
                    Text(
                        text = "Screen Time Math Guard",
                        fontSize = 13.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                Surface(
                    color = Color(0xFF334155),
                    shape = CircleShape,
                    modifier = Modifier.clickable {
                        showParentGate = true
                    }
                ) {
                    Text(
                        text = "⚙️",
                        fontSize = 20.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Starlight Stars Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFFFB300), RoundedCornerShape(20.dp))
                    .shadow(8.dp, RoundedCornerShape(20.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "⭐", fontSize = 36.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "$starsToday Stars Today!",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFFFD54F)
                            )
                            Text(
                                text = "$totalStars Total Stars Collected",
                                fontSize = 13.sp,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Buddy Selector Tabs (Dog Man, Numberblocks, Alphablocks, Colorblocks, Monster)
            Text(
                text = "✨ Choose Learning Buddy ✨",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CharacterTheme.entries.forEach { theme ->
                    val isSelected = currentTheme == theme
                    Surface(
                        color = if (isSelected) Color(0xFF00C9A7) else Color(0xFF1E293B),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                currentTheme = theme
                                prefs.selectedTheme = theme
                            }
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Color.White else Color(0xFF334155),
                                shape = RoundedCornerShape(14.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = theme.emoji, fontSize = 22.sp)
                            Text(
                                text = when (theme) {
                                    CharacterTheme.DOG_MAN -> "Dog Man"
                                    CharacterTheme.NUMBERBLOCKS -> "Numbers"
                                    CharacterTheme.ALPHABLOCKS -> "Alpha"
                                    CharacterTheme.COLORBLOCKS -> "Colors"
                                    CharacterTheme.MONSTER -> "Monster"
                                },
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                                color = if (isSelected) Color.Black else Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Buddy Character Avatar
            BuddyAvatarView(
                modifier = Modifier.size(220.dp),
                theme = currentTheme,
                mood = MonsterMood.HUNGRY
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = currentTheme.tagline,
                color = Color(0xFFFFD54F),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Action 1: Free Play Mode (Kid)
            Button(
                onClick = {
                    IntermissionActivity.launchFreePlay(context)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .shadow(8.dp, RoundedCornerShape(20.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C9A7)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = "🎮 Play Free Mode & Feed Monster",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary Action 2: Test YouTube Intermission (Parent / Test)
            OutlinedButton(
                onClick = {
                    IntermissionActivity.launchIntermission(context)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = "🚀 Test Intermission Overlay Now",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF38BDF8)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Potty Timer Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isPottyActive) Color(0xFF1E3A5F) else Color(0xFF1E293B)
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        2.dp,
                        if (isPottyActive) Color(0xFF10B981) else Color(0xFF0284C7),
                        RoundedCornerShape(20.dp)
                    )
                    .shadow(8.dp, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🚽", fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Potty Time Mode",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                Text(
                                    text = "5-min limit + 1-min extension if good",
                                    fontSize = 12.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }

                        if (isPottyActive) {
                            val mins = pottyRemainingSeconds / 60
                            val secs = pottyRemainingSeconds % 60
                            Surface(
                                color = Color(0xFF10B981),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = String.format("%d:%02d", mins, secs),
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (!isPottyActive) {
                        Button(
                            onClick = {
                                ScreenIntermissionService.startPotty(context, prefs.pottyDefaultMinutes)
                                // Optional jump directly into YouTube Kids or YouTube if installed
                                val pm = context.packageManager
                                val targetPkg = if (pm.getLaunchIntentForPackage("com.google.android.apps.youtube.kids") != null) {
                                    "com.google.android.apps.youtube.kids"
                                } else "com.google.android.youtube"
                                pm.getLaunchIntentForPackage(targetPkg)?.let { context.startActivity(it) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = "🚽 Start ${prefs.pottyDefaultMinutes}-Min Potty Session",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                IntermissionActivity.launchPottyTimeUp(context)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "⏱️ Test Potty Check-In Overlay",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF38BDF8)
                            )
                        }
                    } else {
                        // When potty timer is running:
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    ScreenIntermissionService.extendPotty(context)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = "➕ +1 Min",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Button(
                                onClick = {
                                    ScreenIntermissionService.stopPotty(context)
                                    prefs.cancelPottyTimer()
                                    prefs.addStar()
                                    starsToday = prefs.getStarsToday()
                                    totalStars = prefs.totalStars
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = "🧼 All Done! ⭐",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD54F)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                ScreenIntermissionService.stopPotty(context)
                                prefs.cancelPottyTimer()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Cancel Potty Timer",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Setup / Permissions Checklist
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📱 Pixel 7 Setup Status",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    PermissionRow(
                        title = "1. Screen Usage Access",
                        subtitle = "Detects when YouTube Kids is open",
                        isGranted = hasUsagePermission,
                        onClickAction = {
                            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                            context.startActivity(intent)
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    PermissionRow(
                        title = "2. Display Over Apps",
                        subtitle = "Allows math snack popup over video",
                        isGranted = hasOverlayPerm,
                        onClickAction = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Parent Gate Challenge Dialog
        if (showParentGate) {
            ParentGateDialog(
                onSuccess = {
                    showParentGate = false
                    showSettings = true
                },
                onDismiss = {
                    showParentGate = false
                }
            )
        }

        // Settings Dialog
        if (showSettings) {
            SettingsDialog(
                prefs = prefs,
                onDismiss = {
                    showSettings = false
                    starsToday = prefs.getStarsToday()
                    totalStars = prefs.totalStars
                    hasUsagePermission = checkUsageAccess(context)
                    hasOverlayPerm = checkOverlayAccess(context)
                }
            )
        }
    }
}

@Composable
private fun PermissionRow(
    title: String,
    subtitle: String,
    isGranted: Boolean,
    onClickAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClickAction),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(text = subtitle, color = Color(0xFF94A3B8), fontSize = 12.sp)
        }

        Surface(
            color = if (isGranted) Color(0xFF166534) else Color(0xFF991B1B),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (isGranted) "✓ Granted" else "Tap to Allow",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun ParentGateDialog(
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    var answerInput by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    // Adult math gate: 28 + 37 = 65
    val num1 = 28
    val num2 = 37
    val expected = num1 + num2

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Parent Gate 🔒", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("For grown-ups: Solve this to open settings:")
                Spacer(modifier = Modifier.height(8.dp))
                Text("$num1 + $num2 = ?", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = answerInput,
                    onValueChange = { answerInput = it },
                    placeholder = { Text("Enter answer") },
                    isError = isError,
                    singleLine = true
                )
                if (isError) {
                    Text("Try again!", color = Color.Red, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (answerInput.trim() == expected.toString()) {
                        onSuccess()
                    } else {
                        isError = true
                    }
                }
            ) {
                Text("Unlock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun checkUsageAccess(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
    } else {
        @Suppress("DEPRECATION")
        appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
    }
    return mode == AppOpsManager.MODE_ALLOWED
}

private fun checkOverlayAccess(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        Settings.canDrawOverlays(context)
    } else {
        true
    }
}

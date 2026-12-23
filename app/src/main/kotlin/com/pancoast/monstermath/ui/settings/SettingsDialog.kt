package com.pancoast.monstermath.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pancoast.monstermath.data.PreferencesManager

@Composable
fun SettingsDialog(
    prefs: PreferencesManager,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    var interval by remember { mutableIntStateOf(prefs.intervalMinutes) }
    var questionsCount by remember { mutableIntStateOf(prefs.questionsPerIntermission) }
    var mathLimit by remember { mutableIntStateOf(prefs.mathMaxLimit) }
    var floatingPill by remember { mutableStateOf(prefs.isFloatingPillEnabled) }
    var pottyMinutes by remember { mutableIntStateOf(prefs.pottyDefaultMinutes) }
    var enableAdd by remember { mutableStateOf(prefs.enabledAddition) }
    var enableSub by remember { mutableStateOf(prefs.enabledSubtraction) }
    var enablePhonics by remember { mutableStateOf(prefs.enabledPhonics) }
    var serviceEnabled by remember { mutableStateOf(prefs.isServiceEnabled) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1E293B),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "⚙️ Parent Settings",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Guard Service Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Screen Guard Active", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Monitors YouTube Kids screen time", color = Color(0xFF94A3B8), fontSize = 12.sp)
                    }
                    Switch(
                        checked = serviceEnabled,
                        onCheckedChange = {
                            serviceEnabled = it
                            prefs.isServiceEnabled = it
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Floating On-Screen Timer Pill Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Floating Timer Pill", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Shows countdown bubble over video", color = Color(0xFF94A3B8), fontSize = 12.sp)
                    }
                    Switch(
                        checked = floatingPill,
                        onCheckedChange = {
                            floatingPill = it
                            prefs.isFloatingPillEnabled = it
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Intermission Interval
                Text("Screen Break Interval", color = Color.White, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2, 3, 5, 10).forEach { mins ->
                        FilterChip(
                            selected = interval == mins,
                            onClick = {
                                interval = mins
                                prefs.intervalMinutes = mins
                            },
                            label = { Text("${mins} min") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Math Number Range (4yo vs Kindergarten)
                Text("Math Difficulty (For Theo)", color = Color.White, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = mathLimit == 5,
                        onClick = {
                            mathLimit = 5
                            prefs.mathMaxLimit = 5
                        },
                        label = { Text("Preschool (Up to 5)") }
                    )
                    FilterChip(
                        selected = mathLimit == 10,
                        onClick = {
                            mathLimit = 10
                            prefs.mathMaxLimit = 10
                        },
                        label = { Text("Advanced (Up to 10)") }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Questions per intermission
                Text("Questions Per Break", color = Color.White, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 2, 3).forEach { count ->
                        FilterChip(
                            selected = questionsCount == count,
                            onClick = {
                                questionsCount = count
                                prefs.questionsPerIntermission = count
                            },
                            label = { Text(if (count == 1) "1 (Fast Resume)" else "$count questions") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Potty Timer Setting
                Text("🚽 Potty Timer Duration", color = Color.White, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(3, 5, 7, 10).forEach { mins ->
                        FilterChip(
                            selected = pottyMinutes == mins,
                            onClick = {
                                pottyMinutes = mins
                                prefs.pottyDefaultMinutes = mins
                            },
                            label = { Text("${mins} min") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Learning Subjects
                Text("Active Math Skills", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                SubjectToggle("➕ Addition (e.g. 2 + 1)", enableAdd) {
                    enableAdd = it
                    prefs.enabledAddition = it
                }
                SubjectToggle("➖ Subtraction (e.g. 3 - 1)", enableSub) {
                    enableSub = it
                    prefs.enabledSubtraction = it
                }
                SubjectToggle("🔢 Counting & Numbers (⭐ ⭐ ⭐)", enablePhonics) {
                    enablePhonics = it
                    prefs.enabledPhonics = it
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Required System Permissions
                Text("Android Overlay & Usage Permissions", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("1. Open Usage Access Settings")
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(intent)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("2. Open Display Over Apps Settings")
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C9A7))
                ) {
                    Text("Save & Close", fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }
    }
}

@Composable
private fun SubjectToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color(0xFFE2E8F0), fontSize = 14.sp)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

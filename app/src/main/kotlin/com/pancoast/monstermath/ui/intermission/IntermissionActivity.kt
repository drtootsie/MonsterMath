package com.pancoast.monstermath.ui.intermission

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import com.pancoast.monstermath.data.PreferencesManager
import com.pancoast.monstermath.ui.theme.MonsterMathTheme

class IntermissionActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = PreferencesManager(this)
        val mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_MATH

        // Prevent accidental back dismissal during math intermission or potty overlay
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (mode == MODE_FREE_PLAY) {
                    finish()
                }
            }
        })

        setContent {
            MonsterMathTheme {
                when (mode) {
                    MODE_POTTY -> {
                        PottyIntermissionScreen(
                            prefs = prefs,
                            onFinish = {
                                finish()
                            }
                        )
                    }
                    else -> {
                        IntermissionScreen(
                            prefs = prefs,
                            isFreePlay = (mode == MODE_FREE_PLAY),
                            onCompleted = {
                                finish()
                            }
                        )
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_MODE = "extra_mode"
        const val MODE_MATH = "mode_math"
        const val MODE_FREE_PLAY = "mode_free_play"
        const val MODE_POTTY = "mode_potty"

        fun launchIntermission(context: Context) {
            val intent = Intent(context, IntermissionActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra(EXTRA_MODE, MODE_MATH)
            }
            context.startActivity(intent)
        }

        fun launchFreePlay(context: Context) {
            val intent = Intent(context, IntermissionActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(EXTRA_MODE, MODE_FREE_PLAY)
            }
            context.startActivity(intent)
        }

        fun launchPottyTimeUp(context: Context) {
            val intent = Intent(context, IntermissionActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra(EXTRA_MODE, MODE_POTTY)
            }
            context.startActivity(intent)
        }
    }
}

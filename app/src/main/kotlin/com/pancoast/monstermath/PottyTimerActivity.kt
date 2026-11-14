package com.pancoast.monstermath

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import com.pancoast.monstermath.data.PreferencesManager
import com.pancoast.monstermath.service.ScreenIntermissionService
import com.pancoast.monstermath.ui.sound.SoundSpeechManager

class PottyTimerActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (intent.getBooleanExtra("PIN_TO_HOME", false)) {
            requestPinToHomeScreen()
            return
        }

        val prefs = PreferencesManager(this)
        ScreenIntermissionService.startPotty(this, prefs.pottyDefaultMinutes)

        val speech = SoundSpeechManager(this)
        speech.speak("Five minute potty timer started! Happy potty time, Theo!")

        Toast.makeText(this, "🚽 5-Min Potty Timer Started! Opening YouTube...", Toast.LENGTH_LONG).show()

        val pm = packageManager
        val targetPkg = if (pm.getLaunchIntentForPackage("com.google.android.apps.youtube.kids") != null) {
            "com.google.android.apps.youtube.kids"
        } else if (pm.getLaunchIntentForPackage("com.google.android.youtube") != null) {
            "com.google.android.youtube"
        } else null

        if (targetPkg != null) {
            val launchIntent = pm.getLaunchIntentForPackage(targetPkg)
            if (launchIntent != null) {
                startActivity(launchIntent)
            }
        }

        finish()
    }

    private fun requestPinToHomeScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val shortcutManager = getSystemService(ShortcutManager::class.java)
            if (shortcutManager != null && shortcutManager.isRequestPinShortcutSupported) {
                val pinShortcutInfo = ShortcutInfo.Builder(this, "potty_timer_launcher_pin")
                    .setIcon(Icon.createWithResource(this, R.drawable.ic_launcher_potty))
                    .setShortLabel("Potty Timer")
                    .setIntent(Intent(Intent.ACTION_MAIN).setComponent(ComponentName(this, PottyTimerActivity::class.java)))
                    .build()
                shortcutManager.requestPinShortcut(pinShortcutInfo, null)
            }
        }
    }
}

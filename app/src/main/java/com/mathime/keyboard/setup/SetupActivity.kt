package com.mathime.keyboard.setup

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.WindowInsets
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.Toast
import com.mathime.keyboard.R

/**
 * A small, offline setup screen. There are no accounts, ads or analytics.
 * The buttons open Android's own settings/picker; this activity never reads
 * or changes secure settings directly.
 */
class SetupActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setup)
        applySystemBarInsets(findViewById(R.id.setupRoot))

        findViewById<Button>(R.id.openKeyboardSettings).setOnClickListener {
            openImeSettings()
        }
        findViewById<Button>(R.id.chooseKeyboard).setOnClickListener {
            chooseKeyboard()
        }
        findViewById<Button>(R.id.clearLearned).setOnClickListener {
            getSharedPreferences("math_ime", MODE_PRIVATE).edit()
                .remove("personal_words").apply()
            showToast(R.string.clear_learned_done)
        }
    }

    private fun applySystemBarInsets(root: View) {
        root.setOnApplyWindowInsetsListener { view, insets ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val bars = insets.getInsets(
                    WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                )
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            } else {
                @Suppress("DEPRECATION")
                view.setPadding(
                    insets.systemWindowInsetLeft,
                    insets.systemWindowInsetTop,
                    insets.systemWindowInsetRight,
                    insets.systemWindowInsetBottom
                )
            }
            insets
        }
        root.requestApplyInsets()
    }

    private fun openImeSettings() {
        try {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            showToast(R.string.open_settings_unavailable)
        } catch (_: SecurityException) {
            showToast(R.string.open_settings_unavailable)
        }
    }

    private fun chooseKeyboard() {
        val manager = getSystemService(InputMethodManager::class.java)
        if (manager == null) {
            showToast(R.string.choose_keyboard_unavailable)
            return
        }
        try {
            manager.showInputMethodPicker()
        } catch (_: RuntimeException) {
            showToast(R.string.choose_keyboard_unavailable)
        }
    }

    private fun showToast(messageRes: Int) {
        Toast.makeText(applicationContext, messageRes, Toast.LENGTH_LONG).show()
    }
}

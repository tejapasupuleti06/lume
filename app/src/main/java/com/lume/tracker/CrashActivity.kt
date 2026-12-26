package com.lume.tracker

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.FragmentActivity

/**
 * Pure Android Views fallback screen (zero Compose/Room dependencies)
 * so if anything crashes at startup, the user sees the exact error instead
 * of the app silently closing.
 */
class CrashActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val trace = LumeApp.getLastCrash(this) ?: "No crash log recorded."

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#071E22"))
            setPadding(48, 120, 48, 64)
        }

        val title = TextView(this).apply {
            text = "Lume ran into an error"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#F4C095"))
        }

        val subtitle = TextView(this).apply {
            text = "Copy the details below and share them so we can fix it right away."
            textSize = 13f
            setTextColor(Color.parseColor("#A6C1BD"))
            setPadding(0, 16, 0, 28)
        }

        val boxBg = GradientDrawable().apply {
            setColor(Color.parseColor("#0B292D"))
            cornerRadius = 24f
            setStroke(2, Color.parseColor("#679289"))
        }

        val logView = TextView(this).apply {
            text = trace
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#EEF4F3"))
            setPadding(28, 28, 28, 28)
            setTextIsSelectable(true)
        }

        val scroll = ScrollView(this).apply {
            background = boxBg
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            addView(logView)
        }

        val copyBtn = Button(this).apply {
            text = "Copy Error Details"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1D7874"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 28 }
            setOnClickListener {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Lume Crash Log", trace))
                Toast.makeText(this@CrashActivity, "Error details copied", Toast.LENGTH_SHORT).show()
            }
        }

        val retryBtn = Button(this).apply {
            text = "Clear Error & Retry Launch"
            setTextColor(Color.parseColor("#071E22"))
            setBackgroundColor(Color.parseColor("#F4C095"))
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 16 }
            setOnClickListener {
                LumeApp.clearCrash(this@CrashActivity)
                startActivity(
                    Intent(this@CrashActivity, MainActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
                finish()
            }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(scroll)
        root.addView(copyBtn)
        root.addView(retryBtn)

        setContentView(root)
    }
}

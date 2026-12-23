package com.pancoast.monstermath.service

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class FloatingTimerManager(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var floatingView: LinearLayout? = null
    private var timerTextView: TextView? = null
    private var extendBtn: Button? = null
    private var doneBtn: Button? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f

    private var currentOnExtend: () -> Unit = {}
    private var currentOnDone: () -> Unit = {}

    fun showOrUpdate(
        text: String,
        isPotty: Boolean,
        onExtend: () -> Unit,
        onDone: () -> Unit
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
            return
        }

        currentOnExtend = onExtend
        currentOnDone = onDone

        if (floatingView == null) {
            initFloatingView()
        }

        timerTextView?.text = text
        extendBtn?.visibility = if (isPotty) View.VISIBLE else View.GONE
        doneBtn?.visibility = if (isPotty) View.VISIBLE else View.GONE
    }

    private fun initFloatingView() {
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 40
            y = 120
        }

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dpToPx(12), dpToPx(6), dpToPx(12), dpToPx(6))

            background = GradientDrawable().apply {
                setColor(Color.parseColor("#E60F172A")) // Slate 900 semi-transparent
                cornerRadius = dpToPx(24).toFloat()
                setStroke(dpToPx(2), Color.parseColor("#38BDF8")) // Sky blue border
            }
            elevation = dpToPx(8).toFloat()
        }

        timerTextView = TextView(context).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        container.addView(timerTextView)

        // Extend Button (+1m)
        extendBtn = Button(context).apply {
            text = "➕1m"
            setTextColor(Color.BLACK)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#10B981")) // Emerald green
                cornerRadius = dpToPx(16).toFloat()
            }
            val pad = dpToPx(6)
            setPadding(pad, 0, pad, 0)
            val lp = LinearLayout.LayoutParams(dpToPx(56), dpToPx(34)).apply {
                leftMargin = dpToPx(8)
            }
            layoutParams = lp
            setOnClickListener { currentOnExtend() }
        }
        container.addView(extendBtn)

        // Done Button (🧼)
        doneBtn = Button(context).apply {
            text = "🧼"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#2563EB")) // Blue
                cornerRadius = dpToPx(16).toFloat()
            }
            val pad = dpToPx(4)
            setPadding(pad, 0, pad, 0)
            val lp = LinearLayout.LayoutParams(dpToPx(42), dpToPx(34)).apply {
                leftMargin = dpToPx(6)
            }
            layoutParams = lp
            setOnClickListener { currentOnDone() }
        }
        container.addView(doneBtn)

        // Drag listener on the container
        container.setOnTouchListener { _, event ->
            val lp = layoutParams ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = lp.x
                    initialY = lp.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    lp.x = initialX + (event.rawX - initialTouchX).toInt()
                    lp.y = initialY + (event.rawY - initialTouchY).toInt()
                    try {
                        windowManager.updateViewLayout(container, lp)
                    } catch (_: Exception) {}
                    true
                }
                else -> false
            }
        }

        try {
            windowManager.addView(container, layoutParams)
            floatingView = container
        } catch (_: Exception) {
            floatingView = null
        }
    }

    fun hide() {
        floatingView?.let { view ->
            try {
                windowManager.removeView(view)
            } catch (_: Exception) {}
        }
        floatingView = null
        timerTextView = null
        extendBtn = null
        doneBtn = null
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }
}

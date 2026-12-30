package com.example.automsgsender

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class FloatingOverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var floatingButton: View? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var initialWindowX = 0
    private var initialWindowY = 0
    private var isDragging = false

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as? WindowManager
        if (windowManager == null) {
            stopSelf()
            return
        }

        val button = LayoutInflater.from(this).inflate(R.layout.floating_button, null)
        floatingButton = button
        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 160
        }
        layoutParams = params
        button.setOnTouchListener { _, event -> handleTouch(event) }

        try {
            windowManager?.addView(button, params)
            renderButtonState()
        } catch (_: SecurityException) {
            stopSelf()
        } catch (_: WindowManager.BadTokenException) {
            stopSelf()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_NOT_STICKY

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        floatingButton?.let { view ->
            try {
                windowManager?.removeView(view)
            } catch (_: IllegalArgumentException) {
                // The window was already removed.
            }
        }
        floatingButton = null
        layoutParams = null
        windowManager = null
        DataHolder.stopSending()
        super.onDestroy()
    }

    private fun handleTouch(event: MotionEvent): Boolean {
        val params = layoutParams ?: return false
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                initialTouchX = event.rawX
                initialTouchY = event.rawY
                initialWindowX = params.x
                initialWindowY = params.y
                isDragging = false
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val deltaX = (event.rawX - initialTouchX).toInt()
                val deltaY = (event.rawY - initialTouchY).toInt()
                if (abs(deltaX) > touchSlop || abs(deltaY) > touchSlop) {
                    isDragging = true
                }
                if (isDragging) {
                    params.x = initialWindowX + deltaX
                    params.y = initialWindowY + deltaY
                    try {
                        floatingButton?.let { windowManager?.updateViewLayout(it, params) }
                    } catch (_: IllegalArgumentException) {
                        stopSelf()
                    }
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                if (!isDragging) toggleSending()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                isDragging = false
                return true
            }
        }
        return false
    }

    private fun toggleSending() {
        if (DataHolder.isRunning) {
            DataHolder.stopSending()
            renderButtonState()
            return
        }

        if (!DataHolder.startSending()) {
            Toast.makeText(this, "Enable Accessibility and try again", Toast.LENGTH_SHORT).show()
            renderButtonState()
            return
        }
        renderButtonState()
    }

    private fun renderButtonState() {
        val label = floatingButton?.findViewById<TextView>(R.id.floating_button_label) ?: return
        val running = DataHolder.isRunning
        label.text = if (running) "PAUSE" else "PLAY"
        label.contentDescription = if (running) "Pause message sending" else "Play message sending"
        label.setBackgroundResource(
            if (running) R.drawable.floating_button_background_running
            else R.drawable.floating_button_background
        )
    }

    private val touchSlop: Int
        get() = (8 * resources.displayMetrics.density).toInt().coerceAtLeast(1)
}

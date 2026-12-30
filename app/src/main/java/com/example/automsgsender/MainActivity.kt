package com.example.automsgsender

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var messagesInput: EditText
    private lateinit var delayInput: EditText
    private lateinit var maxMessagesInput: EditText
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        messagesInput = findViewById(R.id.messages_input)
        delayInput = findViewById(R.id.delay_input)
        maxMessagesInput = findViewById(R.id.etMaxMessages)
        statusText = findViewById(R.id.status_text)
        messagesInput.setText(PrefsHelper.loadMessages(this))
        delayInput.setText(PrefsHelper.loadSleepTime(this).toString())
        maxMessagesInput.setText(PrefsHelper.loadMaxMessages(this).toString())

        findViewById<Button>(R.id.accessibility_button).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        findViewById<Button>(R.id.overlay_permission_button).setOnClickListener {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }
        findViewById<Button>(R.id.start_button).setOnClickListener {
            startSending()
        }
        findViewById<Button>(R.id.stop_button).setOnClickListener {
            DataHolder.stopSending()
            stopService(Intent(this, FloatingOverlayService::class.java))
            renderIdleStatus()
        }
        findViewById<Button>(R.id.open_test_chat_button).setOnClickListener {
            startActivity(Intent(this, TestChatActivity::class.java))
        }

        renderCurrentStatus()
    }

    private fun startSending() {
        val messages = messagesInput.text
            ?.toString()
            ?.lineSequence()
            ?.map(String::trim)
            ?.filter(String::isNotEmpty)
            ?.toList()
            .orEmpty()

        if (messages.isEmpty()) {
            messagesInput.error = "Enter at least one message"
            return
        }
        messagesInput.error = null

        val delaySeconds = delayInput.text?.toString()?.trim()?.toIntOrNull()
        if (delaySeconds == null) {
            delayInput.error = "Enter a delay in seconds"
            return
        }
        if (delaySeconds < MIN_DELAY_SECONDS) {
            delayInput.error = "Delay must be at least $MIN_DELAY_SECONDS seconds"
            return
        }
        delayInput.error = null

        val maxCount = maxMessagesInput.text?.toString()?.trim()?.toIntOrNull()
            ?.takeIf { it >= 0 } ?: 0

        DataHolder.setMessages(messages)
        DataHolder.setDelaySeconds(delaySeconds)
        DataHolder.maxMessages = maxCount
        DataHolder.sentCount = 0
        PrefsHelper.saveMessages(this, messagesInput.text?.toString().orEmpty())
        PrefsHelper.saveSleepTime(this, delaySeconds)
        PrefsHelper.saveMaxMessages(this, maxCount)

        if (!Settings.canDrawOverlays(this)) {
            renderIdleStatus("Grant overlay permission before starting")
            Toast.makeText(this, "Grant overlay permission, then try again", Toast.LENGTH_LONG).show()
            return
        }

        DataHolder.stopSending()
        startService(Intent(this, FloatingOverlayService::class.java))

        statusText.text = "Status: Ready — ${messages.size} messages, ${delaySeconds}s delay. Tap floating Play to start."
        Toast.makeText(this, "Floating Play/Pause button ready", Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        if (::statusText.isInitialized) renderCurrentStatus()
    }

    private fun renderCurrentStatus() {
        if (!DataHolder.isRunning) {
            renderIdleStatus()
            return
        }
        val count = DataHolder.messagesSnapshot().size
        val delay = DataHolder.delayMillis() / 1_000L
        statusText.text = "Status: Running — $count messages, ${delay}s delay"
    }

    private fun renderIdleStatus(detail: String? = null) {
        statusText.text = detail?.let { "Status: Idle — $it" } ?: "Status: Idle"
    }

    private companion object {
        const val MIN_DELAY_SECONDS = 2
    }
}

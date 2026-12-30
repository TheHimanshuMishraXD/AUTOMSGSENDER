package com.example.automsgsender

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView

class TestChatActivity : Activity() {
    private val sentMessages = mutableListOf<String>()
    private lateinit var messageInput: EditText
    private lateinit var messagesView: TextView
    private lateinit var messagesScroll: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_test_chat)

        messageInput = findViewById(R.id.etTestMessage)
        messagesView = findViewById(R.id.tvTestMessages)
        messagesScroll = findViewById(R.id.testChatScroll)

        findViewById<Button>(R.id.btnTestSend).setOnClickListener { appendCurrentMessage() }
        findViewById<Button>(R.id.btnClearTestChat).setOnClickListener {
            sentMessages.clear()
            renderMessages()
        }
    }

    private fun appendCurrentMessage() {
        val message = messageInput.text?.toString()?.trim().orEmpty()
        if (message.isEmpty()) return

        sentMessages.add(message)
        messageInput.text?.clear()
        renderMessages()
        messagesScroll.post { messagesScroll.fullScroll(ScrollView.FOCUS_DOWN) }
    }

    private fun renderMessages() {
        messagesView.text = if (sentMessages.isEmpty()) {
            "No test messages yet."
        } else {
            sentMessages.mapIndexed { index, message -> "#${index + 1}: $message" }
                .joinToString("\n")
        }
    }
}

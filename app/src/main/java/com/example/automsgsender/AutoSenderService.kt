package com.example.automsgsender

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/** Accessibility engine: uses ACTION_SET_TEXT and ACTION_CLICK only. */
class AutoSenderService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var isLoopActive = false
    private var messageIndex = 0

    private val sendNextMessage = object : Runnable {
        override fun run() {
            if (!isLoopActive) return

            val messages = DataHolder.messagesSnapshot()
            if (messages.isEmpty()) {
                stopSending()
                return
            }

            try {
                val root = rootInActiveWindow ?: run {
                    stopSending()
                    return
                }
                val editor = root.findFirstEditableNode()
                val sendControl = root.findSendControl()

                // Stop rather than retrying, which could unexpectedly send duplicates.
                if (editor == null || sendControl == null || !setText(editor, messages[messageIndex])) {
                    stopSending()
                    return
                }

                if (!performActionSafely(sendControl, AccessibilityNodeInfo.ACTION_CLICK)) {
                    stopSending()
                    return
                }
            } catch (_: RuntimeException) {
                // Accessibility nodes may become stale while the target app redraws.
                stopSending()
                return
            }

            DataHolder.sentCount++
            if (DataHolder.maxMessages > 0 && DataHolder.sentCount >= DataHolder.maxMessages) {
                isLoopActive = false
                DataHolder.setRunning(false)
                handler.removeCallbacks(this)
                Log.i("AutoSender", "Reached maxMessages limit; stopping.")
                return
            }

            messageIndex = (messageIndex + 1) % messages.size
            handler.postDelayed(this, DataHolder.delayMillis())
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        DataHolder.attach(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() {
        stopSending()
        handler.removeCallbacksAndMessages(null)
    }

    override fun onDestroy() {
        stopSending()
        handler.removeCallbacksAndMessages(null)
        DataHolder.detach(this)
        super.onDestroy()
    }

    fun startSending() {
        if (isLoopActive) return
        isLoopActive = true
        messageIndex = 0
        DataHolder.setRunning(true)
        handler.post(sendNextMessage)
    }

    fun stopSending() {
        isLoopActive = false
        handler.removeCallbacks(sendNextMessage)
        DataHolder.setRunning(false)
    }

    private fun setText(editor: AccessibilityNodeInfo, text: String): Boolean {
        val arguments = Bundle().apply {
            putCharSequence(
                AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                text
            )
        }
        return performActionSafely(editor, AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)
    }

    private fun performActionSafely(
        node: AccessibilityNodeInfo,
        action: Int,
        arguments: Bundle? = null
    ): Boolean = try {
        node.performAction(action, arguments)
    } catch (_: RuntimeException) {
        false
    }

    private fun AccessibilityNodeInfo.findFirstEditableNode(): AccessibilityNodeInfo? {
        if (isEditable && isEnabled) return this
        for (index in 0 until childCount) {
            getChild(index)?.findFirstEditableNode()?.let { return it }
        }
        return null
    }

    private fun AccessibilityNodeInfo.findSendControl(): AccessibilityNodeInfo? {
        for (index in 0 until childCount) {
            val child = getChild(index) ?: continue
            val label = listOfNotNull(child.text, child.contentDescription)
                .joinToString(" ")
                .trim()
                .lowercase()

            if (label.contains("send")) {
                var candidate: AccessibilityNodeInfo? = child
                while (candidate != null) {
                    if (candidate.isClickable && candidate.isEnabled) return candidate
                    candidate = candidate.parent
                }
            }

            child.findSendControl()?.let { return it }
        }
        return null
    }
}

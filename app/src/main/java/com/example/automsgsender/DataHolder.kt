package com.example.automsgsender

/** Shared, in-memory configuration used by the activity and accessibility service. */
object DataHolder {
    @Volatile
    private var service: AutoSenderService? = null

    @Volatile
    private var configuredMessages: List<String> = emptyList()

    @Volatile
    private var configuredDelaySeconds: Int = MIN_DELAY_SECONDS

    @Volatile
    var maxMessages: Int = 0

    @Volatile
    var sentCount: Int = 0

    @Volatile
    var isRunning: Boolean = false
        private set

    fun setMessages(messages: List<String>) {
        configuredMessages = messages.map(String::trim).filter(String::isNotEmpty)
    }

    fun setDelaySeconds(seconds: Int) {
        configuredDelaySeconds = seconds.coerceAtLeast(MIN_DELAY_SECONDS)
    }

    internal fun messagesSnapshot(): List<String> = configuredMessages.toList()

    internal fun delayMillis(): Long = configuredDelaySeconds * 1_000L

    fun startSending(): Boolean {
        val currentService = service ?: return false
        if (configuredMessages.isEmpty()) return false
        currentService.startSending()
        return true
    }

    fun stopSending() {
        service?.stopSending()
    }

    internal fun attach(currentService: AutoSenderService) {
        service = currentService
    }

    internal fun detach(currentService: AutoSenderService) {
        if (service === currentService) {
            service = null
        }
        isRunning = false
    }

    internal fun setRunning(running: Boolean) {
        isRunning = running
    }

    private const val MIN_DELAY_SECONDS = 2
}

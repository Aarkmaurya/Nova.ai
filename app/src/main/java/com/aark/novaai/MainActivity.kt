package com.aark.novaai

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.EditText
import android.widget.ScrollView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var store: ChatStore
    private lateinit var api: GeminiClient
    private lateinit var router: AgentOrchestrator
    private lateinit var list: LinearLayout
    private lateinit var input: EditText
    private lateinit var status: TextView

    private val speech = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let {
            input.setText(it)
            input.setSelection(input.text.length)
            send()
        }
    }
    private val micPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (allowed) listen() else toast("Microphone permission denied.")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        store = ChatStore(this)
        api = GeminiClient()
        router = AgentOrchestrator(this)
        list = findViewById(R.id.messageContainer)
        input = findViewById(R.id.messageInput)
        status = findViewById(R.id.statusText)

        store.loadMessages().forEach { addBubble(it, false) }
        findViewById<View>(R.id.menuButton).setOnClickListener { startActivity(Intent(this, HistoryActivity::class.java)) }
        findViewById<View>(R.id.newChatButton).setOnClickListener {
            store.newSession()
            list.removeAllViews()
            val welcome = ChatMessage("assistant", "A fresh session is ready, Sir. What shall we work on?")
            store.saveMessage(welcome)
            addBubble(welcome, true)
        }
        findViewById<View>(R.id.settingsButton).setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        findViewById<View>(R.id.sendButton).setOnClickListener { send() }
        input.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_SEND) { send(); true } else false
        }
        findViewById<View>(R.id.micButton).setOnClickListener { requestMicOrListen() }
        findViewById<View>(R.id.voiceModeButton).setOnClickListener {
            toast("Voice conversation mode is planned. Starting one-shot voice input.")
            requestMicOrListen()
        }
        findViewById<View>(R.id.visionButton).setOnClickListener {
            toast("Screen Vision is not active yet. No screen content is captured.")
        }
        findViewById<View>(R.id.mobileButton).setOnClickListener {
            startActivity(Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        if (store.loadMessages().isEmpty()) {
            val welcome = ChatMessage("assistant", "Good to have you back, Sir. NOVA is online and ready for your next instruction.")
            store.saveMessage(welcome)
            addBubble(welcome, true)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::store.isInitialized && ::list.isInitialized) {
            list.removeAllViews()
            store.loadMessages().forEach { addBubble(it, false) }
        }
    }

    private fun requestMicOrListen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) listen()
        else micPermission.launch(Manifest.permission.RECORD_AUDIO)
    }

    private fun send() {
        val prompt = input.text.toString().trim()
        if (prompt.isBlank()) return
        input.text.clear()
        val user = ChatMessage("user", prompt)
        val prior = store.loadMessages()
        store.saveMessage(user)
        addBubble(user, true)
        status.text = "● THINKING"
        val local = router.tryExecute(prompt)
        if (local.handled) {
            val answer = ChatMessage("assistant", local.message)
            store.saveMessage(answer)
            addBubble(answer, true)
            status.text = "● ACTION REQUESTED"
            return
        }
        lifecycleScope.launch {
            try {
                val answer = api.generate(store.apiKey(), prompt, prior, store.setting("model_name", "gemini-2.5-flash"))
                val message = ChatMessage("assistant", answer)
                store.saveMessage(message)
                addBubble(message, true)
                status.text = "● ONLINE  ·  READY"
            } catch (error: Exception) {
                val safeMessage = when {
                    error.message?.contains("API key missing") == true -> "Gemini API key is missing. Open Settings to add your own key."
                    else -> "I couldn't complete that request, Sir. ${error.message ?: "Please check the network and API settings."}"
                }
                addBubble(ChatMessage("assistant", safeMessage), true)
                status.text = "● NEEDS ATTENTION"
            }
        }
    }

    private fun addBubble(message: ChatMessage, scroll: Boolean) {
        val isUser = message.role == "user"
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = if (isUser) Gravity.END else Gravity.START
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 }
        }
        val label = TextView(this).apply {
            text = if (isUser) "YOU" else "NOVA"
            textSize = 9f
            letterSpacing = 0.12f
            setTextColor(if (isUser) 0xFFB9C7D9.toInt() else 0xFF72E6F2.toInt())
            setPadding(5, 0, 5, 4)
        }
        val bubble = TextView(this).apply {
            text = message.text
            textSize = 14f
            setTextColor(0xFFF3F4FA.toInt())
            setPadding(15, 12, 15, 12)
            setBackgroundResource(if (isUser) R.drawable.user_bubble else R.drawable.assistant_bubble)
            maxWidth = (resources.displayMetrics.widthPixels * 0.86f).toInt()
        }
        wrapper.addView(label)
        wrapper.addView(bubble)
        if (!isUser) {
            val actions = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.START
                setPadding(2, 4, 0, 0)
            }
            val copy = TextView(this).apply {
                text = "COPY"
                textSize = 9f
                setTextColor(0xFF9EACC1.toInt())
                setPadding(6, 5, 14, 5)
                setOnClickListener {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("NOVA response", message.text))
                    toast("Response copied.")
                }
            }
            val like = TextView(this).apply {
                text = "LIKE"
                textSize = 9f
                setTextColor(0xFF9EACC1.toInt())
                setPadding(8, 5, 14, 5)
                setOnClickListener { toast("Feedback noted for this response.") }
            }
            actions.addView(copy)
            actions.addView(like)
            wrapper.addView(actions)
        }
        list.addView(wrapper)
        if (scroll) {
            findViewById<ScrollView>(R.id.chatScroll).post {
                findViewById<ScrollView>(R.id.chatScroll).fullScroll(View.FOCUS_DOWN)
            }
        }
    }

    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to NOVA")
        }
        runCatching { speech.launch(intent) }.onFailure { toast("Speech recognition is unavailable on this device.") }
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}

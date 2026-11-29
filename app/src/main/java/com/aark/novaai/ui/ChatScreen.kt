package com.aark.novaai.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.text.Editable
import android.text.TextWatcher
import com.aark.novaai.core.NovaPalette
import com.aark.novaai.ui.components.NovaUi
import org.json.JSONArray

/** Chat UI refresh: clearer response actions, voice controls, composer and scroll behavior. */
class ChatScreen(
    private val activity: Activity,
    private val onHome: () -> Unit,
    private val onNewChat: () -> Unit,
    private val onSend: () -> Unit,
    private val onStop: () -> Unit,
    private val onVoiceInput: () -> Unit,
    private val onVoiceConversation: () -> Unit,
    private val onSpeakText: (String) -> Unit,
    private val onRegenerate: () -> Unit
) {
    private lateinit var messages: LinearLayout
    private lateinit var transcript: ScrollView
    private lateinit var status: TextView
    private lateinit var sendButton: TextView
    private lateinit var stopButton: TextView
    private lateinit var micButton: TextView
    private lateinit var voiceButton: TextView
    private lateinit var newChatButton: TextView
    private var voiceModeActive = false
    private var shouldFollowBottom = true
    lateinit var input: EditText
        private set

    private val ink = Color.rgb(35, 34, 48)
    private val mutedInk = Color.rgb(105, 101, 119)
    private val accent = Color.rgb(84, 85, 214)
    private val paleSurface = Color.rgb(250, 248, 253)
    private val softStroke = Color.rgb(222, 216, 235)

    fun create(): LinearLayout {
        val root = NovaUi.pageRoot(activity).apply {
            setPadding(NovaUi.dp(activity, 12), NovaUi.dp(activity, 8), NovaUi.dp(activity, 12), NovaUi.dp(activity, 9))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(232, 226, 241), Color.rgb(246, 231, 222), Color.rgb(224, 231, 249))
            )
        }
        val header = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, NovaUi.dp(activity, 2), 0, NovaUi.dp(activity, 2))
        }
        val menu = roundControl("☰", 21f, ink, Color.rgb(255, 255, 255), "Open navigation") { onHome() }
        header.addView(menu, LinearLayout.LayoutParams(NovaUi.dp(activity, 46), NovaUi.dp(activity, 46)))
        val brand = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(NovaUi.dp(activity, 11), 0, 0, 0)
            addView(NovaUi.label(activity, "NOVA", 19f, accent, true))
            addView(NovaUi.label(activity, "AI CHAT", 9f, mutedInk, true))
        }
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        newChatButton = roundControl("＋", 25f, accent, Color.rgb(255, 255, 255), "New chat") { onNewChat() }
        header.addView(newChatButton, LinearLayout.LayoutParams(NovaUi.dp(activity, 46), NovaUi.dp(activity, 46)))
        root.addView(header)

        transcript = ScrollView(activity).apply {
            isFillViewport = true
            clipToPadding = false
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(NovaUi.dp(activity, 3), NovaUi.dp(activity, 8), NovaUi.dp(activity, 3), NovaUi.dp(activity, 8))
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        }
        messages = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, NovaUi.dp(activity, 8), 0, NovaUi.dp(activity, 12))
        }
        transcript.addView(messages)
        transcript.setOnScrollChangeListener { _, _, _, _, _ ->
            shouldFollowBottom = isNearBottom()
        }
        root.addView(transcript, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = NovaUi.dp(activity, 5)
            bottomMargin = NovaUi.dp(activity, 5)
        })

        status = NovaUi.label(activity, "", 12f, accent, true).apply {
            visibility = View.GONE
            setPadding(NovaUi.dp(activity, 13), NovaUi.dp(activity, 7), NovaUi.dp(activity, 13), NovaUi.dp(activity, 7))
            background = glassSurface(22f)
        }
        root.addView(status, LinearLayout.LayoutParams(-2, -2).apply {
            bottomMargin = NovaUi.dp(activity, 7)
            marginStart = NovaUi.dp(activity, 2)
        })

        val composer = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = glassSurface(28f, true)
            setPadding(NovaUi.dp(activity, 9), NovaUi.dp(activity, 7), NovaUi.dp(activity, 8), NovaUi.dp(activity, 7))
            elevation = NovaUi.dp(activity, 5).toFloat()
        }
        val inputRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        input = EditText(activity).apply {
            hint = "Message NOVA"
            setHintTextColor(Color.rgb(137, 132, 151))
            setTextColor(ink)
            textSize = 16f
            minLines = 1
            maxLines = 5
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            imeOptions = EditorInfo.IME_ACTION_SEND
            background = null
            setPadding(NovaUi.dp(activity, 9), NovaUi.dp(activity, 10), NovaUi.dp(activity, 5), NovaUi.dp(activity, 10))
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEND) { onSend(); true } else false
            }
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { updateComposerMode() }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        inputRow.addView(input, LinearLayout.LayoutParams(0, -2, 1f))
        micButton = roundControl("mic", 17f, accent, Color.rgb(239, 237, 251), "Voice input") { onVoiceInput() }
        micButton.text = "🎙"
        inputRow.addView(micButton, LinearLayout.LayoutParams(NovaUi.dp(activity, 48), NovaUi.dp(activity, 48)).apply {
            marginStart = NovaUi.dp(activity, 3)
        })
        voiceButton = roundControl("≋", 25f, Color.WHITE, accent, "Start voice conversation") { onVoiceConversation() }
        inputRow.addView(voiceButton, LinearLayout.LayoutParams(NovaUi.dp(activity, 48), NovaUi.dp(activity, 48)).apply {
            marginStart = NovaUi.dp(activity, 7)
        })
        sendButton = roundControl("↑", 27f, Color.WHITE, accent, "Send message") { onSend() }.apply { visibility = View.GONE }
        inputRow.addView(sendButton, LinearLayout.LayoutParams(NovaUi.dp(activity, 48), NovaUi.dp(activity, 48)).apply {
            marginStart = NovaUi.dp(activity, 7)
        })
        stopButton = roundControl("■", 18f, Color.WHITE, Color.rgb(197, 72, 91), "Stop response") { onStop() }.apply { visibility = View.GONE }
        inputRow.addView(stopButton, LinearLayout.LayoutParams(NovaUi.dp(activity, 48), NovaUi.dp(activity, 48)).apply {
            marginStart = NovaUi.dp(activity, 7)
        })
        composer.addView(inputRow)
        root.addView(composer)
        return root
    }

    private fun glassSurface(radius: Float, stronger: Boolean = false): GradientDrawable =
        GradientDrawable().apply {
            setColor(if (stronger) Color.rgb(255, 255, 255) else Color.argb(205, 255, 255, 255))
            cornerRadius = NovaUi.dp(activity, radius.toInt()).toFloat()
            setStroke(NovaUi.dp(activity, 1), if (stronger) Color.rgb(255, 255, 255) else softStroke)
        }

    private fun roundControl(symbol: String, size: Float, textColor: Int, fill: Int, description: String, click: () -> Unit): TextView =
        NovaUi.centerLabel(activity, symbol, size, textColor, true).apply {
            contentDescription = description
            isClickable = true
            isFocusable = true
            background = RippleDrawable(
                ColorStateList.valueOf(Color.argb(45, 84, 85, 214)),
                GradientDrawable().apply { setColor(fill); cornerRadius = NovaUi.dp(activity, 24).toFloat() },
                null
            )
            setOnClickListener { click() }
        }

    private fun updateComposerMode() {
        val hasText = input.text?.toString()?.isNotBlank() == true
        if (hasText) {
            voiceButton.visibility = View.GONE
            sendButton.visibility = View.VISIBLE
        } else {
            sendButton.visibility = View.GONE
            voiceButton.visibility = View.VISIBLE
        }
    }

    fun showWelcome() {
        messages.removeAllViews()
        val welcome = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(NovaUi.dp(activity, 12), NovaUi.dp(activity, 35), NovaUi.dp(activity, 12), NovaUi.dp(activity, 35))
        }
        val orb = NovaUi.centerLabel(activity, "✦", 42f, accent, true).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.rgb(225, 184, 241), Color.rgb(164, 180, 225))).apply {
                shape = GradientDrawable.OVAL
            }
        }
        welcome.addView(orb, LinearLayout.LayoutParams(NovaUi.dp(activity, 82), NovaUi.dp(activity, 82)))
        welcome.addView(NovaUi.centerLabel(activity, "How can I help you?", 23f, ink, true).apply {
            setPadding(0, NovaUi.dp(activity, 18), 0, NovaUi.dp(activity, 5))
        })
        welcome.addView(NovaUi.centerLabel(activity, "Ask me anything. I'm here to help.", 13f, mutedInk))
        messages.addView(welcome, LinearLayout.LayoutParams(-1, -2))
        input.setText("")
        scrollToBottom()
    }

    fun showNewChatWelcome() = showWelcome()

    fun addChatBubble(role: String, message: String) {
        val stickToBottom = shouldFollowBottom
        val container = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = if (role == "user") Gravity.END else Gravity.START
            setPadding(0, NovaUi.dp(activity, 7), 0, NovaUi.dp(activity, 7))
        }
        val messageView = TextView(activity).apply {
            text = message
            textSize = 16f
            setTextColor(ink)
            includeFontPadding = true
            if (role == "user") {
                val p = NovaUi.dp(activity, 13)
                setPadding(p, NovaUi.dp(activity, 10), p, NovaUi.dp(activity, 10))
                background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.rgb(225, 220, 249), Color.rgb(211, 224, 250))).apply {
                    cornerRadius = NovaUi.dp(activity, 20).toFloat()
                }
            } else {
                setPadding(NovaUi.dp(activity, 3), NovaUi.dp(activity, 4), NovaUi.dp(activity, 3), NovaUi.dp(activity, 4))
            }
            maxWidth = (activity.resources.displayMetrics.widthPixels * 0.88f).toInt()
        }
        container.addView(messageView, LinearLayout.LayoutParams(-2, -2))
        if (role != "user") attachResponseActions(messageView, message)
        messages.addView(container, LinearLayout.LayoutParams(-1, -2))
        if (stickToBottom) scrollToBottom()
    }

    fun addStreamingBubble(): TextView {
        val stickToBottom = shouldFollowBottom
        val container = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.START
            setPadding(0, NovaUi.dp(activity, 7), 0, NovaUi.dp(activity, 7))
        }
        val thinking = NovaUi.label(activity, "✦  NOVA is thinking…", 13f, accent, true).apply {
            setPadding(NovaUi.dp(activity, 12), NovaUi.dp(activity, 8), NovaUi.dp(activity, 12), NovaUi.dp(activity, 8))
            background = glassSurface(18f)
        }
        container.addView(thinking, LinearLayout.LayoutParams(-2, -2).apply { bottomMargin = NovaUi.dp(activity, 5) })
        val response = TextView(activity).apply {
            text = ""
            textSize = 16f
            setTextColor(ink)
            setPadding(NovaUi.dp(activity, 3), NovaUi.dp(activity, 6), NovaUi.dp(activity, 3), NovaUi.dp(activity, 4))
            maxWidth = (activity.resources.displayMetrics.widthPixels * 0.9f).toInt()
        }
        container.addView(response)
        messages.addView(container, LinearLayout.LayoutParams(-1, -2))
        if (stickToBottom) scrollToBottom()
        return response
    }

    fun attachResponseActions(response: TextView, message: String) {
        val container = response.parent as? LinearLayout ?: return
        if (container.tag == "actions_added") return
        container.tag = "actions_added"
        if (container.childCount > 1) {
            val first = container.getChildAt(0)
            if (first is TextView && first.text.toString().startsWith("✦  NOVA is thinking")) container.removeViewAt(0)
        }
        val row = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, NovaUi.dp(activity, 8), 0, NovaUi.dp(activity, 2))
        }
        fun action(symbol: String, description: String, onClick: () -> Unit) {
            val button = NovaUi.centerLabel(activity, symbol, 19f, mutedInk, true).apply {
                contentDescription = description
                isClickable = true
                isFocusable = true
                minimumWidth = NovaUi.dp(activity, 44)
                minimumHeight = NovaUi.dp(activity, 44)
                background = RippleDrawable(ColorStateList.valueOf(Color.argb(40, 84, 85, 214)), glassSurface(15f), null)
                setOnClickListener { onClick() }
            }
            row.addView(button, LinearLayout.LayoutParams(0, NovaUi.dp(activity, 44), 1f).apply {
                marginEnd = NovaUi.dp(activity, 5)
            })
        }
        action("▢", "Copy response") { copyResponse(message) }
        action("♡", "Like response") { Toast.makeText(activity, "Thanks for your feedback", Toast.LENGTH_SHORT).show() }
        action("☹", "Dislike response") { Toast.makeText(activity, "Feedback noted", Toast.LENGTH_SHORT).show() }
        action("◖))", "Listen to response") { onSpeakText(message) }
        action("↗", "Share response") { shareResponse(message) }
        val more = NovaUi.centerLabel(activity, "⋯", 21f, accent, true).apply {
            contentDescription = "More response actions"
            isClickable = true
            isFocusable = true
            minimumWidth = NovaUi.dp(activity, 44)
            minimumHeight = NovaUi.dp(activity, 44)
            background = RippleDrawable(ColorStateList.valueOf(Color.argb(40, 84, 85, 214)), glassSurface(15f), null)
            setOnClickListener {
                val popup = PopupMenu(activity, this)
                popup.menu.add("Regenerate response").setOnMenuItemClickListener { onRegenerate(); true }
                popup.menu.add("Copy response").setOnMenuItemClickListener { copyResponse(message); true }
                popup.menu.add("Share response").setOnMenuItemClickListener { shareResponse(message); true }
                popup.show()
            }
        }
        row.addView(more, LinearLayout.LayoutParams(NovaUi.dp(activity, 44), NovaUi.dp(activity, 44)))
        container.addView(row)
    }

    private fun copyResponse(message: String) {
        val clipboard = activity.getSystemService(Activity.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("NOVA response", message))
        Toast.makeText(activity, "Copied", Toast.LENGTH_SHORT).show()
    }

    private fun shareResponse(message: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        activity.startActivity(Intent.createChooser(intent, "Share NOVA response"))
    }

    fun rebuildChatBubbles(history: JSONArray) {
        messages.removeAllViews()
        for (i in 0 until history.length()) {
            val item = history.optJSONObject(i) ?: continue
            val role = item.optString("role")
            val text = item.optJSONArray("parts")?.optJSONObject(0)?.optString("text").orEmpty()
            if (text.isNotBlank()) addChatBubble(if (role == "user") "user" else "assistant", text)
        }
    }

    fun setStatus(value: String) {
        status.text = value
        status.visibility = if (value.isBlank()) View.GONE else View.VISIBLE
    }

    fun setInputText(value: String) {
        input.setText(value)
        input.setSelection(input.text?.length ?: 0)
    }

    fun setMicActive(active: Boolean) {
        micButton.alpha = if (active) 0.72f else 1f
        micButton.text = if (active) "◉" else "🎙"
        micButton.background = RippleDrawable(
            ColorStateList.valueOf(Color.argb(50, 84, 85, 214)),
            GradientDrawable().apply {
                setColor(if (active) Color.rgb(225, 220, 249) else Color.rgb(239, 237, 251))
                cornerRadius = NovaUi.dp(activity, 24).toFloat()
            }, null
        )
    }

    fun setVoiceModeState(active: Boolean, message: String) {
        voiceModeActive = active
        if (active) hideKeyboard()
        micButton.visibility = if (active) View.GONE else View.VISIBLE
        voiceButton.text = if (active) "■" else "≋"
        voiceButton.background = RippleDrawable(
            ColorStateList.valueOf(Color.argb(45, 255, 255, 255)),
            GradientDrawable().apply {
                setColor(if (active) Color.rgb(197, 72, 91) else accent)
                cornerRadius = NovaUi.dp(activity, 24).toFloat()
            }, null
        )
        voiceButton.setTextColor(Color.WHITE)
        voiceButton.contentDescription = if (active) "Stop voice conversation" else "Start voice conversation"
        setStatus(message)
    }

    private fun hideKeyboard() {
        val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(input.windowToken, 0)
        input.clearFocus()
    }

    fun setRequestUi(running: Boolean, value: String) {
        setStatus(value)
        sendButton.isEnabled = !running
        stopButton.visibility = if (running) View.VISIBLE else View.GONE
        sendButton.visibility = if (!running && input.text?.isNotBlank() == true) View.VISIBLE else View.GONE
        voiceButton.visibility = if (!running && input.text?.isBlank() != false) View.VISIBLE else View.GONE
        micButton.visibility = if (running || voiceModeActive) View.GONE else View.VISIBLE
        newChatButton.isEnabled = !running
        newChatButton.alpha = if (running) 0.55f else 1f
    }

    private fun isNearBottom(): Boolean {
        if (!::transcript.isInitialized) return true
        val distance = transcript.getChildAt(0)?.let { it.height - transcript.height - transcript.scrollY } ?: 0
        return distance <= NovaUi.dp(activity, 72)
    }

    fun scrollIfNearBottom() {
        if (shouldFollowBottom) scrollToBottom()
    }

    fun scrollToBottom() {
        transcript.post { transcript.fullScroll(View.FOCUS_DOWN) }
    }
}

package com.aark.novaai.ui

import android.app.Activity
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import com.aark.novaai.chat.ChatManager
import com.aark.novaai.core.NovaPalette
import com.aark.novaai.ui.components.NovaUi
import java.text.DateFormat
import java.util.Date

/** Locally persisted conversation history. */
class HistoryScreen(
    private val activity: Activity,
    private val sessions: List<ChatManager.SessionSummary>,
    private val onBack: () -> Unit,
    private val onOpen: (String) -> Unit,
    private val onDelete: (String) -> Unit
) {
    fun create(): LinearLayout {
        val root = NovaUi.pageRoot(activity)
        val header = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        header.addView(NovaUi.pillButton(activity, "‹", onBack))
        header.addView(NovaUi.label(activity, "Chat History", 23f, NovaPalette.ink, true).apply { setPadding(NovaUi.dp(activity, 14), 0, 0, 0) }, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(header)
        root.addView(NovaUi.label(activity, "Your saved conversations", 13f, NovaPalette.muted).apply { setPadding(NovaUi.dp(activity, 4), NovaUi.dp(activity, 8), 0, NovaUi.dp(activity, 18)) })
        if (sessions.isEmpty()) {
            val empty = NovaUi.card(activity, 24).apply { gravity = Gravity.CENTER; addView(NovaUi.centerLabel(activity, "◷", 34f, Color.BLACK, true)); addView(NovaUi.centerLabel(activity, "No chat history yet", 17f, NovaPalette.ink, true)); addView(NovaUi.centerLabel(activity, "Your conversations will appear here.", 12f, NovaPalette.muted)) }
            root.addView(empty, LinearLayout.LayoutParams(-1, -2))
        } else sessions.forEach { session ->
            val item = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; background = NovaUi.rounded(Color.WHITE, 20f, NovaPalette.stroke); val pad = NovaUi.dp(activity, 13); setPadding(pad, pad, pad, pad); isClickable = true; isFocusable = true; setOnClickListener { onOpen(session.id) } }
            val text = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
            text.addView(NovaUi.label(activity, session.title.ifBlank { "New Chat" }, 15f, NovaPalette.ink, true))
            val date = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(session.updatedAt))
            text.addView(NovaUi.label(activity, "$date  •  ${session.messageCount} messages", 11f, NovaPalette.muted).apply { setPadding(0, NovaUi.dp(activity, 5), 0, 0) })
            item.addView(text, LinearLayout.LayoutParams(0, -2, 1f))
            item.addView(NovaUi.pillButton(activity, "×") { onDelete(session.id) })
            root.addView(item, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = NovaUi.dp(activity, 10) })
        }
        return root
    }
    fun show() = NovaUi.installScrollable(activity, create())
}

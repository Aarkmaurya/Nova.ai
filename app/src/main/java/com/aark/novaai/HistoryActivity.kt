package com.aark.novaai

import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = ChatStore(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 24, 18, 18)
            setBackgroundColor(0xFF090D18.toInt())
        }
        root.addView(TextView(this).apply {
            text = "CHAT HISTORY"
            textSize = 20f
            letterSpacing = 0.1f
            setTextColor(0xFFF3F4FA.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Select a saved conversation to continue"
            textSize = 12f
            setTextColor(0xFFA7B0C5.toInt())
            setPadding(0, 5, 0, 18)
        })
        val scroll = ScrollView(this)
        val items = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val formatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        store.listSessions().forEach { session ->
            val id = session.optString("id")
            val messages = session.optJSONArray("messages")
            val preview = messages?.optJSONObject((messages.length() - 1).coerceAtLeast(0))?.optString("text").orEmpty()
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(14, 12, 14, 12)
                setBackgroundResource(R.drawable.panel_glass)
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 9 }
                setOnClickListener { store.openSession(id); finish() }
            }
            card.addView(TextView(this).apply {
                text = session.optString("title", "Conversation")
                textSize = 15f
                setTextColor(0xFFF3F4FA.toInt())
            })
            card.addView(TextView(this).apply {
                text = preview.take(110).ifBlank { "No messages yet" }
                textSize = 12f
                setTextColor(0xFFA7B0C5.toInt())
                setPadding(0, 4, 0, 4)
            })
            card.addView(TextView(this).apply {
                text = "${messages?.length() ?: 0} messages  ·  ${formatter.format(Date(session.optLong("updated")))}"
                textSize = 10f
                setTextColor(0xFF72E6F2.toInt())
            })
            items.addView(card)
        }
        if (items.childCount == 0) {
            items.addView(TextView(this).apply {
                text = "No saved conversations yet."
                textSize = 14f
                setTextColor(0xFFA7B0C5.toInt())
                setPadding(0, 18, 0, 18)
            })
        }
        scroll.addView(items)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(TextView(this).apply {
            text = "BACK"
            gravity = Gravity.CENTER
            textSize = 12f
            setTextColor(0xFF72E6F2.toInt())
            setPadding(12, 14, 12, 10)
            setOnClickListener { finish() }
        })
        setContentView(root)
    }
}

package com.aark.novaai

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {
    private lateinit var store: ChatStore
    private lateinit var key: EditText
    private lateinit var model: Spinner
    private lateinit var voice: Spinner
    private lateinit var personality: Spinner
    private lateinit var userName: EditText

    private fun spinner(id: Int, values: List<String>, selected: String): Spinner {
        val view = findViewById<Spinner>(id)
        view.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, values)
        val index = values.indexOf(selected).coerceAtLeast(0)
        view.setSelection(index)
        return view
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        store = ChatStore(this)
        key = findViewById(R.id.apiKeyInput)
        key.setText(store.apiKey())
        userName = findViewById(R.id.userNameInput)
        userName.setText(store.setting("user_name", ""))

        model = spinner(
            R.id.modelSpinner,
            listOf("gemini-2.5-flash", "gemini-2.5-pro"),
            store.setting("model_name", "gemini-2.5-flash")
        )
        voice = spinner(
            R.id.voiceSpinner,
            listOf("Puck", "Charon", "Kore", "Fenrir", "Aoede", "Leda", "Orus", "Zephyr"),
            store.setting("voice_name", "Puck")
        )
        personality = spinner(
            R.id.personalitySpinner,
            listOf("Butler Assistant", "Focus Mode", "Friendly Assistant"),
            store.setting("personality_mode", "Butler Assistant")
        )

        findViewById<ImageButton>(R.id.backButton).setOnClickListener { finish() }
        findViewById<TextView>(R.id.saveKeyButton).setOnClickListener {
            store.saveApiKey(key.text.toString())
            store.saveSetting("model_name", model.selectedItem.toString())
            store.saveSetting("voice_name", voice.selectedItem.toString())
            store.saveSetting("personality_mode", personality.selectedItem.toString())
            store.saveSetting("user_name", userName.text.toString().trim())
            Toast.makeText(this, "Settings saved securely on this device.", Toast.LENGTH_SHORT).show()
            finish()
        }
        findViewById<Button>(R.id.accessibilityButton).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        findViewById<Button>(R.id.clearMemoryButton).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clear local chat data?")
                .setMessage("This permanently clears NOVA's locally stored conversation messages on this device.")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("CLEAR") { _, _ ->
                    store.clearMessages()
                    Toast.makeText(this, "Local chat data cleared.", Toast.LENGTH_SHORT).show()
                }.show()
        }
    }
}

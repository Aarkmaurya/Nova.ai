package com.aark.novaai

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class ChatStore(context: Context) {
    private val prefs = context.getSharedPreferences("nova_local_data", Context.MODE_PRIVATE)
    private val vault = ApiKeyVault()

    init { migrateLegacyMessages() }

    private fun migrateLegacyMessages() {
        if (prefs.contains("sessions")) return
        val legacy = JSONArray(prefs.getString("messages", "[]"))
        val sessions = JSONArray()
        if (legacy.length() > 0) {
            val id = UUID.randomUUID().toString()
            sessions.put(JSONObject()
                .put("id", id)
                .put("title", "Earlier conversation")
                .put("updated", System.currentTimeMillis())
                .put("messages", legacy))
            prefs.edit().putString("active_session", id).apply()
        }
        prefs.edit().putString("sessions", sessions.toString()).remove("messages").apply()
        // Migrate the previous plaintext API-key preference into the Keystore vault once.
        val oldKey = prefs.getString("gemini_key", "").orEmpty()
        if (oldKey.isNotBlank() && prefs.getString("gemini_key_enc", "").isNullOrBlank()) {
            prefs.edit().putString("gemini_key_enc", vault.encrypt(oldKey)).remove("gemini_key").apply()
        }
    }

    private fun sessions(): JSONArray = JSONArray(prefs.getString("sessions", "[]"))
    private fun saveSessions(data: JSONArray) { prefs.edit().putString("sessions", data.toString()).apply() }

    private fun activeId(): String {
        val saved = prefs.getString("active_session", null)
        if (!saved.isNullOrBlank()) return saved
        return newSession()
    }

    fun newSession(): String {
        val id = UUID.randomUUID().toString()
        val all = sessions()
        all.put(JSONObject().put("id", id).put("title", "New conversation")
            .put("updated", System.currentTimeMillis()).put("messages", JSONArray()))
        saveSessions(all)
        prefs.edit().putString("active_session", id).apply()
        return id
    }

    fun openSession(id: String) {
        if ((0 until sessions().length()).any { sessions().optJSONObject(it)?.optString("id") == id }) {
            prefs.edit().putString("active_session", id).apply()
        }
    }

    fun saveMessage(message: ChatMessage) {
        val all = sessions()
        val id = activeId()
        for (i in 0 until all.length()) {
            val session = all.optJSONObject(i) ?: continue
            if (session.optString("id") != id) continue
            val messages = session.optJSONArray("messages") ?: JSONArray()
            messages.put(JSONObject().put("role", message.role).put("text", message.text).put("time", message.timestamp))
            if (session.optString("title") == "New conversation" && message.role == "user") {
                session.put("title", message.text.take(48))
            }
            session.put("messages", messages).put("updated", System.currentTimeMillis())
            break
        }
        saveSessions(all)
    }

    fun loadMessages(): List<ChatMessage> {
        val all = sessions()
        val id = activeId()
        for (i in 0 until all.length()) {
            val session = all.optJSONObject(i) ?: continue
            if (session.optString("id") == id) {
                val a = session.optJSONArray("messages") ?: JSONArray()
                return (0 until a.length()).mapNotNull { index -> runCatching {
                    val o = a.getJSONObject(index)
                    ChatMessage(o.optString("role"), o.optString("text"), o.optLong("time"))
                }.getOrNull() }.takeLast(100)
            }
        }
        return emptyList()
    }

    fun listSessions(): List<JSONObject> {
        val all = sessions()
        return (0 until all.length()).mapNotNull { all.optJSONObject(it) }
            .sortedByDescending { it.optLong("updated") }
    }

    fun clearMessages() {
        prefs.edit().remove("sessions").remove("active_session").apply()
        newSession()
    }

    fun apiKey(): String = vault.decrypt(prefs.getString("gemini_key_enc", "") ?: "")
    fun saveApiKey(value: String) {
        prefs.edit().putString("gemini_key_enc", vault.encrypt(value.trim())).remove("gemini_key").apply()
    }
    fun setting(key: String, fallback: String): String = prefs.getString(key, fallback) ?: fallback
    fun saveSetting(key: String, value: String) { prefs.edit().putString(key, value).apply() }
}

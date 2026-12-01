package com.aark.novaai
data class ChatMessage(val role: String, val text: String, val timestamp: Long = System.currentTimeMillis())

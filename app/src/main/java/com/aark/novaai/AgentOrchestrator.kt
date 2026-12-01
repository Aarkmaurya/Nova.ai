package com.aark.novaai
import android.content.Context
import android.content.Intent
import android.net.Uri
class AgentOrchestrator(private val context: Context) {
 data class Result(val handled: Boolean, val message: String)
 fun tryExecute(command: String): Result {
  val normalized = command.trim().lowercase()
  val apps = mapOf("youtube" to "com.google.android.youtube", "chrome" to "com.android.chrome",
   "settings" to "com.android.settings", "calculator" to "com.google.android.calculator",
   "maps" to "com.google.android.apps.maps")
  val target = Regex("^(open|launch|kholo|chalao)\\s+([a-z0-9 ._-]+)$").find(normalized)?.groupValues?.get(2)?.trim()
  if (target != null && apps.containsKey(target)) {
   val launch = context.packageManager.getLaunchIntentForPackage(apps.getValue(target))
   if (launch != null) { launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); context.startActivity(launch); return Result(true, "Opening $target. Please verify that it appeared.") }
   return Result(true, "$target is not installed or has no launch activity.")
  }
  if (normalized.startsWith("open website ")) {
   val raw = command.substringAfter("open website ").trim()
   val uri = runCatching { Uri.parse(if (raw.startsWith("http")) raw else "https://$raw") }.getOrNull()
   if (uri != null && uri.scheme in listOf("http", "https") && !uri.host.isNullOrBlank()) {
    context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    return Result(true, "Opened the website in your default browser. Please verify the page.")
   }
  }
  return Result(false, "")
 }
}

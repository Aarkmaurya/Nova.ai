package com.aark.novaai
import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
/** Opt-in placeholder. No screen text is collected and no taps are performed in this foundation build. */
class NovaAccessibilityService:AccessibilityService(){
 override fun onAccessibilityEvent(event:AccessibilityEvent?){ /* future semantic actions require explicit user request */ }
 override fun onInterrupt()=Unit
}

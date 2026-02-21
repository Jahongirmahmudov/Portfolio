package com.fulcrum.services

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class FocusAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() {
        super.onServiceConnected()
        // Explicitly consent-based: user enables this in system settings only if desired.
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Optional app switching telemetry could be recorded here to reinforce focus behavior.
    }

    override fun onInterrupt() = Unit
}

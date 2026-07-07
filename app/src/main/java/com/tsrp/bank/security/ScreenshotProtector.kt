package com.tsrp.bank.security

import android.app.Activity
import android.view.WindowManager
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Adds FLAG_SECURE to block screenshots and recents-thumbnail preview.
 * Applied to the host activity for sensitive screens (login, cards, profile).
 */
@Singleton
class ScreenshotProtector @Inject constructor() {

    fun applySecureFlag(activity: Activity) {
        activity.window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
    }

    fun clearSecureFlag(activity: Activity) {
        activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }
}
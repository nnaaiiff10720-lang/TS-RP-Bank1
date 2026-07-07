package com.tsrp.bank.security

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.tsrp.bank.R

/** Convenience function: show a biometric prompt or fall back if unavailable. */
fun FragmentActivity.promptBiometric(
    onSuccess: () -> Unit,
    onFallback: () -> Unit,
) {
    val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK
    val availability = BiometricManager.from(this).canAuthenticate(authenticators)
    if (availability != BiometricManager.BIOMETRIC_SUCCESS) {
        onFallback()
        return
    }
    val executor = ContextCompat.getMainExecutor(this)
    val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onSuccess()
        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) = onFallback()
    })
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle(getString(R.string.biometric_title))
        .setSubtitle(getString(R.string.biometric_subtitle))
        .setNegativeButtonText(getString(R.string.biometric_cancel))
        .setAllowedAuthenticators(authenticators)
        .build()
    prompt.authenticate(info)
}
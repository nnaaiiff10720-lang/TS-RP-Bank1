package com.tsrp.bank.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Android Keystore wrapper for AES-GCM encryption/decryption of sensitive
 * fields at rest (e.g. card CVV, beneficiary tokens).
 */
@Singleton
class KeystoreCrypto @Inject constructor() {

    private val ks: KeyStore = KeyStore.getInstance(STORE).apply { load(null) }

    private fun getOrCreateKey(alias: String): SecretKey {
        ks.getKey(alias, null)?.let { return it as SecretKey }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, STORE)
        gen.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return gen.generateKey()
    }

    fun encrypt(alias: String, plaintext: ByteArray): EncryptedBlob {
        val cipher = Cipher.getInstance(TRANSFORM)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey(alias))
        val iv = cipher.iv
        val ct = cipher.doFinal(plaintext)
        return EncryptedBlob(iv = iv, ciphertext = ct)
    }

    fun decrypt(alias: String, blob: EncryptedBlob): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORM)
        val spec = GCMParameterSpec(GCM_TAG_BITS, blob.iv)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(alias), spec)
        return cipher.doFinal(blob.ciphertext)
    }

    data class EncryptedBlob(val iv: ByteArray, val ciphertext: ByteArray)

    companion object {
        private const val STORE = "AndroidKeyStore"
        private const val TRANSFORM = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
    }
}
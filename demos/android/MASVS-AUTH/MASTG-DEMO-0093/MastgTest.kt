package org.owasp.mastestapp

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import javax.crypto.KeyGenerator

// SUMMARY: This sample demonstrates Android Keystore keys that require user authentication but allow an excessive 24-hour validity period.

class MastgTest(private val context: Context) {

    private val androidKeyStore = "AndroidKeyStore"
    private val legacyKeyName = "mastg_demo_0093_legacy_key"
    private val modernKeyName = "mastg_demo_0093_modern_key"

    @Suppress("DEPRECATION")
    private fun generateLegacyKey() {
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, androidKeyStore)
        val keySpec = KeyGenParameterSpec.Builder(
            legacyKeyName,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(true)
            .setUserAuthenticationValidityDurationSeconds(86400)
            .build()

        keyGenerator.init(keySpec)
        keyGenerator.generateKey()
    }

    private fun generateModernKey() {
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, androidKeyStore)
        val keySpec = KeyGenParameterSpec.Builder(
            modernKeyName,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(true)
            .setUserAuthenticationParameters(
                86400,
                KeyProperties.AUTH_BIOMETRIC_STRONG
            )
            .build()

        keyGenerator.init(keySpec)
        keyGenerator.generateKey()
    }

    fun mastgTest(): String {
        return try {
            generateLegacyKey()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                generateModernKey()
            }

            "Generated keys requiring user authentication with a 24-hour validity period."
        } catch (exception: Exception) {
            "Failed to generate authentication-bound keys: ${exception.message}"
        }
    }
}

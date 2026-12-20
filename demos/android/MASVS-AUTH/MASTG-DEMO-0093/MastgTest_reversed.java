package org.owasp.mastestapp;

import android.content.Context;
import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import javax.crypto.KeyGenerator;

public final class MastgTest {
    private final Context context;
    private final String androidKeyStore = "AndroidKeyStore";
    private final String legacyKeyName = "mastg_demo_0093_legacy_key";
    private final String modernKeyName = "mastg_demo_0093_modern_key";

    public MastgTest(Context context) {
        this.context = context;
    }

    @SuppressWarnings("deprecation")
    private final void generateLegacyKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES", this.androidKeyStore);
        KeyGenParameterSpec keySpec = new KeyGenParameterSpec.Builder(
                this.legacyKeyName,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes("GCM")
                .setEncryptionPaddings("NoPadding")
                .setUserAuthenticationRequired(true)
                .setUserAuthenticationValidityDurationSeconds(86400)
                .build();
        keyGenerator.init(keySpec);
        keyGenerator.generateKey();
    }

    private final void generateModernKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES", this.androidKeyStore);
        KeyGenParameterSpec keySpec = new KeyGenParameterSpec.Builder(
                this.modernKeyName,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes("GCM")
                .setEncryptionPaddings("NoPadding")
                .setUserAuthenticationRequired(true)
                .setUserAuthenticationParameters(86400, KeyProperties.AUTH_BIOMETRIC_STRONG)
                .build();
        keyGenerator.init(keySpec);
        keyGenerator.generateKey();
    }

    public final String mastgTest() {
        try {
            generateLegacyKey();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                generateModernKey();
            }
            return "Generated keys requiring user authentication with a 24-hour validity period.";
        } catch (Exception exception) {
            return "Failed to generate authentication-bound keys: " + exception.getMessage();
        }
    }
}

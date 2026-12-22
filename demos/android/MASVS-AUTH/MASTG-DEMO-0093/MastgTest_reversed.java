package org.owasp.mastestapp;

import android.content.Context;
import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import java.security.InvalidAlgorithmParameterException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import javax.crypto.KeyGenerator;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: compiled from: MastgTest.kt */
/* JADX INFO: loaded from: mastg-demo-0093.jar:org/owasp/mastestapp/MastgTest.class */
@Metadata(mv = {2, 4, 0}, k = 1, xi = 48, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\b\u0010\n\u001a\u00020\u000bH\u0002J\b\u0010\f\u001a\u00020\u000bH\u0002J\u0006\u0010\r\u001a\u00020\u0007R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0007X\u0082D¢\u0006\u0002\n\u0000"}, d2 = {"Lorg/owasp/mastestapp/MastgTest;", "", "context", "Landroid/content/Context;", "<init>", "(Landroid/content/Context;)V", "androidKeyStore", "", "legacyKeyName", "modernKeyName", "generateLegacyKey", "", "generateModernKey", "mastgTest"})
public final class MastgTest {

    @NotNull
    private final Context context;

    @NotNull
    private final String androidKeyStore;

    @NotNull
    private final String legacyKeyName;

    @NotNull
    private final String modernKeyName;

    public MastgTest(@NotNull Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.androidKeyStore = "AndroidKeyStore";
        this.legacyKeyName = "mastg_demo_0093_legacy_key";
        this.modernKeyName = "mastg_demo_0093_modern_key";
    }

    private final void generateLegacyKey() throws NoSuchAlgorithmException, NoSuchProviderException, InvalidAlgorithmParameterException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES", this.androidKeyStore);
        KeyGenParameterSpec keySpec = new KeyGenParameterSpec.Builder(this.legacyKeyName, 3).setBlockModes("GCM").setEncryptionPaddings("NoPadding").setUserAuthenticationRequired(true).setUserAuthenticationValidityDurationSeconds(86400).build();
        Intrinsics.checkNotNullExpressionValue(keySpec, "build(...)");
        keyGenerator.init(keySpec);
        keyGenerator.generateKey();
    }

    private final void generateModernKey() throws NoSuchAlgorithmException, NoSuchProviderException, InvalidAlgorithmParameterException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES", this.androidKeyStore);
        KeyGenParameterSpec keySpec = new KeyGenParameterSpec.Builder(this.modernKeyName, 3).setBlockModes("GCM").setEncryptionPaddings("NoPadding").setUserAuthenticationRequired(true).setUserAuthenticationParameters(86400, 2).build();
        Intrinsics.checkNotNullExpressionValue(keySpec, "build(...)");
        keyGenerator.init(keySpec);
        keyGenerator.generateKey();
    }

    @NotNull
    public final String mastgTest() {
        String str;
        try {
            generateLegacyKey();
            if (Build.VERSION.SDK_INT >= 30) {
                generateModernKey();
            }
            str = "Generated keys requiring user authentication with a 24-hour validity period.";
        } catch (Exception exception) {
            str = "Failed to generate authentication-bound keys: " + exception.getMessage();
        }
        return str;
    }
}

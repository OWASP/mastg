package org.owasp.mastestapp.mastgdemo0101;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: MastgTest.kt */
/* JADX INFO: loaded from: classes3.dex */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\n\n\u0002\u0010\u0012\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u0000 \u001a2\u00020\u0001:\u0001\u001aB\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u0006\u0010\u0006\u001a\u00020\u0007J\u0010\u0010\b\u001a\u00020\u00072\u0006\u0010\t\u001a\u00020\u0007H\u0002J\u0010\u0010\n\u001a\u00020\u00072\u0006\u0010\t\u001a\u00020\u0007H\u0002J\b\u0010\u000b\u001a\u00020\fH\u0002J\u0018\u0010\r\u001a\u00020\f2\u0006\u0010\u000e\u001a\u00020\u00072\u0006\u0010\t\u001a\u00020\u0007H\u0002J\u0018\u0010\u000f\u001a\u00020\f2\u0006\u0010\u000e\u001a\u00020\u00072\u0006\u0010\t\u001a\u00020\u0007H\u0002J\u0018\u0010\u0010\u001a\u00020\u00072\u0006\u0010\u000e\u001a\u00020\u00072\u0006\u0010\u0011\u001a\u00020\u0007H\u0002J\u0018\u0010\u0012\u001a\u00020\u00072\u0006\u0010\u000e\u001a\u00020\u00072\u0006\u0010\u0011\u001a\u00020\u0007H\u0002J\u0010\u0010\u0013\u001a\u00020\u00072\u0006\u0010\u0014\u001a\u00020\u0007H\u0002J\u0010\u0010\u0015\u001a\u00020\u00072\u0006\u0010\u0016\u001a\u00020\u0017H\u0002J\b\u0010\u0018\u001a\u00020\u0019H\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000Ê\u0001\f\b\u001c\u0012\b\b\u001d\u0012\u0004\b\u0003\u0010\u0000¨\u0006\u001b"}, d2 = {"Lorg/owasp/mastestapp/mastgdemo0101/MastgTest;", "", "context", "Landroid/content/Context;", "<init>", "(Landroid/content/Context;)V", "mastgTest", "", "describeInsecure", "value", "describeSecure", "initializeDemoData", "", "savePlain", "key", "saveProtected", "loadPlain", "defaultValue", "loadProtected", "calculateHmac", "data", "bytesToHex", "bytes", "", "prefs", "Landroid/content/SharedPreferences;", "Companion", "app", "Landroidx/compose/runtime/internal/StabilityInferred;", "parameters"}, k = 1, mv = {2, 4, 0}, xi = 48)
public final class MastgTest {
    private static final String DEFAULT_ROLE = "user";
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String KEY_ROLE_INSECURE = "user_role_insecure";
    private static final String KEY_ROLE_SECURE = "user_role_secure";
    private static final String KEY_ROLE_SECURE_HMAC = "user_role_secure_hmac";
    private static final String KEY_SETUP_COMPLETE = "setup_complete";
    private static final String PREFS_NAME = "app_settings";
    private static final String SECRET_KEY = "this-is-a-very-secret-key-for-the-demo";
    private static final String TAG = "MASTG-TEST";
    private static final String TAMPERING_DETECTED = "tampering_detected";
    private final Context context;
    public static final int $stable = 8;

    public MastgTest(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
    }

    public final String mastgTest() {
        SharedPreferences prefs = prefs();
        if (!prefs.contains("setup_complete")) {
            initializeDemoData();
            return "SETUP DONE.\n\nStored values:\ninsecure = user\nsecure = user\nsecure_hmac = HMAC(user)\n\nRun the app again after editing app_settings.xml.";
        }
        String insecureRole = loadPlain("user_role_insecure", "error");
        String secureRole = loadProtected("user_role_secure", "tampering_detected");
        return StringsKt.trimIndent("\nStored now:\ninsecure = " + prefs.getString("user_role_insecure", null) + "\nsecure = " + prefs.getString("user_role_secure", null) + "\nsecure_hmac = " + prefs.getString("user_role_secure_hmac", null) + "\n\nLoaded:\ninsecure = " + insecureRole + "\nsecure = " + secureRole + "\n\nResult:\n" + describeInsecure(insecureRole) + "\n" + describeSecure(secureRole) + "\n");
    }

    private final String describeInsecure(String value) {
        if (Intrinsics.areEqual(value, "admin")) {
            return "❌ Insecure check bypassed.";
        }
        return Intrinsics.areEqual(value, "user") ? "✅ Insecure value unchanged." : "⚠️ Insecure value unexpected.";
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:17:0x002c A[ORIG_RETURN, RETURN] */
    private final String describeSecure(String value) {
        switch (value) {
            case "tampering_detected":
                return "✅ Secure check detected tampering.";
            case "user":
                return "✅ Secure value unchanged.";
            case "admin":
                return "⚠️ Secure check bypassed with forged HMAC.";
            default:
                return "⚠️ Secure value unexpected.";
        }
    }

    private final void initializeDemoData() {
        savePlain("user_role_insecure", "user");
        saveProtected("user_role_secure", "user");
        SharedPreferences.Editor editorEdit = prefs().edit();
        Intrinsics.checkNotNull(editorEdit);
        editorEdit.putBoolean("setup_complete", true);
        editorEdit.commit();
    }

    private final void savePlain(String key, String value) {
        SharedPreferences.Editor editorEdit = prefs().edit();
        Intrinsics.checkNotNull(editorEdit);
        editorEdit.putString(key, value);
        editorEdit.commit();
        Log.d("MASTG-TEST", "Saved plain value, key=" + key + ", value=" + value);
    }

    private final void saveProtected(String key, String value) {
        String hmac = calculateHmac(value);
        SharedPreferences.Editor editorEdit = prefs().edit();
        Intrinsics.checkNotNull(editorEdit);
        editorEdit.putString(key, value);
        editorEdit.putString(key + "_hmac", hmac);
        editorEdit.commit();
        Log.d("MASTG-TEST", "Saved protected value, key=" + key + ", value=" + value + ", hmac=" + hmac);
    }

    private final String loadPlain(String key, String defaultValue) {
        String string = prefs().getString(key, defaultValue);
        return string == null ? defaultValue : string;
    }

    private final String loadProtected(String key, String defaultValue) {
        String storedHmac;
        String value = prefs().getString(key, null);
        if (value == null || (storedHmac = prefs().getString(key + "_hmac", null)) == null) {
            return defaultValue;
        }
        String calculatedHmac = calculateHmac(value);
        return Intrinsics.areEqual(storedHmac, calculatedHmac) ? value : defaultValue;
    }

    private final String calculateHmac(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            byte[] bytes = "this-is-a-very-secret-key-for-the-demo".getBytes(Charsets.UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            SecretKeySpec key = new SecretKeySpec(bytes, "HmacSHA256");
            mac.init(key);
            byte[] bytes2 = data.getBytes(Charsets.UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes2, "getBytes(...)");
            byte[] bArrDoFinal = mac.doFinal(bytes2);
            Intrinsics.checkNotNullExpressionValue(bArrDoFinal, "doFinal(...)");
            return bytesToHex(bArrDoFinal);
        } catch (InvalidKeyException e) {
            Log.e("MASTG-TEST", "Invalid HMAC key", e);
            return "";
        } catch (NoSuchAlgorithmException e2) {
            Log.e("MASTG-TEST", "HMAC algorithm not found", e2);
            return "";
        }
    }

    private final String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            int i = b & 255;
            result.append("0123456789abcdef".charAt(i >>> 4));
            result.append("0123456789abcdef".charAt(i & 15));
        }
        String string = result.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return string;
    }

    private final SharedPreferences prefs() {
        SharedPreferences sharedPreferences = this.context.getSharedPreferences("app_settings", 0);
        Intrinsics.checkNotNullExpressionValue(sharedPreferences, "getSharedPreferences(...)");
        return sharedPreferences;
    }
}

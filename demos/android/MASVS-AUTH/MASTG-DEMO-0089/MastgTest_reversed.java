package org.owasp.mastestapp.mastgdemo0089;

import android.content.Context;
import android.content.DialogInterface;
import android.hardware.biometrics.BiometricPrompt;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import java.util.concurrent.CountDownLatch;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref;

/* JADX INFO: compiled from: MastgTest.kt */
/* JADX INFO: loaded from: classes3.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u0016\u0010\f\u001a\u00020\rH\u0007b\f\b\u000e\u0012\b\b\u000f\u0012\u0004\b\u0003\u0010<R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\u00020\u0007X\u0086D¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000Ê\u0001\f\b\u0011\u0012\b\b\u0012\u0012\u0004\b\u0003\u0010\u0000¨\u0006\u0010"}, d2 = {"Lorg/owasp/mastestapp/mastgdemo0089/MastgTest;", "", "context", "Landroid/content/Context;", "<init>", "(Landroid/content/Context;)V", "shouldRunInMainThread", "", "getShouldRunInMainThread", "()Z", "mainHandler", "Landroid/os/Handler;", "mastgTest", "", "Landroidx/annotation/RequiresApi;", "value", "app", "Landroidx/compose/runtime/internal/StabilityInferred;", "parameters"}, k = 1, mv = {2, 4, 0}, xi = 48)
public final class MastgTest {
    public static final int $stable = 8;
    private final Context context;
    private final Handler mainHandler;
    private final boolean shouldRunInMainThread;

    public MastgTest(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public final boolean getShouldRunInMainThread() {
        return this.shouldRunInMainThread;
    }

    public final String mastgTest() throws InterruptedException {
        final DemoResults results = new DemoResults("0083");
        final CountDownLatch latch1 = new CountDownLatch(1);
        final Ref.ObjectRef authResult1 = new Ref.ObjectRef();
        final BiometricPrompt prompt1 = new BiometricPrompt.Builder(this.context).setTitle("Test 1: Device Credential").setSubtitle("Using DEVICE_CREDENTIAL (Security: FAIL)").setDescription("This allows also PIN/pattern/password authentication").setAllowedAuthenticators(32783).setDeviceCredentialAllowed(true).build();
        Intrinsics.checkNotNullExpressionValue(prompt1, "build(...)");
        this.mainHandler.post(new Runnable() { // from class: org.owasp.mastestapp.mastgdemo0089.MastgTest$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                prompt1.authenticate(new CancellationSignal(), this.context.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() { // from class: org.owasp.mastestapp.mastgdemo0089.MastgTest$mastgTest$1$1
                    @Override // android.hardware.biometrics.BiometricPrompt.AuthenticationCallback
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        Intrinsics.checkNotNullParameter(result, "result");
                        Log.d("MASTG-TEST", "DEVICE_CREDENTIAL authentication succeeded");
                        objectRef.element = "User can authenticate with DEVICE_CREDENTIAL (PIN/pattern/password)";
                        $results.add(Status.FAIL, ((Object) objectRef.element) + ". \n🔓 AUTH - Success!\n⚠️ Allows also PIN/Pattern/Password\n⚠️ Uses DEVICE_CREDENTIAL fallback\n");
                        $latch1.countDown();
                    }

                    @Override // android.hardware.biometrics.BiometricPrompt.AuthenticationCallback
                    public void onAuthenticationFailed() {
                        Log.d("MASTG-TEST", "DEVICE_CREDENTIAL authentication failed");
                        objectRef.element = "Authentication attempt failed";
                        $results.add(Status.FAIL, ((Object) objectRef.element) + ". \n⚠️ AUTH - Failed\n⚠️ Allows PIN/Pattern/Password\n⚠️ Uses DEVICE_CREDENTIAL fallback\n");
                        $latch1.countDown();
                    }

                    /* JADX WARN: Type inference failed for: r1v8, types: [T, java.lang.String] */
                    @Override // android.hardware.biometrics.BiometricPrompt.AuthenticationCallback
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        Intrinsics.checkNotNullParameter(errString, "errString");
                        Log.d("MASTG-TEST", "DEVICE_CREDENTIAL authentication error: " + ((Object) errString));
                        objectRef.element = "Authentication error: " + ((Object) errString) + " (code: " + errorCode + ")";
                        $results.add(Status.ERROR, ((Object) objectRef.element) + ". \n⚠️ AUTH - Error\n⚠️ Allows PIN/Pattern/Password\n⚠️ Uses DEVICE_CREDENTIAL fallback\n");
                        $latch1.countDown();
                    }
                });
            }
        });
        latch1.await();
        final CountDownLatch latch2 = new CountDownLatch(1);
        final Ref.ObjectRef authResult2 = new Ref.ObjectRef();
        final BiometricPrompt prompt2 = new BiometricPrompt.Builder(this.context).setTitle("Test 2: Biometric Strong").setSubtitle("Using BIOMETRIC_STRONG (Security: PASS)").setDescription("This only allows Class 3 biometrics").setAllowedAuthenticators(15).setNegativeButton("Cancel", this.context.getMainExecutor(), new DialogInterface.OnClickListener() { // from class: org.owasp.mastestapp.mastgdemo0089.MastgTest$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MastgTest.mastgTest$lambda$1(authResult2, latch2, dialogInterface, i);
            }
        }).build();
        Intrinsics.checkNotNullExpressionValue(prompt2, "build(...)");
        this.mainHandler.post(new Runnable() { // from class: org.owasp.mastestapp.mastgdemo0089.MastgTest$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                prompt2.authenticate(new CancellationSignal(), this.context.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() { // from class: org.owasp.mastestapp.mastgdemo0089.MastgTest$mastgTest$2$1
                    @Override // android.hardware.biometrics.BiometricPrompt.AuthenticationCallback
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        Intrinsics.checkNotNullParameter(result, "result");
                        Log.d("MASTG-TEST", "BIOMETRIC_STRONG authentication succeeded");
                        objectRef.element = "User authenticated with BIOMETRIC_STRONG";
                        $results.add(Status.PASS, ((Object) objectRef.element) + ". \n🔓 AUTH - Success!\n✅ Allows only Strong Biometric\n\nThis configuration is secure because it only allows Class 3 biometrics.");
                        $latch2.countDown();
                    }

                    @Override // android.hardware.biometrics.BiometricPrompt.AuthenticationCallback
                    public void onAuthenticationFailed() {
                        Log.d("MASTG-TEST", "BIOMETRIC_STRONG authentication failed");
                        objectRef.element = "Authentication attempt failed (biometric not recognized)";
                        $results.add(Status.FAIL, ((Object) objectRef.element) + ". \n⚠️ AUTH - Failed\n");
                        $latch2.countDown();
                    }

                    /* JADX WARN: Type inference failed for: r1v8, types: [T, java.lang.String] */
                    @Override // android.hardware.biometrics.BiometricPrompt.AuthenticationCallback
                    public void onAuthenticationError(int errorCode, CharSequence errString) {
                        Intrinsics.checkNotNullParameter(errString, "errString");
                        Log.d("MASTG-TEST", "BIOMETRIC_STRONG authentication error: " + ((Object) errString));
                        objectRef.element = "Authentication error: " + ((Object) errString) + " (code: " + errorCode + ")";
                        $results.add(Status.ERROR, ((Object) objectRef.element) + ". \n⚠️ AUTH - Error\n");
                        $latch2.countDown();
                    }
                });
            }
        });
        latch2.await();
        return results.toJson();
    }

    static final void mastgTest$lambda$1(Ref.ObjectRef $authResult2, CountDownLatch $latch2, DialogInterface dialogInterface, int i) {
        Log.d("MASTG-TEST", "BIOMETRIC_STRONG authentication cancelled");
        $authResult2.element = "User cancelled authentication";
        $latch2.countDown();
    }
}

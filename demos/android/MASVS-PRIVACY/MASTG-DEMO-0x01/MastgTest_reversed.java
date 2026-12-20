package org.owasp.mastestapp;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.IntentCompat;
import androidx.core.content.PackageManagerCompat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MastgTest.kt */
/* JADX INFO: loaded from: classes3.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u0006\u0010\n\u001a\u00020\u0007J\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u0007H\u0002J\b\u0010\u000e\u001a\u00020\u0007H\u0002J\b\u0010\u000f\u001a\u00020\u0007H\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082D¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00070\tX\u0082\u0004¢\u0006\u0002\n\u0000Ê\u0001\f\b\u0011\u0012\b\b\u0012\u0012\u0004\b\u0003\u0010\u0000¨\u0006\u0010"}, d2 = {"Lorg/owasp/mastestapp/MastgTest;", "", "context", "Landroid/content/Context;", "<init>", "(Landroid/content/Context;)V", "cameraPermission", "", "locationPermissions", "", "mastgTest", "isGranted", "", "permission", "scanPairingCode", "detectHomeRegion", "app", "Landroidx/compose/runtime/internal/StabilityInferred;", "parameters"}, k = 1, mv = {2, 4, 0}, xi = 48)
public final class MastgTest {
    public static final int $stable = 8;
    private final String cameraPermission;
    private final Context context;
    private final List<String> locationPermissions;

    public MastgTest(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.cameraPermission = "android.permission.CAMERA";
        this.locationPermissions = CollectionsKt.listOf((Object[]) new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"});
    }

    public final String mastgTest() {
        DemoResults r = new DemoResults("0x01");
        Context context = this.context;
        final Activity activity = context instanceof Activity ? (Activity) context : null;
        final List missing = new ArrayList();
        if (!isGranted(this.cameraPermission)) {
            missing.add(this.cameraPermission);
        }
        Iterable iterable = this.locationPermissions;
        boolean z = true;
        if (!(iterable instanceof Collection) || !((Collection) iterable).isEmpty()) {
            Iterator it = iterable.iterator();
            while (it.hasNext()) {
                if (isGranted((String) it.next())) {
                    z = false;
                    break;
                }
            }
        }
        if (z) {
            CollectionsKt.addAll(missing, this.locationPermissions);
        }
        if (!missing.isEmpty()) {
            if (activity == null) {
                r.add(Status.ERROR, "The context isn't an Activity, so the permissions can't be requested.");
                return r.toJson();
            }
            ContextCompat.getMainExecutor(this.context).execute(new Runnable() { // from class: org.owasp.mastestapp.MastgTest$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    ActivityCompat.requestPermissions(activity, (String[]) missing.toArray(new String[0]), 1);
                }
            });
            r.add(Status.ERROR, "Grant " + CollectionsKt.joinToString$default(missing, null, null, null, 0, null, null, 63, null) + " and tap Start again.");
            return r.toJson();
        }
        String pairingCode = scanPairingCode();
        String homeRegion = detectHomeRegion();
        if (Build.VERSION.SDK_INT >= 33) {
            this.context.revokeSelfPermissionsOnKill(this.locationPermissions);
            r.add(Status.PASS, "Home region '" + homeRegion + "' set. Revocation of " + CollectionsKt.joinToString$default(this.locationPermissions, null, null, null, 0, null, null, 63, null) + " requested; it takes effect when the app's processes are killed.");
        } else {
            r.add(Status.ERROR, "Self-revocation requires Android 13 (API level 33) or higher.");
        }
        r.add(Status.FAIL, "Pairing code '" + pairingCode + "' scanned. " + this.cameraPermission + " granted: " + isGranted(this.cameraPermission) + ". The app never revokes it.");
        try {
            Integer status = PackageManagerCompat.getUnusedAppRestrictionsStatus(this.context).get(5L, TimeUnit.SECONDS);
            if ((status != null && status.intValue() == 3) || ((status != null && status.intValue() == 4) || (status != null && status.intValue() == 5))) {
                if (activity != null) {
                    final Intent intent = IntentCompat.createManageUnusedAppRestrictionsIntent(this.context, ((Activity) this.context).getPackageName());
                    Intrinsics.checkNotNullExpressionValue(intent, "createManageUnusedAppRestrictionsIntent(...)");
                    ContextCompat.getMainExecutor(this.context).execute(new Runnable() { // from class: org.owasp.mastestapp.MastgTest$$ExternalSyntheticLambda1
                        @Override // java.lang.Runnable
                        public final void run() {
                            activity.startActivityForResult(intent, 2);
                        }
                    });
                    r.add(Status.FAIL, "Unused app restrictions status: " + status + ". The app opened the settings screen to ask the user to turn them off.");
                } else {
                    r.add(Status.ERROR, "Unused app restrictions status: " + status + ". The context isn't an Activity, so the settings screen can't be opened.");
                }
            } else if (status != null && status.intValue() == 2) {
                r.add(Status.ERROR, "Unused app restrictions status: " + status + ". They're already turned off for this app; turn them on in the app's settings and tap Start again.");
            } else {
                r.add(Status.ERROR, "Unused app restrictions status: " + status + ". They aren't available on this device.");
            }
            return r.toJson();
        } catch (Exception e) {
            r.add(Status.ERROR, "Couldn't get the unused app restrictions status: " + e);
            return r.toJson();
        }
    }

    private final boolean isGranted(String permission) {
        return ContextCompat.checkSelfPermission(this.context, permission) == 0;
    }

    private final String scanPairingCode() {
        return "PAIR-1234";
    }

    private final String detectHomeRegion() {
        return "EU";
    }
}

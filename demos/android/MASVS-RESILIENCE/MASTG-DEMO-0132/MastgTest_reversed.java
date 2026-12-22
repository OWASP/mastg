package org.owasp.mastestapp.mastgdemo0132;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import defpackage.pq;
import defpackage.rr1;
import defpackage.to;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;

/* JADX INFO: compiled from: r8-map-id-0944f3ef9ecf5ce2aeaa31d699cd5024c797148632e20bfb451cb2ce0997a974 */
/* JADX INFO: loaded from: classes.dex */
@Metadata(d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\b\u0007\u0018\u00002\u00020\u0001R\u001a\u0010\u0003\u001a\u00020\u00028\u0006X\u0086D¢\u0006\f\n\u0004\b\u0003\u0010\u0004\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0007"}, d2 = {"Lorg/owasp/mastestapp/mastgdemo0132/MastgTest;", "", "", "shouldRunInMainThread", "Z", "getShouldRunInMainThread", "()Z", "app"}, k = 1, mv = {2, 4, 0}, xi = 48)
public final class MastgTest {
    public final Context a;
    public final List b;

    public MastgTest(Context context) {
        context.getClass();
        this.a = context;
        this.b = to.z("com.topjohnwu.magisk", "eu.chainfire.supersu", "me.weishu.kernelsu");
    }

    /* JADX INFO: Removed unreachable split cross block B:30:0x0035 */
    public final String a() {
        Context context;
        Object next;
        pq pqVar = new pq((byte) 0);
        try {
            Iterator it = this.b.iterator();
            while (true) {
                boolean zHasNext = it.hasNext();
                context = this.a;
                if (!zHasNext) {
                    next = null;
                    break;
                }
                next = it.next();
                String str = (String) next;
                PackageManager packageManager = context.getPackageManager();
                try {
                    if (Build.VERSION.SDK_INT < 33) {
                        packageManager.getPackageInfo(str, 0);
                        break;
                    }
                    packageManager.getPackageInfo(str, PackageManager.PackageInfoFlags.of(0L));
                    break;
                } catch (PackageManager.NameNotFoundException unused) {
                }
            }
            String str2 = (String) next;
            if (str2 != null) {
                String str3 = "Detected root manager package '" + str2 + "' and triggered the root-detection branch. The test fails because this security-relevant logic remains identifiable in the decompiled Java/Kotlin code despite minification.";
                Log.w("MASTG-DEMO-0132", str3);
                pqVar.a(rr1.j, str3);
                Activity activity = context instanceof Activity ? (Activity) context : null;
                if (activity != null) {
                    activity.finishAffinity();
                }
            } else {
                pqVar.a(rr1.k, "The root-detection branch was not triggered in this execution.");
            }
            return pqVar.d();
        } catch (Exception e) {
            pqVar.a(rr1.l, e.toString());
            return pqVar.d();
        }
    }

    public final boolean getShouldRunInMainThread() {
        return true;
    }
}

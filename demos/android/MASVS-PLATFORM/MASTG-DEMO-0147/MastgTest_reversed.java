package org.owasp.mastestapp.mastgdemo0147;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import androidx.compose.runtime.composer.linkbuffer.GroupFlagsKt;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MastgTest.kt */
/* JADX INFO: loaded from: classes3.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u0006\u0010\u0006\u001a\u00020\u0007R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000Ê\u0001\f\b\t\u0012\b\b\n\u0012\u0004\b\u0003\u0010\u0000¨\u0006\b"}, d2 = {"Lorg/owasp/mastestapp/mastgdemo0147/MastgTest;", "", "context", "Landroid/content/Context;", "<init>", "(Landroid/content/Context;)V", "mastgTest", "", "app", "Landroidx/compose/runtime/internal/StabilityInferred;", "parameters"}, k = 1, mv = {2, 4, 0}, xi = 48)
public final class MastgTest {
    public static final int $stable = 8;
    private final Context context;

    public MastgTest(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
    }

    public final String mastgTest() {
        StringBuilder results = new StringBuilder();
        Intent implicitIntent = new Intent("android.intent.action.VIEW");
        PendingIntent.getActivity(this.context, 0, implicitIntent, GroupFlagsKt.HasRecompositionRequiredFlag);
        results.append("Created mutable PendingIntent with implicit intent\n");
        Intent explicitMutableIntent = new Intent(this.context, (Class<?>) MastgTest.class);
        PendingIntent.getService(this.context, 1, explicitMutableIntent, GroupFlagsKt.HasAuxSlotFlag);
        results.append("Created explicitly mutable PendingIntent\n");
        Intent broadcastIntent = new Intent("com.example.CUSTOM_ACTION");
        PendingIntent.getBroadcast(this.context, 2, broadcastIntent, 0);
        results.append("Created broadcast PendingIntent with implicit intent\n");
        Intent secureIntent = new Intent(this.context, (Class<?>) MastgTest.class);
        secureIntent.setPackage(this.context.getPackageName());
        PendingIntent.getActivity(this.context, 3, secureIntent, 67108864);
        results.append("Created secure PendingIntent with FLAG_IMMUTABLE\n");
        String string = results.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return string;
    }
}

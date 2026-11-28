package org.owasp.mastestapp.mastgdemo0078;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import androidx.core.app.NotificationCompat;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MastgTest.kt */
/* JADX INFO: loaded from: classes3.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u0006\u0010\u0010\u001a\u00020\u000bJ\b\u0010\u0011\u001a\u00020\u0012H\u0002J\b\u0010\u0013\u001a\u00020\u0012H\u0002J\r\u0010\u0014\u001a\u00070\u0012¢\u0006\u0002\b\u0015H\u0002J\r\u0010\u0016\u001a\u00070\u0012¢\u0006\u0002\b\u0015H\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0014\u0010\n\u001a\u00020\u000bX\u0086D¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0014\u0010\u000e\u001a\u00020\u000bX\u0086D¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\rÊ\u0001\f\b\u0018\u0012\b\b\u0019\u0012\u0004\b\u0003\u0010\u0000¨\u0006\u0017"}, d2 = {"Lorg/owasp/mastestapp/mastgdemo0078/MastgTest;", "", "context", "Landroid/content/Context;", "<init>", "(Landroid/content/Context;)V", "notificationManager", "Landroid/app/NotificationManager;", "getNotificationManager", "()Landroid/app/NotificationManager;", "sensitiveTitle", "", "getSensitiveTitle", "()Ljava/lang/String;", "sensitiveText", "getSensitiveText", "mastgTest", "createNotification", "Landroid/app/Notification;", "createNotificationOnChannel", "createNotificationCompat", "Lorg/jspecify/annotations/NonNull;", "createNotificationCompatOnChannel", "app", "Landroidx/compose/runtime/internal/StabilityInferred;", "parameters"}, k = 1, mv = {2, 4, 0}, xi = 48)
public final class MastgTest {
    public static final int $stable = 8;
    private final Context context;
    private final NotificationManager notificationManager;
    private final String sensitiveText;
    private final String sensitiveTitle;

    public MastgTest(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        Object systemService = this.context.getSystemService("notification");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.NotificationManager");
        NotificationManager notificationManager = (NotificationManager) systemService;
        notificationManager.createNotificationChannel(new NotificationChannel("TEST_CHANNEL_ID", "Test Channel", 3));
        this.notificationManager = notificationManager;
        this.sensitiveTitle = "Hi John Doe";
        this.sensitiveText = "Hi John Doe <- This is a sensitive string containing PII";
    }

    public final NotificationManager getNotificationManager() {
        return this.notificationManager;
    }

    public final String getSensitiveTitle() {
        return this.sensitiveTitle;
    }

    public final String getSensitiveText() {
        return this.sensitiveText;
    }

    public final String mastgTest() {
        this.notificationManager.notify(1, createNotification());
        this.notificationManager.notify(2, createNotificationOnChannel());
        this.notificationManager.notify(3, createNotificationCompat());
        this.notificationManager.notify(4, createNotificationCompatOnChannel());
        return this.sensitiveText;
    }

    private final Notification createNotification() {
        Notification notificationBuild = new Notification.Builder(this.context).setContentTitle(this.sensitiveTitle).setContentText(this.sensitiveText).setSmallIcon(android.R.drawable.ic_menu_info_details).build();
        Intrinsics.checkNotNullExpressionValue(notificationBuild, "build(...)");
        return notificationBuild;
    }

    private final Notification createNotificationOnChannel() {
        Notification notificationBuild = new Notification.Builder(this.context, "TEST_CHANNEL_ID").setContentTitle(this.sensitiveTitle).setContentText(this.sensitiveText).setSmallIcon(android.R.drawable.ic_menu_info_details).build();
        Intrinsics.checkNotNullExpressionValue(notificationBuild, "build(...)");
        return notificationBuild;
    }

    private final Notification createNotificationCompat() {
        Notification notificationBuild = new NotificationCompat.Builder(this.context).setContentTitle(this.sensitiveTitle).setContentText(this.sensitiveText).setSmallIcon(android.R.drawable.ic_menu_info_details).build();
        Intrinsics.checkNotNullExpressionValue(notificationBuild, "build(...)");
        return notificationBuild;
    }

    private final Notification createNotificationCompatOnChannel() {
        Notification notificationBuild = new NotificationCompat.Builder(this.context, "TEST_CHANNEL_ID").setContentTitle(this.sensitiveTitle).setContentText(this.sensitiveText).setSmallIcon(android.R.drawable.ic_menu_info_details).build();
        Intrinsics.checkNotNullExpressionValue(notificationBuild, "build(...)");
        return notificationBuild;
    }
}

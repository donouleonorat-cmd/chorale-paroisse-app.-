package org.paroisse.chorale;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/** Affiche la notification au moment prevu, sauf si la repetition a deja commence. */
public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent in) {
        long ts = in.getLongExtra("ts", 0);
        long left = ts - System.currentTimeMillis();
        if (left <= 0) return; // date et heure passees : plus de rappel
        long min = Math.max(1, Math.round(left / 60000.0));
        String when = min < 60 ? "Dans " + min + " min" : "Dans " + Math.round(min / 60.0) + " h";
        String t = in.getStringExtra("t");
        String text = when + " \u00b7 " + in.getStringExtra("title") + (t == null || t.isEmpty() ? "" : " \u00b7 " + t);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel("rappels", "Rappels de loyers et factures", NotificationManager.IMPORTANCE_HIGH);
            nm.createNotificationChannel(ch);
        }
        Intent open = new Intent(c, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, "rappels") : new Notification.Builder(c);
        b.setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("Mes Locations \uD83D\uDD14")
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setAutoCancel(true)
                .setContentIntent(pi);
        nm.notify(in.getIntExtra("code", 1), b.build());
    }
}

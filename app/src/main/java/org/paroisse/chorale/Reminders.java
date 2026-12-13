package org.paroisse.chorale;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

/** Programme les rappels de loyers et de factures (24 h, 12 h et 3 h avant) meme quand l'application est fermee. */
public class Reminders {
    static final String PREF = "reminders";
    static final long H = 3600000L;
    static final long[] OFFSETS = {24 * H, 12 * H, 3 * H};

    /** Enregistre la liste envoyee par la page puis reprogramme tout. */
    static void save(Context c, String json) {
        c.getSharedPreferences(PREF, 0).edit().putString("items", json == null ? "[]" : json).apply();
        schedule(c);
    }

    private static PendingIntent pi(Context c, int code, Intent i) {
        return PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void schedule(Context c) {
        try {
            SharedPreferences p = c.getSharedPreferences(PREF, 0);
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            // 1) annuler les anciens rappels
            for (String s : p.getString("codes", "").split(",")) {
                if (s.isEmpty()) continue;
                try { am.cancel(pi(c, Integer.parseInt(s), new Intent(c, ReminderReceiver.class))); } catch (Exception ignored) { }
            }
            // 2) programmer les rappels a venir (jamais apres l'heure de la repetition)
            JSONArray arr = new JSONArray(p.getString("items", "[]"));
            long now = System.currentTimeMillis();
            StringBuilder codes = new StringBuilder();
            for (int k = 0; k < arr.length(); k++) {
                JSONObject o = arr.getJSONObject(k);
                long ts = o.getLong("ts");
                if (ts <= now) continue;
                for (long off : OFFSETS) {
                    long at = ts - off;
                    if (at <= now) continue;
                    int code = (o.getString("id") + "|" + off).hashCode();
                    Intent i = new Intent(c, ReminderReceiver.class);
                    i.putExtra("title", o.optString("title"));
                    i.putExtra("t", o.optString("t"));
                    i.putExtra("ts", ts);
                    i.putExtra("code", code);
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi(c, code, i));
                    if (codes.length() > 0) codes.append(",");
                    codes.append(code);
                }
            }
            p.edit().putString("codes", codes.toString()).apply();
        } catch (Exception ignored) { }
    }
}

package org.paroisse.chorale;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Reprogramme les rappels apres un redemarrage du telephone ou une mise a jour de l'application. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent in) {
        Reminders.schedule(c);
    }
}

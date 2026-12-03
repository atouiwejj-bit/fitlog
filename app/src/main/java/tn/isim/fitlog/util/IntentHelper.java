package tn.isim.fitlog.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.provider.CalendarContract;
import android.widget.Toast;

import tn.isim.fitlog.R;

/** Intents IMPLICITES : on décrit l'action, Android choisit l'application. */
public final class IntentHelper {
    private IntentHelper() { }

    /** Protège TOUS les lancements implicites : pas d'application disponible = message, pas de plantage. */
    public static void startSafely(Context context, Intent intent) {
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.error_no_app, Toast.LENGTH_LONG).show();
        }
    }

    /** ACTION_SEND + sélecteur d'applications. */
    public static void shareText(Context context, String subject, String text, int chooserTitleRes) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        if (subject != null) intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, text);
        startSafely(context, Intent.createChooser(intent, context.getString(chooserTitleRes)));
    }

    /** ACTION_INSERT : crée un évènement dans le calendrier (titre et date préremplis). */
    public static void addToCalendar(Context context, String title, long dateMillis) {
        Intent intent = new Intent(Intent.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.Events.TITLE, title)
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, dateMillis)
                .putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true);
        startSafely(context, intent);
    }
}

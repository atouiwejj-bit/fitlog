package tn.isim.fitlog.util;

import android.content.Context;

import tn.isim.fitlog.data.database.AppDatabase;
import tn.isim.fitlog.data.entity.Exercice;
import tn.isim.fitlog.data.entity.Seance;

/** Données de départ insérées UNE seule fois (préférence booléenne "seeded"), dans un thread séparé. */
public final class DataSeeder {
    private DataSeeder() { }

    private static final long DAY = 24L * 60 * 60 * 1000;

    public static void seedIfNeeded(Context context) {
        PrefsManager prefs = new PrefsManager(context);
        if (prefs.isSeeded()) return;
        prefs.setSeeded();
        AppDatabase db = AppDatabase.getInstance(context);
        long now = System.currentTimeMillis();
        new Thread(() -> {   // Room interdit l'écriture sur le thread principal
            long jambes = db.seanceDao().insert(new Seance("Jambes", now - DAY, "Séance d'exemple"));
            db.exerciceDao().insert(new Exercice((int) jambes, "Squat", 3, 10, 20, 10));
            db.exerciceDao().insert(new Exercice((int) jambes, "Presse à cuisses", 4, 8, 15, 12));
            // Jeu de test : 3x10x20 + 4x8x15 = 600 + 480 = 1080 kg
            long pecs = db.seanceDao().insert(new Seance("Pectoraux", now - 3 * DAY, ""));
            db.exerciceDao().insert(new Exercice((int) pecs, "Développé couché", 4, 10, 30, 15));
            db.exerciceDao().insert(new Exercice((int) pecs, "Pompes", 3, 15, 0, 8));
        }).start();
    }
}

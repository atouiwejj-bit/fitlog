package tn.isim.fitlog;

import android.app.Application;

import tn.isim.fitlog.util.PrefsManager;

/** Appliqué au démarrage du processus : le thème sombre est donc actif dès le premier écran. */
public class FitLogApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        new PrefsManager(this).applyTheme();
    }
}

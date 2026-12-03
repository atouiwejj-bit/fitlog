package tn.isim.fitlog.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Accès centralisé aux SharedPreferences (fichier "fitlog_prefs").
 * Toutes les écritures utilisent apply() : écriture en arrière-plan, sans bloquer l'interface
 * (commit() est synchrone et bloquerait le thread principal).
 */
public class PrefsManager {
    public static final int SORT_DATE = 0;
    public static final int SORT_NAME = 1;

    private static final String FILE = "fitlog_prefs";
    private static final String KEY_LOGGED_IN = "logged_in";
    private static final String KEY_USER = "username";
    private static final String KEY_DARK = "dark_mode";
    private static final String KEY_SORT = "sort_mode";
    private static final String KEY_SEEDED = "seeded";

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    // ----- Session -----
    public boolean isLoggedIn() { return prefs.getBoolean(KEY_LOGGED_IN, false); }

    /** Case « Se souvenir de moi » cochée : on mémorise la session et le nom. */
    public void rememberLogin(String username) {
        prefs.edit().putBoolean(KEY_LOGGED_IN, true).putString(KEY_USER, username).apply();
    }

    public String getUserName() { return prefs.getString(KEY_USER, ""); }

    /**
     * Déconnexion : on retire seulement la session. (clear() effacerait aussi le thème, le tri
     * et le drapeau "seeded", ce qui réinsérerait les données d'exemple.)
     */
    public void logout() {
        prefs.edit().remove(KEY_LOGGED_IN).remove(KEY_USER).apply();
    }

    // ----- Réglages -----
    public boolean isDarkMode() { return prefs.getBoolean(KEY_DARK, false); }
    public void setDarkMode(boolean dark) { prefs.edit().putBoolean(KEY_DARK, dark).apply(); }

    public int getSortMode() { return prefs.getInt(KEY_SORT, SORT_DATE); }
    public void setSortMode(int mode) { prefs.edit().putInt(KEY_SORT, mode).apply(); }

    /** Applique le thème choisi ; AppCompat recrée les activités si le mode change. */
    public void applyTheme() {
        AppCompatDelegate.setDefaultNightMode(isDarkMode()
                ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    // ----- Données initiales -----
    public boolean isSeeded() { return prefs.getBoolean(KEY_SEEDED, false); }
    public void setSeeded() { prefs.edit().putBoolean(KEY_SEEDED, true).apply(); }
}

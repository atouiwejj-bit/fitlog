package tn.isim.fitlog.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.fitlog.util.DataSeeder;
import tn.isim.fitlog.util.PrefsManager;

/** Écran de démarrage SANS layout : il aiguille vers la bonne activité puis disparaît. */
public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PrefsManager prefs = new PrefsManager(this);

        DataSeeder.seedIfNeeded(this);   // données d'exemple au tout premier lancement

        // Session mémorisée : accueil directement ; sinon connexion
        Class<?> target = prefs.isLoggedIn() ? HomeActivity.class : LoginActivity.class;
        startActivity(new Intent(this, target));
        finish(); // le Splash ne doit jamais rester dans la pile : « Retour » ne le ré-affiche pas
    }
}

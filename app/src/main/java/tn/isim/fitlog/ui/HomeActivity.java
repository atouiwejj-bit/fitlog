package tn.isim.fitlog.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.fitlog.R;
import tn.isim.fitlog.databinding.ActivityHomeBinding;
import tn.isim.fitlog.util.IntentHelper;
import tn.isim.fitlog.util.PrefsManager;
public class HomeActivity extends AppCompatActivity {
    public static final String EXTRA_USERNAME = "tn.isim.fitlog.EXTRA_USERNAME";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityHomeBinding binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setTitle(R.string.title_home);
        PrefsManager prefs = new PrefsManager(this);
        String name = getIntent().getStringExtra(EXTRA_USERNAME);
        if (name == null || name.isEmpty()) name = prefs.getUserName();
        if (name.isEmpty()) name = getString(R.string.default_user);
        binding.txtWelcome.setText(getString(R.string.home_welcome, name));

        // Intent EXPLICITE
        binding.btnSeances.setOnClickListener(v ->
                startActivity(new Intent(this, SeancesActivity.class)));

        // Intent IMPLICITE n°1 : e-mail pré-rempli (destinataire + objet)
        binding.btnContact.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO,
                    Uri.parse("mailto:" + getString(R.string.contact_email)));
            intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.contact_subject));
            IntentHelper.startSafely(this, intent);
        });

        // Intent IMPLICITE n°2 : carte (aucun setPackage : sans application de cartes, échec géré)
        binding.btnLocate.setOnClickListener(v -> {
            Uri geo = Uri.parse("geo:0,0?q=" + Uri.encode(getString(R.string.map_query)));
            IntentHelper.startSafely(this, new Intent(Intent.ACTION_VIEW, geo));
        });

        // Intent IMPLICITE n°3 : partage de l'application
        binding.btnShareApp.setOnClickListener(v ->
                IntentHelper.shareText(this, null, getString(R.string.share_app_text),
                        R.string.share_app_chooser));

        // Mode sombre : mémorisé (apply) et appliqué immédiatement
        binding.switchDark.setChecked(prefs.isDarkMode());
        binding.switchDark.setOnCheckedChangeListener((button, checked) -> {
            prefs.setDarkMode(checked);
            prefs.applyTheme();
        });

        // Déconnexion : session effacée, retour à la connexion, Home fermé
        binding.btnLogout.setOnClickListener(v -> {
            prefs.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}

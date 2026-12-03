package tn.isim.fitlog.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.fitlog.R;
import tn.isim.fitlog.databinding.ActivityLoginBinding;
import tn.isim.fitlog.util.PrefsManager;

public class LoginActivity extends AppCompatActivity {
    private static final int MIN_PASSWORD = 4;

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        PrefsManager prefs = new PrefsManager(this);

        binding.btnLogin.setOnClickListener(v -> {
            String username = binding.editUsername.getText().toString().trim();
            String password = binding.editPassword.getText().toString();

            // Validation : on teste les deux champs pour afficher toutes les erreurs
            boolean ok = true;
            if (username.isEmpty()) {
                binding.editUsername.setError(getString(R.string.error_required));
                ok = false;
            }
            if (password.isEmpty()) {
                binding.editPassword.setError(getString(R.string.error_required));
                ok = false;
            } else if (password.length() < MIN_PASSWORD) {
                binding.editPassword.setError(getString(R.string.error_password_short));
                ok = false;
            }
            if (!ok) return;

            if (binding.chkRemember.isChecked()) {
                prefs.rememberLogin(username);          // logged_in = true + nom
            }
            Intent intent = new Intent(this, HomeActivity.class);
            intent.putExtra(HomeActivity.EXTRA_USERNAME, username); // Intent explicite + extra
            startActivity(intent);
            finish(); // empêche le retour vers l'écran de connexion
        });
    }
}

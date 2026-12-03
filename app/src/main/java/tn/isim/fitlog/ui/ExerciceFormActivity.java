package tn.isim.fitlog.ui;

import android.os.Bundle;
import android.widget.EditText;

import androidx.lifecycle.ViewModelProvider;

import tn.isim.fitlog.R;
import tn.isim.fitlog.data.database.AppDatabase;
import tn.isim.fitlog.viewmodel.ExerciceViewModelFactory;
import tn.isim.fitlog.data.entity.Exercice;
import tn.isim.fitlog.databinding.ActivityExerciceFormBinding;
import tn.isim.fitlog.util.Extras;
import tn.isim.fitlog.viewmodel.ExerciceViewModel;

/** Création ou modification d'un exercice, avec validation des intervalles. */
public class ExerciceFormActivity extends BaseChildActivity {
    private static final int SERIES_MAX = 20;
    private static final int REPS_MAX = 100;
    private static final double POIDS_MAX = 500;
    private static final int DUREE_MAX = 180;

    private ActivityExerciceFormBinding binding;
    private ExerciceViewModel viewModel;
    private int seanceId;
    private Exercice current;      // null en création
    private boolean prefilled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExerciceFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        seanceId = getIntent().getIntExtra(Extras.SEANCE_ID, -1);
        if (seanceId == -1) {   // robustesse : pas de séance parente, on quitte
            finish();
            return;
        }
        AppDatabase db = AppDatabase.getInstance(this);
        viewModel = new ViewModelProvider(this,
                new ExerciceViewModelFactory(db.seanceDao(), db.exerciceDao()))
                .get(ExerciceViewModel.class);

        int exerciceId = getIntent().getIntExtra(Extras.EXERCICE_ID, -1);
        if (exerciceId != -1) {
            setTitle(R.string.title_edit_exercice);
            viewModel.getExercice(exerciceId).observe(this, e -> {
                if (e == null) return;
                current = e;
                // Pré-remplissage une seule fois, et jamais après une rotation (on garde la saisie)
                if (savedInstanceState == null && !prefilled) {
                    prefilled = true;
                    binding.etExNom.setText(e.nom);
                    binding.etSeries.setText(String.valueOf(e.series));
                    binding.etReps.setText(String.valueOf(e.repetitions));
                    binding.etPoids.setText(String.valueOf(e.poidsKg));
                    binding.etDuree.setText(String.valueOf(e.dureeMin));
                }
            });
        } else {
            setTitle(R.string.title_new_exercice);
        }
        binding.btnExSave.setOnClickListener(v -> save());
    }

    /** Vrai si l'entier saisi est dans [min, max] ; sinon affiche l'erreur sur le champ. */
    private boolean validInt(EditText et, int min, int max) {
        try {
            int v = Integer.parseInt(et.getText().toString().trim());
            if (v >= min && v <= max) return true;
        } catch (NumberFormatException ignored) { }
        et.setError(getString(R.string.error_range, min, max));
        return false;
    }

    /** Poids facultatif (vide = 0 = poids du corps). Accepte la virgule française. */
    private boolean validPoids(EditText et) {
        String raw = et.getText().toString().trim().replace(',', '.');
        if (raw.isEmpty()) return true;
        try {
            double v = Double.parseDouble(raw);
            if (v >= 0 && v <= POIDS_MAX) return true;
        } catch (NumberFormatException ignored) { }
        et.setError(getString(R.string.error_range, 0, (int) POIDS_MAX));
        return false;
    }

    private void save() {
        String nom = binding.etExNom.getText().toString().trim();
        boolean ok = true;
        if (nom.isEmpty()) {
            binding.etExNom.setError(getString(R.string.error_nom_required));
            ok = false;
        }
        // '&=' (et non '&&') : on teste TOUS les champs pour afficher toutes les erreurs
        ok &= validInt(binding.etSeries, 1, SERIES_MAX);
        ok &= validInt(binding.etReps, 1, REPS_MAX);
        ok &= validPoids(binding.etPoids);
        ok &= validInt(binding.etDuree, 1, DUREE_MAX);
        if (!ok) return;

        int series = Integer.parseInt(binding.etSeries.getText().toString().trim());
        int reps = Integer.parseInt(binding.etReps.getText().toString().trim());
        String rawPoids = binding.etPoids.getText().toString().trim().replace(',', '.');
        double poids = rawPoids.isEmpty() ? 0 : Double.parseDouble(rawPoids);
        int duree = Integer.parseInt(binding.etDuree.getText().toString().trim());

        if (current != null) {
            current.nom = nom;
            current.series = series;
            current.repetitions = reps;
            current.poidsKg = poids;
            current.dureeMin = duree;
            viewModel.update(current);
        } else {
            viewModel.insert(new Exercice(seanceId, nom, series, reps, poids, duree));
        }
        finish();
    }
}

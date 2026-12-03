package tn.isim.fitlog.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.format.DateFormat;

import androidx.lifecycle.ViewModelProvider;

import java.util.Calendar;
import java.util.Date;

import tn.isim.fitlog.R;
import tn.isim.fitlog.data.database.AppDatabase;
import tn.isim.fitlog.util.PrefsManager;
import tn.isim.fitlog.viewmodel.SeanceViewModelFactory;
import tn.isim.fitlog.data.entity.Seance;
import tn.isim.fitlog.databinding.ActivitySeanceFormBinding;
import tn.isim.fitlog.util.Extras;
import tn.isim.fitlog.viewmodel.SeanceViewModel;

/** Création (pas d'extra) ou modification (EXTRA_SEANCE_ID présent) d'une séance. */
public class SeanceFormActivity extends BaseChildActivity {
    private static final String STATE_DATE = "state_date";

    private ActivitySeanceFormBinding binding;
    private SeanceViewModel viewModel;
    private Seance current;          // séance en cours de modification (null en création)
    private long dateMillis = System.currentTimeMillis();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySeanceFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        AppDatabase db = AppDatabase.getInstance(this);
        viewModel = new ViewModelProvider(this,
                new SeanceViewModelFactory(db.seanceDao(), new PrefsManager(this).getSortMode()))
                .get(SeanceViewModel.class);

        // Rotation : on restaure la date choisie (les EditText se restaurent seuls grâce à leur id)
        if (savedInstanceState != null) {
            dateMillis = savedInstanceState.getLong(STATE_DATE, dateMillis);
        }

        int id = getIntent().getIntExtra(Extras.SEANCE_ID, -1);
        if (id != -1) {
            setTitle(R.string.title_edit_seance);
            viewModel.getSeance(id).observe(this, seance -> {
                if (seance == null) return;
                current = seance;
                // On pré-remplit seulement au 1er affichage : sinon la rotation écraserait la saisie
                if (savedInstanceState == null && binding.etNom.getText().length() == 0) {
                    binding.etNom.setText(seance.nom);
                    binding.etNotes.setText(seance.notes);
                    dateMillis = seance.dateMillis;
                    showDate();
                }
            });
        } else {
            setTitle(R.string.title_new_seance);
        }

        showDate();
        binding.btnDate.setOnClickListener(v -> pickDate());
        binding.btnSave.setOnClickListener(v -> save());
    }

    private void showDate() {
        binding.btnDate.setText(DateFormat.getMediumDateFormat(this).format(new Date(dateMillis)));
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(dateMillis);
        new DatePickerDialog(this, (view, y, m, d) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(y, m, d);
            dateMillis = picked.getTimeInMillis();
            showDate();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void save() {
        String nom = binding.etNom.getText().toString().trim();
        if (nom.isEmpty()) {                       // robustesse : saisie vide = message, pas de plantage
            binding.etNom.setError(getString(R.string.error_nom_required));
            return;
        }
        String notes = binding.etNotes.getText().toString().trim();

        if (current != null) {
            current.nom = nom;
            current.dateMillis = dateMillis;
            current.notes = notes;
            viewModel.update(current);
        } else {
            viewModel.insert(new Seance(nom, dateMillis, notes));
        }
        finish(); // enregistrement réussi : retour à la liste
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_DATE, dateMillis);
    }
}

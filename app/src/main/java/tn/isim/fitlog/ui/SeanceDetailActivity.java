package tn.isim.fitlog.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import tn.isim.fitlog.R;
import tn.isim.fitlog.data.database.AppDatabase;
import tn.isim.fitlog.viewmodel.ExerciceViewModelFactory;
import tn.isim.fitlog.data.entity.Exercice;
import tn.isim.fitlog.data.entity.Seance;
import tn.isim.fitlog.databinding.ActivitySeanceDetailBinding;
import tn.isim.fitlog.util.Extras;
import tn.isim.fitlog.util.IntentHelper;
import tn.isim.fitlog.util.PrefsManager;
import tn.isim.fitlog.util.SummaryBuilder;
import tn.isim.fitlog.util.VolumeCalculator;
import tn.isim.fitlog.viewmodel.ExerciceViewModel;

/** Détail d'une séance : exercices, totaux calculés, partage et calendrier. */
public class SeanceDetailActivity extends BaseChildActivity implements ExerciceAdapter.OnExerciceClickListener {

    private ActivitySeanceDetailBinding binding;
    private ExerciceViewModel viewModel;
    private int seanceId;
    private Seance current;
    private List<Exercice> exercices = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySeanceDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setTitle(R.string.title_detail);

        // Robustesse : sans identifiant valide, on ferme l'écran au lieu de planter
        seanceId = getIntent().getIntExtra(Extras.SEANCE_ID, -1);
        if (seanceId == -1) {
            finish();
            return;
        }

        PrefsManager prefs = new PrefsManager(this);
        AppDatabase db = AppDatabase.getInstance(this);
        viewModel = new ViewModelProvider(this,
                new ExerciceViewModelFactory(db.seanceDao(), db.exerciceDao()))
                .get(ExerciceViewModel.class);

        ExerciceAdapter adapter = new ExerciceAdapter(this);
        binding.recyclerExercices.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerExercices.setAdapter(adapter);

        viewModel.getSeance(seanceId).observe(this, s -> {
            if (s == null) return;
            current = s;
            binding.txtSeanceNom.setText(s.nom);
            binding.txtSeanceDate.setText(DateFormat.getMediumDateFormat(this).format(new Date(s.dateMillis)));
            boolean hasNotes = s.notes != null && !s.notes.isEmpty();
            binding.txtSeanceNotes.setText(s.notes);
            binding.txtSeanceNotes.setVisibility(hasNotes ? View.VISIBLE : View.GONE);
        });

        viewModel.getExercices(seanceId).observe(this, list -> {
            exercices = list == null ? new ArrayList<>() : list;
            adapter.submitList(exercices);
            binding.txtEmptyEx.setVisibility(exercices.isEmpty() ? View.VISIBLE : View.GONE);
            // Calcul métier : un total à 0 si la liste est vide
            binding.txtVolume.setText(getString(R.string.volume_total,
                    VolumeCalculator.formatKg(VolumeCalculator.totalVolume(exercices))));
            binding.txtDuree.setText(getString(R.string.duree_total, VolumeCalculator.totalDuree(exercices)));
        });

        binding.btnAddExercice.setOnClickListener(v -> {
            Intent intent = new Intent(this, ExerciceFormActivity.class);
            intent.putExtra(Extras.SEANCE_ID, seanceId);
            startActivity(intent);
        });
        binding.btnEditSeance.setOnClickListener(v -> {
            Intent intent = new Intent(this, SeanceFormActivity.class);
            intent.putExtra(Extras.SEANCE_ID, seanceId);
            startActivity(intent);
        });
        binding.btnShare.setOnClickListener(v -> {
            if (current == null) return;
            IntentHelper.shareText(this, getString(R.string.share_subject, current.nom),
                    SummaryBuilder.build(this, current, exercices, prefs.getUserName()),
                    R.string.share_chooser);
        });
        binding.btnCalendar.setOnClickListener(v -> {
            if (current == null) return;
            IntentHelper.addToCalendar(this, current.nom, current.dateMillis);
        });
    }

    @Override
    public void onExerciceClick(Exercice exercice) {
        Intent intent = new Intent(this, ExerciceFormActivity.class);
        intent.putExtra(Extras.SEANCE_ID, seanceId);
        intent.putExtra(Extras.EXERCICE_ID, exercice.id);
        startActivity(intent);
    }

    @Override
    public void onExerciceDelete(Exercice exercice) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_ex_title)
                .setMessage(getString(R.string.dialog_delete_ex_message, exercice.nom))
                .setPositiveButton(R.string.action_delete, (d, w) -> viewModel.delete(exercice.id))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}

package tn.isim.fitlog.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import tn.isim.fitlog.R;
import tn.isim.fitlog.data.database.AppDatabase;
import tn.isim.fitlog.data.entity.Seance;
import tn.isim.fitlog.databinding.ActivitySeancesBinding;
import tn.isim.fitlog.util.Extras;
import tn.isim.fitlog.util.PrefsManager;
import tn.isim.fitlog.viewmodel.SeanceViewModel;
import tn.isim.fitlog.viewmodel.SeanceViewModelFactory;

/** Liste des séances : RecyclerView + ListAdapter + DiffUtil, recherche et tri mémorisé. */
public class SeancesActivity extends BaseChildActivity implements SeanceAdapter.OnSeanceClickListener {

    private ActivitySeancesBinding binding;
    private SeanceViewModel viewModel;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySeancesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setTitle(R.string.title_seances);
        prefs = new PrefsManager(this);

        SeanceAdapter adapter = new SeanceAdapter(this);
        binding.recyclerSeances.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerSeances.setAdapter(adapter);

        // ViewModel créé avec sa Factory (elle lui donne le DAO)
        AppDatabase db = AppDatabase.getInstance(this);
        viewModel = new ViewModelProvider(this,
                new SeanceViewModelFactory(db.seanceDao(), prefs.getSortMode()))
                .get(SeanceViewModel.class);

        viewModel.getSeances().observe(this, list -> {
            adapter.submitList(list); // DiffUtil calcule les changements en arrière-plan
            boolean empty = list == null || list.isEmpty();
            binding.txtEmpty.setText(viewModel.getQuery().isEmpty()
                    ? R.string.empty_seances : R.string.empty_search);
            binding.txtEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, SeanceFormActivity.class)));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_seances, menu);

        // Coche le tri mémorisé
        menu.findItem(prefs.getSortMode() == PrefsManager.SORT_NAME
                ? R.id.sort_name : R.id.sort_date).setChecked(true);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint(getString(R.string.search_hint));

        // Après rotation : on rouvre la recherche si un filtre était actif
        String q = viewModel.getQuery();
        if (!q.isEmpty()) {
            searchItem.expandActionView();
            searchView.setQuery(q, false);
        }
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String query) { return false; }

            @Override public boolean onQueryTextChange(String newText) {
                viewModel.setQuery(newText.trim());
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.sort_date || id == R.id.sort_name) {
            int mode = id == R.id.sort_name ? PrefsManager.SORT_NAME : PrefsManager.SORT_DATE;
            item.setChecked(true);
            prefs.setSortMode(mode);     // réglage mémorisé (apply)
            viewModel.setSort(mode);     // la liste se réordonne immédiatement
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** Intent explicite avec extra : ouvre le détail de la séance. */
    @Override
    public void onSeanceClick(Seance seance) {
        Intent intent = new Intent(this, SeanceDetailActivity.class);
        intent.putExtra(Extras.SEANCE_ID, seance.id);
        startActivity(intent);
    }

    @Override
    public void onSeanceDelete(Seance seance) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, seance.nom))
                .setPositiveButton(R.string.action_delete, (d, w) -> viewModel.delete(seance.id))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}

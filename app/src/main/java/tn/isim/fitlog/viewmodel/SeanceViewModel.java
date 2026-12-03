package tn.isim.fitlog.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import java.util.List;

import tn.isim.fitlog.data.dao.SeanceDao;
import tn.isim.fitlog.data.entity.Seance;
import tn.isim.fitlog.util.PrefsManager;
public class SeanceViewModel extends ViewModel {
    private static class Filter {
        final String query;
        final int sort;
        Filter(String query, int sort) { this.query = query; this.sort = sort; }
    }
    private final SeanceDao dao;
    private final MutableLiveData<Filter> filter;
    private final LiveData<List<Seance>> seances;
    public SeanceViewModel(SeanceDao dao, int initialSort) {
        this.dao = dao;
        filter = new MutableLiveData<>(new Filter("", initialSort));
        // Chaque changement de filtre relance la bonne requête Room
        seances = Transformations.switchMap(filter, f ->
                f.sort == PrefsManager.SORT_NAME
                        ? dao.searchByNom(f.query)
                        : dao.searchByDate(f.query));
    }

    public LiveData<List<Seance>> getSeances() { return seances; }
    public LiveData<Seance> getSeance(int id) { return dao.getById(id); }

    public String getQuery() { return filter.getValue().query; }

    public void setQuery(String query) {
        Filter f = filter.getValue();
        if (!f.query.equals(query)) filter.setValue(new Filter(query, f.sort));
    }

    public void setSort(int sort) {
        Filter f = filter.getValue();
        if (f.sort != sort) filter.setValue(new Filter(f.query, sort));
    }

    // Room interdit l'écriture sur le thread principal : chaque écriture a son thread.
    public void insert(Seance s) { new Thread(() -> dao.insert(s)).start(); }
    public void update(Seance s) { new Thread(() -> dao.update(s)).start(); }
    public void delete(int id) { new Thread(() -> dao.deleteById(id)).start(); }
}

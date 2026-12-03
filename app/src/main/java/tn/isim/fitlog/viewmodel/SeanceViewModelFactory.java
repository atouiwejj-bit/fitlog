package tn.isim.fitlog.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.fitlog.data.dao.SeanceDao;

/** Fabrique : permet de donner le DAO (et le tri initial) au ViewModel. */
public class SeanceViewModelFactory implements ViewModelProvider.Factory {
    private final SeanceDao dao;
    private final int initialSort;

    public SeanceViewModelFactory(SeanceDao dao, int initialSort) {
        this.dao = dao;
        this.initialSort = initialSort;
    }

    @SuppressWarnings("unchecked")
    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new SeanceViewModel(dao, initialSort);
    }
}

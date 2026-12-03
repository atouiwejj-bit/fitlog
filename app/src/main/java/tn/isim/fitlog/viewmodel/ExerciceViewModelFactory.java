package tn.isim.fitlog.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.fitlog.data.dao.ExerciceDao;
import tn.isim.fitlog.data.dao.SeanceDao;

public class ExerciceViewModelFactory implements ViewModelProvider.Factory {
    private final SeanceDao seanceDao;
    private final ExerciceDao exerciceDao;

    public ExerciceViewModelFactory(SeanceDao seanceDao, ExerciceDao exerciceDao) {
        this.seanceDao = seanceDao;
        this.exerciceDao = exerciceDao;
    }

    @SuppressWarnings("unchecked")
    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new ExerciceViewModel(seanceDao, exerciceDao);
    }
}

package tn.isim.fitlog.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import tn.isim.fitlog.data.dao.ExerciceDao;
import tn.isim.fitlog.data.dao.SeanceDao;
import tn.isim.fitlog.data.entity.Exercice;
import tn.isim.fitlog.data.entity.Seance;

public class ExerciceViewModel extends ViewModel {
    private final SeanceDao seanceDao;
    private final ExerciceDao exerciceDao;

    public ExerciceViewModel(SeanceDao seanceDao, ExerciceDao exerciceDao) {
        this.seanceDao = seanceDao;
        this.exerciceDao = exerciceDao;
    }

    public LiveData<Seance> getSeance(int seanceId) { return seanceDao.getById(seanceId); }
    public LiveData<List<Exercice>> getExercices(int seanceId) { return exerciceDao.getBySeance(seanceId); }
    public LiveData<Exercice> getExercice(int id) { return exerciceDao.getById(id); }

    public void insert(Exercice e) { new Thread(() -> exerciceDao.insert(e)).start(); }
    public void update(Exercice e) { new Thread(() -> exerciceDao.update(e)).start(); }
    public void delete(int id) { new Thread(() -> exerciceDao.deleteById(id)).start(); }
}

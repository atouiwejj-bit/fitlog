package tn.isim.fitlog.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import tn.isim.fitlog.data.entity.Exercice;

@Dao
public interface ExerciceDao {
    @Insert
    long insert(Exercice exercice);

    @Update
    int update(Exercice exercice);

    @Query("DELETE FROM exercice WHERE id = :id")
    int deleteById(int id);

    /** Requête paramétrée : uniquement les exercices de LA séance demandée (relation 1-N). */
    @Query("SELECT * FROM exercice WHERE seanceId = :seanceId ORDER BY id")
    LiveData<List<Exercice>> getBySeance(int seanceId);

    @Query("SELECT * FROM exercice WHERE id = :id")
    LiveData<Exercice> getById(int id);
}

package tn.isim.fitlog.data.dao;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import tn.isim.fitlog.data.entity.Seance;
@Dao
public interface SeanceDao { @Insert
    long insert(Seance seance);
    @Update
    int update(Seance seance);
    @Query("DELETE FROM seance WHERE id = :id")
    int deleteById(int id);
    @Query("SELECT * FROM seance WHERE id = :id")
    LiveData<Seance> getById(int id);

    @Query("SELECT * FROM seance WHERE nom LIKE '%' || :query || '%' ORDER BY dateMillis DESC")
    LiveData<List<Seance>> searchByDate(String query);

    @Query("SELECT * FROM seance WHERE nom LIKE '%' || :query || '%' ORDER BY nom COLLATE NOCASE ASC")
    LiveData<List<Seance>> searchByNom(String query);
}

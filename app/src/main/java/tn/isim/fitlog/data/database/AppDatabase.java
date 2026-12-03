package tn.isim.fitlog.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import tn.isim.fitlog.data.dao.ExerciceDao;
import tn.isim.fitlog.data.dao.SeanceDao;
import tn.isim.fitlog.data.entity.Exercice;
import tn.isim.fitlog.data.entity.Seance;

@Database(entities = {Seance.class, Exercice.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract SeanceDao seanceDao();
    public abstract ExerciceDao exerciceDao();

    private static volatile AppDatabase instance;

    /** Singleton : une seule instance pour toute l'application (context applicatif, pas d'Activity). */
    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "fitlog.db").build();
                }
            }
        }
        return instance;
    }
}

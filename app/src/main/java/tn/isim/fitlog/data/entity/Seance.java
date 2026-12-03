package tn.isim.fitlog.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/** Entité PARENT : une séance d'entraînement. */
@Entity(tableName = "seance")
public class Seance {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String nom = "";
    public long dateMillis;
    public String notes;

    public Seance() { }

    @Ignore
    public Seance(@NonNull String nom, long dateMillis, String notes) {
        this.nom = nom;
        this.dateMillis = dateMillis;
        this.notes = notes;
    }
}

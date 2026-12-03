package tn.isim.fitlog.data.entity;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
@Entity(tableName = "exercice",
        foreignKeys = @ForeignKey(entity = Seance.class, parentColumns = "id",
                childColumns = "seanceId", onDelete = ForeignKey.CASCADE), indices = @Index("seanceId"))
public class Exercice {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int seanceId;
    @NonNull
    public String nom = "";
    public int series;
    public int repetitions;
    public double poidsKg;
    public int dureeMin;
    public Exercice() { }
    @Ignore
    public Exercice(int seanceId, @NonNull String nom, int series, int repetitions, double poidsKg, int dureeMin) {
        this.seanceId = seanceId;
        this.nom = nom;
        this.series = series;
        this.repetitions = repetitions;
        this.poidsKg = poidsKg;
        this.dureeMin = dureeMin;
    }
}

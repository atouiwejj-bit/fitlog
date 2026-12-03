package tn.isim.fitlog.util;

import java.util.List;
import java.util.Locale;

import tn.isim.fitlog.data.entity.Exercice;

/**
 * Logique métier : volume = somme(séries x répétitions x poids), durée = somme des durées.
 * Une liste vide (ou null) donne 0 : pas de plantage, pas de valeur null.
 */
public final class VolumeCalculator {
    private VolumeCalculator() { }

    public static double volume(Exercice e) {
        return (double) e.series * e.repetitions * e.poidsKg;
    }

    public static double totalVolume(List<Exercice> exercices) {
        double total = 0;
        if (exercices != null) {
            for (Exercice e : exercices) total += volume(e);
        }
        return total;
    }

    public static int totalDuree(List<Exercice> exercices) {
        int total = 0;
        if (exercices != null) {
            for (Exercice e : exercices) total += e.dureeMin;
        }
        return total;
    }

    /** 1080.0 -> "1080" ; 52.5 -> "52.5" (affichage lisible). */
    public static String formatKg(double value) {
        if (value == Math.rint(value)) return String.valueOf((long) value);
        return String.format(Locale.getDefault(), "%.1f", value);
    }
}

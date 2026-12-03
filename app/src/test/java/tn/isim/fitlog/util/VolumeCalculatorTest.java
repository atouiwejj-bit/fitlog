package tn.isim.fitlog.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;

import tn.isim.fitlog.data.entity.Exercice;

/** Jeu de test du Sprint 2 : 3x10x20 + 4x8x15 = 600 + 480 = 1080. */
public class VolumeCalculatorTest {

    @Test
    public void volume_jeuDeTest() {
        Exercice a = new Exercice(1, "Squat", 3, 10, 20, 10);
        Exercice b = new Exercice(1, "Developpe", 4, 8, 15, 12);
        assertEquals(1080.0, VolumeCalculator.totalVolume(Arrays.asList(a, b)), 0.001);
        assertEquals(22, VolumeCalculator.totalDuree(Arrays.asList(a, b)));
    }

    @Test
    public void listeVide_donneZero() {
        assertEquals(0.0, VolumeCalculator.totalVolume(new ArrayList<>()), 0.001);
        assertEquals(0, VolumeCalculator.totalDuree(null));
    }

    @Test
    public void poidsDuCorps_volumeNul() {
        assertEquals(0.0, VolumeCalculator.volume(new Exercice(1, "Pompes", 3, 15, 0, 5)), 0.001);
    }

    @Test
    public void formatKg() {
        assertEquals("1080", VolumeCalculator.formatKg(1080.0));
    }
}

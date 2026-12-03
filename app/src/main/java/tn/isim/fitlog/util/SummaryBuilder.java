package tn.isim.fitlog.util;

import android.content.Context;

import java.util.Date;
import java.util.List;

import tn.isim.fitlog.R;
import tn.isim.fitlog.data.entity.Exercice;
import tn.isim.fitlog.data.entity.Seance;

/** Construit le texte partagé (traduit grâce aux ressources strings). */
public final class SummaryBuilder {
    private SummaryBuilder() { }

    public static String build(Context c, Seance s, List<Exercice> exercices, String userName) {
        java.text.DateFormat df = android.text.format.DateFormat.getMediumDateFormat(c);
        StringBuilder sb = new StringBuilder();
        sb.append(c.getString(R.string.share_header, s.nom, df.format(new Date(s.dateMillis)))).append('\n');
        if (exercices == null || exercices.isEmpty()) {
            sb.append(c.getString(R.string.share_no_exercices)).append('\n');
        } else {
            for (Exercice e : exercices) {
                sb.append(c.getString(R.string.share_line, e.nom, e.series, e.repetitions,
                        VolumeCalculator.formatKg(e.poidsKg), e.dureeMin)).append('\n');
            }
        }
        sb.append(c.getString(R.string.share_totals,
                VolumeCalculator.formatKg(VolumeCalculator.totalVolume(exercices)),
                VolumeCalculator.totalDuree(exercices)));
        if (userName != null && !userName.isEmpty()) {
            sb.append('\n').append(c.getString(R.string.share_signature, userName));
        }
        return sb.toString();
    }
}

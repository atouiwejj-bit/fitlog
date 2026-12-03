package tn.isim.fitlog.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import tn.isim.fitlog.R;
import tn.isim.fitlog.data.entity.Exercice;
import tn.isim.fitlog.databinding.ItemExerciceBinding;
import tn.isim.fitlog.util.VolumeCalculator;

public class ExerciceAdapter extends ListAdapter<Exercice, ExerciceAdapter.Holder> {

    public interface OnExerciceClickListener {
        void onExerciceClick(Exercice exercice);
        void onExerciceDelete(Exercice exercice);
    }

    private final OnExerciceClickListener listener;

    public ExerciceAdapter(OnExerciceClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Exercice> DIFF = new DiffUtil.ItemCallback<Exercice>() {
        @Override
        public boolean areItemsTheSame(@NonNull Exercice a, @NonNull Exercice b) {
            return a.id == b.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Exercice a, @NonNull Exercice b) {
            return a.nom.equals(b.nom) && a.series == b.series && a.repetitions == b.repetitions
                    && a.poidsKg == b.poidsKg && a.dureeMin == b.dureeMin;
        }
    };

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemExerciceBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Exercice e = getItem(position);
        h.binding.txtExNom.setText(e.nom);
        h.binding.txtExDetail.setText(h.itemView.getContext().getString(R.string.exercice_detail,
                e.series, e.repetitions, VolumeCalculator.formatKg(e.poidsKg), e.dureeMin));
        h.binding.getRoot().setOnClickListener(v -> listener.onExerciceClick(e));
        h.binding.btnExDelete.setOnClickListener(v -> listener.onExerciceDelete(e));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemExerciceBinding binding;
        Holder(ItemExerciceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

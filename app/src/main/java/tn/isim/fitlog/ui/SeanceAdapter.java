package tn.isim.fitlog.ui;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Date;

import tn.isim.fitlog.data.entity.Seance;
import tn.isim.fitlog.databinding.ItemSeanceBinding;

public class SeanceAdapter extends ListAdapter<Seance, SeanceAdapter.Holder> {

    public interface OnSeanceClickListener {
        void onSeanceClick(Seance seance);
        void onSeanceDelete(Seance seance);
    }
    private final OnSeanceClickListener listener;
    public SeanceAdapter(OnSeanceClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }
    private static final DiffUtil.ItemCallback<Seance> DIFF = new DiffUtil.ItemCallback<Seance>() {
        @Override
        public boolean areItemsTheSame(@NonNull Seance a, @NonNull Seance b) {
            return a.id == b.id;
        }
        @Override
        public boolean areContentsTheSame(@NonNull Seance a, @NonNull Seance b) {
            return a.nom.equals(b.nom) && a.dateMillis == b.dateMillis
                    && java.util.Objects.equals(a.notes, b.notes);
        }
    };
    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemSeanceBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }
    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Seance s = getItem(position);
        h.binding.txtNom.setText(s.nom);
        h.binding.txtDate.setText(DateFormat.getMediumDateFormat(h.itemView.getContext())
                .format(new Date(s.dateMillis)));
        h.binding.getRoot().setOnClickListener(v -> listener.onSeanceClick(s));
        h.binding.btnDelete.setOnClickListener(v -> listener.onSeanceDelete(s));
    }
    static class Holder extends RecyclerView.ViewHolder {
        final ItemSeanceBinding binding;
        Holder(ItemSeanceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

package br.com.controlecomandas.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.com.controlecomandas.R;
import br.com.controlecomandas.dao.ComandaDAO;
import br.com.controlecomandas.model.Comanda;

public class ComandaAdapter extends RecyclerView.Adapter<ComandaAdapter.ComandaViewHolder> {

    public interface OnComandaClickListener {
        void onComandaClick(Comanda comanda);
    }

    private List<Comanda> comandas = new ArrayList<>();
    private final OnComandaClickListener listener;
    private final NumberFormat moedaFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public ComandaAdapter(OnComandaClickListener listener) {
        this.listener = listener;
    }

    public void atualizarLista(List<Comanda> novaLista) {
        this.comandas = novaLista != null ? novaLista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ComandaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comanda, parent, false);
        return new ComandaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ComandaViewHolder holder, int position) {
        holder.bind(comandas.get(position));
    }

    @Override
    public int getItemCount() {
        return comandas.size();
    }

    class ComandaViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvIdentificacao;
        private final TextView tvDataAbertura;
        private final TextView tvStatus;
        private final TextView tvValorTotal;

        public ComandaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIdentificacao = itemView.findViewById(R.id.tvIdentificacaoComanda);
            tvDataAbertura = itemView.findViewById(R.id.tvDataAberturaComanda);
            tvStatus = itemView.findViewById(R.id.tvStatusComanda);
            tvValorTotal = itemView.findViewById(R.id.tvValorTotalComanda);
        }

        public void bind(final Comanda comanda) {
            tvIdentificacao.setText(comanda.getIdentificacao());
            tvDataAbertura.setText("Aberta em: " + comanda.getDataAbertura());
            tvValorTotal.setText(moedaFormat.format(comanda.getValorTotal()));

            String status = comanda.getStatus();
            tvStatus.setText(status);

            if (ComandaDAO.STATUS_ABERTA.equalsIgnoreCase(status)) {
                tvStatus.setTextColor(Color.parseColor("#1B5E20"));
                tvStatus.setBackgroundColor(Color.parseColor("#E8F5E9"));
            } else {
                tvStatus.setTextColor(Color.parseColor("#424242"));
                tvStatus.setBackgroundColor(Color.parseColor("#EEEEEE"));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onComandaClick(comanda);
                }
            });
        }
    }
}
package br.com.controlecomandas.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

// Trocar de com.lanchonete.comandas para:
import br.com.controlecomandas.R;
import br.com.controlecomandas.model.Comanda;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ResumoAdapter extends RecyclerView.Adapter<ResumoAdapter.ResumoViewHolder> {

    private final List<Comanda> comandas = new ArrayList<>();
    private final NumberFormat formatadorMoeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public void atualizarLista(List<Comanda> novaLista) {
        comandas.clear();
        if (novaLista != null) {
            comandas.addAll(novaLista);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ResumoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_resumo, parent, false);
        return new ResumoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResumoViewHolder holder, int position) {
        Comanda comanda = comandas.get(position);
        holder.tvIdentificacao.setText(comanda.getIdentificacao());
        holder.tvData.setText(comanda.getDataAbertura());
        holder.tvStatus.setText(comanda.getStatus());
        holder.tvValor.setText(formatadorMoeda.format(comanda.getValorTotal()));
    }

    @Override
    public int getItemCount() {
        return comandas.size();
    }

    static class ResumoViewHolder extends RecyclerView.ViewHolder {
        final TextView tvIdentificacao;
        final TextView tvData;
        final TextView tvStatus;
        final TextView tvValor;

        ResumoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIdentificacao = itemView.findViewById(R.id.tvItemIdentificacao);
            tvData = itemView.findViewById(R.id.tvItemData);
            tvStatus = itemView.findViewById(R.id.tvItemStatus);
            tvValor = itemView.findViewById(R.id.tvItemValor);
        }
    }
}
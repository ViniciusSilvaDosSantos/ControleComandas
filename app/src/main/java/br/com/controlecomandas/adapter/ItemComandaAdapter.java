package br.com.controlecomandas.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.com.controlecomandas.R;
import br.com.controlecomandas.model.ItemComanda;

/**
 * Adapter para RecyclerView de itens da comanda.
 * <p>
 * Expõe callbacks para ações de UI: incrementar, decrementar, remover e click no item.
 * </p>
 *
 * @author Integrante 4 - Módulo Pedidos/Itens/Fechamento
 * @since 1.0
 */
public class ItemComandaAdapter extends RecyclerView.Adapter<ItemComandaAdapter.ItemViewHolder> {

    public interface OnItemActionListener {
        void onIncrementar(ItemComanda item, int position);
        void onDecrementar(ItemComanda item, int position);
        void onRemover(ItemComanda item, int position);
        void onItemClick(ItemComanda item, int position); // para editar observação, etc.
    }

    private final List<ItemComanda> itens = new ArrayList<>();
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private OnItemActionListener listener;

    public void setOnItemActionListener(OnItemActionListener listener) {
        this.listener = listener;
    }

    public void atualizarLista(List<ItemComanda> novaLista) {
        itens.clear();
        if (novaLista != null) {
            itens.addAll(novaLista);
        }
        notifyDataSetChanged();
    }

    public List<ItemComanda> getItens() {
        return new ArrayList<>(itens);
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pedido_comanda, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        ItemComanda item = itens.get(position);
        holder.bind(item, position);
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    class ItemViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNome;
        final TextView tvCategoria;
        final TextView tvObs;
        final TextView tvSubtotal;
        final TextView tvQuantidade;
        final ImageButton btnIncrement;
        final ImageButton btnDecrement;
        final ImageButton btnRemover;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNome = itemView.findViewById(R.id.tvItemNome);
            tvCategoria = itemView.findViewById(R.id.tvItemCategoria);
            tvObs = itemView.findViewById(R.id.tvItemObs);
            tvSubtotal = itemView.findViewById(R.id.tvItemSubtotal);
            tvQuantidade = itemView.findViewById(R.id.tvItemQuantidade);
            btnIncrement = itemView.findViewById(R.id.btnIncrement);
            btnDecrement = itemView.findViewById(R.id.btnDecrement);
            btnRemover = itemView.findViewById(R.id.btnRemover);
        }

        void bind(ItemComanda item, int position) {
            tvNome.setText(item.getNomeProduto() != null ? item.getNomeProduto() : "Produto #" + item.getIdProduto());
            tvCategoria.setText(item.getCategoriaProduto() != null ? item.getCategoriaProduto() : "—");
            tvSubtotal.setText(moeda.format(item.getSubtotal()));
            tvQuantidade.setText(String.valueOf(item.getQuantidade()));

            // Observação
            if (item.hasObservacao()) {
                tvObs.setText("Obs: " + item.getObservacao());
                tvObs.setVisibility(View.VISIBLE);
            } else {
                tvObs.setVisibility(View.GONE);
            }

            // Listeners
            btnIncrement.setOnClickListener(v -> {
                if (listener != null) listener.onIncrementar(item, position);
            });
            btnDecrement.setOnClickListener(v -> {
                if (listener != null) listener.onDecrementar(item, position);
            });
            btnRemover.setOnClickListener(v -> {
                if (listener != null) listener.onRemover(item, position);
            });
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(item, position);
            });
        }
    }
}
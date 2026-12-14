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
import br.com.controlecomandas.model.Produto;

/**
 * Adapter para RecyclerView de produtos do cardápio.
 * <p>
 * Expõe callbacks para click (editar) e long click (inativar).
 * </p>
 *
 * @author Integrante 2 - Módulo Cardápio
 * @since 1.0
 */
public class ProdutoAdapter extends RecyclerView.Adapter<ProdutoAdapter.ProdutoViewHolder> {

    public interface OnProdutoActionListener {
        void onProdutoClick(Produto produto);
        void onProdutoLongClick(Produto produto);
    }

    private final List<Produto> produtos = new ArrayList<>();
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private OnProdutoActionListener listener;

    public void setOnProdutoActionListener(OnProdutoActionListener listener) {
        this.listener = listener;
    }

    public void atualizarLista(List<Produto> novaLista) {
        produtos.clear();
        if (novaLista != null) {
            produtos.addAll(novaLista);
        }
        notifyDataSetChanged();
    }

    public List<Produto> getProdutos() {
        return new ArrayList<>(produtos);
    }

    @NonNull
    @Override
    public ProdutoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_produto, parent, false);
        return new ProdutoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProdutoViewHolder holder, int position) {
        Produto produto = produtos.get(position);
        holder.bind(produto);
    }

    @Override
    public int getItemCount() {
        return produtos.size();
    }

    class ProdutoViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNome;
        final TextView tvCategoria;
        final TextView tvPreco;
        final ImageButton btnInativar;

        ProdutoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNome = itemView.findViewById(R.id.tvProdutoNome);
            tvCategoria = itemView.findViewById(R.id.tvProdutoCategoria);
            tvPreco = itemView.findViewById(R.id.tvProdutoPreco);
            btnInativar = itemView.findViewById(R.id.btnInativarProduto);
        }

        void bind(Produto produto) {
            tvNome.setText(produto.getNome());
            tvCategoria.setText(produto.getCategoria());
            tvPreco.setText(NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(produto.getPreco()));

            // Click curto = editar
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onProdutoClick(produto);
            });

            // Long click = inativar
            btnInativar.setOnClickListener(v -> {
                if (listener != null) listener.onProdutoLongClick(produto);
            });
        }
    }
}
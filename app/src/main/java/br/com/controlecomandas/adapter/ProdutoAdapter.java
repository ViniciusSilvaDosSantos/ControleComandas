package br.com.controlecomandas.adapter;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import br.com.controlecomandas.R;
import br.com.controlecomandas.adapter.ProdutoAdapter;
import br.com.controlecomandas.dao.ProdutoDAO;
import br.com.controlecomandas.model.Produto;

import java.util.List;
import java.util.Locale;

public class ProdutoAdapter extends RecyclerView.Adapter<ProdutoAdapter.ProdutoViewHolder> {

    public interface OnProdutoActionListener {
        void onEditarClick(Produto produto);
        void onInativarClick(Produto produto);
    }

    private List<Produto> produtos;
    private final OnProdutoActionListener listener;

    public ProdutoAdapter(List<Produto> produtos, OnProdutoActionListener listener) {
        this.produtos = produtos;
        this.listener = listener;
    }

    public void atualizarLista(List<Produto> novaLista) {
        this.produtos = novaLista;
        notifyDataSetChanged();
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
        holder.tvNome.setText(produto.getNome());
        holder.tvCategoria.setText(produto.getCategoria());
        holder.tvPreco.setText(String.format(new Locale("pt", "BR"), "R$ %.2f", produto.getPreco()));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEditarClick(produto);
        });

        holder.btnInativar.setOnClickListener(v -> {
            if (listener != null) listener.onInativarClick(produto);
        });
    }

    @Override
    public int getItemCount() {
        return produtos != null ? produtos.size() : 0;
    }

    static class ProdutoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNome, tvCategoria, tvPreco;
        ImageButton btnInativar;

        public ProdutoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNome = itemView.findViewById(R.id.tvNomeProduto);
            tvCategoria = itemView.findViewById(R.id.tvCategoriaProduto);
            tvPreco = itemView.findViewById(R.id.tvPrecoProduto);
            btnInativar = itemView.findViewById(R.id.btnInativarProduto);
        }
    }
}
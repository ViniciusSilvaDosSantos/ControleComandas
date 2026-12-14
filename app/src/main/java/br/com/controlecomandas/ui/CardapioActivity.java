package br.com.controlecomandas.ui;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import br.com.controlecomandas.R;
import br.com.controlecomandas.adapter.ProdutoAdapter;
import br.com.controlecomandas.dao.ProdutoDAO;
import br.com.controlecomandas.model.Produto;

import java.util.ArrayList;
import java.util.List;

public class CardapioActivity extends AppCompatActivity implements ProdutoAdapter.OnProdutoActionListener {

    public static final String EXTRA_PRODUTO_ID = "EXTRA_PRODUTO_ID";

    private RecyclerView rvProdutos;
    private TextView tvListaVazia;
    private ProdutoAdapter adapter;
    private ProdutoDAO produtoDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cardapio);
        setTitle("Cardápio");

        produtoDAO = new ProdutoDAO(this);

        rvProdutos = findViewById(R.id.rvProdutos);
        tvListaVazia = findViewById(R.id.tvListaVaziaCardapio);
        FloatingActionButton fabNovoProduto = findViewById(R.id.fabNovoProduto);

        rvProdutos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProdutoAdapter(new ArrayList<>(), this);
        rvProdutos.setAdapter(adapter);

        fabNovoProduto.setOnClickListener(v -> {
            Intent intent = new Intent(CardapioActivity.this, FormProdutoActivity.class);
            intent.putExtra(EXTRA_PRODUTO_ID, -1);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarProdutos();
    }

    private void carregarProdutos() {
        List<Produto> lista = produtoDAO.listarAtivos();
        adapter.atualizarLista(lista);

        if (lista.isEmpty()) {
            tvListaVazia.setVisibility(View.VISIBLE);
            rvProdutos.setVisibility(View.GONE);
        } else {
            tvListaVazia.setVisibility(View.GONE);
            rvProdutos.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onEditarClick(Produto produto) {
        Intent intent = new Intent(this, FormProdutoActivity.class);
        intent.putExtra(EXTRA_PRODUTO_ID, produto.getId());
        startActivity(intent);
    }

    @Override
    public void onInativarClick(Produto produto) {
        new AlertDialog.Builder(this)
                .setTitle("Remover do Cardápio")
                .setMessage("Deseja inativar \"" + produto.getNome() + "\"? Ele não aparecerá para novos pedidos, mas será mantido no histórico de vendas.")
                .setPositiveButton("Inativar", (dialog, which) -> {
                    produtoDAO.inativar(produto.getId());
                    Toast.makeText(this, "Produto inativado!", Toast.LENGTH_SHORT).show();
                    carregarProdutos();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
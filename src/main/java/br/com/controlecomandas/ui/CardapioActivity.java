package br.com.controlecomandas.ui;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import br.com.controlecomandas.R;
import br.com.controlecomandas.adapter.ProdutoAdapter;
import br.com.controlecomandas.dao.ProdutoDAO;
import br.com.controlecomandas.model.Produto;

/**
 * Activity do Cardápio - lista produtos, permite cadastrar/editar/inativar.
 * <p>
 * Segue o design system "Fogo & Sabor" do projeto.
 * </p>
 *
 * @author Integrante 2 - Módulo Cardápio
 * @since 1.0
 */
public class CardapioActivity extends AppCompatActivity
        implements ProdutoAdapter.OnProdutoActionListener {

    private RecyclerView rvProdutos;
    private View llEstadoVazio;
    private FloatingActionButton fabNovoProduto;
    private ProdutoDAO produtoDAO;
    private ProdutoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cardapio);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupFab();
        setupDAO();
        carregarProdutos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarProdutos();
    }

    private void initViews() {
        rvProdutos = findViewById(R.id.rvProdutos);
        llEstadoVazio = findViewById(R.id.llEstadoVazio);
        fabNovoProduto = findViewById(R.id.fabNovoProduto);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbarCardapio);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
    }

    private void setupRecyclerView() {
        adapter = new ProdutoAdapter();
        adapter.setOnProdutoActionListener(this);
        rvProdutos.setLayoutManager(new LinearLayoutManager(this));
        rvProdutos.setAdapter(adapter);
    }

    private void setupFab() {
        fabNovoProduto.setOnClickListener(v -> {
            startActivity(FormProdutoActivity.newIntent(this, -1));
        });
    }

    private void setupDAO() {
        // Usa o DAO real que implementa ProdutoProvider (para integração com Int.4)
        //ProdutoDAO dao = new ProdutoDAO(this);
    }

    private void carregarProdutos() {
        ProdutoDAO dao = new ProdutoDAO(this);
        adapter.atualizarLista(dao.listarAtivos());
        atualizarEstadoVazio(dao.listarAtivos().isEmpty());
    }

    private void atualizarEstadoVazio(boolean vazio) {
        llEstadoVazio.setVisibility(vazio ? View.VISIBLE : View.GONE);
    }

    // ==================== CALLBACKS DO ADAPTER ====================

    @Override
    public void onProdutoClick(Produto produto) {
        // Click curto = editar
        startActivity(FormProdutoActivity.newIntent(this, produto.getId()));
    }

    @Override
    public void onProdutoLongClick(Produto produto) {
        // Long click = inativar (exclusão lógica)
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Inativar Produto")
                .setMessage("Deseja inativar \"" + produto.getNome() + "\"?\nEle não aparecerá mais no cardápio, mas o histórico será preservado.")
                .setPositiveButton("Inativar", (dialog, which) -> {
                    ProdutoDAO dao = new ProdutoDAO(this);
                    if (dao.inativar(produto.getId()) > 0) {
                        carregarProdutos();
                        Toast.makeText(this, "Produto inativado", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Erro ao inativar", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_cardapio, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
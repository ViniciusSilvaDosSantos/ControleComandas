package br.com.controlecomandas.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import br.com.controlecomandas.R;
import br.com.controlecomandas.dao.ProdutoDAO;
import br.com.controlecomandas.model.Produto;

/**
 * Activity para cadastro e edição de produtos do cardápio.
 * <p>
 * Usa categorias padrão do sistema: Lanche, Bebida, Porção.
 * </p>
 *
 * @author Integrante 2 - Módulo Cardápio (ajustado para integração)
 * @since 1.0
 */
public class FormProdutoActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUTO_ID = "produto_id";

    public static Intent newIntent(android.content.Context context, int produtoId) {
        Intent intent = new Intent(context, FormProdutoActivity.class);
        intent.putExtra(EXTRA_PRODUTO_ID, produtoId);
        return intent;
    }

    private EditText etNome;
    private Spinner spCategoria;
    private EditText etPreco;
    private Button btnSalvar;

    private ProdutoDAO produtoDAO;
    private Produto produtoEditando;
    private boolean isEdicao = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_produto);

        initViews();
        setupToolbar();
        setupSpinner();
        setupDAO();
        verificarModoEdicao();
        setupListeners();
    }

    private void initViews() {
        etNome = findViewById(R.id.etNomeProduto);
        spCategoria = findViewById(R.id.spCategoriaProduto);
        etPreco = findViewById(R.id.etPrecoProduto);
        btnSalvar = findViewById(R.id.btnSalvarProduto);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbarFormProduto);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
    }

    private void setupSpinner() {
        // Usa as 3 categorias padrão do sistema (alinhadas com DatabaseHelper)
        String[] categorias = ProdutoDAO.CATEGORIAS_PADRAO;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categorias);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(adapter);
    }

    private void setupDAO() {
        produtoDAO = new ProdutoDAO(this);
    }

    private void verificarModoEdicao() {
        if (getIntent() != null && getIntent().hasExtra("produto_id")) {
            int id = getIntent().getIntExtra("produto_id", -1);
            if (id != -1) {
                isEdicao = true;
                carregarProduto(id);
            }
        }
        atualizarTitulo();
    }

    private void carregarProduto(int id) {
        Produto p = new ProdutoDAO(this).buscarPorId(id);
        if (p != null) {
            produtoEditando = p;
            etNome.setText(p.getNome());
            etPreco.setText(String.valueOf(p.getPreco()).replace(".", ","));

            // Seleciona a categoria no spinner
            String[] categorias = ProdutoDAO.CATEGORIAS_PADRAO;
            for (int i = 0; i < categorias.length; i++) {
                if (categorias[i].equalsIgnoreCase(p.getCategoria())) {
                    spCategoria.setSelection(i);
                    break;
                }
            }
        }
    }

    private void atualizarTitulo() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(isEdicao ? "Editar Produto" : "Novo Produto");
        }
    }

    private void setupListeners() {
        btnSalvar.setOnClickListener(v -> salvarProduto());
    }

    private void salvarProduto() {
        String nome = etNome.getText().toString().trim();
        String precoStr = etPreco.getText().toString().trim().replace(",", ".");
        String categoria = spCategoria.getSelectedItem().toString();

        if (TextUtils.isEmpty(nome)) {
            etNome.setError("Informe o nome do produto");
            etNome.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(precoStr)) {
            etPreco.setError("Informe o preço");
            etPreco.requestFocus();
            return;
        }

        double preco;
        try {
            preco = Double.parseDouble(precoStr);
        } catch (NumberFormatException e) {
            etPreco.setError("Preço inválido");
            etPreco.requestFocus();
            return;
        }

        if (preco <= 0) {
            etPreco.setError("Preço deve ser maior que zero");
            etPreco.requestFocus();
            return;
        }

        ProdutoDAO dao = new ProdutoDAO(this);
        boolean sucesso;

        if (isEdicao && produtoEditando != null) {
            Produto p = new Produto(produtoEditando.getId(), nome, categoria, preco, 1);
            sucesso = dao.atualizar(p) > 0;
        } else {
            Produto p = new Produto(nome, categoria, preco, 1);
            sucesso = dao.inserir(p) > 0;
        }

        if (sucesso) {
            Toast.makeText(this, isEdicao ? "Produto atualizado!" : "Produto cadastrado!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Erro ao salvar produto", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
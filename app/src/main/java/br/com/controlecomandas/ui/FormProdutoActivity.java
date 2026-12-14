package br.com.controlecomandas.ui;


import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import br.com.controlecomandas.R;
import br.com.controlecomandas.adapter.ProdutoAdapter;
import br.com.controlecomandas.dao.ProdutoDAO;
import br.com.controlecomandas.model.Produto;

public class FormProdutoActivity extends AppCompatActivity {

    private EditText etNome, etPreco;
    private Spinner spCategoria;
    private ProdutoDAO produtoDAO;
    private int produtoId = -1;

    private final String[] CATEGORIAS = {
            "Lanches", "Salgados", "Bebidas", "Porções", "Sobremesas", "Outros"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_produto);

        produtoDAO = new ProdutoDAO(this);

        etNome = findViewById(R.id.etNomeProduto);
        spCategoria = findViewById(R.id.spCategoriaProduto);
        etPreco = findViewById(R.id.etPrecoProduto);
        Button btnSalvar = findViewById(R.id.btnSalvarProduto);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, CATEGORIAS
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(spinnerAdapter);

        if (getIntent() != null && getIntent().hasExtra(CardapioActivity.EXTRA_PRODUTO_ID)) {
            produtoId = getIntent().getIntExtra(CardapioActivity.EXTRA_PRODUTO_ID, -1);
        }

        if (produtoId != -1) {
            setTitle("Editar Produto");
            carregarDadosProduto(produtoId);
        } else {
            setTitle("Novo Produto");
        }

        btnSalvar.setOnClickListener(v -> salvarProduto());
    }

    private void carregarDadosProduto(int id) {
        Produto produto = produtoDAO.buscarPorId(id);
        if (produto != null) {
            etNome.setText(produto.getNome());
            etPreco.setText(String.valueOf(produto.getPreco()));

            for (int i = 0; i < CATEGORIAS.length; i++) {
                if (CATEGORIAS[i].equalsIgnoreCase(produto.getCategoria())) {
                    spCategoria.setSelection(i);
                    break;
                }
            }
        }
    }

    private void salvarProduto() {
        String nome = etNome.getText().toString().trim();
        String precoStr = etPreco.getText().toString().trim().replace(",", ".");
        String categoria = spCategoria.getSelectedItem().toString();

        if (nome.isEmpty()) {
            etNome.setError("Informe o nome do produto");
            etNome.requestFocus();
            return;
        }

        if (precoStr.isEmpty()) {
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
            etPreco.setError("O preço deve ser maior que zero");
            etPreco.requestFocus();
            return;
        }

        if (produtoId == -1) {
            Produto novo = new Produto(nome, categoria, preco, 1);
            long res = produtoDAO.inserir(novo);
            if (res > 0) {
                Toast.makeText(this, "Produto cadastrado!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Erro ao cadastrar produto.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Produto editado = new Produto(produtoId, nome, categoria, preco, 1);
            int res = produtoDAO.atualizar(editado);
            if (res > 0) {
                Toast.makeText(this, "Produto atualizado!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Erro ao atualizar produto.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
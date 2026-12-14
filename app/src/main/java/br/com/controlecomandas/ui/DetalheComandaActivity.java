package br.com.controlecomandas.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.com.controlecomandas.R;
import br.com.controlecomandas.adapter.ItemComandaAdapter;
import br.com.controlecomandas.dao.ComandaDAO;
import br.com.controlecomandas.dao.ItemComandaDAO;
import br.com.controlecomandas.dao.ProdutoDAO;
import br.com.controlecomandas.model.Comanda;
import br.com.controlecomandas.model.ItemComanda;
import br.com.controlecomandas.model.Produto;

public class DetalheComandaActivity extends AppCompatActivity
        implements ItemComandaAdapter.OnItemActionListener {

    public static final String EXTRA_COMANDA_ID = "EXTRA_COMANDA_ID";

    // Views
    private TextView tvIdentificacao;
    private TextView tvData;
    private TextView tvStatus;
    private RecyclerView rvItens;
    private TextView tvListaVazia;
    private TextView tvTotalComanda;
    private TextView tvQtdItens;
    private FloatingActionButton fabAddItem;
    private MaterialButton btnFecharComanda;

    // Dados e DAOs reais (SQLite)
    private int comandaId;
    private Comanda comanda;
    private ProdutoDAO produtoDAO;
    private ComandaDAO comandaDAO;
    private ItemComandaDAO dao;
    private ItemComandaAdapter adapter;
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public static Intent newIntent(Context context, int comandaId) {
        Intent intent = new Intent(context, DetalheComandaActivity.class);
        intent.putExtra(EXTRA_COMANDA_ID, comandaId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhe_comanda);

        comandaId = getIntent().getIntExtra(EXTRA_COMANDA_ID, -1);
        if (comandaId == -1) {
            Toast.makeText(this, "Comanda inválida", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();

        // Injeção dos DAOs reais conectados ao SQLite
        produtoDAO = new ProdutoDAO(this);
        comandaDAO = new ComandaDAO(this);
        dao = new ItemComandaDAO(this, produtoDAO, comandaDAO);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (carregarComanda()) {
            carregarItens();
        }
    }

    private void initViews() {
        tvIdentificacao = findViewById(R.id.tvComandaIdentificacao);
        tvData = findViewById(R.id.tvComandaData);
        tvStatus = findViewById(R.id.tvComandaStatus);
        rvItens = findViewById(R.id.rvItensComanda);
        tvListaVazia = findViewById(R.id.tvListaVazia);
        tvTotalComanda = findViewById(R.id.tvTotalComanda);
        tvQtdItens = findViewById(R.id.tvQtdItens);
        fabAddItem = findViewById(R.id.fabAddItem);
        btnFecharComanda = findViewById(R.id.btnFecharComanda);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbarDetalhe);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
    }

    private void setupRecyclerView() {
        adapter = new ItemComandaAdapter();
        adapter.setOnItemActionListener(this);
        rvItens.setLayoutManager(new LinearLayoutManager(this));
        rvItens.setAdapter(adapter);
    }

    private void setupListeners() {
        fabAddItem.setOnClickListener(v -> mostrarDialogAdicionarItem());
        btnFecharComanda.setOnClickListener(v -> confirmarFecharComanda());
    }

    private boolean carregarComanda() {
        comanda = comandaDAO.getComandaById(comandaId);
        if (comanda == null) {
            Toast.makeText(this, "Comanda não encontrada", Toast.LENGTH_SHORT).show();
            finish();
            return false;
        }

        tvIdentificacao.setText(comanda.getIdentificacao());
        tvData.setText(comanda.getDataAbertura());

        boolean aberta = isComandaAberta();
        atualizarEstadoUI(aberta);
        return true;
    }

    private boolean isComandaAberta() {
        return comanda != null && ComandaDAO.STATUS_ABERTA.equalsIgnoreCase(comanda.getStatus());
    }

    private void atualizarEstadoUI(boolean aberta) {
        if (aberta) {
            tvStatus.setText(ComandaDAO.STATUS_ABERTA);
            tvStatus.setBackgroundResource(R.drawable.bg_status_chip);
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_aberta_text));
            btnFecharComanda.setEnabled(true);
            btnFecharComanda.setText("Fechar Comanda");
        } else {
            tvStatus.setText(ComandaDAO.STATUS_FECHADA);
            tvStatus.setBackgroundResource(R.drawable.bg_status_chip_fechada);
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_fechada_text));
            btnFecharComanda.setEnabled(false);
            btnFecharComanda.setText("Comanda Fechada");
        }
        atualizarVisibilidadeFAB(aberta);
    }

    private void atualizarVisibilidadeFAB(boolean aberta) {
        if (fabAddItem != null) {
            fabAddItem.setVisibility(aberta ? View.VISIBLE : View.GONE);
            fabAddItem.setEnabled(aberta);
            if (aberta) {
                fabAddItem.bringToFront();
            }
        }
    }

    private void carregarItens() {
        List<ItemComanda> lista = dao.listarPorComanda(comandaId);
        adapter.atualizarLista(lista);
        atualizarResumo(lista);
    }

    private void atualizarResumo(List<ItemComanda> lista) {
        boolean vazia = lista.isEmpty();
        tvListaVazia.setVisibility(vazia ? View.VISIBLE : View.GONE);
        rvItens.setVisibility(vazia ? View.GONE : View.VISIBLE);

        double total = 0;
        for (ItemComanda item : lista) {
            total += item.getSubtotal();
        }
        if (vazia && comanda != null && comanda.getValorTotal() > 0) {
            total = comanda.getValorTotal();
        }
        tvTotalComanda.setText(moeda.format(total));
        tvQtdItens.setText(lista.size() + " item" + (lista.size() == 1 ? "" : "s"));
    }

    // ==================== DIALOG ADICIONAR ITEM (RF04) ====================

    private void mostrarDialogAdicionarItem() {
        if (!isComandaAberta()) {
            Toast.makeText(this, "Comanda fechada não permite novos itens", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Produto> produtos = produtoDAO.getProdutosAtivos();
        if (produtos.isEmpty()) {
            Toast.makeText(this, "Nenhum produto ativo no cardápio. Cadastre produtos primeiro.", Toast.LENGTH_LONG).show();
            return;
        }

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_item, null);

        AutoCompleteTextView actvProduto = dialogView.findViewById(R.id.actvProduto);
        TextInputEditText etQuantidade = dialogView.findViewById(R.id.etQuantidade);
        TextInputEditText etObservacao = dialogView.findViewById(R.id.etObservacao);
        TextView tvPrecoInfo = dialogView.findViewById(R.id.tvPrecoInfo);
        TextInputLayout tilProduto = dialogView.findViewById(R.id.tilProduto);
        TextInputLayout tilQuantidade = dialogView.findViewById(R.id.tilQuantidade);

        List<String> nomesProdutos = new ArrayList<>();
        for (Produto p : produtos) {
            nomesProdutos.add(p.getNome());
        }

        ArrayAdapter<String> adapterProdutos = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, nomesProdutos);
        actvProduto.setAdapter(adapterProdutos);

        actvProduto.setOnItemClickListener((parent, view, position, id) -> {
            Produto selecionado = produtos.get(position);
            tvPrecoInfo.setText("Preço unitário: " + moeda.format(selecionado.getPreco()));
            tilProduto.setError(null);
        });

        etQuantidade.setText("1");

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Adicionar Item")
                .setView(dialogView)
                .setPositiveButton("Adicionar", null)
                .setNegativeButton("Cancelar", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nomeProduto = actvProduto.getText().toString().trim();
            String qtdStr = etQuantidade.getText() != null ? etQuantidade.getText().toString().trim() : "";
            String obs = etObservacao.getText() != null ? etObservacao.getText().toString().trim() : "";

            tilProduto.setError(null);
            tilQuantidade.setError(null);

            if (TextUtils.isEmpty(nomeProduto)) {
                tilProduto.setError("Selecione um produto");
                return;
            }

            int quantidade;
            try {
                quantidade = Integer.parseInt(qtdStr);
            } catch (NumberFormatException e) {
                tilQuantidade.setError("Informe uma quantidade válida");
                return;
            }

            if (quantidade <= 0) {
                tilQuantidade.setError("Quantidade deve ser maior que zero");
                return;
            }

            Produto produtoSel = null;
            for (Produto p : produtos) {
                if (p.getNome().equals(nomeProduto)) {
                    produtoSel = p;
                    break;
                }
            }
            if (produtoSel == null) {
                tilProduto.setError("Selecione um produto da lista");
                return;
            }

            ItemComanda novoItem = new ItemComanda(
                    comandaId,
                    produtoSel.getId(),
                    quantidade,
                    produtoSel.getPreco(),
                    TextUtils.isEmpty(obs) ? null : obs
            );

            try {
                long result = dao.inserir(novoItem);
                if (result > 0) {
                    carregarItens();
                    Toast.makeText(this, "Item adicionado", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Erro ao adicionar item", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }));

        dialog.show();
    }

    // ==================== CALLBACKS DO ADAPTER (RF05 / RF06) ====================

    @Override
    public void onIncrementar(ItemComanda item, int position) {
        if (!isComandaAberta()) {
            Toast.makeText(this, "Comanda fechada não permite alterações", Toast.LENGTH_SHORT).show();
            return;
        }
        int novaQtd = item.getQuantidade() + 1;
        if (dao.atualizarQuantidade(item.getId(), novaQtd)) {
            item.setQuantidade(novaQtd);
            adapter.notifyItemChanged(position);
            atualizarResumo(adapter.getItens());
        }
    }

    @Override
    public void onDecrementar(ItemComanda item, int position) {
        if (!isComandaAberta()) {
            Toast.makeText(this, "Comanda fechada não permite alterações", Toast.LENGTH_SHORT).show();
            return;
        }
        int novaQtd = item.getQuantidade() - 1;
        if (novaQtd <= 0) {
            onRemover(item, position);
            return;
        }
        if (dao.atualizarQuantidade(item.getId(), novaQtd)) {
            item.setQuantidade(novaQtd);
            adapter.notifyItemChanged(position);
            atualizarResumo(adapter.getItens());
        }
    }

    @Override
    public void onRemover(ItemComanda item, int position) {
        if (!isComandaAberta()) {
            Toast.makeText(this, "Comanda fechada não permite alterações", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Remover Item")
                .setMessage("Remover \"" + item.getNomeProduto() + "\"?")
                .setPositiveButton("Remover", (dialog, which) -> {
                    if (dao.remover(item.getId())) {
                        carregarItens();
                        Toast.makeText(this, "Item removido", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Erro ao remover item", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onItemClick(ItemComanda item, int position) {
        if (item.hasObservacao()) {
            Toast.makeText(this, "Obs: " + item.getObservacao(), Toast.LENGTH_SHORT).show();
        }
    }

    // ==================== FECHAR COMANDA (RF07) ====================

    private void confirmarFecharComanda() {
        if (!dao.podeFecharComanda(comandaId)) {
            Toast.makeText(this, "Adicione ao menos um item antes de fechar a comanda", Toast.LENGTH_SHORT).show();
            return;
        }

        double totalFinal = dao.calcularTotalComanda(comandaId);
        int qtdItens = adapter.getItemCount();

        String mensagem = "Comanda: " + comanda.getIdentificacao()
                + "\nItens lançados: " + qtdItens
                + "\nValor total: " + moeda.format(totalFinal)
                + "\n\nApós o fechamento não será possível alterar itens.";

        new AlertDialog.Builder(this)
                .setTitle("Fechar Comanda")
                .setMessage(mensagem)
                .setPositiveButton("Confirmar Fechamento", (dialog, which) -> {
                    comandaDAO.atualizarValorTotalComanda(comandaId, totalFinal);
                    comandaDAO.fecharComanda(comandaId);
                    Toast.makeText(this, "Comanda fechada com sucesso!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
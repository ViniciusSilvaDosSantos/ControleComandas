package br.com.controlecomandas.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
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
import br.com.controlecomandas.dao.ItemComandaDAO;
import br.com.controlecomandas.model.Comanda;
import br.com.controlecomandas.model.ItemComanda;
import br.com.controlecomandas.model.Produto;
import br.com.controlecomandas.stub.StubProviders;

/**
 * Tela de detalhe da comanda: lista itens, permite adicionar/alterar/remover itens,
 * mostra total em tempo real e fecha a comanda (RF04, RF05, RF06, RF07).
 * <p>
 * <b>Desenvolvimento isolado:</b> Usa {@link StubProviders} para não depender
 * dos Integrantes 2 e 3. Para integrar, troque a injeção no {@code onCreate}:
 * <pre>
 * ItemComandaDAO dao = new ItemComandaDAO(this,
 *         new ProdutoDAO(this),      // Integrante 2
 *         new ComandaDAO(this));     // Integrante 3
 * </pre>
 * </p>
 *
 * @author Integrante 4 - Módulo Pedidos/Itens/Fechamento
 * @since 1.0
 */
public class DetalheComandaActivity extends AppCompatActivity
        implements ItemComandaAdapter.OnItemActionListener {

    private static final String EXTRA_COMANDA_ID = "comanda_id";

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

    // Dados
    private int comandaId;
    private Comanda comanda;
    private ItemComandaDAO dao;
    private ItemComandaAdapter adapter;
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public static Intent newIntent(android.content.Context context, int comandaId) {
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

        // === INJEÇÃO DE DEPENDÊNCIAS (STUB HOJE, REAL DEPOIS) ===
        dao = new ItemComandaDAO(
                this,
                StubProviders.produtoProvider(),   // 👈 HOJE: Stub
                StubProviders.comandaManager()     // 👈 HOJE: Stub
        );
        // === QUANDO INTEGRAR: ===
        // dao = new ItemComandaDAO(this, new ProdutoDAO(this), new ComandaDAO(this));

        carregarComanda();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarItens();
        // Garante visibilidade do FAB ao voltar para a tela
        boolean aberta = "ABERTA".equals(tvStatus.getText().toString());
        atualizarVisibilidadeFAB(aberta);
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
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarDetalhe);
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

    private void carregarComanda() {
        comanda = dao.listarPorComanda(comandaId).isEmpty() ? null : null; // busca via ComandaManager no futuro
        // Por enquanto usa o stub via DAO indiretamente
        // TODO: quando ComandaManager real existir: comanda = comandaManager.getComandaById(comandaId);

        // Mock temporário para UI
        tvIdentificacao.setText("Mesa 05");
        tvData.setText("13/12/2026 19:30");
        tvStatus.setText("ABERTA");
        tvStatus.setBackgroundResource(R.drawable.bg_status_chip);
        int corStatus = ContextCompat.getColor(this, R.color.status_aberta_text);
        tvStatus.setTextColor(corStatus);

        // Garante que o FAB esteja visível para comanda ABERTA
        atualizarVisibilidadeFAB(true);
    }

    /**
     * Atualiza a visibilidade do FAB baseado no status da comanda.
     * @param aberta true se comanda está aberta (mostra FAB), false se fechada (esconde FAB)
     */
    private void atualizarVisibilidadeFAB(boolean aberta) {
        if (fabAddItem != null) {
            fabAddItem.setVisibility(aberta ? View.VISIBLE : View.GONE);
            fabAddItem.setEnabled(aberta);
            if (aberta) {
                fabAddItem.bringToFront(); // Garante que fica acima de outros views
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
        tvTotalComanda.setText(moeda.format(total));
        tvQtdItens.setText(lista.size() + " item" + (lista.size() == 1 ? "" : "s"));
    }

    // ==================== DIALOG ADICIONAR ITEM (RF04) ====================

    private void mostrarDialogAdicionarItem() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_item, null);

        AutoCompleteTextView actvProduto = dialogView.findViewById(R.id.actvProduto);
        TextInputEditText etQuantidade = dialogView.findViewById(R.id.etQuantidade);
        TextInputEditText etObservacao = dialogView.findViewById(R.id.etObservacao);
        TextView tvPrecoInfo = dialogView.findViewById(R.id.tvPrecoInfo);
        TextInputLayout tilProduto = dialogView.findViewById(R.id.tilProduto);
        TextInputLayout tilQuantidade = dialogView.findViewById(R.id.tilQuantidade);

        // Carrega produtos no AutoCompleteTextView (Spinner style)
        List<Produto> produtos = StubProviders.produtoProvider().getProdutosAtivos();
        List<String> nomesProdutos = new ArrayList<>();
        for (Produto p : produtos) nomesProdutos.add(p.getNome());

        ArrayAdapter<String> adapterProdutos = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, nomesProdutos);
        actvProduto.setAdapter(adapterProdutos);

        // Atualiza preço ao selecionar produto
        actvProduto.setOnItemClickListener((parent, view, position, id) -> {
            Produto selecionado = produtos.get(position);
            tvPrecoInfo.setText("Preço unitário: " + moeda.format(selecionado.getPreco()));
            tilProduto.setError(null);
        });

        // Valida quantidade
        etQuantidade.setText("1");

        new AlertDialog.Builder(this)
                .setTitle("Adicionar Item")
                .setView(dialogView)
                .setPositiveButton("Adicionar", (dialog, which) -> {
                    String nomeProduto = actvProduto.getText().toString().trim();
                    String qtdStr = etQuantidade.getText().toString().trim();
                    String obs = etObservacao.getText().toString().trim();

                    if (TextUtils.isEmpty(nomeProduto)) {
                        tilProduto.setError("Selecione um produto");
                        return;
                    }
                    if (TextUtils.isEmpty(qtdStr)) {
                        tilQuantidade.setError("Informe a quantidade");
                        return;
                    }

                    int quantidade = Integer.parseInt(qtdStr);
                    if (quantidade <= 0) {
                        tilQuantidade.setError("Quantidade deve ser > 0");
                        return;
                    }

                    // Encontra produto selecionado
                    Produto produtoSel = null;
                    for (Produto p : produtos) {
                        if (p.getNome().equals(nomeProduto)) {
                            produtoSel = p;
                            break;
                        }
                    }
                    if (produtoSel == null) {
                        Toast.makeText(this, "Produto inválido", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Cria e insere item
                    ItemComanda novoItem = new ItemComanda(
                            comandaId,
                            produtoSel.getId(),
                            quantidade,
                            produtoSel.getPreco(), // preço do momento
                            TextUtils.isEmpty(obs) ? null : obs
                    );

                    try {
                        long result = dao.inserir(novoItem);
                        if (result > 0) {
                            carregarItens();
                            Toast.makeText(this, "Item adicionado", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Erro ao adicionar item (result <= 0)", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // ==================== CALLBACKS DO ADAPTER ====================

    @Override
    public void onIncrementar(ItemComanda item, int position) {
        int novaQtd = item.getQuantidade() + 1;
        if (dao.atualizarQuantidade(item.getId(), novaQtd)) {
            item.setQuantidade(novaQtd);
            adapter.notifyItemChanged(position);
            atualizarResumo(adapter.getItens());
        }
    }

    @Override
    public void onDecrementar(ItemComanda item, int position) {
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
        new AlertDialog.Builder(this)
                .setTitle("Remover Item")
                .setMessage("Remover \"" + item.getNomeProduto() + "\"?")
                .setPositiveButton("Remover", (dialog, which) -> {
                    if (dao.remover(item.getId())) {
                        adapter.atualizarLista(adapter.getItens()); // refresca lista do DAO
                        carregarItens(); // recalcula total
                        Toast.makeText(this, "Item removido", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Erro ao remover", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onItemClick(ItemComanda item, int position) {
        // TODO: Dialog para editar observação
        Toast.makeText(this, "Click: " + item.getNomeProduto(), Toast.LENGTH_SHORT).show();
    }

    // ==================== FECHAR COMANDA (RF07) ====================

    private void confirmarFecharComanda() {
        if (!dao.podeFecharComanda(comandaId)) {
            Toast.makeText(this, "Comanda vazia ou já fechada", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Fechar Comanda")
                .setMessage("Confirmar fechamento? Não será mais possível alterar itens.")
                .setPositiveButton("Fechar", (dialog, which) -> {
                    // Chama ComandaManager para fechar (stub ou real)
                    StubProviders.comandaManager().fecharComanda(comandaId);
                    // Atualiza UI
                    tvStatus.setText("FECHADA");
                    tvStatus.setBackgroundResource(R.drawable.bg_status_chip_fechada);
                    int corStatus = ContextCompat.getColor(this, R.color.status_fechada_text);
                    tvStatus.setTextColor(corStatus);
                    btnFecharComanda.setEnabled(false);
                    btnFecharComanda.setText("Comanda Fechada");
                    atualizarVisibilidadeFAB(false);
                    Toast.makeText(this, "Comanda fechada!", Toast.LENGTH_SHORT).show();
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
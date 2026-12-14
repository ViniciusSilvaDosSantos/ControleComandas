package br.com.controlecomandas;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.com.controlecomandas.dao.ComandaDAO;
import br.com.controlecomandas.dao.ProdutoDAO;
import br.com.controlecomandas.model.Comanda;
import br.com.controlecomandas.ui.DetalheComandaActivity;
import br.com.controlecomandas.ui.ResumoVendasActivity;

/**
 * Activity principal - Lista de comandas com filtro Abertas/Fechadas.
 * <p>
 * Implementação completa para testar integração com Integrante 4 (DetalheComandaActivity).
 * Inclui: Pull-to-refresh, Editar identificação (long click), Nova comanda, Filtro Abertas/Fechadas.
 * </p>
 *
 * @author Integrante 3 - Módulo Principal/Comandas (stub para teste do Int.4)
 * @since 1.0
 */
public class MainActivity extends AppCompatActivity {

    // Views
    private Toolbar toolbar;
    private ChipGroup chipGroupFiltro;
    private Chip chipAbertas;
    private Chip chipFechadas;
    private RecyclerView rvComandas;
    private View llEstadoVazio;
    private TextView tvEstadoVazioTitulo;
    private FloatingActionButton fabNovaComanda;
    private SwipeRefreshLayout swipeRefresh;

    // Dados
    private ComandaDAO comandaDAO;
    private ComandaAdapter adapter;
    private List<Comanda> todasComandas = new ArrayList<>();
    private boolean filtroAbertas = true;
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupChipGroup();
        setupFab();
        setupSwipeRefresh();
        setupDAO();
        
        // Seed produtos base no banco (só roda se tabela vazia)
        new ProdutoDAO(this).seedProdutosBaseSeVazio();
        
        carregarComandas();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbarMain);
        chipGroupFiltro = findViewById(R.id.chipGroupFiltro);
        chipAbertas = findViewById(R.id.chipAbertas);
        chipFechadas = findViewById(R.id.chipFechadas);
        rvComandas = findViewById(R.id.rvComandas);
        llEstadoVazio = findViewById(R.id.llEstadoVazio);
        tvEstadoVazioTitulo = findViewById(R.id.tvEstadoVazioTitulo);
        fabNovaComanda = findViewById(R.id.fabNovaComanda);
        swipeRefresh = findViewById(R.id.swipeRefresh);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
    }

    private void setupRecyclerView() {
        adapter = new ComandaAdapter();
        rvComandas.setLayoutManager(new LinearLayoutManager(this));
        rvComandas.setAdapter(adapter);
    }

    private void setupChipGroup() {
        chipGroupFiltro.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chipAbertas)) {
                filtroAbertas = true;
                toolbar.setSubtitle("Abertas");
                tvEstadoVazioTitulo.setText("Nenhuma comanda aberta");
                filtrarEAtualizar();
            } else if (checkedIds.contains(R.id.chipFechadas)) {
                filtroAbertas = false;
                toolbar.setSubtitle("Fechadas");
                tvEstadoVazioTitulo.setText("Nenhuma comanda fechada");
                filtrarEAtualizar();
            }
        });
    }

    private void setupFab() {
        fabNovaComanda.setOnClickListener(v -> mostrarDialogNovaComanda());
    }

    private void setupSwipeRefresh() {
        swipeRefresh.setOnRefreshListener(this::carregarComandas);
        swipeRefresh.setColorSchemeResources(
                R.color.primary,
                R.color.primary_dark,
                R.color.secondary
        );
    }

    private void setupDAO() {
        comandaDAO = new ComandaDAO(this);
    }

    private void carregarComandas() {
        todasComandas = comandaDAO.listarTodas();
        filtrarEAtualizar();
        swipeRefresh.setRefreshing(false);
    }

    private void filtrarEAtualizar() {
        List<Comanda> filtradas = new ArrayList<>();
        for (Comanda c : todasComandas) {
            if (filtroAbertas && Comanda.STATUS_ABERTA.equals(c.getStatus())) {
                filtradas.add(c);
            } else if (!filtroAbertas && Comanda.STATUS_FECHADA.equals(c.getStatus())) {
                filtradas.add(c);
            }
        }
        adapter.atualizarLista(filtradas);
        atualizarEstadoVazio(filtradas.isEmpty());
    }

    private void atualizarEstadoVazio(boolean vazia) {
        llEstadoVazio.setVisibility(vazia ? View.VISIBLE : View.GONE);
        rvComandas.setVisibility(vazia ? View.GONE : View.VISIBLE);
    }

    private void mostrarDialogNovaComanda() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_nova_comanda, null);
        TextInputLayout tilIdentificacao = dialogView.findViewById(R.id.tilIdentificacao);
        TextInputEditText etIdentificacao = dialogView.findViewById(R.id.etIdentificacao);

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Nova Comanda")
                .setView(dialogView)
                .setPositiveButton("Criar", (dialog, which) -> {
                    String identificacao = etIdentificacao.getText().toString().trim();
                    if (TextUtils.isEmpty(identificacao)) {
                        tilIdentificacao.setError("Informe a identificação");
                        return;
                    }
                    long id = comandaDAO.abrirComanda(identificacao);
                    if (id > 0) {
                        carregarComandas();
                        Toast.makeText(this, "Comanda criada: " + identificacao, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogEditarComanda(Comanda comanda) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_nova_comanda, null);
        TextInputLayout tilIdentificacao = dialogView.findViewById(R.id.tilIdentificacao);
        TextInputEditText etIdentificacao = dialogView.findViewById(R.id.etIdentificacao);
        etIdentificacao.setText(comanda.getIdentificacao());
        etIdentificacao.setSelection(comanda.getIdentificacao().length());

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Editar Comanda")
                .setView(dialogView)
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String novaIdentificacao = etIdentificacao.getText().toString().trim();
                    if (TextUtils.isEmpty(novaIdentificacao)) {
                        tilIdentificacao.setError("Informe a identificação");
                        return;
                    }
                    boolean ok = comandaDAO.atualizarIdentificacao(comanda.getId(), novaIdentificacao);
                    if (ok) {
                        carregarComandas();
                        Toast.makeText(this, "Comanda atualizada", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Erro ao atualizar", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // ==================== ADAPTER INTERNO ====================

    private class ComandaAdapter extends RecyclerView.Adapter<ComandaAdapter.ViewHolder> {

        private List<Comanda> comandas = new ArrayList<>();

        void atualizarLista(List<Comanda> novaLista) {
            comandas.clear();
            if (novaLista != null) comandas.addAll(novaLista);
            notifyDataSetChanged();
        }

        @androidx.annotation.NonNull
        @Override
        public ViewHolder onCreateViewHolder(@androidx.annotation.NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_comanda_lista, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@androidx.annotation.NonNull ViewHolder holder, int position) {
            Comanda comanda = comandas.get(position);
            holder.bind(comanda);
        }

        @Override
        public int getItemCount() {
            return comandas.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            final TextView tvIdentificacao;
            final TextView tvStatus;
            final TextView tvValor;
            final TextView tvData;

            ViewHolder(@androidx.annotation.NonNull View itemView) {
                super(itemView);
                tvIdentificacao = itemView.findViewById(R.id.tvComandaIdentificacao);
                tvStatus = itemView.findViewById(R.id.tvComandaStatus);
                tvValor = itemView.findViewById(R.id.tvComandaValor);
                tvData = itemView.findViewById(R.id.tvComandaData);
            }

            void bind(Comanda comanda) {
                tvIdentificacao.setText(comanda.getIdentificacao());
                tvValor.setText(moeda.format(comanda.getValorTotal()));
                tvData.setText(comanda.getDataAbertura());

                boolean aberta = Comanda.STATUS_ABERTA.equals(comanda.getStatus());
                tvStatus.setText(aberta ? "ABERTA" : "FECHADA");
                int corStatus = ContextCompat.getColor(MainActivity.this, aberta ? R.color.status_aberta_text : R.color.status_fechada_text);
                tvStatus.setTextColor(corStatus);
                int bgRes = aberta ? R.drawable.bg_status_chip : R.drawable.bg_status_chip_fechada;
                tvStatus.setBackgroundResource(bgRes);

                // Click curto: abre detalhe (só se aberta)
                itemView.setOnClickListener(v -> {
                    if (aberta) {
                        startActivity(DetalheComandaActivity.newIntent(MainActivity.this, comanda.getId()));
                    } else {
                        Toast.makeText(MainActivity.this, "Comanda fechada - somente visualização", Toast.LENGTH_SHORT).show();
                    }
                });

                // Long click: editar identificação
                itemView.setOnLongClickListener(v -> {
                    mostrarDialogEditarComanda(comanda);
                    return true;
                });
            }
        }
    }
}
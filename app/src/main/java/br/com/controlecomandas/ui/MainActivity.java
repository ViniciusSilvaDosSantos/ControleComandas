package br.com.controlecomandas.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import br.com.controlecomandas.R;
import br.com.controlecomandas.adapter.ComandaAdapter;
import br.com.controlecomandas.dao.ComandaDAO;
import br.com.controlecomandas.model.Comanda;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_COMANDA_ID = "EXTRA_COMANDA_ID";

    private ComandaDAO comandaDAO;
    private ComandaAdapter adapter;

    private ConstraintLayout rootLayout;
    private RecyclerView rvComandas;
    private TextView tvEstadoVazio;
    private ChipGroup chipGroupFiltro;
    private MaterialButton btnCardapio;
    private MaterialButton btnResumoVendas;
    private FloatingActionButton fabNovaComanda;

    private String statusSelecionado = ComandaDAO.STATUS_ABERTA;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        comandaDAO = new ComandaDAO(this);

        inicializarComponentes();
        configurarRecyclerView();
        configurarEventos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarComandas();
    }

    private void inicializarComponentes() {
        rootLayout = findViewById(R.id.rootMainActivity);
        rvComandas = findViewById(R.id.rvComandas);
        tvEstadoVazio = findViewById(R.id.tvEstadoVazio);
        chipGroupFiltro = findViewById(R.id.chipGroupFiltroStatus);
        btnCardapio = findViewById(R.id.btnIrCardapio);
        btnResumoVendas = findViewById(R.id.btnIrResumoVendas);
        fabNovaComanda = findViewById(R.id.fabNovaComanda);
    }

    private void configurarRecyclerView() {
        adapter = new ComandaAdapter(comanda -> {
            Intent intent = new Intent(MainActivity.this, DetalheComandaActivity.class);
            intent.putExtra(EXTRA_COMANDA_ID, comanda.getId());
            startActivity(intent);
        });

        rvComandas.setLayoutManager(new LinearLayoutManager(this));
        rvComandas.setAdapter(adapter);
    }

    private void configurarEventos() {
        chipGroupFiltro.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chipAbertas)) {
                statusSelecionado = ComandaDAO.STATUS_ABERTA;
            } else if (checkedIds.contains(R.id.chipFechadas)) {
                statusSelecionado = ComandaDAO.STATUS_FECHADA;
            }
            carregarComandas();
        });

        btnCardapio.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CardapioActivity.class);
            startActivity(intent);
        });

        btnResumoVendas.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ResumoVendasActivity.class);
            startActivity(intent);
        });

        fabNovaComanda.setOnClickListener(v -> exibirDialogNovaComanda());
    }

    private void carregarComandas() {
        List<Comanda> lista = comandaDAO.listarPorStatus(statusSelecionado);
        adapter.atualizarLista(lista);

        if (lista.isEmpty()) {
            rvComandas.setVisibility(View.GONE);
            tvEstadoVazio.setVisibility(View.VISIBLE);
            tvEstadoVazio.setText(
                    ComandaDAO.STATUS_ABERTA.equals(statusSelecionado)
                            ? "Nenhuma comanda aberta no momento.\nToque no botão + para abrir uma comanda."
                            : "Nenhuma comanda fechada encontrada."
            );
        } else {
            rvComandas.setVisibility(View.VISIBLE);
            tvEstadoVazio.setVisibility(View.GONE);
        }
    }

    private void exibirDialogNovaComanda() {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_nova_comanda, null);

        TextInputLayout tilIdentificacao = dialogView.findViewById(R.id.tilIdentificacaoComanda);
        TextInputEditText etIdentificacao = dialogView.findViewById(R.id.etIdentificacaoComanda);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Abrir Nova Comanda")
                .setView(dialogView)
                .setNegativeButton("Cancelar", (d, which) -> d.dismiss())
                .setPositiveButton("Abrir", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String identificacao = etIdentificacao.getText() != null
                        ? etIdentificacao.getText().toString().trim()
                        : "";

                if (TextUtils.isEmpty(identificacao)) {
                    tilIdentificacao.setError("Informe o número da mesa ou nome do cliente");
                    etIdentificacao.requestFocus();
                    return;
                }

                tilIdentificacao.setError(null);
                long novoId = comandaDAO.abrirComanda(identificacao);

                if (novoId != -1) {
                    dialog.dismiss();
                    statusSelecionado = ComandaDAO.STATUS_ABERTA;
                    chipGroupFiltro.check(R.id.chipAbertas);
                    carregarComandas();

                    Snackbar.make(rootLayout, "Comanda \"" + identificacao + "\" aberta!", Snackbar.LENGTH_SHORT)
                            .setAnchorView(fabNovaComanda)
                            .show();
                } else {
                    Snackbar.make(rootLayout, "Não foi possível abrir a comanda.", Snackbar.LENGTH_SHORT)
                            .setAnchorView(fabNovaComanda)
                            .show();
                }
            });
        });

        dialog.show();
    }
}
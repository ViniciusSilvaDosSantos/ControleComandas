package br.com.controlecomandas.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
// Trocar de com.lanchonete.comandas para:
import br.com.controlecomandas.R;
import br.com.controlecomandas.adapter.ResumoAdapter;
import br.com.controlecomandas.dao.RelatorioDAO;
import br.com.controlecomandas.model.Comanda;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ResumoVendasActivity extends AppCompatActivity {

    private TextView tvFaturamentoTotal;
    private TextView tvQtdComandasFechadas;
    private TextView tvListaVazia;
    private RecyclerView rvComandasFechadas;

    private RelatorioDAO relatorioDAO;
    private ResumoAdapter adapter;
    private final NumberFormat formatadorMoeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resumo_vendas);

        configurarToolbar();
        inicializarComponentes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarDadosResumo();
    }

    private void configurarToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbarResumo);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void inicializarComponentes() {
        tvFaturamentoTotal = findViewById(R.id.tvFaturamentoTotal);
        tvQtdComandasFechadas = findViewById(R.id.tvQtdComandasFechadas);
        tvListaVazia = findViewById(R.id.tvListaVazia);
        rvComandasFechadas = findViewById(R.id.rvComandasFechadas);

        relatorioDAO = new RelatorioDAO(this);
        adapter = new ResumoAdapter();

        rvComandasFechadas.setLayoutManager(new LinearLayoutManager(this));
        rvComandasFechadas.setAdapter(adapter);
    }

    private void carregarDadosResumo() {
        double faturamentoTotal = relatorioDAO.calcularFaturamentoTotal();
        int qtdFechadas = relatorioDAO.contarComandasFechadas();
        List<Comanda> comandasFechadas = relatorioDAO.listarComandasFechadas();

        tvFaturamentoTotal.setText(formatadorMoeda.format(faturamentoTotal));
        tvQtdComandasFechadas.setText(String.valueOf(qtdFechadas));
        adapter.atualizarLista(comandasFechadas);

        boolean estaVazia = comandasFechadas.isEmpty();
        tvListaVazia.setVisibility(estaVazia ? View.VISIBLE : View.GONE);
        rvComandasFechadas.setVisibility(estaVazia ? View.GONE : View.VISIBLE);
    }
}
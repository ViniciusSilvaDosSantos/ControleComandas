package br.com.controlecomandas.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import br.com.controlecomandas.contract.ComandaManager;
import br.com.controlecomandas.database.DatabaseHelper;
import br.com.controlecomandas.model.Comanda;

/**
 * DAO para Comanda - implementa ComandaManager para integração com Integrante 4.
 * <p>
 * Inclui stub de dados em memória para desenvolvimento isolado.
 * </p>
 *
 * @author Integrante 3 - Módulo Principal/Comandas (stub para teste do Int.4)
 * @since 1.0
 */
public class ComandaDAO implements ComandaManager {

    private final DatabaseHelper dbHelper;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    // Stub em memória para desenvolvimento isolado
    private final List<Comanda> comandasMemoria = new ArrayList<>();
    private int proximoId = 1;

    public ComandaDAO(Context context) {
        this.dbHelper = new DatabaseHelper(context.getApplicationContext());
        // Inicializa com alguns dados de teste
        inicializarDadosTeste();
    }

    private void inicializarDadosTeste() {
        // Comanda aberta
        Comanda c1 = new Comanda(proximoId++, "Mesa 01", Comanda.STATUS_ABERTA, dateFormat.format(new Date()), 0.0);
        comandasMemoria.add(c1);
        
        Comanda c2 = new Comanda(proximoId++, "Mesa 05", Comanda.STATUS_ABERTA, dateFormat.format(new Date()), 0.0);
        comandasMemoria.add(c2);

        // Comanda fechada
        Comanda c3 = new Comanda(proximoId++, "João", Comanda.STATUS_FECHADA, "12/12/2026 18:30", 87.50);
        comandasMemoria.add(c3);

        Comanda c4 = new Comanda(proximoId++, "Balcão 2", Comanda.STATUS_FECHADA, "11/12/2026 20:15", 123.90);
        comandasMemoria.add(c4);
    }

    // ==================== MÉTODOS DA INTERFACE ComandaManager ====================

    @Override
    public Comanda getComandaById(int id) {
        for (Comanda c : comandasMemoria) {
            if (c.getId() == id) return c;
        }
        return null;
    }

    @Override
    public void atualizarValorTotalComanda(int idComanda, double novoTotal) {
        for (Comanda c : comandasMemoria) {
            if (c.getId() == idComanda) {
                c.setValorTotal(novoTotal);
                break;
            }
        }
    }

    @Override
    public void fecharComanda(int idComanda) {
        for (Comanda c : comandasMemoria) {
            if (c.getId() == idComanda) {
                c.setStatus(Comanda.STATUS_FECHADA);
                break;
            }
        }
    }

    @Override
    public boolean isComandaAberta(int idComanda) {
        Comanda c = getComandaById(idComanda);
        return c != null && Comanda.STATUS_ABERTA.equals(c.getStatus());
    }

    // ==================== MÉTODOS PRÓPRIOS (CRUD) ====================

    public long abrirComanda(String identificacao) {
        String data = dateFormat.format(new Date());
        Comanda nova = new Comanda(proximoId++, identificacao, Comanda.STATUS_ABERTA, data, 0.0);
        comandasMemoria.add(nova);
        return nova.getId();
    }

    public List<Comanda> listarAbertas() {
        List<Comanda> lista = new ArrayList<>();
        for (Comanda c : comandasMemoria) {
            if (Comanda.STATUS_ABERTA.equals(c.getStatus())) lista.add(c);
        }
        return lista;
    }

    public List<Comanda> listarFechadas() {
        List<Comanda> lista = new ArrayList<>();
        for (Comanda c : comandasMemoria) {
            if (Comanda.STATUS_FECHADA.equals(c.getStatus())) lista.add(c);
        }
        return lista;
    }

    public List<Comanda> listarTodas() {
        return new ArrayList<>(comandasMemoria);
    }

    public boolean atualizarIdentificacao(int id, String novaIdentificacao) {
        for (Comanda c : comandasMemoria) {
            if (c.getId() == id) {
                c.setIdentificacao(novaIdentificacao);
                return true;
            }
        }
        return false;
    }

    // ==================== PERSISTÊNCIA REAL (SQLite) - Para implementação futura ====================
    /*
    public long inserirReal(Comanda comanda) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_COM_IDENTIFICACAO, comanda.getIdentificacao());
        values.put(DatabaseHelper.COL_COM_STATUS, comanda.getStatus());
        values.put(DatabaseHelper.COL_COM_DATA_ABERTURA, comanda.getDataAbertura());
        values.put(DatabaseHelper.COL_COM_VALOR_TOTAL, comanda.getValorTotal());
        return db.insert(DatabaseHelper.TABELA_COMANDAS, null, values);
    }
    */
}
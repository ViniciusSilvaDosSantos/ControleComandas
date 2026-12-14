package br.com.controlecomandas.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import br.com.controlecomandas.contract.ComandaManager;
import br.com.controlecomandas.database.DatabaseHelper;
import br.com.controlecomandas.model.Comanda;

public class ComandaDAO implements ComandaManager {

    public static final String TABELA_COMANDAS = DatabaseHelper.TABELA_COMANDAS;
    public static final String COL_ID = DatabaseHelper.COL_COM_ID;
    public static final String COL_IDENTIFICACAO = DatabaseHelper.COL_COM_IDENTIFICACAO;
    public static final String COL_STATUS = DatabaseHelper.COL_COM_STATUS;
    public static final String COL_DATA_ABERTURA = DatabaseHelper.COL_COM_DATA_ABERTURA;
    public static final String COL_VALOR_TOTAL = DatabaseHelper.COL_COM_VALOR_TOTAL;

    public static final String STATUS_ABERTA = DatabaseHelper.STATUS_ABERTA;
    public static final String STATUS_FECHADA = DatabaseHelper.STATUS_FECHADA;

    private final DatabaseHelper dbHelper;

    public ComandaDAO(Context context) {
        this.dbHelper = new DatabaseHelper(context.getApplicationContext());
    }

    public long abrirComanda(String identificacao) {
        if (identificacao == null || TextUtils.isEmpty(identificacao.trim())) {
            return -1;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        String dataHoraAtual = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date());

        values.put(COL_IDENTIFICACAO, identificacao.trim());
        values.put(COL_STATUS, STATUS_ABERTA);
        values.put(COL_DATA_ABERTURA, dataHoraAtual);
        values.put(COL_VALOR_TOTAL, 0.0);

        return db.insert(TABELA_COMANDAS, null, values);
    }

    public List<Comanda> listarPorStatus(String status) {
        List<Comanda> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] colunas = {
                COL_ID, COL_IDENTIFICACAO, COL_STATUS, COL_DATA_ABERTURA, COL_VALOR_TOTAL
        };

        try (Cursor cursor = db.query(
                TABELA_COMANDAS,
                colunas,
                COL_STATUS + " = ?",
                new String[]{status},
                null,
                null,
                COL_ID + " DESC"
        )) {
            while (cursor.moveToNext()) {
                lista.add(cursorParaComanda(cursor));
            }
        }

        return lista;
    }

    public Comanda buscarPorId(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] colunas = {
                COL_ID, COL_IDENTIFICACAO, COL_STATUS, COL_DATA_ABERTURA, COL_VALOR_TOTAL
        };

        try (Cursor cursor = db.query(
                TABELA_COMANDAS,
                colunas,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return cursorParaComanda(cursor);
            }
        }

        return null;
    }

    public boolean atualizarValorTotal(int id, double total) {
        if (total < 0) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_VALOR_TOTAL, total);

        int linhasAfetadas = db.update(
                TABELA_COMANDAS,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        return linhasAfetadas > 0;
    }

    // ==================== IMPLEMENTAÇÃO DE ComandaManager ====================

    @Override
    public Comanda getComandaById(int id) {
        return buscarPorId(id);
    }

    @Override
    public void atualizarValorTotalComanda(int idComanda, double novoTotal) {
        atualizarValorTotal(idComanda, novoTotal);
    }

    @Override
    public void fecharComanda(int idComanda) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, STATUS_FECHADA);

        db.update(
                TABELA_COMANDAS,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(idComanda)}
        );
    }

    @Override
    public boolean isComandaAberta(int idComanda) {
        Comanda comanda = buscarPorId(idComanda);
        return comanda != null && STATUS_ABERTA.equalsIgnoreCase(comanda.getStatus());
    }

    private Comanda cursorParaComanda(Cursor cursor) {
        Comanda comanda = new Comanda();
        comanda.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
        comanda.setIdentificacao(cursor.getString(cursor.getColumnIndexOrThrow(COL_IDENTIFICACAO)));
        comanda.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)));
        comanda.setDataAbertura(cursor.getString(cursor.getColumnIndexOrThrow(COL_DATA_ABERTURA)));
        comanda.setValorTotal(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_VALOR_TOTAL)));
        return comanda;
    }
}
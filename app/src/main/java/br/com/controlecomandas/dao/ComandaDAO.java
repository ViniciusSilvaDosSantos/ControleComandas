package br.com.controlecomandas.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import com.lanchonete.comandas.database.DatabaseHelper;
import com.lanchonete.comandas.model.Comanda;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ComandaDAO {

    public static final String TABELA_COMANDAS = "comandas";
    public static final String COL_ID = "id";
    public static final String COL_IDENTIFICACAO = "identificacao";
    public static final String COL_STATUS = "status";
    public static final String COL_DATA_ABERTURA = "data_abertura";
    public static final String COL_VALOR_TOTAL = "valor_total";

    public static final String STATUS_ABERTA = "ABERTA";
    public static final String STATUS_FECHADA = "FECHADA";

    private final DatabaseHelper dbHelper;

    public ComandaDAO(Context context) {
        this.dbHelper = new DatabaseHelper(context.getApplicationContext());
    }

    /**
     * RF02: Abre uma nova comanda com data/hora atual, status ABERTA e valor_total = 0.0.
     */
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

    /**
     * RF03: Lista comandas filtradas por status (ABERTA ou FECHADA).
     */
    public List<Comanda> listarPorStatus(String status) {
        List<Comanda> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] colunas = {
                COL_ID,
                COL_IDENTIFICACAO,
                COL_STATUS,
                COL_DATA_ABERTURA,
                COL_VALOR_TOTAL
        };

        Cursor cursor = null;
        try {
            cursor = db.query(
                    TABELA_COMANDAS,
                    colunas,
                    COL_STATUS + " = ?",
                    new String[]{status},
                    null,
                    null,
                    COL_ID + " DESC"
            );

            while (cursor.moveToNext()) {
                lista.add(cursorParaComanda(cursor));
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return lista;
    }

    /**
     * Busca uma comanda específica pelo seu ID.
     */
    public Comanda buscarPorId(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Comanda comanda = null;

        String[] colunas = {
                COL_ID,
                COL_IDENTIFICACAO,
                COL_STATUS,
                COL_DATA_ABERTURA,
                COL_VALOR_TOTAL
        };

        Cursor cursor = null;
        try {
            cursor = db.query(
                    TABELA_COMANDAS,
                    colunas,
                    COL_ID + " = ?",
                    new String[]{String.valueOf(id)},
                    null,
                    null,
                    null
            );

            if (cursor.moveToFirst()) {
                comanda = cursorParaComanda(cursor);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return comanda;
    }

    /**
     * RF06: Atualiza o valor_total da comanda sempre que itens forem inseridos/alterados/removidos.
     */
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

    /**
     * RF07: Altera o status da comanda para FECHADA.
     */
    public boolean fecharComanda(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, STATUS_FECHADA);

        int linhasAfetadas = db.update(
                TABELA_COMANDAS,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        return linhasAfetadas > 0;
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
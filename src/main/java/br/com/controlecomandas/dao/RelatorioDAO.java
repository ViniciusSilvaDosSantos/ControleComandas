package br.com.controlecomandas.dao;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import br.com.controlecomandas.database.DatabaseHelper;
import br.com.controlecomandas.model.Comanda;

import java.util.ArrayList;
import java.util.List;

public class RelatorioDAO {

    private final DatabaseHelper dbHelper;

    public RelatorioDAO(Context context) {
        this.dbHelper = new DatabaseHelper(context.getApplicationContext());
    }

    public List<Comanda> listarComandasFechadas() {
        List<Comanda> lista = new ArrayList<>();
        String sql = "SELECT "
                + DatabaseHelper.COL_COM_ID + ", "
                + DatabaseHelper.COL_COM_IDENTIFICACAO + ", "
                + DatabaseHelper.COL_COM_STATUS + ", "
                + DatabaseHelper.COL_COM_DATA_ABERTURA + ", "
                + DatabaseHelper.COL_COM_VALOR_TOTAL
                + " FROM " + DatabaseHelper.TABELA_COMANDAS
                + " WHERE " + DatabaseHelper.COL_COM_STATUS + " = ?"
                + " ORDER BY " + DatabaseHelper.COL_COM_ID + " DESC";

        String[] args = { DatabaseHelper.STATUS_FECHADA };

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(sql, args)) {
            while (cursor.moveToNext()) {
                Comanda comanda = new Comanda(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getDouble(4)
                );
                lista.add(comanda);
            }
        }
        return lista;
    }

    public double calcularFaturamentoTotal() {
        double total = 0.0;
        String sql = "SELECT COALESCE(SUM(" + DatabaseHelper.COL_COM_VALOR_TOTAL + "), 0)"
                + " FROM " + DatabaseHelper.TABELA_COMANDAS
                + " WHERE " + DatabaseHelper.COL_COM_STATUS + " = ?";

        String[] args = { DatabaseHelper.STATUS_FECHADA };

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(sql, args)) {
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
        }
        return total;
    }

    public int contarComandasFechadas() {
        int quantidade = 0;
        String sql = "SELECT COUNT(*)"
                + " FROM " + DatabaseHelper.TABELA_COMANDAS
                + " WHERE " + DatabaseHelper.COL_COM_STATUS + " = ?";

        String[] args = { DatabaseHelper.STATUS_FECHADA };

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(sql, args)) {
            if (cursor.moveToFirst()) {
                quantidade = cursor.getInt(0);
            }
        }
        return quantidade;
    }
}
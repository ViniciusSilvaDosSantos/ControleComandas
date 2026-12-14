package br.com.controlecomandas.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.lanchonete.comandas.database.DatabaseHelper;
import com.lanchonete.comandas.model.Produto;

import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    private final DatabaseHelper dbHelper;

    public ProdutoDAO(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    public long inserir(Produto produto) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nome", produto.getNome());
        values.put("categoria", produto.getCategoria());
        values.put("preco", produto.getPreco());
        values.put("ativo", 1);

        long idGerado = db.insert("produtos", null, values);
        db.close();
        return idGerado;
    }

    public int atualizar(Produto produto) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nome", produto.getNome());
        values.put("categoria", produto.getCategoria());
        values.put("preco", produto.getPreco());

        int linhasAfetadas = db.update(
                "produtos",
                values,
                "id = ?",
                new String[]{String.valueOf(produto.getId())}
        );
        db.close();
        return linhasAfetadas;
    }

    // Exclusão lógica (preserva histórico das comandas antigas)
    public int inativar(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("ativo", 0);

        int linhasAfetadas = db.update(
                "produtos",
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
        db.close();
        return linhasAfetadas;
    }

    public Produto buscarPorId(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Produto produto = null;

        Cursor cursor = db.query(
                "produtos",
                new String[]{"id", "nome", "categoria", "preco", "ativo"},
                "id = ?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        if (cursor != null && cursor.moveToFirst()) {
            produto = new Produto(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("nome")),
                    cursor.getString(cursor.getColumnIndexOrThrow("categoria")),
                    cursor.getDouble(cursor.getColumnIndexOrThrow("preco")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("ativo"))
            );
            cursor.close();
        }
        db.close();
        return produto;
    }

    public List<Produto> listarAtivos() {
        List<Produto> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                "produtos",
                new String[]{"id", "nome", "categoria", "preco", "ativo"},
                "ativo = ?",
                new String[]{"1"},
                null, null,
                "categoria ASC, nome ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Produto p = new Produto(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("nome")),
                        cursor.getString(cursor.getColumnIndexOrThrow("categoria")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("preco")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("ativo"))
                );
                lista.add(p);
            }
            cursor.close();
        }
        db.close();
        return lista;
    }
}

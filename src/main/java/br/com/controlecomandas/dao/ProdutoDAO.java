package br.com.controlecomandas.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import br.com.controlecomandas.contract.ProdutoProvider;
import br.com.controlecomandas.database.DatabaseHelper;
import br.com.controlecomandas.model.Produto;

/**
 * DAO para {@link Produto} - implementa {@link ProdutoProvider} para integração com Integrante 4.
 * <p>
 * CRUD completo de produtos do cardápio com exclusão lógica (ativo = 0).
 * </p>
 *
 * @author Integrante 2 - Módulo Cardápio (ajustado para integração)
 * @since 1.0
 */
public class ProdutoDAO implements ProdutoProvider {

    private final DatabaseHelper dbHelper;

    // Categorias padrão do sistema (alinhadas com DatabaseHelper)
    public static final String[] CATEGORIAS_PADRAO = {"Lanche", "Bebida", "Porção"};

    public ProdutoDAO(Context context) {
        this.dbHelper = new DatabaseHelper(context.getApplicationContext());
    }

    // ==================== MÉTODOS DA INTERFACE ProdutoProvider ====================

    // ==================== MÉTODOS DA INTERFACE ProdutoProvider ====================

    @Override
    public List<Produto> getProdutosAtivos() {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT " +
                DatabaseHelper.COL_PROD_ID + ", " +
                DatabaseHelper.COL_PROD_NOME + ", " +
                DatabaseHelper.COL_PROD_CATEGORIA + ", " +
                DatabaseHelper.COL_PROD_PRECO + ", " +
                DatabaseHelper.COL_PROD_ATIVO +
                " FROM " + DatabaseHelper.TABELA_PRODUTOS +
                " WHERE " + DatabaseHelper.COL_PROD_ATIVO + " = 1" +
                " ORDER BY " + DatabaseHelper.COL_PROD_CATEGORIA + ", " + DatabaseHelper.COL_PROD_NOME;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                Produto p = new Produto(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getInt(4)
                );
                lista.add(p);
            }
        }
        return lista;
    }

    /**
     * Alias para {@link #getProdutosAtivos()} - nome mais intuitivo para uso interno.
     */
    public List<Produto> listarAtivos() {
        return getProdutosAtivos();
    }

    @Override
    public Produto getProdutoById(int id) {
        String sql = "SELECT " +
                DatabaseHelper.COL_PROD_ID + ", " +
                DatabaseHelper.COL_PROD_NOME + ", " +
                DatabaseHelper.COL_PROD_CATEGORIA + ", " +
                DatabaseHelper.COL_PROD_PRECO + ", " +
                DatabaseHelper.COL_PROD_ATIVO +
                " FROM " + DatabaseHelper.TABELA_PRODUTOS +
                " WHERE " + DatabaseHelper.COL_PROD_ID + " = ? AND " + DatabaseHelper.COL_PROD_ATIVO + " = 1";

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (cursor.moveToFirst()) {
                return new Produto(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getInt(4)
                );
            }
        }
        return null;
    }

    @Override
    public boolean existsById(int id) {
        String sql = "SELECT 1 FROM " + DatabaseHelper.TABELA_PRODUTOS +
                " WHERE " + DatabaseHelper.COL_PROD_ID + " = ? AND " + DatabaseHelper.COL_PROD_ATIVO + " = 1";

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)})) {
            return cursor.moveToFirst();
        }
    }

    // ==================== CRUD PRÓPRIO ====================

    public long inserir(Produto produto) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_PROD_NOME, produto.getNome());
        values.put(DatabaseHelper.COL_PROD_CATEGORIA, produto.getCategoria());
        values.put(DatabaseHelper.COL_PROD_PRECO, produto.getPreco());
        values.put(DatabaseHelper.COL_PROD_ATIVO, produto.getAtivo());

        long id = db.insert(DatabaseHelper.TABELA_PRODUTOS, null, values);
        return id;
    }

    public int atualizar(Produto produto) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_PROD_NOME, produto.getNome());
        values.put(DatabaseHelper.COL_PROD_CATEGORIA, produto.getCategoria());
        values.put(DatabaseHelper.COL_PROD_PRECO, produto.getPreco());
        values.put(DatabaseHelper.COL_PROD_ATIVO, produto.getAtivo());

        int rows = db.update(
                DatabaseHelper.TABELA_PRODUTOS,
                values,
                DatabaseHelper.COL_PROD_ID + " = ?",
                new String[]{String.valueOf(produto.getId())}
        );
        return rows;
    }

    // Exclusão lógica (ativo = 0) - preserva histórico de itens
    public int inativar(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_PROD_ATIVO, 0);

        int rows = db.update(
                DatabaseHelper.TABELA_PRODUTOS,
                values,
                DatabaseHelper.COL_PROD_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
        return rows;
    }

    public Produto buscarPorId(int id) {
        String sql = "SELECT " +
                DatabaseHelper.COL_PROD_ID + ", " +
                DatabaseHelper.COL_PROD_NOME + ", " +
                DatabaseHelper.COL_PROD_CATEGORIA + ", " +
                DatabaseHelper.COL_PROD_PRECO + ", " +
                DatabaseHelper.COL_PROD_ATIVO +
                " FROM " + DatabaseHelper.TABELA_PRODUTOS +
                " WHERE " + DatabaseHelper.COL_PROD_ID + " = ?";

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (cursor.moveToFirst()) {
                return new Produto(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getInt(4)
                );
            }
        }
        return null;
    }

    public List<Produto> listarTodos() {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT " +
                DatabaseHelper.COL_PROD_ID + ", " +
                DatabaseHelper.COL_PROD_NOME + ", " +
                DatabaseHelper.COL_PROD_CATEGORIA + ", " +
                DatabaseHelper.COL_PROD_PRECO + ", " +
                DatabaseHelper.COL_PROD_ATIVO +
                " FROM " + DatabaseHelper.TABELA_PRODUTOS +
                " ORDER BY " + DatabaseHelper.COL_PROD_CATEGORIA + ", " + DatabaseHelper.COL_PROD_NOME;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                Produto p = new Produto(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getInt(4)
                );
                lista.add(p);
            }
        }
        return lista;
    }

    /**
     * Insere produtos base no banco se a tabela estiver vazia.
     * Deve ser chamado uma vez na inicialização do app.
     */
    public void seedProdutosBaseSeVazio() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABELA_PRODUTOS, null)) {
            if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
                // Tabela vazia, insere produtos base
                db = dbHelper.getWritableDatabase();
                db.beginTransaction();
                try {
                    inserirBase(db);
                    db.setTransactionSuccessful();
                } finally {
                    db.endTransaction();
                }
            }
        }
    }

    private void inserirBase(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        
        // Lanches
        inserirProduto(db, "X-Burger", "Lanche", 25.90);
        inserirProduto(db, "X-Bacon", "Lanche", 28.90);
        inserirProduto(db, "X-Tudo", "Lanche", 32.90);
        inserirProduto(db, "Hambúrguer Simples", "Lanche", 18.90);
        inserirProduto(db, "Cheeseburger", "Lanche", 22.90);
        
        // Bebidas
        inserirProduto(db, "Coca-Cola 350ml", "Bebida", 8.50);
        inserirProduto(db, "Guaraná 350ml", "Bebida", 7.50);
        inserirProduto(db, "Suco Natural 300ml", "Bebida", 10.00);
        inserirProduto(db, "Água Mineral 500ml", "Bebida", 4.50);
        inserirProduto(db, "Água com Gás 500ml", "Bebida", 5.00);
        inserirProduto(db, "Sprite 350ml", "Bebida", 8.00);
        inserirProduto(db, "Fanta 350ml", "Bebida", 8.00);
        
        // Porções
        inserirProduto(db, "Batata Frita Pequena", "Porção", 15.00);
        inserirProduto(db, "Batata Frita Grande", "Porção", 22.00);
        inserirProduto(db, "Onion Rings", "Porção", 18.00);
        inserirProduto(db, "Batata Frita c/ Cheddar", "Porção", 25.00);
        inserirProduto(db, "Mandioca Frita", "Porção", 18.00);
    }
    
    private void inserirProduto(SQLiteDatabase db, String nome, String categoria, double preco) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_PROD_NOME, nome);
        values.put(DatabaseHelper.COL_PROD_CATEGORIA, categoria);
        values.put(DatabaseHelper.COL_PROD_PRECO, preco);
        values.put(DatabaseHelper.COL_PROD_ATIVO, 1);
        db.insert(DatabaseHelper.TABELA_PRODUTOS, null, values);
    }

    public List<Produto> listarPorCategoria(String categoria) {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT " +
                DatabaseHelper.COL_PROD_ID + ", " +
                DatabaseHelper.COL_PROD_NOME + ", " +
                DatabaseHelper.COL_PROD_CATEGORIA + ", " +
                DatabaseHelper.COL_PROD_PRECO + ", " +
                DatabaseHelper.COL_PROD_ATIVO +
                " FROM " + DatabaseHelper.TABELA_PRODUTOS +
                " WHERE " + DatabaseHelper.COL_PROD_CATEGORIA + " = ? AND " + DatabaseHelper.COL_PROD_ATIVO + " = 1" +
                " ORDER BY " + DatabaseHelper.COL_PROD_NOME;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(sql, new String[]{categoria})) {
            while (cursor.moveToNext()) {
                Produto p = new Produto(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getInt(4)
                );
                lista.add(p);
            }
        }
        return lista;
    }
}
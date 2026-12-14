package br.com.controlecomandas.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import br.com.controlecomandas.contract.ComandaManager;
import br.com.controlecomandas.contract.ProdutoProvider;
import br.com.controlecomandas.database.DatabaseHelper;
import br.com.controlecomandas.model.ItemComanda;
import br.com.controlecomandas.model.Produto;

/**
 * Data Access Object para {@link ItemComanda}.
 * <p>
 * Isola todo SQL da camada de UI (RNF03). Recebe dependências via construtor
 * para permitir desenvolvimento isolado com stubs e testes com mocks.
 * </p>
 *
 * @author Integrante 4 - Módulo Pedidos/Itens/Fechamento
 * @since 1.0
 */
public class ItemComandaDAO {

    private final DatabaseHelper dbHelper;
    private final ProdutoProvider produtoProvider;
    private final ComandaManager comandaManager;

    /**
     * Construtor com injeção de dependências.
     *
     * @param context           Contexto da aplicação
     * @param produtoProvider   Fornecedor de dados de produto (Integrante 2 ou Stub)
     * @param comandaManager    Gerenciador de comanda (Integrante 3 ou Stub)
     */
    public ItemComandaDAO(Context context,
                          ProdutoProvider produtoProvider,
                          ComandaManager comandaManager) {
        this.dbHelper = new DatabaseHelper(context.getApplicationContext());
        this.produtoProvider = produtoProvider;
        this.comandaManager = comandaManager;
    }

    // ==================== INSERIR (RF04) ====================

    /**
     * Insere um novo item na comanda.
     * <p>
     * <b>Regra de negócio (RNF04):</b> Grava o {@code precoUnitario} do produto
     * <b>no momento do pedido</b> para que reajustes no cardápio não alterem comandas antigas.
     * </p>
     *
     * @param item Item a ser inserido (id = 0, precoUnitario será preenchido aqui)
     * @return ID do item inserido, ou -1 se erro
     */
    public long inserir(ItemComanda item) {
        // 1. Validações (RNF04)
        if (item.getQuantidade() <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }
        if (!produtoProvider.existsById(item.getIdProduto())) {
            throw new IllegalArgumentException("Produto inválido ou inativo (id=" + item.getIdProduto() + ")");
        }

        // 2. Busca preço ATUAL do produto e grava no item (RNF04)
        Produto produto = produtoProvider.getProdutoById(item.getIdProduto());
        if (produto == null) {
            throw new IllegalStateException("Produto não encontrado: " + item.getIdProduto());
        }
        item.setPrecoUnitario(produto.getPreco());
        // Preenche campos transientes para UI imediata
        item.setNomeProduto(produto.getNome());
        item.setCategoriaProduto(produto.getCategoria());

        // 3. Garante que o produto exista no banco real (FK constraint)
        garantirProdutoNoBanco(produto);

        // 4. Insere no banco
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_ITEM_ID_COMANDA, item.getIdComanda());
        values.put(DatabaseHelper.COL_ITEM_ID_PRODUTO, item.getIdProduto());
        values.put(DatabaseHelper.COL_ITEM_QUANTIDADE, item.getQuantidade());
        values.put(DatabaseHelper.COL_ITEM_PRECO_UNITARIO, item.getPrecoUnitario());
        values.put(DatabaseHelper.COL_ITEM_OBSERVACAO, item.getObservacao());

        long newId = db.insert(DatabaseHelper.TABELA_ITENS, null, values);

        if (newId > 0) {
            item.setId((int) newId);
            // 4. Recalcula total da comanda pai automaticamente (RF06)
            recalcularETotalizarComanda(item.getIdComanda());
        }
        return newId;
    }

    /**
     * Garante que o produto exista no banco real (tabela produtos).
     * Se não existir, insere a partir do provider.
     */
    private void garantirProdutoNoBanco(Produto produto) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String sql = "SELECT 1 FROM " + DatabaseHelper.TABELA_PRODUTOS + " WHERE " + DatabaseHelper.COL_PROD_ID + " = ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(produto.getId())})) {
            if (!cursor.moveToFirst()) {
                // Produto não existe no banco real, insere
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COL_PROD_ID, produto.getId());
                values.put(DatabaseHelper.COL_PROD_NOME, produto.getNome());
                values.put(DatabaseHelper.COL_PROD_CATEGORIA, produto.getCategoria());
                values.put(DatabaseHelper.COL_PROD_PRECO, produto.getPreco());
                values.put(DatabaseHelper.COL_PROD_ATIVO, produto.getAtivo());
                db.insert(DatabaseHelper.TABELA_PRODUTOS, null, values);
            }
        }
    }

    // ==================== LISTAR POR COMANDA ====================

    /**
     * Lista todos os itens de uma comanda, enriquecendo com dados do produto (nome, categoria).
     *
     * @param idComanda ID da comanda
     * @return Lista não nula (pode ser vazia)
     */
    public List<ItemComanda> listarPorComanda(int idComanda) {
        List<ItemComanda> lista = new ArrayList<>();
        String sql = "SELECT " +
                DatabaseHelper.COL_ITEM_ID + ", " +
                DatabaseHelper.COL_ITEM_ID_COMANDA + ", " +
                DatabaseHelper.COL_ITEM_ID_PRODUTO + ", " +
                DatabaseHelper.COL_ITEM_QUANTIDADE + ", " +
                DatabaseHelper.COL_ITEM_PRECO_UNITARIO + ", " +
                DatabaseHelper.COL_ITEM_OBSERVACAO +
                " FROM " + DatabaseHelper.TABELA_ITENS +
                " WHERE " + DatabaseHelper.COL_ITEM_ID_COMANDA + " = ?" +
                " ORDER BY " + DatabaseHelper.COL_ITEM_ID + " ASC";

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(idComanda)})) {
            while (cursor.moveToNext()) {
                ItemComanda item = new ItemComanda(
                        cursor.getInt(0),   // id
                        cursor.getInt(1),   // id_comanda
                        cursor.getInt(2),   // id_produto
                        cursor.getInt(3),   // quantidade
                        cursor.getDouble(4),// preco_unitario
                        cursor.getString(5) // observacao
                );
                // Enriquece com dados do produto para UI
                Produto p = produtoProvider.getProdutoById(item.getIdProduto());
                if (p != null) {
                    item.setNomeProduto(p.getNome());
                    item.setCategoriaProduto(p.getCategoria());
                } else {
                    item.setNomeProduto("Produto #" + item.getIdProduto() + " (removido)");
                    item.setCategoriaProduto("—");
                }
                lista.add(item);
            }
        }
        return lista;
    }

    // ==================== ATUALIZAR QUANTIDADE (RF05) ====================

    /**
     * Atualiza a quantidade de um item (incremento/decremento via botões +/-).
     * <p>
     * Dispara recálculo automático do total da comanda (RF06).
     * </p>
     *
     * @param idItem     ID do item
     * @param novaQuant  Nova quantidade (deve ser > 0)
     * @return {@code true} se atualizou, {@code false} se item não encontrado
     */
    public boolean atualizarQuantidade(int idItem, int novaQuant) {
        if (novaQuant <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_ITEM_QUANTIDADE, novaQuant);

        int rows = db.update(
                DatabaseHelper.TABELA_ITENS,
                values,
                DatabaseHelper.COL_ITEM_ID + " = ?",
                new String[]{String.valueOf(idItem)}
        );

        if (rows > 0) {
            // Busca idComanda para recalcular total
            int idComanda = buscarIdComandaPorItem(idItem);
            if (idComanda > 0) {
                recalcularETotalizarComanda(idComanda);
            }
            return true;
        }
        return false;
    }

    // ==================== REMOVER ITEM (RF05) ====================

    /**
     * Remove um item da comanda.
     * <p>
     * Dispara recálculo automático do total da comanda (RF06).
     * </p>
     *
     * @param idItem ID do item a remover
     * @return {@code true} se removeu, {@code false} se não encontrado
     */
    public boolean remover(int idItem) {
        int idComanda = buscarIdComandaPorItem(idItem);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(
                DatabaseHelper.TABELA_ITENS,
                DatabaseHelper.COL_ITEM_ID + " = ?",
                new String[]{String.valueOf(idItem)}
        );

        if (rows > 0 && idComanda > 0) {
            recalcularETotalizarComanda(idComanda);
            return true;
        }
        return false;
    }

    // ==================== CALCULAR TOTAL COMANDA (RF06) ====================

    /**
     * Calcula o valor total de uma comanda (soma dos subtotais dos itens).
     *
     * @param idComanda ID da comanda
     * @return Total calculado (0 se sem itens)
     */
    public double calcularTotalComanda(int idComanda) {
        String sql = "SELECT COALESCE(SUM(" + DatabaseHelper.COL_ITEM_QUANTIDADE + " * "
                + DatabaseHelper.COL_ITEM_PRECO_UNITARIO + "), 0) "
                + "FROM " + DatabaseHelper.TABELA_ITENS
                + " WHERE " + DatabaseHelper.COL_ITEM_ID_COMANDA + " = ?";

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(idComanda)})) {
            if (cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
        }
        return 0.0;
    }

    // Recalcula total e notifica ComandaManager (RF06)
    private void recalcularETotalizarComanda(int idComanda) {
        double total = calcularTotalComanda(idComanda);
        comandaManager.atualizarValorTotalComanda(idComanda, total);
    }

    // ==================== HELPERS ====================

    private int buscarIdComandaPorItem(int idItem) {
        String sql = "SELECT " + DatabaseHelper.COL_ITEM_ID_COMANDA
                + " FROM " + DatabaseHelper.TABELA_ITENS
                + " WHERE " + DatabaseHelper.COL_ITEM_ID + " = ?";
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(idItem)})) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return -1;
    }

    // ==================== FECHAR COMANDA (RF07) ====================

    /**
     * Verifica se a comanda pode ser fechada (tem itens, está aberta).
     *
     * @param idComanda ID da comanda
     * @return {@code true} se pode fechar
     */
    public boolean podeFecharComanda(int idComanda) {
        return comandaManager.isComandaAberta(idComanda)
                && !listarPorComanda(idComanda).isEmpty();
    }
}
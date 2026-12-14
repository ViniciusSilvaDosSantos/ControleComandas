package br.com.controlecomandas.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "lanchonete_comandas.db";
    public static final int DATABASE_VERSION = 1;

    // Constantes de status
    public static final String STATUS_ABERTA = "ABERTA";
    public static final String STATUS_FECHADA = "FECHADA";

    // Tabela produtos
    public static final String TABELA_PRODUTOS = "produtos";
    public static final String COL_PROD_ID = "id";
    public static final String COL_PROD_NOME = "nome";
    public static final String COL_PROD_CATEGORIA = "categoria";
    public static final String COL_PROD_PRECO = "preco";
    public static final String COL_PROD_ATIVO = "ativo";

    // Tabela comandas
    public static final String TABELA_COMANDAS = "comandas";
    public static final String COL_COM_ID = "id";
    public static final String COL_COM_IDENTIFICACAO = "identificacao";
    public static final String COL_COM_STATUS = "status";
    public static final String COL_COM_DATA_ABERTURA = "data_abertura";
    public static final String COL_COM_VALOR_TOTAL = "valor_total";

    // Tabela itens_comanda
    public static final String TABELA_ITENS = "itens_comanda";
    public static final String COL_ITEM_ID = "id";
    public static final String COL_ITEM_ID_COMANDA = "id_comanda";
    public static final String COL_ITEM_ID_PRODUTO = "id_produto";
    public static final String COL_ITEM_QUANTIDADE = "quantidade";
    public static final String COL_ITEM_PRECO_UNITARIO = "preco_unitario";
    public static final String COL_ITEM_OBSERVACAO = "observacao";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Ativa PRAGMA foreign_keys = ON de forma nativa no Android
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sqlProdutos = "CREATE TABLE " + TABELA_PRODUTOS + " ("
                + COL_PROD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_PROD_NOME + " TEXT NOT NULL, "
                + COL_PROD_CATEGORIA + " TEXT NOT NULL, "
                + COL_PROD_PRECO + " REAL NOT NULL CHECK(" + COL_PROD_PRECO + " > 0), "
                + COL_PROD_ATIVO + " INTEGER NOT NULL DEFAULT 1"
                + ");";

        String sqlComandas = "CREATE TABLE " + TABELA_COMANDAS + " ("
                + COL_COM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_COM_IDENTIFICACAO + " TEXT NOT NULL, "
                + COL_COM_STATUS + " TEXT NOT NULL DEFAULT '" + STATUS_ABERTA + "', "
                + COL_COM_DATA_ABERTURA + " TEXT NOT NULL, "
                + COL_COM_VALOR_TOTAL + " REAL NOT NULL DEFAULT 0.0"
                + ");";

        String sqlItens = "CREATE TABLE " + TABELA_ITENS + " ("
                + COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ITEM_ID_COMANDA + " INTEGER NOT NULL, "
                + COL_ITEM_ID_PRODUTO + " INTEGER NOT NULL, "
                + COL_ITEM_QUANTIDADE + " INTEGER NOT NULL CHECK(" + COL_ITEM_QUANTIDADE + " > 0), "
                + COL_ITEM_PRECO_UNITARIO + " REAL NOT NULL, "
                + COL_ITEM_OBSERVACAO + " TEXT, "
                + "FOREIGN KEY(" + COL_ITEM_ID_COMANDA + ") REFERENCES "
                + TABELA_COMANDAS + "(" + COL_COM_ID + ") ON DELETE CASCADE, "
                + "FOREIGN KEY(" + COL_ITEM_ID_PRODUTO + ") REFERENCES "
                + TABELA_PRODUTOS + "(" + COL_PROD_ID + ")"
                + ");";

        db.execSQL(sqlProdutos);
        db.execSQL(sqlComandas);
        db.execSQL(sqlItens);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_ITENS);
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_COMANDAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_PRODUTOS);
        onCreate(db);
    }
}
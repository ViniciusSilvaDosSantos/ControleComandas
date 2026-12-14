package br.com.controlecomandas.model;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Modelo de Produto (Item do Cardápio).
 * <p>
 * Implementa {@link Parcelable} para passagem via Intent entre Activities.
 * Implementado conforme contrato {@link br.com.controlecomandas.contract.ProdutoProvider}.
 * </p>
 *
 * @author Integrante 2 - Módulo Cardápio (ajustado para integração)
 * @since 1.0
 */
public class Produto implements Parcelable {

    private int id;
    private String nome;
    private String categoria;
    private double preco;
    private int ativo; // 1 = ativo, 0 = inativo (exclusão lógica)

    // Construtor vazio
    public Produto() {}

    // Construtor completo
    public Produto(int id, String nome, String categoria, double preco, int ativo) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.preco = preco;
        this.ativo = ativo;
    }

    // Construtor para uso geral (ativo = 1 por padrão)
    public Produto(int id, String nome, String categoria, double preco) {
        this(id, nome, categoria, preco, 1);
    }

    // Construtor sem ID (para inserção nova)
    public Produto(String nome, String categoria, double preco, int ativo) {
        this(0, nome, categoria, preco, ativo);
    }

    public Produto(String nome, String categoria, double preco) {
        this(0, nome, categoria, preco, 1);
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }

    public int getAtivo() { return ativo; }
    public void setAtivo(int ativo) { this.ativo = ativo; }

    public boolean isAtivo() { return ativo == 1; }

    // ==================== PARCELABLE ====================

    @Override
    public int describeContents() { return 0; }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(nome);
        dest.writeString(categoria);
        dest.writeDouble(preco);
        dest.writeInt(ativo);
    }

    public static final Creator<Produto> CREATOR = new Creator<Produto>() {
        @Override
        public Produto createFromParcel(Parcel in) { return new Produto(in); }
        @Override
        public Produto[] newArray(int size) { return new Produto[size]; }
    };

    private Produto(Parcel in) {
        id = in.readInt();
        nome = in.readString();
        categoria = in.readString();
        preco = in.readDouble();
        ativo = in.readInt();
    }

    @Override
    public String toString() {
        return nome + " - R$ " + String.format("%.2f", preco);
    }
}
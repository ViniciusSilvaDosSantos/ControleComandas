package br.com.controlecomandas.model;


public class Produto {
    private int id;
    private String nome;
    private String categoria;
    private double preco;
    private int ativo; // 1 = ativo, 0 = inativo

    public Produto() {
    }

    public Produto(String nome, String categoria, double preco, int ativo) {
        this.nome = nome;
        this.categoria = categoria;
        this.preco = preco;
        this.ativo = ativo;
    }

    public Produto(int id, String nome, String categoria, double preco, int ativo) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.preco = preco;
        this.ativo = ativo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public int getAtivo() {
        return ativo;
    }

    public void setAtivo(int ativo) {
        this.ativo = ativo;
    }

    // Útil caso o Integrante 4 jogue uma List<Produto> direto em um Spinner
    @Override
    public String toString() {
        return String.format("%s - R$ %.2f", nome, preco);
    }
}

package br.com.controlecomandas.model;

public class Comanda {

    private int id;
    private String identificacao;
    private String status;
    private String dataAbertura;
    private double valorTotal;

    public Comanda() {
    }

    public Comanda(int id, String identificacao, String status, String dataAbertura, double valorTotal) {
        this.id = id;
        this.identificacao = identificacao;
        this.status = status;
        this.dataAbertura = dataAbertura;
        this.valorTotal = valorTotal;
    }

    public Comanda(String identificacao, String status, String dataAbertura, double valorTotal) {
        this.identificacao = identificacao;
        this.status = status;
        this.dataAbertura = dataAbertura;
        this.valorTotal = valorTotal;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public void setIdentificacao(String identificacao) {
        this.identificacao = identificacao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDataAbertura() {
        return dataAbertura;
    }

    public void setDataAbertura(String dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public boolean isAberta() {
        return "ABERTA".equalsIgnoreCase(this.status);
    }
}
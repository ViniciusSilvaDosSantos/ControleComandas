package br.com.controlecomandas.model;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Modelo de Item de Comanda (entidade associativa Comanda x Produto).
 * <p>
 * Correspondente à tabela {@code itens_comanda} no SQLite.
 * Campos {@code nomeProduto} e {@code categoriaProduto} são <b>transientes</b>
 * (não persistem no banco) — preenchidos via {@link br.com.controlecomandas.contract.ProdutoProvider}
 * para exibição no RecyclerView.
 * </p>
 *
 * @author Integrante 4 - Módulo Pedidos/Itens/Fechamento
 * @since 1.0
 */
public class ItemComanda implements Parcelable {

    private int id;
    private int idComanda;
    private int idProduto;
    private int quantidade;
    private double precoUnitario;   // Preço NO MOMENTO DO PEDIDO (RNF04) — não muda se produto reajustar
    private String observacao;

    // Campos transientes para UI (não vão pro banco)
    private transient String nomeProduto;
    private transient String categoriaProduto;

    // Construtores
    public ItemComanda() {}

    public ItemComanda(int id, int idComanda, int idProduto, int quantidade,
                       double precoUnitario, String observacao) {
        this.id = id;
        this.idComanda = idComanda;
        this.idProduto = idProduto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.observacao = observacao;
    }

    // Construtor para inserção nova (id = 0, preço vem do ProdutoProvider no DAO)
    public ItemComanda(int idComanda, int idProduto, int quantidade,
                       double precoUnitario, String observacao) {
        this(0, idComanda, idProduto, quantidade, precoUnitario, observacao);
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdComanda() { return idComanda; }
    public void setIdComanda(int idComanda) { this.idComanda = idComanda; }

    public int getIdProduto() { return idProduto; }
    public void setIdProduto(int idProduto) { this.idProduto = idProduto; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public double getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(double precoUnitario) { this.precoUnitario = precoUnitario; }

    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }

    // Campos transientes (UI)
    public String getNomeProduto() { return nomeProduto; }
    public void setNomeProduto(String nomeProduto) { this.nomeProduto = nomeProduto; }

    public String getCategoriaProduto() { return categoriaProduto; }
    public void setCategoriaProduto(String categoriaProduto) { this.categoriaProduto = categoriaProduto; }

    // Métodos de negócio
    /**
     * Subtotal deste item = quantidade × preço unitário (RNF04).
     */
    public double getSubtotal() {
        return quantidade * precoUnitario;
    }

    /**
     * Verifica se o item tem observação não vazia.
     */
    public boolean hasObservacao() {
        return observacao != null && !observacao.trim().isEmpty();
    }

    // Parcelable implementation
    @Override
    public int describeContents() { return 0; }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeInt(idComanda);
        dest.writeInt(idProduto);
        dest.writeInt(quantidade);
        dest.writeDouble(precoUnitario);
        dest.writeString(observacao);
        // Campos transientes NÃO são serializados
    }

    public static final Creator<ItemComanda> CREATOR = new Creator<ItemComanda>() {
        @Override
        public ItemComanda createFromParcel(Parcel in) { return new ItemComanda(in); }
        @Override
        public ItemComanda[] newArray(int size) { return new ItemComanda[size]; }
    };

    private ItemComanda(Parcel in) {
        id = in.readInt();
        idComanda = in.readInt();
        idProduto = in.readInt();
        quantidade = in.readInt();
        precoUnitario = in.readDouble();
        observacao = in.readString();
    }

    @Override
    public String toString() {
        return (nomeProduto != null ? nomeProduto : "Produto #" + idProduto)
                + " x" + quantidade
                + " = R$ " + String.format("%.2f", getSubtotal());
    }
}
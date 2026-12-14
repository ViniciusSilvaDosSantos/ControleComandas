package br.com.controlecomandas.contract;

import br.com.controlecomandas.model.Produto;
import java.util.List;

/**
 * Contrato para acesso a dados de Produto (Cardápio).
 * <p>
 * Implementação real deve ser fornecida pelo Integrante 2 ({@code ProdutoDAO}).
 * Para desenvolvimento isolado, use {@link br.com.controlecomandas.stub.StubProviders#produtoProvider()}.
 * </p>
 *
 * @author Integrante 4 - Módulo Pedidos/Itens/Fechamento
 * @since 1.0
 */
public interface ProdutoProvider {

    /**
     * Retorna todos os produtos ativos (ativo = 1) para popular Spinner no dialog de adição de item.
     *
     * @return Lista não nula de produtos ativos (pode ser vazia)
     */
    List<Produto> getProdutosAtivos();

    /**
     * Busca um produto pelo ID.
     *
     * @param id ID do produto
     * @return Produto encontrado ou {@code null} se não existir ou estiver inativo
     */
    Produto getProdutoById(int id);

    /**
     * Verifica se um produto existe e está ativo.
     *
     * @param id ID do produto
     * @return {@code true} se existe e ativo, {@code false} caso contrário
     */
    boolean existsById(int id);
}
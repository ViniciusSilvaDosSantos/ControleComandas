package br.com.controlecomandas.contract;

import br.com.controlecomandas.model.Comanda;

/**
 * Contrato para gerenciamento do ciclo de vida da Comanda.
 * <p>
 * Implementação real deve ser fornecida pelo Integrante 3 ({@code ComandaDAO}).
 * Para desenvolvimento isolado, use {@link br.com.controlecomandas.stub.StubProviders#comandaManager()}.
 * </p>
 *
 * @author Integrante 4 - Módulo Pedidos/Itens/Fechamento
 * @since 1.0
 */
public interface ComandaManager {

    /**
     * Busca uma comanda pelo ID.
     *
     * @param id ID da comanda
     * @return Comanda encontrada ou {@code null} se não existir
     */
    Comanda getComandaById(int id);

    /**
     * Atualiza o valor total da comanda no banco de dados.
     * <p>
     * Chamado automaticamente pelo {@code ItemComandaDAO} após inserir/alterar/remover itens (RF06).
     * </p>
     *
     * @param idComanda ID da comanda
     * @param novoTotal Novo valor total calculado (soma dos subtotais dos itens)
     */
    void atualizarValorTotalComanda(int idComanda, double novoTotal);

    /**
     * Fecha a comanda: muda status para {@code FECHADA} e bloqueia edições futuras (RF07).
     *
     * @param idComanda ID da comanda a ser fechada
     */
    void fecharComanda(int idComanda);

    /**
     * Verifica se a comanda está aberta (editável).
     *
     * @param idComanda ID da comanda
     * @return {@code true} se status = ABERTA, {@code false} se FECHADA ou não existir
     */
    boolean isComandaAberta(int idComanda);
}
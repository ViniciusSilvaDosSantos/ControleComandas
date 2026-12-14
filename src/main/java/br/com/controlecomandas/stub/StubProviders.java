package br.com.controlecomandas.stub;

import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import br.com.controlecomandas.contract.ComandaManager;
import br.com.controlecomandas.contract.ProdutoProvider;
import br.com.controlecomandas.model.Comanda;
import br.com.controlecomandas.model.Produto;

/**
 * Providers MOCK para desenvolvimento/teste do Integrante 4 SEM depender dos outros integrantes.
 * <p>
 * <b>USO TEMPORÁRIO:</b> Substitua por implementações reais ({@code ProdutoDAO}, {@code ComandaDAO})
 * quando os Integrantes 2 e 3 entregarem seus módulos.
 * </p>
 * <p>
 * Na {@code DetalheComandaActivity}, troque:
 * <pre>
 * // HOJE (stub)
 * ItemComandaDAO dao = new ItemComandaDAO(this,
 *         StubProviders.produtoProvider(),
 *         StubProviders.comandaManager());
 *
 * // DEPOIS (real)
 * ItemComandaDAO dao = new ItemComandaDAO(this,
 *         new ProdutoDAO(this),
 *         new ComandaDAO(this));
 * </pre>
 * </p>
 *
 * @author Integrante 4 - Módulo Pedidos/Itens/Fechamento
 * @since 1.0
 */
public final class StubProviders {

    private StubProviders() {}

    // ==================== PRODUTO PROVIDER (Stub) ====================

    public static ProdutoProvider produtoProvider() {
        return new ProdutoProvider() {
            private final List<Produto> produtos = new ArrayList<>(Arrays.asList(
                    // Lanches
                    new Produto(1, "X-Burger", "Lanche", 25.90),
                    new Produto(2, "X-Bacon", "Lanche", 28.90),
                    new Produto(3, "X-Tudo", "Lanche", 32.90),
                    new Produto(10, "Hambúrguer Simples", "Lanche", 18.90),
                    new Produto(11, "Cheeseburger", "Lanche", 22.90),
                    // Bebidas
                    new Produto(4, "Coca-Cola 350ml", "Bebida", 8.50),
                    new Produto(5, "Guaraná 350ml", "Bebida", 7.50),
                    new Produto(6, "Suco Natural 300ml", "Bebida", 10.00),
                    new Produto(12, "Água Mineral 500ml", "Bebida", 4.50),
                    new Produto(13, "Água com Gás 500ml", "Bebida", 5.00),
                    new Produto(14, "Sprite 350ml", "Bebida", 8.00),
                    new Produto(15, "Fanta 350ml", "Bebida", 8.00),
                    // Porções
                    new Produto(7, "Batata Frita Pequena", "Porção", 15.00),
                    new Produto(8, "Batata Frita Grande", "Porção", 22.00),
                    new Produto(9, "Onion Rings", "Porção", 18.00),
                    new Produto(16, "Batata Frita c/ Cheddar", "Porção", 25.00),
                    new Produto(17, "Mandioca Frita", "Porção", 18.00)
            ));

            @Override
            public List<Produto> getProdutosAtivos() {
                List<Produto> ativos = new ArrayList<>();
                for (Produto p : produtos) {
                    if (p.isAtivo()) ativos.add(p);
                }
                return ativos;
            }

            @Override
            public Produto getProdutoById(int id) {
                for (Produto p : produtos) {
                    if (p.getId() == id) return p;
                }
                return null;
            }

            @Override
            public boolean existsById(int id) {
                return getProdutoById(id) != null;
            }
        };
    }

    // ==================== COMANDA MANAGER (Stub) ====================

    public static ComandaManager comandaManager() {
        return new ComandaManager() {
            // Simula uma comanda aberta em memória
            private final Comanda comandaAberta = new Comanda(
                    1, "Mesa 05", Comanda.STATUS_ABERTA, "13/12/2026 19:30", 0.0
            );
            private final AtomicInteger totalAtualizado = new AtomicInteger(0);

            @Override
            public Comanda getComandaById(int id) {
                if (id == comandaAberta.getId()) {
                    // Retorna cópia com valor total atualizado
                    Comanda c = new Comanda(
                            comandaAberta.getId(),
                            comandaAberta.getIdentificacao(),
                            comandaAberta.getStatus(),
                            comandaAberta.getDataAbertura(),
                            totalAtualizado.get() // valor total simulado
                    );
                    return c;
                }
                return null;
            }

            @Override
            public void atualizarValorTotalComanda(int idComanda, double novoTotal) {
                if (idComanda == comandaAberta.getId()) {
                    totalAtualizado.set((int) (novoTotal * 100)); // centavos p/ precisão
                    Log.d("STUB_ComandaManager", "Comanda " + idComanda + " total atualizado: R$ "
                            + String.format("%.2f", novoTotal));
                }
            }

            @Override
            public void fecharComanda(int idComanda) {
                if (idComanda == comandaAberta.getId()) {
                    comandaAberta.setStatus(Comanda.STATUS_FECHADA);
                    Log.d("STUB_ComandaManager", "Comanda " + idComanda + " FECHADA. Total final: R$ "
                            + String.format("%.2f", totalAtualizado.get() / 100.0));
                }
            }

            @Override
            public boolean isComandaAberta(int idComanda) {
                return idComanda == comandaAberta.getId()
                        && Comanda.STATUS_ABERTA.equals(comandaAberta.getStatus());
            }
        };
    }
}
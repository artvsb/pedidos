package br.com.pedidos.application;

import br.com.pedidos.domain.ItemPedido;
import br.com.pedidos.domain.Pedido;

import java.util.List;

/**
 * Caso de uso responsável por validar a entrada, construir o agregado Pedido e persistir via Pedidos.
 */
public class CriarPedidoService implements CriarPedido {

    private final Pedidos pedidos;

    public CriarPedidoService(Pedidos pedidos) {
        if (pedidos == null) {
            throw new IllegalArgumentException("Repositório de pedidos não pode ser nulo.");
        }
        this.pedidos = pedidos;
    }

    @Override
    public Pedido executar(String clienteId, List<ItemPedido> itens) {
        if (itens == null || itens.isEmpty()) {
            throw new PedidoSemItensException("Lista de itens não pode ser nula ou vazia.");
        }

        Pedido pedido = Pedido.novo(clienteId);
        for (ItemPedido item : itens) {
            pedido = pedido.adicionarItem(item);
        }

        return pedidos.salvar(pedido);
    }
}

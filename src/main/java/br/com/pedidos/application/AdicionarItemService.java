package br.com.pedidos.application;

import br.com.pedidos.domain.ItemPedido;
import br.com.pedidos.domain.Pedido;

import java.util.UUID;

/**
 * Caso de uso responsável por buscar um pedido, adicionar um item via domínio e persistir.
 */
public class AdicionarItemService implements AdicionarItem {

    private final Pedidos pedidos;

    public AdicionarItemService(Pedidos pedidos) {
        if (pedidos == null) {
            throw new IllegalArgumentException("Repositório de pedidos não pode ser nulo.");
        }
        this.pedidos = pedidos;
    }

    @Override
    public Pedido executar(UUID pedidoId, ItemPedido item) {
        if (pedidoId == null) {
            throw new IllegalArgumentException("Identificador do pedido não pode ser nulo.");
        }
        if (item == null) {
            throw new IllegalArgumentException("Item do pedido não pode ser nulo.");
        }

        Pedido pedido = pedidos.buscarPorId(pedidoId)
                .orElseThrow(() -> new PedidoNaoEncontradoException(pedidoId));

        Pedido atualizado = pedido.adicionarItem(item);
        return pedidos.salvar(atualizado);
    }
}

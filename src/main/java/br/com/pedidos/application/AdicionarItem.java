package br.com.pedidos.application;

import br.com.pedidos.domain.ItemPedido;
import br.com.pedidos.domain.Pedido;

import java.util.UUID;

/**
 * Port de entrada para adicionar um item a um pedido existente.
 */
public interface AdicionarItem {

    Pedido executar(UUID pedidoId, ItemPedido item);
}

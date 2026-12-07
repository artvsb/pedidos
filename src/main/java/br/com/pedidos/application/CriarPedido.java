package br.com.pedidos.application;

import br.com.pedidos.domain.ItemPedido;
import br.com.pedidos.domain.Pedido;

import java.util.List;

/**
 * Port de entrada para criação de um novo pedido a partir de um cliente e seus itens.
 */
public interface CriarPedido {

    Pedido executar(String clienteId, List<ItemPedido> itens);
}

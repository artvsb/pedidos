package br.com.pedidos.application;

import java.util.UUID;

/**
 * Exceção lançada quando um pedido não é encontrado pelo seu identificador.
 */
public class PedidoNaoEncontradoException extends RuntimeException {

    public PedidoNaoEncontradoException(UUID pedidoId) {
        super("Pedido não encontrado: " + pedidoId);
    }
}

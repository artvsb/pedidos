package br.com.pedidos.application;

/**
 * Exceção lançada quando se tenta criar um pedido sem itens.
 */
public class PedidoSemItensException extends IllegalArgumentException {

    public PedidoSemItensException(String message) {
        super(message);
    }
}

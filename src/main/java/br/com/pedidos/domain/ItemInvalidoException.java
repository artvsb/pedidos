package br.com.pedidos.domain;

/**
 * Exceção lançada quando um item de pedido viola invariantes do domínio.
 */
public class ItemInvalidoException extends IllegalArgumentException {

    public ItemInvalidoException(String message) {
        super(message);
    }
}

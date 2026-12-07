package br.com.pedidos.domain;

import java.math.BigDecimal;

/**
 * Representa um item pertencente a um pedido, garantindo quantidade e preço unitário positivos.
 */
public record ItemPedido(String produtoId, int quantidade, BigDecimal precoUnitario) {

    public ItemPedido {
        if (produtoId == null || produtoId.isBlank()) {
            throw new ItemInvalidoException("Identificador do produto não pode ser nulo ou em branco.");
        }
        if (quantidade <= 0) {
            throw new ItemInvalidoException("Quantidade do item deve ser maior que zero.");
        }
        if (precoUnitario == null || precoUnitario.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ItemInvalidoException("Preço unitário deve ser maior que zero.");
        }
    }

    /**
     * Calcula o subtotal derivado do item (preço unitário multiplicado pela quantidade).
     */
    public BigDecimal subtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}

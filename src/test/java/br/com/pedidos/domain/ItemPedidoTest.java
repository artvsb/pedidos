package br.com.pedidos.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ItemPedidoTest {

    @Test
    void deveCriarItemValidoECalcularSubtotal() {
        ItemPedido item = new ItemPedido("CAFE-500", 2, new BigDecimal("18.90"));

        assertEquals("CAFE-500", item.produtoId());
        assertEquals(2, item.quantidade());
        assertEquals(0, new BigDecimal("18.90").compareTo(item.precoUnitario()));
        assertEquals(0, new BigDecimal("37.80").compareTo(item.subtotal()));
    }

    @Test
    void deveRecusarQuantidadeZero() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ItemPedido("CAFE-500", 0, new BigDecimal("18.90"))
        );
    }

    @Test
    void deveRecusarQuantidadeNegativa() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ItemPedido("CAFE-500", -1, new BigDecimal("18.90"))
        );
    }

    @Test
    void deveRecusarPrecoNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ItemPedido("CAFE-500", 1, null)
        );
    }

    @Test
    void deveRecusarPrecoZero() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ItemPedido("CAFE-500", 1, new BigDecimal("0.00"))
        );
    }

    @Test
    void deveRecusarPrecoNegativo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ItemPedido("CAFE-500", 1, new BigDecimal("-10.00"))
        );
    }

    @Test
    void deveRecusarProdutoIdNuloOuEmBranco() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ItemPedido(null, 1, new BigDecimal("18.90"))
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new ItemPedido("   ", 1, new BigDecimal("18.90"))
        );
    }
}

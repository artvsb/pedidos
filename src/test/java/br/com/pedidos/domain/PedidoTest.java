package br.com.pedidos.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PedidoTest {

    @Test
    void deveCriarPedidoNovoAbertoEVazioComUuid() {
        Pedido pedido = Pedido.novo("c-1");

        assertNotNull(pedido.id());
        assertEquals("c-1", pedido.clienteId());
        assertEquals(StatusPedido.ABERTO, pedido.status());
        assertTrue(pedido.itens().isEmpty());
        assertEquals(0, BigDecimal.ZERO.compareTo(pedido.total()));
    }

    @Test
    void deveRecusarCriacaoDePedidoNovoQuandoClienteIdForNuloOuEmBranco() {
        assertThrows(IllegalArgumentException.class, () -> Pedido.novo(null));
        assertThrows(IllegalArgumentException.class, () -> Pedido.novo("   "));
    }

    @Test
    void deveAdicionarItemDevolvendoNovoPedidoSemAlterarOriginalNoCenarioDaAula() {
        Pedido rascunho = Pedido.novo("c-1");
        ItemPedido cafe = new ItemPedido("CAFE-500", 2, new BigDecimal("18.90"));

        Pedido atualizado = rascunho.adicionarItem(cafe);

        assertNotSame(rascunho, atualizado);
        assertTrue(rascunho.itens().isEmpty());
        assertEquals(0, BigDecimal.ZERO.compareTo(rascunho.total()));

        assertEquals(1, atualizado.itens().size());
        assertEquals(cafe, atualizado.itens().getFirst());
        assertEquals(StatusPedido.ABERTO, atualizado.status());
        assertEquals(0, new BigDecimal("37.80").compareTo(atualizado.total()));
    }

    @Test
    void deveCalcularTotalExatoComMultiplosItens() {
        Pedido pedido = Pedido.novo("c-1")
                .adicionarItem(new ItemPedido("CAFE-500", 2, new BigDecimal("18.90")))
                .adicionarItem(new ItemPedido("FILTRO-100", 3, new BigDecimal("4.25")));

        assertEquals(2, pedido.itens().size());
        assertEquals(0, new BigDecimal("50.55").compareTo(pedido.total()));
    }

    @Test
    void deveRecusarAdicaoDeItemNulo() {
        Pedido pedido = Pedido.novo("c-1");

        assertThrows(IllegalArgumentException.class, () -> pedido.adicionarItem(null));
    }

    @Test
    void deveRecusarAdicaoDeItemEmPedidoPagoOuCancelado() {
        ItemPedido cafe = new ItemPedido("CAFE-500", 2, new BigDecimal("18.90"));
        Pedido pago = Pedido.novo("c-1").adicionarItem(cafe).pagar();
        Pedido cancelado = Pedido.novo("c-1").adicionarItem(cafe).cancelar();

        ItemPedido outro = new ItemPedido("ACUCAR-1KG", 1, new BigDecimal("5.50"));

        assertThrows(IllegalStateException.class, () -> pago.adicionarItem(outro));
        assertThrows(IllegalStateException.class, () -> cancelado.adicionarItem(outro));
    }

    @Test
    void deveProtegerListaDeItensComCopiaDefensivaEImutabilidade() {
        ItemPedido cafe = new ItemPedido("CAFE-500", 2, new BigDecimal("18.90"));
        List<ItemPedido> listaExterna = new ArrayList<>();
        listaExterna.add(cafe);

        Pedido pedido = new Pedido(UUID.randomUUID(), "c-1", listaExterna, StatusPedido.ABERTO);

        // Mutação na lista original não afeta o pedido
        listaExterna.clear();
        assertEquals(1, pedido.itens().size());

        // Lista exposta não pode ser modificada por fora
        ItemPedido outro = new ItemPedido("ACUCAR-1KG", 1, new BigDecimal("5.50"));
        assertThrows(UnsupportedOperationException.class, () -> pedido.itens().add(outro));
        assertThrows(UnsupportedOperationException.class, () -> pedido.itens().removeFirst());
        assertThrows(UnsupportedOperationException.class, () -> pedido.itens().clear());
    }

    @Test
    void devePermitirPagarECancelarPedidoAberto() {
        Pedido aberto = Pedido.novo("c-1")
                .adicionarItem(new ItemPedido("CAFE-500", 2, new BigDecimal("18.90")));

        Pedido pago = aberto.pagar();
        Pedido cancelado = aberto.cancelar();

        assertEquals(StatusPedido.ABERTO, aberto.status());
        assertEquals(StatusPedido.PAGO, pago.status());
        assertEquals(StatusPedido.CANCELADO, cancelado.status());
    }

    @Test
    void deveRecusarTransicoesInvalidasAPartirDePagoOuCancelado() {
        Pedido pago = Pedido.novo("c-1").pagar();
        Pedido cancelado = Pedido.novo("c-1").cancelar();

        assertThrows(IllegalStateException.class, pago::pagar);
        assertThrows(IllegalStateException.class, pago::cancelar);
        assertThrows(IllegalStateException.class, cancelado::pagar);
        assertThrows(IllegalStateException.class, cancelado::cancelar);
    }
}

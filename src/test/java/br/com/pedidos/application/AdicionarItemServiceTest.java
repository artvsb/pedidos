package br.com.pedidos.application;

import br.com.pedidos.domain.ItemPedido;
import br.com.pedidos.domain.Pedido;
import br.com.pedidos.domain.StatusPedido;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AdicionarItemServiceTest {

    @Test
    void deveAdicionarItemAtualizandoTotalEMantendoMesmoUuid() {
        PedidosEmMemoria pedidos = new PedidosEmMemoria();
        Pedido inicial = Pedido.novo("c-1")
                .adicionarItem(new ItemPedido("CAFE-500", 2, new BigDecimal("18.90")));
        pedidos.salvar(inicial);

        AdicionarItem adicionarItem = new AdicionarItemService(pedidos);
        Pedido atualizado = adicionarItem.executar(
                inicial.id(),
                new ItemPedido("CAFE-500", 1, new BigDecimal("18.90"))
        );

        assertEquals(inicial.id(), atualizado.id());
        assertEquals(StatusPedido.ABERTO, atualizado.status());
        assertEquals(2, atualizado.itens().size());
        assertEquals(0, new BigDecimal("56.70").compareTo(atualizado.total()));
        assertEquals(atualizado, pedidos.buscarPorId(inicial.id()).orElseThrow());
    }

    @Test
    void deveLancarPedidoNaoEncontradoQuandoUuidNaoExistir() {
        PedidosEmMemoria pedidos = new PedidosEmMemoria();
        AdicionarItem adicionarItem = new AdicionarItemService(pedidos);
        UUID idInexistente = UUID.randomUUID();
        ItemPedido item = new ItemPedido("CAFE-500", 1, new BigDecimal("18.90"));

        assertThrows(PedidoNaoEncontradoException.class, () -> adicionarItem.executar(idInexistente, item));
        assertEquals(0, pedidos.quantidadeSalva());
    }

    @Test
    void deveRecusarAdicaoEmPedidoPagoOuCanceladoSemSalvar() {
        PedidosEmMemoria pedidos = new PedidosEmMemoria();
        ItemPedido inicial = new ItemPedido("CAFE-500", 2, new BigDecimal("18.90"));
        Pedido pago = Pedido.novo("c-1").adicionarItem(inicial).pagar();
        Pedido cancelado = Pedido.novo("c-2").adicionarItem(inicial).cancelar();
        pedidos.salvar(pago);
        pedidos.salvar(cancelado);

        AdicionarItem adicionarItem = new AdicionarItemService(pedidos);
        ItemPedido extra = new ItemPedido("CAFE-500", 1, new BigDecimal("18.90"));

        assertThrows(IllegalStateException.class, () -> adicionarItem.executar(pago.id(), extra));
        assertThrows(IllegalStateException.class, () -> adicionarItem.executar(cancelado.id(), extra));
        assertEquals(1, pedidos.buscarPorId(pago.id()).orElseThrow().itens().size());
        assertEquals(1, pedidos.buscarPorId(cancelado.id()).orElseThrow().itens().size());
    }

    @Test
    void deveRecusarParametrosNulos() {
        PedidosEmMemoria pedidos = new PedidosEmMemoria();
        AdicionarItem adicionarItem = new AdicionarItemService(pedidos);

        assertThrows(IllegalArgumentException.class, () -> new AdicionarItemService(null));
        assertThrows(IllegalArgumentException.class,
                () -> adicionarItem.executar(null, new ItemPedido("CAFE-500", 1, new BigDecimal("18.90"))));
        assertThrows(IllegalArgumentException.class,
                () -> adicionarItem.executar(UUID.randomUUID(), null));
    }

    private static final class PedidosEmMemoria implements Pedidos {

        private final Map<UUID, Pedido> banco = new LinkedHashMap<>();

        @Override
        public Pedido salvar(Pedido pedido) {
            banco.put(pedido.id(), pedido);
            return pedido;
        }

        @Override
        public Optional<Pedido> buscarPorId(UUID id) {
            return Optional.ofNullable(banco.get(id));
        }

        int quantidadeSalva() {
            return banco.size();
        }
    }
}

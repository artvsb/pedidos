package br.com.pedidos.application;

import br.com.pedidos.domain.ItemPedido;
import br.com.pedidos.domain.Pedido;
import br.com.pedidos.domain.StatusPedido;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CriarPedidoServiceTest {

    @Test
    void deveCriarESalvarPedidoComSucesso() {
        PedidosEmMemoria pedidos = new PedidosEmMemoria();
        CriarPedido criarPedido = new CriarPedidoService(pedidos);
        List<ItemPedido> itens = List.of(
                new ItemPedido("CAFE-500", 2, new BigDecimal("18.90")),
                new ItemPedido("FILTRO-100", 1, new BigDecimal("4.25"))
        );

        Pedido salvo = criarPedido.executar("c-1", itens);

        assertNotNull(salvo.id());
        assertEquals("c-1", salvo.clienteId());
        assertEquals(StatusPedido.ABERTO, salvo.status());
        assertEquals(itens, salvo.itens());
        assertEquals(0, new BigDecimal("42.05").compareTo(salvo.total()));

        assertEquals(1, pedidos.armazenados().size());
        assertEquals(salvo, pedidos.armazenados().get(salvo.id()));
    }

    @Test
    void deveRecusarListaDeItensNulaOuVaziaSemSalvar() {
        PedidosEmMemoria pedidos = new PedidosEmMemoria();
        CriarPedido criarPedido = new CriarPedidoService(pedidos);

        assertThrows(IllegalArgumentException.class, () -> criarPedido.executar("c-1", null));
        assertThrows(IllegalArgumentException.class, () -> criarPedido.executar("c-1", List.of()));
        assertTrue(pedidos.armazenados().isEmpty());
    }

    @Test
    void deveRecusarClienteInvalidoSemSalvar() {
        PedidosEmMemoria pedidos = new PedidosEmMemoria();
        CriarPedido criarPedido = new CriarPedidoService(pedidos);
        List<ItemPedido> itens = List.of(new ItemPedido("CAFE-500", 2, new BigDecimal("18.90")));

        assertThrows(IllegalArgumentException.class, () -> criarPedido.executar(null, itens));
        assertThrows(IllegalArgumentException.class, () -> criarPedido.executar("   ", itens));
        assertTrue(pedidos.armazenados().isEmpty());
    }

    @Test
    void deveRecusarItemNuloNaListaSemSalvar() {
        PedidosEmMemoria pedidos = new PedidosEmMemoria();
        CriarPedido criarPedido = new CriarPedidoService(pedidos);
        List<ItemPedido> itensComNulo = Collections.singletonList(null);

        assertThrows(IllegalArgumentException.class, () -> criarPedido.executar("c-1", itensComNulo));
        assertTrue(pedidos.armazenados().isEmpty());
    }

    @Test
    void deveRecusarRepositorioNuloNoConstrutor() {
        assertThrows(IllegalArgumentException.class, () -> new CriarPedidoService(null));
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

        Map<UUID, Pedido> armazenados() {
            return Map.copyOf(banco);
        }
    }
}

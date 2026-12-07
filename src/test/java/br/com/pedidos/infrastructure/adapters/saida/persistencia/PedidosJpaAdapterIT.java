package br.com.pedidos.infrastructure.adapters.saida.persistencia;

import br.com.pedidos.domain.ItemPedido;
import br.com.pedidos.domain.Pedido;
import br.com.pedidos.domain.StatusPedido;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class PedidosJpaAdapterIT {

    @Autowired
    private PedidosJpaAdapter adapter;

    @Test
    void deveSalvarERecuperarPedidoPorUuidEmNovaTransacao() {
        Pedido pedido = Pedido.novo("c-1")
                .adicionarItem(new ItemPedido("CAFE-500", 2, new BigDecimal("18.90")));

        Pedido salvo = adapter.salvar(pedido);
        Optional<Pedido> recuperadoOpt = adapter.buscarPorId(salvo.id());

        assertTrue(recuperadoOpt.isPresent());
        Pedido recuperado = recuperadoOpt.get();
        assertEquals(salvo.id(), recuperado.id());
        assertEquals("c-1", recuperado.clienteId());
        assertEquals(StatusPedido.ABERTO, recuperado.status());
        assertEquals(1, recuperado.itens().size());
        assertEquals("CAFE-500", recuperado.itens().getFirst().produtoId());
        assertEquals(2, recuperado.itens().getFirst().quantidade());
        assertEquals(0, new BigDecimal("18.90").compareTo(recuperado.itens().getFirst().precoUnitario()));
        assertEquals(0, new BigDecimal("37.80").compareTo(recuperado.total()));
    }

    @Test
    void deveAtualizarPedidoExistenteAoAdicionarNovoItem() {
        Pedido inicial = Pedido.novo("c-1")
                .adicionarItem(new ItemPedido("CAFE-500", 2, new BigDecimal("18.90")));
        adapter.salvar(inicial);

        Pedido comNovoItem = inicial.adicionarItem(new ItemPedido("CAFE-500", 1, new BigDecimal("18.90")));
        adapter.salvar(comNovoItem);

        Pedido recuperado = adapter.buscarPorId(inicial.id()).orElseThrow();
        assertEquals(inicial.id(), recuperado.id());
        assertEquals(2, recuperado.itens().size());
        assertEquals(0, new BigDecimal("56.70").compareTo(recuperado.total()));
    }
}

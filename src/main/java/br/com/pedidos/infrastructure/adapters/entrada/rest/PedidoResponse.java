package br.com.pedidos.infrastructure.adapters.entrada.rest;

import br.com.pedidos.domain.Pedido;
import br.com.pedidos.domain.StatusPedido;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record PedidoResponse(
        UUID id,
        String clienteId,
        List<ItemResponse> itens,
        StatusPedido status,
        BigDecimal total
) {

    public static PedidoResponse from(Pedido pedido) {
        List<ItemResponse> itens = pedido.itens().stream()
                .map(item -> new ItemResponse(
                        item.produtoId(),
                        item.quantidade(),
                        item.precoUnitario(),
                        item.subtotal()
                ))
                .toList();
        return new PedidoResponse(
                pedido.id(),
                pedido.clienteId(),
                itens,
                pedido.status(),
                pedido.total()
        );
    }

    public record ItemResponse(
            String produtoId,
            int quantidade,
            BigDecimal precoUnitario,
            BigDecimal subtotal
    ) {
    }
}

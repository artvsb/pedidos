package br.com.pedidos.infrastructure.adapters.saida.persistencia;

import br.com.pedidos.domain.ItemPedido;
import br.com.pedidos.domain.Pedido;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper manual entre o agregado de domínio Pedido e as entidades JPA.
 */
@Component
public class PedidoJpaMapper {

    public PedidoJpaEntity toEntity(Pedido pedido) {
        PedidoJpaEntity entity = new PedidoJpaEntity(pedido.id(), pedido.clienteId(), pedido.status());
        for (ItemPedido item : pedido.itens()) {
            entity.adicionarItem(new ItemJpaEntity(item.produtoId(), item.quantidade(), item.precoUnitario()));
        }
        return entity;
    }

    public Pedido toDomain(PedidoJpaEntity entity) {
        List<ItemPedido> itens = entity.getItens().stream()
                .map(item -> new ItemPedido(item.getSku(), item.getQuantidade(), item.getPrecoUnitario()))
                .toList();
        return new Pedido(entity.getId(), entity.getClienteId(), itens, entity.getStatus());
    }
}

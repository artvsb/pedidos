package br.com.pedidos.application;

import br.com.pedidos.domain.Pedido;

import java.util.Optional;
import java.util.UUID;

/**
 * Port de saída para persistência de pedidos.
 */
public interface Pedidos {

    Pedido salvar(Pedido pedido);

    Optional<Pedido> buscarPorId(UUID id);
}

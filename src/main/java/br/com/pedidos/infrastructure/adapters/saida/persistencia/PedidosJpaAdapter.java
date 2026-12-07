package br.com.pedidos.infrastructure.adapters.saida.persistencia;

import br.com.pedidos.application.Pedidos;
import br.com.pedidos.domain.Pedido;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de saída JPA para persistência de pedidos no PostgreSQL.
 */
@Component
public class PedidosJpaAdapter implements Pedidos {

    private final PedidoSpringDataRepository repository;
    private final PedidoJpaMapper mapper;

    public PedidosJpaAdapter(PedidoSpringDataRepository repository, PedidoJpaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Pedido salvar(Pedido pedido) {
        PedidoJpaEntity entidade = repository.findById(pedido.id())
                .map(existente -> {
                    PedidoJpaEntity mapeado = mapper.toEntity(pedido);
                    existente.atualizar(mapeado.getStatus(), mapeado.getItens());
                    return existente;
                })
                .orElseGet(() -> mapper.toEntity(pedido));
        PedidoJpaEntity salvo = repository.saveAndFlush(entidade);
        return mapper.toDomain(salvo);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Pedido> buscarPorId(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }
}

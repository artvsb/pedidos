package br.com.pedidos.infrastructure.adapters.saida.persistencia;

import br.com.pedidos.domain.StatusPedido;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "pedido")
public class PedidoJpaEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "cliente_id", nullable = false)
    private String clienteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPedido status;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemJpaEntity> itens = new ArrayList<>();

    protected PedidoJpaEntity() {
    }

    public PedidoJpaEntity(UUID id, String clienteId, StatusPedido status) {
        this.id = id;
        this.clienteId = clienteId;
        this.status = status;
    }

    public void adicionarItem(ItemJpaEntity item) {
        itens.add(item);
        item.associarPedido(this);
    }

    public void atualizar(StatusPedido status, List<ItemJpaEntity> novosItens) {
        this.status = status;
        this.itens.clear();
        for (ItemJpaEntity item : novosItens) {
            adicionarItem(item);
        }
    }

    public UUID getId() {
        return id;
    }

    public String getClienteId() {
        return clienteId;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public List<ItemJpaEntity> getItens() {
        return itens;
    }
}

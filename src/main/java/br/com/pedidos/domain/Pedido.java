package br.com.pedidos.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Agregado imutável de pedido, protegendo suas invariantes e transições de estado.
 */
public record Pedido(UUID id, String clienteId, List<ItemPedido> itens, StatusPedido status) {

    public Pedido {
        if (id == null) {
            throw new IllegalArgumentException("Identificador do pedido não pode ser nulo.");
        }
        if (clienteId == null || clienteId.isBlank()) {
            throw new IllegalArgumentException("Identificador do cliente não pode ser nulo ou em branco.");
        }
        if (itens == null) {
            throw new IllegalArgumentException("Lista de itens não pode ser nula.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status do pedido não pode ser nulo.");
        }
        // Cópia defensiva e imutável; List.copyOf também rejeita elementos nulos.
        itens = List.copyOf(itens);
    }

    /**
     * Cria um novo pedido em rascunho (ABERTO e sem itens) com UUID gerado.
     */
    public static Pedido novo(String clienteId) {
        return new Pedido(UUID.randomUUID(), clienteId, List.of(), StatusPedido.ABERTO);
    }

    /**
     * Devolve um novo pedido com o item adicionado, mantendo a instância atual inalterada.
     */
    public Pedido adicionarItem(ItemPedido item) {
        if (item == null) {
            throw new IllegalArgumentException("Item do pedido não pode ser nulo.");
        }
        if (status != StatusPedido.ABERTO) {
            throw new IllegalStateException("Não é possível adicionar itens a um pedido com status " + status + ".");
        }
        List<ItemPedido> novosItens = new ArrayList<>(itens.size() + 1);
        novosItens.addAll(itens);
        novosItens.add(item);
        return new Pedido(id, clienteId, novosItens, status);
    }

    /**
     * Realiza a transição de ABERTO para PAGO, devolvendo uma nova instância.
     */
    public Pedido pagar() {
        return transicionarPara(StatusPedido.PAGO);
    }

    /**
     * Realiza a transição de ABERTO para CANCELADO, devolvendo uma nova instância.
     */
    public Pedido cancelar() {
        return transicionarPara(StatusPedido.CANCELADO);
    }

    /**
     * Calcula o valor total derivado da soma dos subtotais dos itens.
     */
    public BigDecimal total() {
        return itens.stream()
                .map(ItemPedido::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Pedido transicionarPara(StatusPedido novoStatus) {
        if (status != StatusPedido.ABERTO) {
            throw new IllegalStateException(
                    "Transição inválida: pedido em status " + status + " não pode mudar para " + novoStatus + "."
            );
        }
        return new Pedido(id, clienteId, itens, novoStatus);
    }
}

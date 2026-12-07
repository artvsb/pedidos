package br.com.pedidos.infrastructure.adapters.entrada.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record PedidoRequest(
        @NotBlank(message = "clienteId é obrigatório.")
        String clienteId,
        @NotNull(message = "itens é obrigatório.")
        @Valid
        List<ItemRequest> itens
) {

    public record ItemRequest(
            @NotBlank(message = "produtoId é obrigatório.")
            String produtoId,
            @NotNull(message = "quantidade é obrigatória.")
            Integer quantidade,
            @NotNull(message = "precoUnitario é obrigatório.")
            BigDecimal precoUnitario
    ) {
    }
}

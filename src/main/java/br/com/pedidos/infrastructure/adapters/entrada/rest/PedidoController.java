package br.com.pedidos.infrastructure.adapters.entrada.rest;

import br.com.pedidos.application.AdicionarItem;
import br.com.pedidos.application.CriarPedido;
import br.com.pedidos.domain.ItemPedido;
import br.com.pedidos.domain.Pedido;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final CriarPedido criarPedido;
    private final AdicionarItem adicionarItem;

    public PedidoController(CriarPedido criarPedido, AdicionarItem adicionarItem) {
        this.criarPedido = criarPedido;
        this.adicionarItem = adicionarItem;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody PedidoRequest request) {
        List<ItemPedido> itens = request.itens().stream()
                .map(item -> new ItemPedido(item.produtoId(), item.quantidade(), item.precoUnitario()))
                .toList();
        Pedido criado = criarPedido.executar(request.clienteId(), itens);
        return ResponseEntity.status(HttpStatus.CREATED).body(PedidoResponse.from(criado));
    }

    @PostMapping("/{id}/itens")
    public ResponseEntity<PedidoResponse> adicionarItem(
            @PathVariable UUID id,
            @Valid @RequestBody PedidoRequest.ItemRequest request
    ) {
        ItemPedido item = new ItemPedido(request.produtoId(), request.quantidade(), request.precoUnitario());
        Pedido atualizado = adicionarItem.executar(id, item);
        return ResponseEntity.ok(PedidoResponse.from(atualizado));
    }
}

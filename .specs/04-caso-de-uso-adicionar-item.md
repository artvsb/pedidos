# 04 — Caso de uso AdicionarItem

## 1. Contexto

O serviço **pedidos** já implementa o agregado `Pedido` (`br.com.pedidos.domain`), o caso de uso `CriarPedido` (`br.com.pedidos.application`), a persistência JPA (`PedidosJpaAdapter`) e o endpoint `POST /pedidos` (`PedidoController`).

Atualmente não existe caso de uso nem endpoint para adicionar novos itens a um pedido já existente. O objetivo desta mudança é implementar o fluxo **AdicionarItem** de ponta a ponta (port de entrada, serviço de aplicação, ampliação do port de saída `Pedidos`, adaptador JPA, controller REST e tratamento de erros), mantendo o núcleo livre de frameworks e preservando integralmente o comportamento de `CriarPedido`.

---

## 2. Tarefa

1. **Port de saída (`br.com.pedidos.application.Pedidos`)**:
   - Adicionar operação de consulta por identificador (`Optional<Pedido> buscarPorId(UUID id)`), já suportada pelo adaptador `PedidosJpaAdapter`.
2. **Caso de uso `AdicionarItem` (`br.com.pedidos.application`)**:
   - Port de entrada `AdicionarItem`: recebe o identificador do pedido (`UUID pedidoId`) e o item (`ItemPedido`), devolvendo o `Pedido` atualizado após persistência.
   - Exceção `PedidoNaoEncontradoException` (em `application`, sem imports de framework) lançada quando `buscarPorId(pedidoId)` retornar vazio.
   - Implementação `AdicionarItemService`:
     - busca o pedido pelo port `Pedidos`;
     - se não existir, lança `PedidoNaoEncontradoException`;
     - delega ao domínio `pedido.adicionarItem(item)` (que recusa `PAGO`/`CANCELADO` com `IllegalStateException` e atualiza o total derivado);
     - salva o novo `Pedido` pelo port `Pedidos` e devolve o pedido salvo.
3. **Persistência (`PedidosJpaAdapter`)**:
   - Garantir que `salvar(Pedido)` atualize corretamente um pedido já existente no banco (mesmo `UUID` e seus itens, incluindo o novo item) dentro de transação.
4. **Adaptador REST (`br.com.pedidos.infrastructure.adapters.entrada.rest`)**:
   - Adicionar `POST /pedidos/{id}/itens` no `PedidoController` recebendo `@Valid @RequestBody PedidoRequest.ItemRequest` (ou DTO equivalente de item), chamando `AdicionarItem` e devolvendo `200 OK` com `PedidoResponse`.
   - Ampliar `CasosDeUsoConfig` para expor o bean `AdicionarItem`.
   - Ampliar `PedidoExceptionHandler` existente:
     - `PedidoNaoEncontradoException` -> `404 Not Found`;
     - `IllegalStateException` (pedido fechado: `PAGO` ou `CANCELADO`) -> `409 Conflict`;
     - manter `ItemInvalidoException` -> `422 Unprocessable Entity` e `@Valid`/JSON malformado -> `400 Bad Request`.

---

## 3. Regras

### Regras de negócio e HTTP

1. **Preservação de `CriarPedido`**: não alterar a assinatura, regras ou comportamento de `CriarPedido`, `CriarPedidoService` e `POST /pedidos`.
2. **Busca e erro 404**: se o `UUID` informado não existir em `Pedidos`, lançar `PedidoNaoEncontradoException` e responder `404`.
3. **Pedido fechado e erro 409**: pedidos em status `PAGO` ou `CANCELADO` não aceitam novos itens (`IllegalStateException` no domínio) e respondem `409`.
4. **Item inválido e erro 422**: quantidade `<= 0`, preço unitário `<= 0` ou produto inválido disparam `ItemInvalidoException` e respondem `422`.
5. **Total derivado e mesmo UUID**: adicionar item não altera o `UUID` do pedido e recalcula o total derivado a partir dos itens.
6. **Erros não gravam**: em qualquer recusa (`400`, `404`, `409`, `422`), nenhuma alteração deve ser persistida no banco.

### Limites de arquivos e arquitetura

7. **Núcleo puro**: `br.com.pedidos.domain` e `br.com.pedidos.application` **não podem** importar Spring, JPA, HTTP ou adaptadores.
8. **Dependências e ferramentas**: não alterar `pom.xml`; não usar Lombok ou MapStruct; não criar outros endpoints além de `POST /pedidos/{id}/itens`; não fazer commit.
9. **Escopo de arquivos esperados**:
   - `application/`: `Pedidos.java`, `AdicionarItem.java`, `AdicionarItemService.java`, `PedidoNaoEncontradoException.java`.
   - `infrastructure/`: `CasosDeUsoConfig.java`, `PedidosJpaAdapter.java` (se necessário para merge/atualização), `PedidoController.java`, `PedidoExceptionHandler.java`.
   - `src/test/`: testes unitários de `AdicionarItemService` em memória e teste de integração/HTTP se aplicável.

---

## 4. Definição de pronto

### Casos de teste esperados

1. **Testes unitários (`AdicionarItemServiceTest`, com `Pedidos` em memória sem Spring/Postgres)**:
   - Adiciona item a pedido `ABERTO` existente: mantém o mesmo `UUID`, inclui o novo item, atualiza o total derivado (`37.80 + 1 x 18.90 = 56.70`) e persiste em memória.
   - Pedido inexistente (`UUID` desconhecido): lança `PedidoNaoEncontradoException` sem salvar nada.
   - Pedido `PAGO` ou `CANCELADO`: lança `IllegalStateException` sem salvar nada.
   - Item nulo ou inválido: lança exceção sem alterar o pedido salvo.
2. **Cenário HTTP verificável contra o Postgres**:
   - Criar pedido de `c-1` com `CAFE-500`, `quantidade: 2`, `precoUnitario: 18.90` (`total: 37.80`, `id: <UUID>`).
   - Enviar `POST /pedidos/<UUID>/itens` com `1 x 18.90`: retorna **`200 OK`**, mesmo `UUID`, 2 itens e **`total: 56.70`**.
   - `POST /pedidos/<UUID-inexistente>/itens`: retorna **`404`** e não grava nada.
   - `POST /pedidos/<UUID>/itens` com `quantidade: 0`: retorna **`422`** e não altera os itens/total no banco.
   - `POST /pedidos/<UUID-fechado>/itens` (pedido `PAGO` ou `CANCELADO`): retorna **`409`** e não altera os itens/total no banco.
3. **Verificações finais**:
   - `./mvnw test` (unitários) passa sem banco.
   - Nenhum import de JPA/Spring em `application/` ou `domain/`.
   - Diff exibido sem commit.

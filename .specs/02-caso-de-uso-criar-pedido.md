# 02 — Caso de uso CriarPedido

## 1. Contexto

O núcleo de domínio do serviço **pedidos** já está implementado no pacote `br.com.pedidos.domain` (`Pedido`, `ItemPedido` e `StatusPedido`), garantindo imutabilidade, proteção das invariantes e independência de frameworks.

Atualmente não existe camada de aplicação (`application`) nem portas de entrada/saída para orquestrar a criação e persistência de um pedido. O objetivo desta mudança é implementar o caso de uso **CriarPedido** na camada `application`, definindo o port de entrada `CriarPedido`, sua implementação `CriarPedidoService` e o port de saída `Pedidos`, mantendo isolamento total de Spring, JPA, HTTP e adaptadores.

---

## 2. Tarefa

Implementar na camada `application` (`br.com.pedidos.application`):

- **Port de entrada `CriarPedido`**: interface que define o contrato de entrada para criação de um pedido a partir de um cliente (`String clienteId`) e uma lista de itens (`List<ItemPedido>`), devolvendo o `Pedido` salvo.
- **Port de saída `Pedidos`**: interface que define o contrato de persistência de pedidos (no mínimo a operação de salvar um `Pedido` e devolver o `Pedido` salvo).
- **Implementação `CriarPedidoService`**: classe que implementa `CriarPedido`, recebe `Pedidos` por construtor, valida que a lista de itens não é nula nem vazia, cria o `Pedido` usando o domínio (`Pedido.novo(...)` e `adicionarItem(...)`), salva por meio de `Pedidos` e devolve o pedido salvo.

Além disso, criar testes unitários em `src/test/java/br/com/pedidos/application/` com uma implementação em memória de `Pedidos` dentro do próprio teste, sem Spring e sem Postgres.

Não criar nesta mudança: Controller, entidades/repositórios JPA, DTOs externos, classes de configuração Spring ou commit.

---

## 3. Regras

### Restrições técnicas e arquiteturais

1. **Zero dependências externas na camada `application`**: classes e interfaces em `br.com.pedidos.application` não podem importar Spring (`org.springframework.*`), JPA (`jakarta.persistence.*` / `javax.persistence.*`), HTTP/Web ou pacotes de `infrastructure` / adaptadores.
2. **Sem Lombok**: escrever construtores e métodos explicitamente em Java 21, seguindo `AGENTS.md`.
3. **Nenhuma dependência nova**: não alterar `pom.xml`.
4. **Escopo restrito**: não criar Controller, JPA, DTOs, configuração Spring ou commit.

### Regras de comportamento e negócio

5. **Entrada do caso de uso (`CriarPedido`)**:
   - Recebe `clienteId` (`String`) e `itens` (`List<ItemPedido>`).
   - Devolve o `Pedido` retornado pela persistência (`Pedidos`).
6. **Validação da lista de itens**:
   - Recusar lista de itens nula ou vazia (`IllegalArgumentException`), antes de persistir.
   - Recusar itens inválidos ou nulos (delegando ao domínio `Pedido` / `ItemPedido`).
7. **Orquestração com o domínio e persistência**:
   - Validar que a dependência `Pedidos` recebida no construtor de `CriarPedidoService` não é nula.
   - Criar o rascunho via `Pedido.novo(clienteId)` e adicionar cada item via `adicionarItem(...)`.
   - Salvar o `Pedido` resultante usando a interface `Pedidos` e devolver o `Pedido` retornado por ela.

---

## 4. Definição de pronto

A tarefa será considerada concluída quando:

1. Existirem `CriarPedido`, `CriarPedidoService` e `Pedidos` no pacote `br.com.pedidos.application` sem nenhum import de Spring, JPA, HTTP ou adaptadores.
2. Existir teste unitário para `CriarPedidoService` utilizando uma implementação em memória de `Pedidos` definida dentro do teste, cobrindo:
   - criação e persistência com sucesso de pedido com `clienteId` e um ou mais itens, devolvendo o pedido salvo com status `ABERTO`, `UUID` gerado e total derivado correto;
   - recusa de lista de itens nula ou vazia (sem salvar no repositório em memória);
   - recusa de `clienteId` nulo ou em branco (sem salvar no repositório em memória);
   - recusa de item nulo na lista (sem salvar no repositório em memória).
3. A execução de `./mvnw test` concluir com sucesso e sem falhas.
4. Forem apresentados os imports de `application/`, o resultado dos testes e o `git diff` (sem criar commit).

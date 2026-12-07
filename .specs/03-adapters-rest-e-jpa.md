# 03 — Adapters REST e JPA

## 1. Contexto

O núcleo da aplicação **pedidos** já possui o domínio em `br.com.pedidos.domain` (`Pedido`, `ItemPedido`, `StatusPedido`) e o caso de uso inicial em `br.com.pedidos.application` (`CriarPedido`, `CriarPedidoService`, `Pedidos`), ambos 100% livres de Spring, JPA e HTTP. A infraestrutura local de banco também está definida em `infra/docker-compose.yml` com PostgreSQL 16.

O objetivo desta especificação é conectar o núcleo aos adaptadores de entrada (REST) e saída (JPA/PostgreSQL) em `br.com.pedidos.infrastructure`, validando a integração completa por meio de **três provas progressivas**:

1. **Prova 1 — Banco disponível**: PostgreSQL 16 em execução via Docker Compose respondendo a `pg_isready` e `SELECT 1`.
2. **Prova 2 — Persistência pelo adapter (Checkpoint 4B)**: adaptador JPA gravando e recuperando o agregado `Pedido` e seus itens na tabela `pedido` e tabela de itens, mantendo `domain` e `application` intactos.
3. **Prova 3 — HTTP (Checkpoint posterior)**: adaptador REST expondo endpoints HTTP, DTOs e configuração Spring conectando o controller aos casos de uso, validado por chamada HTTP real.

---

## 2. Tarefa

### Prova 1 — Banco disponível (já concluída na etapa de infraestrutura)

- Subir o serviço `postgres` (`postgres:16`) definido em `infra/docker-compose.yml` com banco/usuário/senha `pedidos`, porta configurável (`POSTGRES_PORT`) e volume nomeado `pedidos_pgdata`.
- Comprovar prontidão com `pg_isready` e `SELECT 1`.

### Prova 2 — Persistência pelo adapter (Checkpoint 4B)

- **Dependências (`pom.xml`)**: adicionar **somente** `spring-boot-starter-data-jpa` e `org.postgresql:postgresql` (sem H2, Lombok ou MapStruct).
- **Configuração (`src/main/resources/application.yml`)**: configurar datasource para o Postgres local (respeitando `POSTGRES_PORT`, padrão compatível com o container ativo), `spring.jpa.open-in-view=false`, geração/validação de schema adequada para desenvolvimento e SQL visível se útil.
- **Persistência em `br.com.pedidos.infrastructure.adapter.out.persistence`**:
  - `PedidoJpaEntity`: mapeada para a tabela `pedido`, utilizando o `UUID` do domínio como ID (`String` ou `UUID`), sem gerar outro ID e **sem coluna `total`** (o total permanece derivado dos itens no domínio).
  - `ItemJpaEntity`: cada item guarda `sku`, `quantidade` e `precoUnitario` (`BigDecimal`), associado ao `PedidoJpaEntity`.
  - `PedidoSpringDataRepository`: interface Spring Data JPA.
  - `PedidoJpaMapper`: mapper manual entre domínio (`Pedido`/`ItemPedido`) e entidades JPA.
  - `PedidosJpaAdapter`: implementa `Pedidos` (`application`), usa `@Transactional` para salvar e mapear os itens antes do fechamento da sessão (`open-in-view=false`) e oferece leitura por `UUID` para prova de recuperação em nova transação.
- **Testes**:
  - Preservar todos os testes unitários (`*Test`) executáveis via `./mvnw test` sem banco.
  - Adaptar `PedidosApplicationTests` para a convenção `*IT` (`PedidosApplicationIT`), sem apagar nem desativar.
  - Criar `PedidosJpaAdapterIT` para execução explícita contra o Postgres: salvar pedido de `c-1` com `CAFE-500`, `2 x 18.90`, e recuperar por `UUID` em uma nova transação, verificando itens, status `ABERTO` e total `37.80`.

### Prova 3 — HTTP (Checkpoint 4C)

- **Exceções de negócio**:
  - `ItemInvalidoException` (no domínio `ItemPedido` para quantidade/preço `<= 0` ou código inválido, estendendo `IllegalArgumentException` para manter compatibilidade com testes unitários existentes).
  - `PedidoSemItensException` (em `CriarPedidoService` para lista de itens vazia, estendendo `IllegalArgumentException`).
- **Configuração (`br.com.pedidos.infrastructure.config.CasosDeUsoConfig`)**:
  - Classe `@Configuration` que expõe o bean `CriarPedido` instanciando `CriarPedidoService(Pedidos)`.
- **Adaptador de entrada REST (`br.com.pedidos.infrastructure.adapters.entrada.rest`)**:
  - `PedidoRequest` (com lista de itens): `@Valid` valida apenas presença e formato (`@NotBlank clienteId`, `@NotNull itens`, e em cada item `@NotBlank produtoId`, `@NotNull quantidade`, `@NotNull precoUnitario`). Regras de quantidade/preço positivos permanecem no domínio (`ItemPedido`) e lista vazia permanece no caso de uso (`CriarPedidoService`).
  - `PedidoResponse`: devolve `id` (`UUID`), `clienteId`, `itens` (com `produtoId`, `quantidade`, `precoUnitario` e `subtotal`), `status` (`ABERTO`) e `total` — com preços e total serializados como números decimais em JSON.
  - `PedidoController`: expõe exclusivamente `POST /pedidos` (sem outros endpoints), recebe `@Valid @RequestBody PedidoRequest`, chama apenas `CriarPedido` (sem conhecer JPA) e retorna `201 Created` com `PedidoResponse`.
  - `PedidoExceptionHandler` (`@RestControllerAdvice`):
    - `ItemInvalidoException` e `PedidoSemItensException` -> `422 Unprocessable Entity` com mensagem de erro.
    - `HttpMessageNotReadableException` (JSON malformado) e `MethodArgumentNotValidException` (campos obrigatórios ausentes/formato inválido via `@Valid`) -> `400 Bad Request` com mensagem.

---

## 3. Regras

1. **Núcleo intacto**: `br.com.pedidos.domain` e `br.com.pedidos.application` não podem ser alterados nem importar Spring, JPA, HTTP ou adaptadores.
2. **Sem dependências extras**: no `pom.xml`, adicionar apenas `spring-boot-starter-data-jpa` e `postgresql`. Proibido H2, Lombok e MapStruct.
3. **Sem endpoint no Checkpoint 4B**: não criar controllers, DTOs HTTP ou rotas REST nesta etapa.
4. **Identidade e total no banco**:
   - O ID da tabela `pedido` deve ser exatamente o `UUID` (ou sua representação `String`) vindo do domínio, sem `@GeneratedValue`.
   - Não deve existir coluna `total` na tabela `pedido`.
5. **Transação e `open-in-view=false`**:
   - Configurar `spring.jpa.open-in-view=false`.
   - Garantir transação no `PedidosJpaAdapter` para que o mapeamento dos itens ocorra antes do fechamento da sessão JPA.
6. **Separação de testes unitários e de integração**:
   - `./mvnw test` deve continuar rodando apenas os testes unitários (`*Test`) sem depender de banco.
   - Testes que dependem de Spring/Postgres devem seguir a convenção `*IT` para execução explícita.

---

## 4. Definição de pronto

### Checkpoint 4B (Prova 2)

1. `pom.xml` contém apenas `spring-boot-starter-data-jpa` e `postgresql` como novas dependências.
2. `domain` e `application` permanecem intactos, sem imports de framework.
3. `./mvnw test` passa sem banco (executando os testes unitários preservados).
4. Execução explícita de `*IT` (`PedidosApplicationIT` e `PedidosJpaAdapterIT`) passa contra o Postgres:
   - salva pedido de `c-1` com `CAFE-500` (`2 x 18.90`);
   - recupera por `UUID` em nova transação;
   - valida itens, status `ABERTO` e total `37.80`.
5. Consulta direta à tabela `pedido` e tabela de itens no Postgres comprova os dados gravados (sem coluna `total`), e o diff completo é exibido.

### Prova 3 (HTTP — Checkpoint 4C)

1. `POST /pedidos` com `c-1`, `CAFE-500`, `quantidade: 2`, `precoUnitario: 18.90` retorna `201` com `UUID`, `clienteId`, `itens`, `status: ABERTO` e `total: 37.80` (números decimais).
2. `quantidade: 0` retorna `422` sem gravar linha no banco.
3. `itens: []` retorna `422` sem gravar linha no banco.
4. JSON malformado ou campo obrigatório ausente retorna `400` sem gravar linha no banco.
5. Consulta no Postgres pelo `UUID` criado comprova persistência do pedido e dos itens; após reiniciar a aplicação, os mesmos dados continuam no banco.

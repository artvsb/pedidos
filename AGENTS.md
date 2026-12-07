# AGENTS.md

Fonte principal de regras e convenções do projeto **pedidos**.

## Objetivo do serviço

O serviço **pedidos** é uma API responsável pelo gerenciamento do ciclo de vida de pedidos, mantendo as regras de negócio isoladas de detalhes de transporte e persistência.

## Stack e dependências

- **Java 21** e **Spring Boot** (configurados em `pom.xml`).
- **Sem Lombok**: não utilize anotações ou dependência do Lombok; escreva construtores, getters, `equals`/`hashCode` ou `record` explicitamente em Java.
- **Nenhuma dependência nova sem pedir**: não adicione bibliotecas ou starters ao `pom.xml` sem solicitar e obter aprovação explícita antes.

## Comandos

Execute build, testes e execução sempre pelo **Maven Wrapper**:

- `./mvnw test` — executa a suíte de testes.
- `./mvnw verify` — executa build completo e verificações.
- `./mvnw spring-boot:run` — inicia a aplicação localmente.

## Arquitetura e modelagem

- **Arquitetura hexagonal (Ports & Adapters)**:
  - `domain`: entidades, objetos de valor, regras de negócio e portas de saída/entrada do domínio.
  - `application`: casos de uso e orquestração da aplicação.
  - `infrastructure` (adaptadores de entrada/saída): controllers REST, persistência, integrações e configurações do Spring.
- **Domínio e aplicação sem Spring/JPA**: classes nos pacotes `domain` e `application` não devem importar anotações ou tipos do Spring Framework ou JPA/Jakarta Persistence (ex.: `@Service`, `@Component`, `@Transactional`, `@Entity`).
- **Dinheiro com `BigDecimal`**: todo valor monetário deve ser representado com `java.math.BigDecimal` (nunca `double` ou `float`).

## Fluxo de trabalho do agente

1. **Ler a spec indicada** (quando houver referência em `.specs/`).
2. **Planejar** as alterações de forma objetiva.
3. **Aguardar OK** do usuário antes de editar ou criar código.
4. **Testar** usando `./mvnw test` (ou `./mvnw verify` quando aplicável) após implementar.
5. **Mostrar diff** e o resumo do que foi alterado ao concluir.

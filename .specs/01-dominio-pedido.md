# 01 — Domínio inicial de Pedido

## 1. Contexto

O serviço **pedidos** é responsável por gerenciar o ciclo de vida de pedidos mantendo as regras de negócio isoladas de detalhes de transporte (REST) e persistência (banco de dados), seguindo a arquitetura hexagonal definida em `AGENTS.md`.

Atualmente o repositório possui apenas a estrutura base do projeto Spring Boot, sem modelagem de domínio implementada. O objetivo desta mudança é estabelecer o núcleo inicial do domínio no pacote `domain`, garantindo imutabilidade, proteção das invariantes de negócio e independência total de frameworks.

### Cenário de referência

Um cliente (`c-1`) inicia um novo pedido em estado de rascunho (`ABERTO` e sem itens). Ao adicionar o item `CAFE-500` com quantidade `2` e preço unitário `18.90`, o sistema produz uma nova versão do pedido contendo esse item e cujo total derivado é `37.80`. A partir desse estado, o pedido pode ser pago ou cancelado; após pago ou cancelado, não aceita novos itens nem novas mudanças de estado.

---

## 2. Tarefa

Modelar e implementar no pacote `domain` os seguintes tipos:

- **`StatusPedido`**: enumeração representando os estados possíveis do ciclo de vida do pedido (`ABERTO`, `PAGO`, `CANCELADO`).
- **`ItemPedido`**: `record` representando um item do pedido (identificador/código do produto, quantidade inteira e preço unitário monetário), com cálculo derivado do seu subtotal.
- **`Pedido`**: `record` representando o agregado de pedido, contendo identificador (`UUID`), identificador do cliente, lista imutável de itens e status atual, oferecendo:
  - fábrica `Pedido.novo(...)` para criar um rascunho `ABERTO`, vazio e com `UUID` gerado;
  - operação `adicionarItem(...)` que devolve um novo `Pedido` com o item incluído;
  - operações de transição de estado (`pagar()` e `cancelar()`) que devolvem um novo `Pedido` com o novo status;
  - cálculo derivado do valor total do pedido.

---

## 3. Regras

### Restrições técnicas e arquiteturais

1. **Zero dependências de Spring/JPA**: nenhuma classe, enum ou `record` do pacote `domain` pode importar tipos ou anotações do Spring Framework ou JPA/Jakarta Persistence.
2. **Sem Lombok**: não utilizar Lombok; modelar com `record`, `enum` e métodos explícitos em Java 21.
3. **Dinheiro com `BigDecimal`**: todo valor monetário (preço unitário, subtotal e total) deve usar `java.math.BigDecimal` (nunca `double` ou `float`).
4. **Imutabilidade com `record` e cópia defensiva**: `Pedido` e `ItemPedido` devem ser `record`s imutáveis. Coleções recebidas ou expostas por `Pedido` não podem permitir mutação externa (cópia defensiva no construtor e exposição via lista não modificável).

### Regras de comportamento e negócio

5. **Criação de rascunho (`Pedido.novo`)**:
   - Todo pedido novo começa com status `ABERTO`, lista de itens vazia e um `UUID` único gerado automaticamente.
   - O identificador do cliente deve ser informado (não nulo e não vazio/em branco).
6. **Validade de item (`ItemPedido`)**:
   - A quantidade deve ser estritamente positiva (`> 0`); valores zero ou negativos devem ser recusados.
   - O preço unitário deve ser não nulo e estritamente positivo (`> 0`); valores nulos, zero ou negativos devem ser recusados.
   - O identificador/código do item deve ser não nulo e não vazio/em branco.
7. **Total derivado**:
   - O subtotal de um item é derivado de `precoUnitario * quantidade`.
   - O total do pedido é sempre derivado da soma dos subtotais dos seus itens (não deve ser armazenado ou aceito como valor arbitrário externo).
   - Um pedido sem itens possui total `0` (`BigDecimal.ZERO`).
   - Exemplo de referência: `CAFE-500` com `2 x 18.90` resulta em `37.80`.
8. **Adição de item (`adicionarItem`)**:
   - Adicionar um item a um pedido `ABERTO` devolve **um novo objeto `Pedido`** contendo os itens anteriores mais o novo item, mantendo o pedido original inalterado.
   - Um item nulo deve ser recusado.
   - Pedidos em status `PAGO` ou `CANCELADO` **não aceitam adição de novos itens** e devem recusar a operação.
9. **Transições de estado (`pagar` e `cancelar`)**:
   - Um pedido `ABERTO` pode transicionar para `PAGO` (via `pagar()`) ou para `CANCELADO` (via `cancelar()`), devolvendo um novo `Pedido` com o respectivo status.
   - Qualquer outra transição é recusada:
     - Um pedido `PAGO` não pode ser pago novamente nem cancelado.
     - Um pedido `CANCELADO` não pode ser cancelado novamente nem pago.

---

## 4. Definição de pronto

A tarefa será considerada concluída quando os tipos de domínio e sua suíte de testes unitários existirem e `./mvnw test` passar cobrindo todos os casos abaixo:

### Casos de teste esperados

1. **Criação de pedido novo (`Pedido.novo`)**:
   - Cria pedido com `UUID` não nulo, status `ABERTO`, lista de itens vazia e total igual a zero.
   - **Erro**: recusar criação quando identificador do cliente for nulo ou em branco.
2. **Validação de `ItemPedido`**:
   - Cria item válido (`CAFE-500`, quantidade `2`, preço `18.90`) e calcula subtotal `37.80`.
   - **Erro**: recusar quantidade zero (`0`).
   - **Erro**: recusar quantidade negativa (`-1`).
   - **Erro**: recusar preço nulo.
   - **Erro**: recusar preço zero (`0.00`).
   - **Erro**: recusar preço negativo (`-10.00`).
   - **Erro**: recusar código/identificador de item nulo ou em branco.
3. **Adição de item e imutabilidade (`adicionarItem`)**:
   - Em pedido `ABERTO`, `adicionarItem` devolve uma nova instância de `Pedido` (instância diferente da original) contendo o item adicionado; o pedido original permanece com a lista anterior.
   - **Cenário da aula**: `c-1` cria pedido novo e adiciona `CAFE-500` (`2 x 18.90`); o novo pedido tem 1 item, status `ABERTO` e total `37.80`.
   - Com múltiplos itens, o total derivado corresponde à soma exata dos subtotais em `BigDecimal`.
   - **Erro**: recusar adição de item nulo.
   - **Erro**: recusar adição de item em pedido `PAGO`.
   - **Erro**: recusar adição de item em pedido `CANCELADO`.
4. **Proteção de lista / cópia defensiva**:
   - Alterar a lista original passada ao construtor de `Pedido` não afeta os itens internos do `Pedido`.
   - Tentar modificar a lista retornada por `pedido.itens()` (ex.: `add`, `remove`, `clear`) lança `UnsupportedOperationException`.
5. **Transições de estado**:
   - Pedido `ABERTO` pode ser pago -> devolve novo `Pedido` com status `PAGO`.
   - Pedido `ABERTO` pode ser cancelado -> devolve novo `Pedido` com status `CANCELADO`.
   - **Erro**: tentar pagar um pedido já `PAGO` é recusado.
   - **Erro**: tentar cancelar um pedido já `PAGO` é recusado.
   - **Erro**: tentar pagar um pedido `CANCELADO` é recusado.
   - **Erro**: tentar cancelar um pedido `CANCELADO` é recusado.
6. **Restrições arquiteturais**:
   - Nenhuma classe em `domain` importa pacotes `org.springframework.*` ou `jakarta.persistence.*` / `javax.persistence.*`.
   - Execução de `./mvnw test` conclui com sucesso e sem falhas.

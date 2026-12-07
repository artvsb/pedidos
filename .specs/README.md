# Especificações de Mudança (`.specs/`)

Esta pasta armazena as especificações das mudanças do projeto **pedidos**.

## Estrutura de cada especificação

Cada arquivo de spec deve descrever uma mudança de forma autocontida, contendo:

1. **Contexto**: motivação, cenário atual e objetivo da mudança.
2. **Tarefa**: o que deve ser implementado ou alterado.
3. **Regras**: restrições técnicas, regras de negócio e critérios específicos.
4. **Definição de pronto**: condições objetivas e testes esperados para considerar a tarefa concluída.

## Regra de carregamento no contexto

O conteúdo de `.specs/` **não deve ser carregado automaticamente**. Esta pasta só entra no contexto quando o agente for explicitamente instruído a ler uma spec específica.

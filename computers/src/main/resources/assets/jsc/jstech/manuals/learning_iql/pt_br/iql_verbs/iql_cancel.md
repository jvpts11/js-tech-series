---
section: iql_verbs
order: 375
---
# CANCEL

O CANCEL cancela Operações que ainda estão em andamento. Uma Operação cancelada termina como DISCARDED: devolve o que tinha e libera o que havia reservado. Uma que já terminou fica como terminou.

```iql cancel.iql
QUERY operations
CANCEL 3f2a9c1b
CANCEL * WHERE item = piston AND state = waiting
CANCEL * LIMIT 5
CANCEL *
```

- Depois do CANCEL, digite o id de uma Operação, como o QUERY operations o mostra na coluna id.
- Com *, o CANCEL cancela toda Operação em andamento que o WHERE aceita. O WHERE lê as colunas da tabela operations: id, verb, state, item, moved, requested e priority.
- O LIMIT para depois dessa quantidade.
- CANCEL * sem WHERE cancela todas as Operações em andamento, então olhe o QUERY operations antes.
- Um script ou um job também pode rodar o CANCEL, e um job pode usá-lo para limpar Operações travadas.

Table: As respostas de CANCEL

| Resposta | O que significa |
| --- | --- |
| `cancelled <verb> <item>` | Essa Operação foi cancelada. |
| `cancelled <n> operations` | O CANCEL * cancelou essa quantidade. |
| `no operation in flight matches; QUERY operations lists them` | O CANCEL * não achou nada em andamento que o WHERE aceite. |
| `no operation <id> in flight (see 'ops')` | Nenhuma Operação em andamento tem esse id. Ela pode já ter terminado. |
| `operation <id> has already settled` | A Operação terminou antes de poder ser cancelada. |

## Se algo der errado

> [!PROBLEM] no operation <id> in flight (see 'ops')
> Digite QUERY operations e copie o id da coluna id. Uma Operação que já terminou não pode ser cancelada.

> [!PROBLEM] O CANCEL * cancelou mais do que você queria.
> Nada que foi cancelado volta sozinho. Digite de novo as instruções que as começaram e, da próxima vez, teste o WHERE no QUERY operations antes: ele mostra as mesmas linhas que o CANCEL * pegaria.

> [!SEE] jsc:operation_states, jsc:query_and_select

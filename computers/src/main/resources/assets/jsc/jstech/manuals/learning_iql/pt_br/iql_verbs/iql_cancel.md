---
section: iql_verbs
order: 375
---
# CANCEL

O CANCEL cancela Operações que ainda estão em andamento. Use quando você pediu o item errado, ou uma quantidade grande demais. A Operação cancelada termina como DISCARDED: devolve o que tinha pegado e solta o que tinha reservado. Já uma que terminou antes fica como terminou.

```iql cancel.iql
QUERY operations
CANCEL 3f2a9c1b
CANCEL * WHERE item = piston AND state = waiting
CANCEL * LIMIT 5
CANCEL *
```

- Depois de CANCEL vai o id de uma Operação, que é o da coluna id da QUERY operations. Os seis primeiros caracteres já bastam. CANCEL OPERATION e o id é a mesma coisa.
- Com *, o CANCEL cancela todas as Operações em andamento que passarem pelo WHERE. O WHERE olha as colunas da tabela operations: id, verb, state, item, moved, requested e priority.
- O LIMIT para depois daquela quantidade.
- CANCEL * sem WHERE cancela tudo o que está em andamento, então olhe a QUERY operations antes.
- Um script ou um job também podem usar o CANCEL. Um job, por exemplo, pode limpar as Operações que ficaram presas.

No prompt, o id é a primeira palavra de cada linha. Se quiser escolher as colunas, use a forma longa, como QUERY id, item, state FROM operations.

Table: As respostas do CANCEL

| Resposta | O que significa |
| --- | --- |
| `cancelado <verbo> <item>` | Essa Operação foi cancelada. |
| `<n> operações canceladas` | O CANCEL * cancelou essa quantidade. |
| `nenhuma operação em andamento combina; o QUERY operations as lista` | O CANCEL * não achou nada em andamento que passe pelo WHERE. |
| `nenhuma operação <id> em andamento (veja 'ops')` | Nenhuma Operação em andamento tem esse id. Ela pode já ter terminado. |
| `a operação <id> já foi encerrada` | A Operação terminou antes de dar tempo de cancelar. |

## Se algo der errado

> [!PROBLEM] nenhuma operação <id> em andamento (veja 'ops')
> Olhe a QUERY operations, ou o interac ops, e copie o id. Uma Operação que já terminou não dá mais para cancelar.

> [!PROBLEM] O CANCEL * cancelou mais do que você queria.
> Nada do que foi cancelado volta sozinho. O RETRY roda uma delas de novo ([](jsc:operation_life)). Da próxima vez, teste o WHERE na QUERY operations antes: aparecem as mesmas linhas que o CANCEL * pegaria.

> [!SEE] jsc:operation_states, jsc:query_and_select

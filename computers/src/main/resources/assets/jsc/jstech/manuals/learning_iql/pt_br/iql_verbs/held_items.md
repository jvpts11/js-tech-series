---
section: iql_verbs
order: 377
---
# Quando os itens estão retidos

Outra Operação pode estar retendo os itens de que um pedido precisa: uma trava, ou um craft que os reservou. Você diz ao pedido o que fazer nesse caso.

A {{table}} mostra as escolhas.

Table: O que um pedido faz com itens retidos

| Palavras | O que acontece | Um exemplo |
| --- | --- | --- |
| nenhuma | Espera o tempo do servidor e depois termina RESOURCE_LOCKED. | `SELECT 64 iron_ingot` |
| `WAIT <tempo>` | Espera esse tempo em vez disso. | `SELECT 64 iron_ingot WAIT 5m` |
| `NOWAIT` | Falha na hora. | `CRAFT 16 piston NOWAIT` |
| `SKIP LOCKED` | Pega o que está livre e termina COMPLETED_PARTIAL. | `SELECT 64 iron_ingot SKIP LOCKED` |

SKIP LOCKED serve para os pedidos que pegam itens aos poucos: SELECT, MOVE, DELETE, DROP e SEND. Um CRAFT e um RECEIVE esperam por tudo, ou falham na hora.

## Deadlocks

> [!DEFINE] deadlock
> Duas Operações em que cada uma espera pelo que a outra retém, de modo que nenhuma consegue seguir.

O Mainframe procura deadlocks a cada segundo. Quando encontra um, a Operação de prioridade mais baixa cede, ou a mais nova, com a mesma prioridade. Ela solta o que retinha e termina RESOURCE_LOCKED, com o id da outra Operação como causa, e a outra segue. O log de eventos da rede avisa.

## Se algo der errado

> [!PROBLEM] O pedido termina RESOURCE_LOCKED.
> Algo reteve os itens por mais tempo do que ele esperou. Veja o que está travado com QUERY locks, ou dê a ele um WAIT mais longo.

> [!PROBLEM] SKIP LOCKED é recusado num CRAFT ou num RECEIVE.
> Esses pegam tudo ou nada. Use NOWAIT ou WAIT no lugar.

> [!SEE] jsc:lock_unlock, jsc:priorities, jsc:operation_states

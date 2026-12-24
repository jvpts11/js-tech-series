---
section: iql_verbs
order: 377
---
# Quando os itens estão reservados

Pode acontecer de os itens de que você precisa já estarem reservados para outra Operação: por uma trava ([](jsc:lock_unlock)), ou por um craft que separou eles para si. Eles estão na sua rede, mas já têm dono. Com uma palavra no fim do pedido, você diz o que ele deve fazer nessa hora.

A {{table}} mostra as opções.

Table: O que um pedido faz com itens reservados

| Palavras | O que acontece | Um exemplo |
| --- | --- | --- |
| nenhuma | Espera o tempo do servidor e, se não der, termina como RESOURCE_LOCKED. | `SELECT 64 iron_ingot` |
| `WAIT <tempo>` | Espera o tempo que você disser. | `SELECT 64 iron_ingot WAIT 5m` |
| `NOWAIT` | Falha na hora. | `CRAFT 16 piston NOWAIT` |
| `SKIP LOCKED` | Leva só o que está livre e termina como COMPLETED_PARTIAL. | `SELECT 64 iron_ingot SKIP LOCKED` |

O tempo do servidor é de 60 segundos, a não ser que o dono do servidor tenha mudado. Um tempo se escreve com um número e uma letra: 30s, 10m ou 2h, para segundos, minutos e horas. Sem letra, o número conta segundos.

SKIP LOCKED serve para os pedidos que levam os itens aos poucos: SELECT, MOVE, DELETE, DROP e SEND. Já um CRAFT e um RECEIVE precisam de tudo junto, então ou esperam, ou falham na hora.

## Deadlocks

> [!DEFINE] deadlock
> Duas Operações em que cada uma espera pelo que a outra está segurando, então nenhuma anda.

O Mainframe procura deadlocks a cada segundo. Quando acha um, a Operação de menor prioridade cede, ou a mais nova, se as duas têm a mesma. Ela solta o que estava segurando e termina como RESOURCE_LOCKED, com o id da outra como causa, e a outra segue em frente. O log de eventos da rede conta o que houve.

## Se algo der errado

> [!PROBLEM] O pedido termina como RESOURCE_LOCKED.
> Os itens ficaram reservados por mais tempo do que ele esperou. Veja o que está travado com QUERY locks, ou dê um WAIT maior.

> [!PROBLEM] SKIP LOCKED só se diz de um pedido que pega itens
> Você usou num CRAFT ou num RECEIVE, que precisam de tudo ou nada. Troque por NOWAIT ou WAIT.

> [!SEE] jsc:lock_unlock, jsc:priorities, jsc:operation_states

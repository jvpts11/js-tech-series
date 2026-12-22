---
section: iql_verbs
order: 378
---
# A vida de uma Operação

Uma Operação em andamento pode ser pausada, retomada, receber outra prioridade e ser cancelada. Uma que não foi feita por inteiro pode rodar de novo. O detalhe do Network Interactor faz o mesmo com seus botões.

```iql life.iql
PAUSE OPERATION 3f2a
RESUME OPERATION 3f2a
SET PRIORITY HIGH FOR OPERATION 3f2a
CANCEL OPERATION 3f2a
RETRY OPERATION 3f2a
```

O id é o curto que toda lista mostra. @last nomeia a última Operação que você iniciou.

Uma Operação pausada abre mão da sua fila e mantém o que retém, até ser retomada. O que move itens aqui, um craft, uma Operação composta, um LOCK aquecendo sua cópia, um MIGRATE e um SCRUB podem ser pausados. O que atravessa para uma rede federada está na linha e não pode.

RETRY roda de novo o comando de uma Operação que falhou, ficou travada, foi cancelada ou terminou parcial. A nova Operação fica ligada à antiga no log. Só o RETRY cria uma linha nova: os outros são escritos no histórico da própria Operação.

## Esperar num corpo

> [!DEFINE] corpo
> Os comandos de um procedimento, de um gatilho ou de um job, rodados um depois do outro.

Um corpo pode esperar sem segurar o tick. WAIT FOR OPERATION espera até uma Operação terminar, e @last é a última que o corpo iniciou. WAIT UNTIL STOCK espera até a rede guardar uma quantidade de um item. A comparação pode ser >=, >, <=, < ou =.

```iql nightly.iql
CRAFT 64 torch
WAIT FOR OPERATION @last
SEND 64 torch TO NETWORK 'Base B'
WAIT UNTIL STOCK iron_ingot >= 64 TIMEOUT 10m
CRAFT 16 piston
```

Com TIMEOUT, um corpo cuja espera não chega para ali, e o log de eventos da rede avisa. Sem TIMEOUT, ele espera o tempo que for preciso. WAIT FOR e WAIT UNTIL só funcionam num corpo, como o WAIT.

## Se algo der errado

> [!PROBLEM] nenhuma Operação em andamento tem esse id
> Ela já terminou. Procure-a no log de Operações.

> [!PROBLEM] O corpo para num WAIT, e o log de eventos diz que o tempo acabou.
> O que ele esperava não chegou até o TIMEOUT. Dê um TIMEOUT mais longo, ou confira o que ele espera.

> [!SEE] jsc:cancelling_and_the_log, jsc:priorities, jsc:databases_procedures

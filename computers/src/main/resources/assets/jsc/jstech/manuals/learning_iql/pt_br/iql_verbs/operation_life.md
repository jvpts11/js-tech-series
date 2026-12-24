---
section: iql_verbs
order: 378
---
# A vida de uma Operação

Enquanto uma Operação está em andamento, você pode pausar, continuar, mudar a prioridade dela ou cancelar. E uma que não foi feita por inteiro pode rodar de novo. A aba Operações do programa Rede faz o mesmo com botões ([](jsc:network_interactor)).

```iql life.iql
PAUSE OPERATION 3f2a9c
RESUME OPERATION 3f2a9c
SET PRIORITY HIGH FOR OPERATION 3f2a9c
CANCEL OPERATION 3f2a9c
RETRY OPERATION 3f2a9c
```

O id é o curto, de seis caracteres, que aparece em todas as listas: digite interac ops ou iql QUERY operations no prompt, ou olhe a coluna id no Management Studio. Um pedaço maior do id também serve, mas um menor, nunca. No lugar do id você pode escrever @last, que é a última Operação que você começou nesta rede. Depois de um CRAFT 64 piston, por exemplo, PAUSE OPERATION @last pausa aquele craft.

Pause um trabalho grande quando outra coisa urgente precisar das filas. A Operação pausada larga a fila dela, mas fica com o que já pegou, até você mandar continuar. Dá para pausar o que leva itens de um lugar para outro aqui, um craft, uma Operação composta, um LOCK que está aquecendo a cópia, um MIGRATE e um SCRUB. Já o que está indo para uma rede federada está no meio do caminho, e não para.

O RETRY roda de novo a instrução de uma Operação que falhou, ficou travada, foi cancelada ou terminou parcial. A nova fica ligada à antiga no log. Só o RETRY cria uma linha nova: o resto vai para o histórico da própria Operação.

A {{table}} mostra as respostas.

Table: As respostas sobre uma Operação

| Resposta | O que significa |
| --- | --- |
| `<tipo> <id> pausada` | Ela parou, e espera um RESUME. |
| `<tipo> <id> retomada` | Ela continua, assim que conseguir uma fila de novo. |
| `<tipo> <id> agora em <nível>` | Ela está com a prioridade nova. |
| `<tipo> <id> rodada de novo: <resposta>` | A instrução rodou de novo, e respondeu aquilo. |

## Esperar no meio de um corpo

> [!DEFINE] corpo
> As instruções de um procedimento, de um gatilho ou de um job, que rodam uma depois da outra.

Um corpo sabe esperar sem travar o jogo. WAIT FOR OPERATION espera uma Operação terminar, e ali @last é a última que o próprio corpo começou. WAIT UNTIL STOCK espera a rede ter uma quantidade de um item. A comparação pode ser >=, >, <=, < ou =.

```iql nightly.iql
CRAFT 64 torch
WAIT FOR OPERATION @last
SEND 64 torch TO NETWORK 'Base B'
WAIT UNTIL STOCK iron_ingot >= 64 TIMEOUT 10m
CRAFT 16 piston
```

Linhas assim vão entre as chaves de um procedimento, com um ponto e vírgula depois de cada uma ([](jsc:databases_procedures)). Com TIMEOUT, se a espera passar do tempo, o corpo para ali, e o log de eventos da rede avisa. Sem TIMEOUT, ele espera o quanto precisar. WAIT FOR e WAIT UNTIL só funcionam dentro de um corpo, como o WAIT.

## Se algo der errado

> [!PROBLEM] nenhuma Operação em andamento tem o id <id>
> Ela já terminou, ou você digitou menos que os seis caracteres. Procure no log de Operações ([](jsc:cancelling_and_the_log)).

> [!PROBLEM] <tipo> <id> não pode ser pausada: termina num instante ou é trabalho de outra máquina
> Deixe ela terminar, ou cancele com CANCEL.

> [!PROBLEM] o log não tem Operação falha, travada ou descartada com o id <id>
> O RETRY é para uma que não foi feita por inteiro, e o log só guarda as últimas 256 Operações. Digite a instrução dela de novo.

> [!PROBLEM] O corpo para num WAIT, e o log de eventos diz que o tempo acabou.
> O que ele esperava não chegou dentro do TIMEOUT. Dê um TIMEOUT maior, ou confira o que ele está esperando.

> [!SEE] jsc:cancelling_and_the_log, jsc:priorities, jsc:databases_procedures

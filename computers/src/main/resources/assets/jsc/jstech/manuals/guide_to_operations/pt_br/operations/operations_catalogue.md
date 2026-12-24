---
section: operations
order: 133
icon: jsc:mainframe
---
# O catálogo de Operações

Aqui estão todas as Operações que a rede conhece, e o que cada uma faz. A maioria tem o nome de um comando de banco de dados, então, se você já viu um pouco de SQL, vai reconhecer várias.

> [!DEFINE] IQL
> Item Query Language, ou linguagem de consulta de itens: a linguagem da própria rede. É nela que você escreve o que quer que seja feito, como SELECT 64 iron_ingot.

> [!DEFINE] instrução
> Uma linha completa de IQL: uma ação, uma pergunta ou um comando de manutenção.

> [!DEFINE] verbo
> A palavra que começa uma instrução de IQL, como SELECT ou QUERY.

> [!DEFINE] placa de uso pessoal
> Uma placa no computador que pede o UPDATE. Ela faz, para esse computador, o trabalho de uma fornalha, de uma mesa de encantamentos ou de uma bigorna.

A {{table}} mostra todas elas.

Table: Todas as Operações

| Operação | O que faz | Um exemplo |
| --- | --- | --- |
| `SELECT` | Tira itens do armazenamento e leva para o computador que pediu. | `SELECT 64 iron_ingot` |
| `INSERT` | Guarda no armazenamento da rede os itens que estão no computador. | `INSERT 64 cobblestone` |
| `MOVE` | Leva itens de um servidor para outro, ou entre um servidor e um barramento com nome. | `MOVE 64 cobblestone FROM <server> TO <server>` |
| `DELETE` | Manda itens para fora da rede, pelo barramento que você indicar depois do TO. Não destrói nada. | `DELETE 64 cobblestone TO '<bus name>'` |
| `DROP` | Destrói itens de vez. | `DROP 64 cobblestone` |
| `CRAFT` | Crafta itens que a rede sabe fazer, em máquinas ou em etapas. | `CRAFT 64 torch` |
| `UPDATE` | Modifica um item guardado na rede, com uma placa de uso pessoal. | `UPDATE 1 iron_pickaxe SET REPAIR` |
| `ANALYZE` | Mantém o índice em dia. Olha só os servidores que mudaram, e esquece os que saíram da rede. | `ANALYZE` |
| `REINDEX` | Refaz o índice inteiro, lendo todos os discos. | `REINDEX` |
| `VACUUM` | Tira do índice as linhas que não guardam nada, ou que apontam para um servidor que não está mais na rede. | `VACUUM` |
| `LOCK` | Reserva itens, e quem precisar deles espera. Pode ter nome, prazo e uma cópia na memória. | `LOCK 64 iron_ingot AS 'rocket' FOR 30m` |
| `UNLOCK` | Solta uma reserva, pelo nome dela ou pelo item. | `UNLOCK 'rocket'` |
| `SEND` | Manda itens para uma rede federada, ou para a rede de outro mod. | `SEND 64 iron_ingot TO NETWORK 'Base B'` |
| `RECEIVE` | Pede itens a uma rede federada, ou à rede de outro mod. | `RECEIVE 64 iron_ingot FROM NETWORK 'Base B'` |
| `MIGRATE` | Muda itens para os discos de um certo tipo. | `MIGRATE HOT 50 TO TIER nvme` |
| `SCRUB` | Lê todos os discos e conserta o que uma cópia ou a paridade consegue consertar. | `SCRUB` |
| `BACKUP` | Um backup feito pelas tarefas do Serviço de Backup. | Nenhum: quem começa é o Serviço de Backup. |
| `RESTORE` | Traz um backup de volta. | `RESTORE BACKUP 'nightly'` |
| `EXPORT` | Grava uma tabela ou um log em um arquivo. | `EXPORT LOG OPERATIONS TO 'ops.txt'` |
| `COMPOSED` | Uma Operação só, feita de vários passos, como reservar, craftar e enviar. | `LOCK FETCH CRAFT 64 torch` |
| `SAMPLE` | Leva itens, ou dados da própria rede, para um dataset que ensina um modelo. | `SAMPLE 512 iron_ingot INTO 'iron.ds'` |
| `TRAIN` | Ensina um dataset a um modelo, num Servidor de IA ou num computador. | `TRAIN 'smith' ON 'iron.ds'` |
| `INFER` | Gera itens com um modelo carregado. | `INFER 64 iron_ingot` |
| `LOAD` | Coloca um modelo na memória de vídeo de uma máquina, pronto para trabalhar. | `LOAD 'smith' ON ai-1` |
| `RUN` | Dá trabalho a uma máquina que outro mod colocou na rede. | `RUN mymod:accel_run` |
| `OPTIMIZE` | Um computador quântico escolhe a melhor opção entre muitas: as receitas de um craft, os servidores dele, ou a ordem da fila. | O próprio Mainframe pede |
| `CRACK` | Um computador quântico descobre a chave de uma carteira. | `quizkit shor trc1q...` |
| `FETCH` | Traz itens de uma rede federada, para um pedido em que eles faltam. | Nenhum: quem começa é a rede. |
| `STORE` | Guarda em uma rede federada os itens que não couberam na sua. | Nenhum: quem começa é a rede. |

Os nomes da primeira coluna são verbos do IQL ([](jsc:query_and_select)), menos BACKUP, COMPOSED, CRACK, FETCH, OPTIMIZE e STORE. O BACKUP vem do Serviço de Backup, uma Operação composta é escrita pelos passos dela, e FETCH e STORE a própria rede começa, quando falta item num pedido ou quando sobra ([](jsc:wan_gateways)). OPTIMIZE e CRACK são coisa de computador quântico ([](jsc:quantum_work)), e SAMPLE, TRAIN, INFER e LOAD são de inteligência artificial ([](jsc:ai_statements)). Já QUERY, COUNT e CHECK CRAFT só leem a rede, então nem são Operações. O livro Aprendendo IQL tem uma página para cada verbo: UPDATE em [](jsc:update_cards), LOCK em [](jsc:lock_unlock), SEND e RECEIVE em [](jsc:send_receive), as compostas em [](jsc:composed_operations), MIGRATE e o resto da manutenção em [](jsc:upkeep_requests), RUN em [](jsc:iql_run), e como pausar e tentar de novo em [](jsc:operation_life).

Mas calma, não precisa decorar nada disso: o programa Rede manda a maioria por você quando você clica. O IQL é para quando você quiser dizer exatamente o que fazer ([](jsc:iql)).

O UPDATE funciona em três etapas. O item sai da rede com um SELECT, a placa trabalha nele, e o resultado volta para a rede com um INSERT. A placa fica no computador que fez o pedido ([](jsc:workshop)).

A {{table}} mostra o que cada placa faz.

Table: As placas do UPDATE

| Placa | O que ela faz num UPDATE |
| --- | --- |
| Placa de Fornalha | `SMELT` |
| Placa de Encantamento | `ENCHANT` |
| Placa de Bigorna | `REPAIR, COMBINE, NAME` |

O trabalho da placa gasta energia do computador em que ela está, a não ser que o servidor tenha escolhido outro preço nas configurações ([](jsc:workshop)). Um nome sem prefixo, como iron_ingot, é sempre o item do Minecraft com esse nome.

> [!WARNING] O DROP destrói os itens de vez, e não existe jeito de trazer eles de volta.

## Se algo der errado

> [!PROBLEM] A resposta diz "a rede não estava guardando o", e depois o nome de um item.
> A rede não tem esse item. Guarde ele primeiro ([](jsc:storage_servers)), ou confira o nome.

> [!PROBLEM] A resposta diz que a placa não conseguiu: nada a mudar, caro demais ou níveis de menos.
> Confira o item. A placa precisa ter o que mudar nele, e, como na mesa de encantamentos, um encantamento exige que você tenha o nível dele.

> [!PROBLEM] A resposta diz "quem pediu não estava aqui".
> A placa trabalha para o jogador que pediu, como uma bigorna ou uma mesa de encantamentos faria, então ele precisa estar no jogo. Peça de novo quando ele estiver.

> [!PROBLEM] Um nome é recusado como desconhecido.
> O verbo está escrito errado, ou o item é de outro mod e precisa do nome completo, como mymod:steel_ingot ([](jsc:iql_errors)).

> [!SEE] jsc:operation_states, jsc:iql

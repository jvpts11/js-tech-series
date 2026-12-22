---
section: operations
order: 133
icon: jsc:mainframe
---
# O catálogo de Operações

Aqui está cada Operação que a rede conhece, e o que ela faz. A maioria dos nomes vem dos comandos de bancos de dados, então, se você conhece um pouco de SQL, já conhece muitas delas.

> [!DEFINE] IQL
> Linguagem de Consulta de Itens: a linguagem própria da rede, na qual você digita o trabalho que quer fazer, como SELECT 64 iron_ingot.

> [!DEFINE] instrução
> Uma instrução do IQL: uma ação, uma pergunta ou um comando de manutenção.

> [!DEFINE] verbo
> A palavra que inicia uma instrução do IQL, como SELECT ou QUERY.

> [!DEFINE] cartão de uso pessoal
> Uma placa de oficina no computador que pede um UPDATE. A placa faz o trabalho para esse computador.

A {{table}} mostra todas as Operações.

Table: Todas as Operações

| Operação | O que faz | Um exemplo |
| --- | --- | --- |
| `SELECT` | Retira itens do armazenamento e os leva para o computador que pediu. | `SELECT 64 iron_ingot` |
| `INSERT` | Coloca no armazenamento da rede os itens que o computador tem. | `INSERT 64 cobblestone` |
| `MOVE` | Move itens entre dois servidores, ou entre um servidor e um barramento indicado. | `MOVE 64 cobblestone FROM <server> TO <server>` |
| `DELETE` | Envia itens para fora da rede, pelo barramento indicado depois de TO. Não destrói nada. | `DELETE 64 cobblestone TO '<bus name>'` |
| `DROP` | Destrói itens para sempre. | `DROP 64 cobblestone` |
| `CRAFT` | Fabrica itens que a rede produz, em máquinas ou em etapas. | `CRAFT 64 torch` |
| `UPDATE` | Altera um item que a rede guarda, com um cartão de uso pessoal. | `UPDATE 1 iron_pickaxe SET REPAIR` |
| `ANALYZE` | Mantém o índice atualizado. Olha apenas os servidores que mudaram e descarta as entradas dos servidores que saíram. | `ANALYZE` |
| `REINDEX` | Reconstrói o índice inteiro a partir de todos os discos. | `REINDEX` |
| `VACUUM` | Remove as entradas do índice que não guardam nada ou que apontam para um servidor que não está mais na rede. | `VACUUM` |
| `LOCK` | Reserva itens, para que outras Operações esperem por eles, com nome, tempo e cópia na memória, se você quiser. | `LOCK 64 iron_ingot AS 'rocket' FOR 30m` |
| `UNLOCK` | Libera uma reserva, pelo nome ou pelo item. | `UNLOCK 'rocket'` |
| `SEND` | Envia itens para uma rede federada, ou para a rede de outro mod. | `SEND 64 iron_ingot TO NETWORK 'Base B'` |
| `RECEIVE` | Pede itens a uma rede federada, ou à rede de outro mod. | `RECEIVE 64 iron_ingot FROM NETWORK 'Base B'` |
| `MIGRATE` | Move itens para os discos de um tier. | `MIGRATE HOT 50 TO TIER nvme` |
| `SCRUB` | Lê todos os discos e conserta o que uma cópia ou paridade consegue consertar. | `SCRUB` |
| `BACKUP` | Um backup que os jobs do Backup Service fizeram. | Nenhum: o Backup Service o inicia. |
| `RESTORE` | Coloca um backup de volta. | `RESTORE BACKUP 'nightly'` |
| `EXPORT` | Grava uma tabela ou um log num arquivo. | `EXPORT LOG OPERATIONS TO 'ops.txt'` |
| `COMPOSED` | Uma Operação feita de passos, como uma trava, um craft e um envio. | `LOCK FETCH CRAFT 64 torch` |
| `OPTIMIZE` | Um computador quântico escolhe a melhor entre muitas: as receitas de um craft, os servidores dele, ou a ordem em que a fila roda. | O Mainframe pede sozinho |
| `CRACK` | Um computador quântico acha a chave de uma carteira. | `quizkit shor trc1q...` |
| `FETCH` | Traz itens de uma rede federada, para um pedido que não os tem em quantidade suficiente. | Nenhum: a rede a inicia. |
| `STORE` | Guarda numa rede federada itens para os quais a rede não tem espaço. | Nenhum: a rede a inicia. |

Cada nome da primeira coluna é um verbo do IQL ([](jsc:query_and_select)), exceto BACKUP, COMPOSED, CRACK, FETCH, OPTIMIZE e STORE. O BACKUP vem do Backup Service, uma Operação composta se escreve como seus passos, e a rede inicia FETCH e STORE sozinha para pedidos e excedentes ([](jsc:wan_gateways)). OPTIMIZE e CRACK são trabalho de um computador quântico ([](jsc:quantum_work)). QUERY, COUNT e CHECK CRAFT apenas leem a rede, por isso não são Operações. O livro Aprendendo IQL explica cada verbo em sua própria entrada: UPDATE em [](jsc:update_cards), LOCK em [](jsc:lock_unlock), SEND e RECEIVE em [](jsc:send_receive), as compostas em [](jsc:composed_operations), MIGRATE e o resto da manutenção em [](jsc:upkeep_requests), e pausar e repetir em [](jsc:operation_life).

O programa Rede envia a maioria delas para você quando você clica, então você não precisa digitá-las. No IQL você pode dizer exatamente o que quer ([](jsc:iql)).

O UPDATE funciona em três etapas. O item é retirado da rede com um SELECT, a placa trabalha nele, e o resultado é devolvido com um INSERT. A placa é uma placa de oficina no computador que pediu ([](jsc:workshop)).

A {{table}} mostra as placas do UPDATE.

Table: As placas do UPDATE

| Placa | Suas ações de UPDATE |
| --- | --- |
| Placa de Fornalha | `SMELT` |
| Placa de Encantamento | `ENCHANT` |
| Placa de Bigorna | `REPAIR, COMBINE, NAME` |

Quem pediu paga o preço de experiência da placa, exceto na fundição. Um nome sem prefixo, como iron_ingot, significa o item do Minecraft com esse nome.

> [!WARNING] DROP destrói itens para sempre, e nada os traz de volta.

## Se algo der errado

> [!PROBLEM] O resultado diz "a rede não estava guardando o", seguido de um item.
> A rede não tem esse item. Armazene-o primeiro ([](jsc:storage_servers)) ou confira o nome.

> [!PROBLEM] O resultado diz que a placa não conseguiu fazer: nada para alterar, custo alto demais ou níveis insuficientes.
> Confira o item. Uma placa precisa de algo para alterar, e o jogador que pediu precisa de níveis suficientes para o trabalho.

> [!PROBLEM] O resultado diz que quem pediu não estava presente para pagar.
> O jogador que pediu precisa estar presente para pagar a experiência. Peça de novo com ele presente.

> [!SEE] jsc:operation_states, jsc:iql

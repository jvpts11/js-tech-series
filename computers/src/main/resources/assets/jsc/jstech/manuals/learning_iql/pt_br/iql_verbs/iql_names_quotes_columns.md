---
section: iql_verbs
order: 365
---
# Nomes, aspas e colunas

Toda instrução começa com um verbo, a palavra que diz o que ela faz, como SELECT ou QUERY. Depois do verbo vem o item ou a tabela em que ela mexe. Por fim vêm as cláusulas, e cada uma acrescenta um detalhe: WHERE escolhe as linhas, ORDER BY coloca elas em ordem e LIMIT corta a lista.

Nos verbos e nas cláusulas, tanto faz maiúscula ou minúscula: query items e QUERY Items são a mesma coisa. Um nome sem dois-pontos é de um item do próprio Minecraft, então cobblestone quer dizer minecraft:cobblestone. Já um item de mod leva o nome do mod na frente, como jscore:tin_ingot. O IQL separa o que você escreve em três tipos de texto, e lê cada um de um jeito, então vale a pena conhecer os três.

A {{table}} mostra quais são.

Table: Os três tipos de texto

| Tipo | Como você escreve |
| --- | --- |
| Palavra | Qualquer sequência sem espaço, parêntese, aspas ou sinal de comparação, como iron_ingot ou qty. |
| Número | Um número inteiro, como 64. Com o sinal de porcentagem, ele vira uma porcentagem. |
| Texto entre aspas | Texto entre aspas simples ou duplas, como 'Old Faithful'. Este pode ter espaços. |

Um sinal de comparação, como = ou <, é sempre uma parte separada, com espaço em volta ou sem. Por isso qty<100 e qty < 100 dão no mesmo: qty, < e 100.

Já o ponto e vírgula, não. Ele é do Management Studio, onde termina cada instrução ([](jsc:studio_queries)). No prompt, e num arquivo que você roda com o run, não coloque nenhum: o IQL leria ele como a última letra da sua última palavra.

## Onde cada tipo é aceito

A {{table}} diz qual dos três vale em cada lugar da instrução.

Table: O que cada lugar de uma instrução aceita

| O lugar na instrução | O que o IQL aceita ali |
| --- | --- |
| O item depois do verbo | Uma palavra, para o id, ou texto entre aspas, para o nome que o jogo mostra, como "Oak Planks". |
| O nome depois de FROM ou TO | Uma palavra, ou texto entre aspas quando o nome tem espaço, como 'Main Storage'. |
| O nome de um barramento, de uma interface ou de um roteador depois de SET ou RENAME | Uma palavra ou texto entre aspas, então 'Ore in' funciona. |
| O item depois de WITH | Uma palavra, para o id. |
| O nome que a bigorna dá, depois de SET NAME | Texto entre aspas, com até 50 caracteres. |
| O valor no WHERE ou no IF | Uma palavra, um número ou texto entre aspas. |
| O campo no WHERE ou no IF | Uma palavra. |
| O nome de uma instrução salva, depois de CREATE ou DROP | Uma palavra, com até 64 caracteres. |

O id de um item não tem espaços, então basta escrever: SELECT 32 oak_planks. O nome que o jogo mostra pode ter, então ele vai entre aspas: SELECT 32 "Oak Planks". Nos dois, tanto faz maiúscula ou minúscula.

A rede procura o nome primeiro no que ela guarda, e depois em todos os itens do jogo. Por isso CRAFT "Piston" funciona mesmo quando ela não tem nenhum pistão. O nome precisa estar inteiro: "Planks" não acha Oak Planks. E às vezes a rede não tem nada com aquele nome, e mais de um item se chama assim, como o lingote de estanho de dois mods. Aí ela recusa a instrução e mostra os ids, para você escrever o do item que quer. Os nomes são os do servidor, então num servidor dedicado eles ficam em inglês. As chamadas Operations do Sigma também aceitam o nome mostrado.

Barramentos e servidores também podem ter espaço no nome, e aí vão entre aspas do mesmo jeito: SET BUS 'Ore in' ON, ou SELECT 64 iron_ingot FROM 'Main Storage'.

## Colunas e campos

Uma tabela é uma lista que a rede mantém, e as colunas são o que ela sabe sobre cada linha. Estas são as tabelas, com as colunas de cada uma:

Table: As tabelas e as colunas delas

| Tabela | Colunas |
| --- | --- |
| `items` | item, qty, server, tag, enchant |
| `servers` | name, used, free, era |
| `disks` | disk, server, tier, size, used, free |
| `operations` | id, verb, state, item, moved, requested, priority, by, day, query |
| `recipes` | recipe, where, machine, chance |
| `computers` | name, kind, era, state, os |
| `events` | event, name, state, starts, ends |
| `power` | server, row, watts, on |
| `local` | item, qty, tag, enchant |
| `locks` | item, qty, tag, enchant, name, owner, left, warm, network |
| `models` | name, kind, parameters, bytes, window, file, host, loaded |
| `inventory` | item, qty, slot, tag, enchant |

As colunas used, free e size contam itens. No disco em que o sistema de um servidor está instalado, o free é menor do que a conta de size menos used, porque o sistema e os arquivos dele também ocupam espaço. Em `operations`, state é pending, running, waiting, locked, done, partial, failed ou discarded, by diz quem pediu, day é o dia do mundo em que ela terminou, e query é a instrução que começou tudo. Em `recipes`, where é o nome do Computador de Crafting que guarda a receita. Em `events`, starts e ends são minutos do relógio do mundo, contados a partir de agora.

A tabela `local` é o que este computador tem no armazenamento dele, que é para onde um SELECT traz as coisas. A `locks` lista as travas feitas à mão, uma por linha ([](jsc:lock_unlock)). A `inventory` é o que você está carregando, e só dá para ler ela num prompt em que você mesmo digita ([](jsc:insert_delete_move_drop)). A rede ainda tem algumas tabelas de sistema, sobre os bancos de dados e os jobs ([](jsc:databases_master)).

Um item tem mais campos do que a tabela mostra. No WHERE, você pode comparar qualquer um destes:

Table: Os campos de um item

| Campo | O que ele guarda |
| --- | --- |
| `item` | O nome interno do item, sem o nome do mod, como iron_ingot. |
| `name` | O nome que o jogo mostra. |
| `qty` | A quantidade. count e amount são a mesma coisa. |
| `server` | O servidor em que a linha está. Só uma QUERY compara este campo: num SELECT ou num MOVE, o servidor vai depois do FROM. |
| `damaged` | true ou false. |
| `durability` | Quanto resta da durabilidade, em porcentagem, de 0 a 100. Um item que não se gasta dá 100. |
| `tag` | A primeira tag do item. |
| `enchant` | Os encantamentos, escritos como texto. |

## Comentários

Um comentário é uma anotação sua, que a rede pula. Ele começa com dois hifens, --. Num script do Management Studio, pode ficar em qualquer lugar, e vai até o fim da linha. Num arquivo que você roda com o run, os hifens precisam abrir a linha. O Management Studio também sabe perguntar um valor para você na hora de rodar: veja os modelos dele em ([](jsc:studio_templates)).

> [!DEFINE] verbo
> A palavra que abre uma instrução e diz o que ela faz, como SELECT ou QUERY.

> [!DEFINE] cláusula
> Uma palavra que acrescenta um detalhe à instrução, como WHERE, ORDER BY ou LIMIT. As cláusulas vêm depois do item.

> [!DEFINE] coluna
> Um dos campos que uma QUERY mostra de uma tabela. Os mesmos nomes servem no WHERE e no ORDER BY.

## Se algo der errado

> [!PROBLEM] item desconhecido: Old Faithful
> Nenhum item mostra esse nome nem tem esse id. Compare com o nome que o jogo mostra, ou rode QUERY items e olhe a coluna item.

> [!PROBLEM] token inesperado: Storage
> Você escreveu um nome de duas palavras sem aspas, como em FROM Main Storage. Coloque o nome inteiro entre aspas: FROM 'Main Storage'.

> [!PROBLEM] vários itens usam o nome <nome>: escreva o id do que você quer, um destes: <ids>
> Dois mods têm um item com esse nome. Copie da mensagem o id do que você quer.

> [!PROBLEM] Uma linha que você esperava não aparece na resposta.
> Um dos campos que você digitou não existe nessa tabela, então a comparação dá sempre falso. Confira o nome na {{table:-2}} e na {{table:-1}}.

> [!SEE] jsc:query_and_select, jsc:clauses_priority_if_with

---
section: iql_verbs
order: 374
---
# PRIORITY, IF, OFFER e WITH

As palavras que vêm depois do item são as cláusulas. Você escreve elas na ordem que quiser, mas cada uma só uma vez. Cada verbo aceita algumas, e recusa as outras com uma mensagem, como "IF não é válido em uma leitura". A tabela mostra o que cada um aceita.

Table: As cláusulas que cada verbo aceita

| Verbo | As cláusulas que ele aceita |
| --- | --- |
| `QUERY` | WHERE, ORDER BY e LIMIT. TO, IF e PRIORITY são recusadas. Com FROM, é a forma longa, que lê tabelas ([](jsc:databases_tables)). |
| `SELECT` | FROM (opcional, um servidor), WHERE, IF, ORDER BY, LIMIT e PRIORITY. TO é recusado. |
| `INSERT` | FROM (opcional, um barramento ou INVENTORY), IF e PRIORITY. WHERE só funciona com FROM INVENTORY. TO é recusado. |
| `DELETE` | TO (obrigatório, um barramento), WHERE, IF, ORDER BY, LIMIT e PRIORITY. FROM é aceito, mas não faz nada. |
| `MOVE` | FROM e TO (os dois obrigatórios), WHERE, IF, ORDER BY, LIMIT e PRIORITY. |
| `DROP` | WHERE, IF, ORDER BY, LIMIT e PRIORITY. FROM é ignorado, e TO é recusado. |
| `CRAFT` | IF e PRIORITY. WHERE, ORDER BY, LIMIT, FROM e TO são aceitos, mas não fazem nada. |
| `COUNT` | WHERE, ORDER BY e LIMIT. IF, FROM, TO e PRIORITY são aceitos, mas não fazem nada. |
| `LOCK, UNLOCK` | IF. WHERE, ORDER BY, LIMIT e PRIORITY são aceitos, mas não fazem nada. |
| `UPDATE` | SET (obrigatório), FROM (opcional, um servidor), WHERE, IF, ORDER BY, LIMIT e PRIORITY. TO é recusado. |
| `SEND, RECEIVE` | TO ou FROM com a outra rede (obrigatório), IF e PRIORITY. |
| `CANCEL` | WHERE e LIMIT, só depois de CANCEL \*. |
| `ANALYZE, VACUUM, REINDEX` | Nenhuma cláusula. Só uma palavra de objeto, que é ignorada. |

O que entra por um barramento, com INSERT ou MOVE, não liga para WHERE, ORDER BY nem LIMIT: vem o item que você disse ou, com um asterisco, tudo o que estiver no barramento.

Algumas palavras servem para uma coisa só e têm página própria. WAIT, NOWAIT e SKIP LOCKED são para os itens que outra Operação está segurando ([](jsc:held_items)). AS, FOR, IN MEMORY e USING LOCK são das travas ([](jsc:lock_unlock)). E NETWORK é para as outras redes ([](jsc:send_receive)).

## PRIORITY

PRIORITY define o nível de cada Operação que a instrução coloca na fila ([](jsc:priorities)). O normal é MEDIUM, e o nível vai depois da palavra, como PRIORITY HIGH.

Table: Os cinco níveis

| Nível | O rótulo curto nas listas |
| --- | --- |
| `LOW` | `BAIXA` |
| `MEDIUM_LOW` | `MÉD-` |
| `MEDIUM` | MÉD, o normal |
| `MEDIUM_HIGH` | `MÉD+` |
| `HIGH` | `ALTA` |

NORMAL é a mesma coisa que MEDIUM. Hífen vale como sublinhado, e tanto faz maiúscula ou minúscula, então medium-high é MEDIUM_HIGH.

## IF

O IF só deixa a instrução rodar se uma condição for verdadeira. A condição se escreve como a de um WHERE ([](jsc:query_and_select)), e a rede confere antes de rodar, olhando quanto ela tem daquele item. Por isso CRAFT 64 torch IF qty < 64 só faz tochas quando a rede tem menos de 64.

A {{table}} mostra os campos que um IF pode olhar.

Table: Os campos que um IF pode olhar

| Campo | O que ele compara |
| --- | --- |
| `qty, count, amount` | Quanto a rede tem do item, somando todas as cópias. |
| `item` | O id do item, ou \* para qualquer item. |
| `name` | O nome que o jogo mostra, ou o item como você digitou, se a rede não tiver nenhum. |
| Qualquer outro campo | Nunca dá verdadeiro, então a instrução não roda. |

Quando a condição é falsa, a instrução não roda, e isso não é um erro. A resposta só avisa: "o IF não se cumpriu, então o SELECT não foi executado", com o verbo que você digitou. Num arquivo, ele segue para a linha de baixo.

O WHERE e o IF se parecem, mas perguntam coisas diferentes. O WHERE escolhe em quais cópias ou tipos de item a instrução vai mexer. Já o IF decide se ela roda ou não.

## WITH

O WITH dá o segundo item do UPDATE: o material do REPAIR, ou o item que o COMBINE junta. Ele vem depois da palavra da ação. A única outra instrução que tem WITH é o RUN, e lá ele dá os campos do trabalho ([](jsc:iql_run)).

Se a rede tiver mais de um tipo desse item, diga entre aspas, logo depois dele, qual você quer: `UPDATE 1 iron_sword SET COMBINE WITH enchanted_book 'Sharpness V'`. A rede procura essas palavras no nome do item e nos encantamentos dele. Se existe mais de um tipo e você não diz qual, ela recusa e mostra a lista.

## OFFER

O OFFER escolhe uma das três ofertas de encantamento, e vem depois de ENCHANT. Depois da palavra você digita 1, 2 ou 3. O que cada oferta quer dizer está em ([](jsc:update_cards)).

## Se algo der errado

> [!PROBLEM] <CLÁUSULA> foi dito duas vezes
> Cada cláusula entra uma vez só. Se você tem duas condições, junte as duas com AND num mesmo WHERE.

> [!PROBLEM] <AÇÃO> não aceita WITH
> Tire o WITH. SMELT, ENCHANT e NAME não usam.

> [!PROBLEM] COMBINE precisa de WITH e do item que acrescenta
> Coloque WITH e o segundo item.

> [!PROBLEM] token inesperado: WITH
> O WITH vai depois da palavra da ação de um UPDATE.

> [!PROBLEM] uma oferta é 1, 2 ou 3, não <n>
> Digite 1, 2 ou 3 depois de OFFER.

> [!PROBLEM] esperava uma oferta depois de OFFER (1, 2 ou 3)
> Faltou o número. Ele vai logo depois da palavra OFFER.

> [!PROBLEM] nível de prioridade desconhecido: <palavra> (esperado LOW, MEDIUM_LOW, MEDIUM, MEDIUM_HIGH ou HIGH)
> Digite uma das cinco palavras de nível.

> [!PROBLEM] IF não é válido em uma leitura
> Uma QUERY não aceita IF. Para escolher as linhas, use o WHERE.

> [!SEE] jsc:priorities, jsc:update_cards, jsc:iql_count

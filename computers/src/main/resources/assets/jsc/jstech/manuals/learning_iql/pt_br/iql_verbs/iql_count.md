---
section: iql_verbs
order: 367
---
# COUNT

O COUNT responde quantos. Com um item depois dele, ele diz quanto daquele item a rede tem. Com uma tabela, diz quantas linhas dela cumprem uma condição.

```iql count.iql
COUNT iron_ingot
COUNT "Iron Ingot"
COUNT iron_pickaxe WHERE damaged = true
COUNT items WHERE qty > 100
```

## Contando um item

COUNT iron_ingot responde uma linha só, com o item e a quantidade, mesmo que não tenha nenhum. Você pode escrever o id do item, ou o nome dele entre aspas. Todas as variantes entram na mesma conta, até as gastas e as encantadas. Se você só quer algumas, use um WHERE: a terceira linha do exemplo conta só as picaretas gastas.

## Contando as linhas de uma tabela

COUNT items WHERE qty > 100 percorre a tabela items, em que cada tipo de item é uma linha. Então ele responde de quantos tipos você tem mais de 100 itens, sem somar as quantidades. No Management Studio, e num programa em Sigma, a resposta traz o número, como "12 linhas" ([](jsc:studio_queries)). Já o prompt mostra as próprias linhas, como faz numa QUERY.

Para ver só o número em qualquer prompt, use a forma longa da QUERY, com FROM ([](jsc:databases_tables)). COUNT(*) conta as linhas, e SUM(qty) soma as quantidades. No próximo exemplo, a primeira linha responde essa mesma pergunta, e a segunda diz quantos itens a rede tem ao todo.

```iql numbers.iql
QUERY COUNT(*) FROM items WHERE qty > 100
QUERY SUM(qty) FROM items
```

O COUNT até lê uma cláusula IF, mas não faz nada com ela: a resposta vem do mesmo jeito.

## Se algo der errado

> [!PROBLEM] esperava um item
> O COUNT precisa de um item ou de uma tabela depois dele, como COUNT iron_ingot ou COUNT items.

> [!PROBLEM] item desconhecido: <palavra>
> Nenhum item e nenhuma tabela tem esse nome. Confira o id, ou escreva o nome do item entre aspas.

> [!PROBLEM] O COUNT não acha nenhum, e você tem o item com você.
> O COUNT pergunta para a rede. O que você está carregando, e o que está no armazenamento deste computador, só conta depois de um INSERT ([](jsc:insert_delete_move_drop)).

> [!SEE] jsc:query_and_select

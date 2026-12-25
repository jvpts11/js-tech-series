---
section: iql_recipe_list
order: 414
icon: jsc:mainframe
---
# Um relatório salvo

Um relatório é uma consulta que você salva com um nome, para olhar os mesmos números de novo mais tarde. No IQL, isso se chama view ([](jsc:iql_views)). Cada vez que você roda uma, ela lê a rede outra vez, então os números são sempre os de agora.

Quem guarda views é o Midsoft IQL Server, o Prophet YourIQL da versão 5.0 em diante e o Prophet Database. Numa rede com o NextgreIQL, ou com um YourIQL mais antigo que a versão 5.0, o CREATE VIEW é recusado.

> [!DEFINE] Linha
> Uma linha de um resultado. Na tabela items, cada linha é um tipo de item.

Table: Do que a receita precisa

| O que | Precisa ter |
| --- | --- |
| Motor | Um que guarde views, rodando no Mainframe, como o Midsoft IQL Server que já vem nele |
| Programa | Nenhum, no prompt; o IQL Server Management Studio, da Legacy em diante, se você quiser uma grade para salvar ([](jsc:studio_overview)) |

1. Digite a linha CREATE VIEW no prompt, com iql na frente. A resposta é "view stock_report criado".
2. Digite iql QUERY stock_report para ler o relatório. O prompt mostra o nome de cada item, onde ele está e quanto tem.
3. Para ver todas as colunas, abra o IQL Server Management Studio e rode QUERY stock_report; nele. E para guardar os resultados em um arquivo, escolha antes Resultados em Arquivo, no menu Consulta.

A {{table}} mostra as linhas para um relatório.

```table
{"caption": "Linhas para um relatório", "rows": [[{"words": "Salvar"}, {"literal": "CREATE VIEW stock_report AS QUERY items WHERE qty > 0 ORDER BY qty DESC LIMIT 20"}], [{"words": "Ler"}, {"literal": "QUERY stock_report"}], [{"words": "Apagar"}, {"literal": "DROP VIEW stock_report"}], [{"words": "Um que soma, por tag"}, {"literal": "CREATE VIEW by_tag AS QUERY tag, SUM(qty) AS total FROM items GROUP BY tag ORDER BY total DESC"}]]}
```

O nome de uma view tem no máximo 64 caracteres. Só não use o nome de uma tabela: se a view se chamar items, o QUERY items passa a rodar ela, e não a tabela.

A última linha da tabela é uma consulta escrita por inteiro, com as colunas e o FROM. Desse jeito, ela também soma, agrupa e junta tabelas ([](jsc:databases_tables)).

O Resultados em Arquivo salva a grade como um arquivo CSV, que é uma tabela em texto simples, que qualquer planilha abre. Se você não tem o estúdio, digite EXPORT TABLE items TO 'stock.csv' no prompt, e a tabela inteira vai para um arquivo desses no seu computador ([](jsc:upkeep_requests)).

A {{table}} mostra as tabelas que um relatório mais usa. As outras estão em [QUERY e SELECT](jsc:query_and_select).

Table: As tabelas que você pode ler

| Tabela | Colunas |
| --- | --- |
| `items` | `item, qty, server, tag, enchant` |
| `servers` | `name, used, free, era` |
| `disks` | `disk, server, tier, size, used` |
| `operations` | `id, verb, state, item, moved, requested, priority, by, day, query` |
| `recipes` | `recipe, where, machine, chance` |
| `computers` | `name, kind, era, state, os` |

Num WHERE ou num ORDER BY, a tabela items também entende name, count, amount, damaged e durability, que não aparecem como colunas. O name é o nome do item como o jogo mostra.

A coluna tag mostra uma tag só: a primeira tag c: do item, em ordem alfabética. Se um item tem duas, a outra fica escondida, e um WHERE com tag pode não achar ele. Um item sem nenhuma tag c: mostra a primeira tag que tiver.

Um job também consegue rodar uma consulta, mas joga as linhas fora, então ele não serve para fazer relatório: rode a view você mesmo. Para ver várias de uma vez, escreva um QUERY para cada view em um arquivo, com um ponto e vírgula depois de cada um, e digite run e o nome do arquivo. Ele mostra todas, uma depois da outra ([](jsc:where_to_type_iql)).

## Se algo der errado

> [!PROBLEM] A resposta é "Nenhuma tabela se chama stock_report".
> A view não foi salva, ou tem outro nome. Digite iql QUERY views para ver as que existem, ou digite a linha CREATE VIEW de novo.

> [!PROBLEM] A resposta é "o motor da rede não guarda views nem procedimentos".
> A rede usa o NextgreIQL, ou um YourIQL antigo. Digite a própria consulta toda vez, guarde ela em um arquivo do estúdio, ou troque de motor ([](jsc:engine_services)).

> [!PROBLEM] A resposta é "recursão do IQL funda demais (um procedimento, uma view ou um gatilho que roda a si mesmo?)".
> A view está chamando a si mesma. Tire o nome dela de dentro dela.

> [!PROBLEM] A resposta é "um nome tem no máximo 64 caracteres".
> Escolha um nome mais curto para a view.

> [!PROBLEM] O estúdio diz "Não há resultados para salvar."
> Rode a consulta antes, para ter o que salvar.

> [!SEE] jsc:iql_views, jsc:studio_overview, jsc:iql_limits, jsc:items_as_data

---
section: iql_recipe_list
order: 415
---
# Jogar fora o que sobra

Uma pedreira nunca pergunta se você quer mais pedregulho. Se ninguém cuidar, ela enche todos os seus servidores, e aí não cabe mais nada: tudo o que tenta entrar é recusado, e o log da rede guarda uma linha só para essas recusas, com quantas foram. Um job que destrói o que passa de um nível deixa o espaço livre para o que importa.

> [!WARNING] O DROP destrói os itens de vez. Ele não pergunta nada, e não existe de onde pegar de volta.

```table
{"caption": "Linhas que jogam fora o que sobra", "rows": [[{"words": "A cada 5 minutos, destruir 1.000 enquanto passar de 10.000"}, {"literal": "CREATE JOB tidy AS DROP 1000 cobblestone IF qty > 10000 EVERY 5m"}], [{"words": "Destruir 2.000 cada vez que o estoque passar de 10.000"}, {"literal": "CREATE JOB tidy AS DROP 2000 cobblestone WHEN qty(cobblestone) > 10000"}]]}
```

1. Instale no Mainframe o Motor de Automação, que é quem guarda os jobs ([](jsc:automation_engine)).
2. Digite primeiro a instrução sozinha, com um número pequeno, como em `iql DROP 1 cobblestone`. A resposta diz o que foi destruído.
3. Digite o job, com iql na frente. A resposta é "job tidy criado".

A primeira linha é a que serve para uma pedreira: ela olha o estoque de tempos em tempos e destrói um pouco de cada vez, até chegar no nível. O número tem que ser maior do que o que entra nesses minutos, senão o estoque continua crescendo. A segunda dispara uma vez só, quando o estoque passa do nível, e só dispara de novo depois que ele cair e passar outra vez.

Antes de destruir, veja se os itens não servem para outra coisa. Um job também pode craftar eles em algo que ocupe menos, ou mandar por um barramento para uma máquina que precise ([](jsc:iql_jobs)).

## Se algo der errado

> [!PROBLEM] O estoque continua crescendo com o job rodando.
> Entra mais do que o job destrói. Aumente o número depois do DROP, ou faça ele rodar mais vezes.

> [!PROBLEM] A rede diz que não tem espaço, e o job está rodando.
> Quem está enchendo é outro item. Digite `iql QUERY items ORDER BY qty DESC` para ver do que mais tem.

> [!SEE] jsc:insert_delete_move_drop, jsc:iql_jobs, jsc:recipe_keep_stock

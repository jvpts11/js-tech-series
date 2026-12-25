---
section: artificial_intelligence
order: 70
icon: jsc:ai_rack
---
# AI Vector Search

O AI Vector Search acha itens parecidos com outro, pelas receitas e pelas tags deles, em vez de procurar pelo nome. Ele faz parte do Prophet Database, então a sua rede precisa ter esse motor ([](jsc:prophet_database)). Ela também precisa de um modelo de embedding, que transforma um item num vetor, ou seja, numa fila de números: itens parecidos ficam com filas parecidas. Qualquer modelo da sua rede serve para isso, desde que esteja carregado numa máquina ([](jsc:neural_manager)).

Crie um índice vetorial numa tabela de itens, dizendo qual é o modelo de embedding que transforma os itens em vetores:

```iql items_vec.iql
CREATE VECTOR INDEX items_vec ON items (item) USING MODEL 'items-embed'
```

Enquanto esse modelo estiver carregado numa máquina da rede, VECTOR_DISTANCE(item, 'diamond_pickaxe') diz o quanto dois itens estão longe um do outro, sendo zero quando são o mesmo. Uma consulta ordenada por ela mostra a distância de cada linha e no que os dois se parecem. Esta aqui acha os seis itens mais parecidos com uma picareta de diamante:

```iql alike.iql
QUERY item, qty FROM items ORDER BY VECTOR_DISTANCE(item, 'diamond_pickaxe') FETCH FIRST 6 ROWS ONLY
```

VECTOR_EMBEDDING(item) devolve o próprio vetor de um item, que é um valor do tipo VECTOR. Sem o modelo carregado, nenhum item tem vetor, e a consulta é recusada.

O Prophet IQL Developer mostra os seus índices vetoriais na árvore dele. A página de um índice traz a tabela, o modelo e onde ele está carregado, os itens e o tamanho, com os botões Reconstruir (ALTER INDEX items_vec REBUILD) e Apagar (DROP INDEX items_vec). Dos motores da rede, só o Prophet Database faz busca por vetor.

## Se algo der errado

> [!PROBLEM] A consulta diz que um item não tem vetor.
> O modelo do índice não está carregado em nenhuma máquina da rede. Carregue ele no Neural Manager ([](jsc:neural_manager)).

> [!SEE] jsc:prophet_database, jsc:prophet_developer, jsc:neural_manager

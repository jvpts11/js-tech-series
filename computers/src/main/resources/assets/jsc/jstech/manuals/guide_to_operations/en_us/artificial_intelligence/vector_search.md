---
section: artificial_intelligence
order: 70
icon: jsc:ai_rack
---
# AI Vector Search

AI Vector Search finds items that are like another one, by their recipes and their tags, instead of by their names. It is part of the Prophet Database, so your network needs that engine ([](jsc:prophet_database)), and an embedding model, which turns an item into a vector, a row of numbers: items that are alike get rows that are close. Any model of your network does as one, once it is loaded on a machine ([](jsc:neural_manager)).

Make a vector index over an item table, naming the embedding model that turns items into vectors:

```iql items_vec.iql
CREATE VECTOR INDEX items_vec ON items (item) USING MODEL 'items-embed'
```

While that model is loaded on a machine of the network, VECTOR_DISTANCE(item, 'diamond_pickaxe') says how far apart two items are, nought for the same. A query ordered by it shows each row's distance and what made it alike. This one finds the six items most like a diamond pickaxe:

```iql alike.iql
QUERY item, qty FROM items ORDER BY VECTOR_DISTANCE(item, 'diamond_pickaxe') FETCH FIRST 6 ROWS ONLY
```

VECTOR_EMBEDDING(item) gives an item's vector itself, a VECTOR value. With no model loaded no item has a vector, and the query is refused.

Prophet IQL Developer lists your vector indexes in its tree; an index's page shows its table, its model and where it is loaded, its items and its size, with Rebuild (ALTER INDEX items_vec REBUILD) and Drop (DROP INDEX items_vec). Only the Prophet Database searches by vector.

## If something goes wrong

> [!PROBLEM] The query says an item has no vector.
> The index's model is loaded on no machine of the network. Load it in the Neural Manager ([](jsc:neural_manager)).

> [!SEE] jsc:prophet_database, jsc:prophet_developer, jsc:neural_manager

---
section: artificial_intelligence
order: 70
icon: jsc:ai_rack
---
# AI Vector Search

The Prophet Database searches items by vector: items like this one, by their recipes and their tags. Make a vector index over an item table, naming the embedding model that turns items into vectors:

CREATE VECTOR INDEX items_vec ON items (item) USING MODEL 'items-embed'

While that model is loaded on a machine of the network, VECTOR_DISTANCE(item, 'diamond_pickaxe') says how far apart two items are, nought for the same, and a query ordered by it shows each row's distance and what made it alike: QUERY item, qty FROM items ORDER BY VECTOR_DISTANCE(item, 'diamond_pickaxe') FETCH FIRST 6. VECTOR_EMBEDDING(item) gives an item's vector itself, a VECTOR value. With no model loaded, the query waits for one.

Prophet IQL Developer lists your vector indexes in its tree; an index's page shows its table, its model and where it is loaded, its items and its size, with Rebuild (ALTER INDEX items_vec REBUILD) and Drop (DROP INDEX items_vec). Only the Prophet Database searches by vector.

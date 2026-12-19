---
section: iql_databases
order: 383
---
# Tables of items

A table of items holds real items, a row for each kind, with how many and any columns of its own. The items stay on the network's servers; the table holds them aside, so nothing else takes them.

```iql ores.iql
CREATE TABLE ores AS ITEMS (price REAL);
MOVE 64 iron_ore FROM items TO shop.ores;
SELECT 8 iron_ore FROM shop.ores;
MOVE * FROM shop TO master.items;
```

1. Type CREATE TABLE, a name, and AS ITEMS. Its own columns, if any, go in brackets after it.
2. MOVE items FROM items TO the table, to put them in it; they must lie free on the database's servers.
3. MOVE them FROM the table TO items to let them go, or SELECT them FROM the table to take them out to your computer.
4. MOVE * FROM a database TO master.items lets every item of every table go.

Its rows change only by the item verbs: INSERT, MOVE, SELECT and DROP of items. INSERT INTO with values is refused, since a row written there would invent items. No item verb runs inside a transaction, as items moved cannot be put back.

A database with servers of its own takes only items that lie on them. MOVE the items to one of its servers first when the answer says they are elsewhere.

## Seeing where they are

The Network Interactor's detail shows where an item lies, by table and by server ([](jsc:network_interactor)). Its Advanced request lets you pick the tables a request takes from.

> [!PROBLEM] The answer says only some of the items are free to move into the table.
> The rest are elsewhere, or held by another table. Move fewer, or free them first.

> [!SEE] jsc:databases_master, jsc:databases_tables

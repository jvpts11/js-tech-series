---
section: iql_databases
order: 383
---
# Tables of items

A table of items holds real items, a row for each kind, with how many of it there are. The items stay on the network's servers; the table holds them aside, so nothing else takes them: no craft uses them up, and a SELECT with no FROM leaves them alone. Use one to keep the diamonds of a project, or the stock of a shop, apart from the rest.

You need a database of your own first ([](jsc:databases_master)). The listing uses one called shop.

```iql ores.iql
CREATE TABLE ores AS ITEMS (price REAL);
MOVE 64 iron_ore FROM items TO shop.ores;
SELECT 8 iron_ore FROM shop.ores;
MOVE * FROM shop TO master.items;
```

1. Type USE shop, then CREATE TABLE, a name, and AS ITEMS. Its own columns, if any, go in brackets after it.
2. MOVE items FROM items TO the table, to put them in it; they must lie free on the database's servers. The reply reads "64 Iron Ore moved into shop.ores."
3. MOVE them FROM the table TO items to let them go, or SELECT them FROM the table to take them out to your computer.
4. MOVE * FROM a database TO master.items lets every item of every table go.

Moving items into a table or out of it takes no time, since they do not leave their disks: only who holds them changes. Read the table with QUERY * FROM shop.ores, which shows the columns item and qty, then the table's own. What a table holds is not in the items table while it holds it: QUERY items counts what is left to the rest of the network.

Its rows come and go only by the item verbs: MOVE, SELECT, DELETE and DROP of items. INSERT INTO with values is refused, since a row written there would invent items, and so is DELETE FROM. The columns of its own are yours to write, with UPDATE: UPDATE shop.ores SET price = 2.5 WHERE item = 'iron_ore'. Until you write one, it holds its DEFAULT, or NULL when it has none. The item and qty columns cannot be written, and what you wrote for a kind goes when the last of that kind leaves the table. No item verb runs inside a transaction, as items moved cannot be put back.

A database with servers of its own takes only items that lie on them. MOVE the items to one of its servers first when the answer says they are elsewhere.

## Seeing where they are

The Network Interactor's detail shows where an item lies, by table and by server ([](jsc:network_interactor)). Its Advanced request lets you pick the tables a request takes from.

## If something goes wrong

> [!PROBLEM] The answer says only some of the items are free to move into the table.
> The rest are elsewhere, or held by another table. Move fewer, or free them first.

> [!PROBLEM] The answer says some of the items "lie free on the servers of" the database.
> The database has servers of its own, and the rest of the items are on others. MOVE them to one of its servers, by the server's name, then into the table.

> [!PROBLEM] The answer says the table "holds no items: CREATE TABLE ... AS ITEMS makes a table that does".
> The table is a table of rows. Make one with AS ITEMS, and move the items there.

> [!PROBLEM] A craft says items are missing, and the network has them.
> A table of items holds them, so the craft leaves them alone. Move what the craft needs back to master.items.

> [!SEE] jsc:databases_master, jsc:databases_tables

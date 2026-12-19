---
section: iql_databases
order: 382
---
# Tables and rows

A table of yours holds rows, each a value for each of its columns. You make it in the database you use, and you read it with QUERY.

```iql prices.iql
CREATE TABLE prices (item ITEM PRIMARY KEY, price REAL NOT NULL, note TEXT DEFAULT 'new');
INSERT INTO prices VALUES ('diamond', 8.5, 'rare'), ('iron_ingot', 0.25, 'common');
UPDATE prices SET price = 9 WHERE item = 'diamond';
QUERY item, price FROM prices WHERE price > 1 ORDER BY price DESC;
```

1. Type CREATE TABLE, a name, and its columns in brackets: each a name and a type.
2. Add PRIMARY KEY, NOT NULL, UNIQUE or DEFAULT and a value after a column to hold it to that.
3. Write rows with INSERT INTO, change them with UPDATE ... SET ... WHERE, and take them out with DELETE FROM ... WHERE.

{{table}} shows the types a column can have.

Table: The types of a column

| Type | Holds |
| --- | --- |
| INT | A whole number. |
| REAL | A number with a fraction. |
| TEXT | Words, in quotes. |
| BOOL | True or false. |
| TIME | A moment of the world, in ticks. |
| ITEM | A kind of item, by its id or its name. |
| FILEPOINTER | A whole file kept in the database. |

ALTER TABLE prices ADD COLUMN stock INT adds a column, and ALTER TABLE prices DROP COLUMN note drops one. TRUNCATE TABLE empties a table, DROP TABLE drops it, and CREATE INDEX by_price ON prices (price) keeps an index of a column.

## Reading rows

QUERY reads rows in full: columns and the values worked out of them, JOIN of two tables ON a condition, WHERE, GROUP BY with COUNT, SUM, AVG, MIN and MAX, HAVING, ORDER BY, DISTINCT, CASE, WITH and subqueries.

```iql report.iql
QUERY p.item, p.price, i.qty FROM prices p JOIN items i ON i.item = p.item WHERE i.qty > 0
```

An item is matched by its id, by the end of its id, or by the name the game shows: WHERE item = 'Oak Planks' finds the oak planks, and WHERE item LIKE '%planks%' every kind of plank.

Each engine limits the rows in its own words ({{table}}).

Table: How each engine limits a QUERY to 10 rows

| Engine | You write |
| --- | --- |
| Midsoft IQL Server | `QUERY TOP 10 * FROM prices` |
| NextgreIQL or Prophet YourIQL | `QUERY * FROM prices LIMIT 10` |
| Prophet Database | `QUERY * FROM prices FETCH FIRST 10 ROWS ONLY` |

SELECT takes items out of the network; it never reads rows. Use QUERY to read a table.

## If something goes wrong

> [!PROBLEM] The answer is "Violation of PRIMARY KEY constraint".
> A row with that key is in the table already. Change the key, or UPDATE the row that is there.

> [!PROBLEM] The answer is "Cannot insert the value NULL into column".
> Give that column a value; it is NOT NULL or part of the key.

> [!SEE] jsc:databases_items, jsc:databases_triggers

---
section: iql_databases
order: 382
---
# Tables and rows

A table of yours holds rows, each a value for each of its columns, like a sheet of a spreadsheet. Use one for anything you want the network to remember: prices, orders, who borrowed what. You make it in the database you use ([](jsc:databases_master)), and you read it with QUERY.

```iql prices.iql
CREATE TABLE prices (item ITEM PRIMARY KEY, price REAL NOT NULL, note TEXT DEFAULT 'new');
INSERT INTO prices VALUES ('diamond', 8.5, 'rare'), ('iron_ingot', 0.25, 'common');
UPDATE prices SET price = 9 WHERE item = 'diamond';
QUERY item, price FROM prices WHERE price > 1 ORDER BY price DESC;
```

1. Type CREATE TABLE, a name, and its columns in brackets: each a name and a type.
2. Add PRIMARY KEY, NOT NULL, UNIQUE or DEFAULT and a value after a column to hold it to that.
3. Write rows with INSERT INTO, change them with UPDATE ... SET ... WHERE, and take them out with DELETE FROM ... WHERE. The reply counts them, as "(2 rows affected)".

With no WHERE, an UPDATE changes every row, and a DELETE FROM takes every row out. PRIMARY KEY marks the column that tells one row from another, so no two rows share its value. NOT NULL refuses a row with nothing in that column, UNIQUE refuses a value another row has, and DEFAULT is the value a row takes when you give none.

{{table}} shows the types a column can have.

Table: The types of a column

| Type | Holds |
| --- | --- |
| INT | A whole number. |
| REAL | A number with a fraction. |
| TEXT | Words, in quotes. |
| BOOL | True or false, written TRUE and FALSE. |
| TIME | A moment of the world, in ticks. |
| ITEM | A kind of item, by its id or its name. |
| FILEPOINTER | A whole file kept in the database, written as FILE and the file's path in quotes. |

ALTER TABLE prices ADD COLUMN stock INT adds a column, and ALTER TABLE prices DROP COLUMN note drops one. TRUNCATE TABLE empties a table, DROP TABLE drops it, and CREATE INDEX by_price ON prices (price) keeps an index of a column.

A table like prices only holds what you write in it. To hold real items in a table, make it AS ITEMS ([](jsc:databases_items)).

## Tables that depend on each other

Say you keep the people who trade with you in one table, and their orders in another. An order by somebody who is not in the first table is a mistake. REFERENCES has the engine refuse it for you.

> [!DEFINE] Reference
> A column that may only hold values another table already has. Databases also call it a foreign key.

```iql orders.iql
CREATE TABLE people (who TEXT PRIMARY KEY, since TIME);
CREATE TABLE orders (id INT PRIMARY KEY, who TEXT REFERENCES people (who), item ITEM, qty INT);
INSERT INTO people (who) VALUES ('mira');
INSERT INTO orders VALUES (1, 'mira', 'oak_planks', 64);
```

After the column's type, write REFERENCES, the other table, and in brackets the column of it that has the values. That column has to be the table's PRIMARY KEY or UNIQUE, and of the same type. With no brackets, it is the key.

From then on the two tables hold each other:

- A row of orders with a name people does not have is refused. An empty name is allowed, unless the column is NOT NULL.
- A person who still has orders cannot be deleted, nor their name changed. Take their orders out first.
- people cannot be dropped or emptied while orders references it.

To add a reference to a column you have already, use ALTER TABLE orders ADD FOREIGN KEY (who) REFERENCES people (who). It is refused while a row holds a name people does not have. For a new column, use ALTER TABLE orders ADD COLUMN and write the reference after the column's type. Both tables have to be in the same database, and a table of items cannot be referenced. The YourIQL Workbench draws these references as lines between the tables ([](jsc:youriql_workbench)).

## Reading rows

QUERY reads rows in full: columns and the values worked out of them, JOIN of two tables ON a condition, WHERE, GROUP BY with COUNT, SUM, AVG, MIN and MAX, HAVING, ORDER BY, DISTINCT, CASE, WITH and subqueries. It reads the network's own tables the same way, so you can join your prices with the items the network holds.

```iql report.iql
QUERY p.item, p.price, i.qty FROM prices p JOIN items i ON i.item = p.item WHERE i.qty > 0
```

An item is matched by its id, by the end of its id, or by the name the game shows: WHERE item = 'Oak Planks' finds the oak planks, and WHERE item LIKE '%planks%' every kind of plank. In a query like this one, words always go in quotes: a bare word is read as the name of a column.

Every engine limits the rows with LIMIT at the end of the query. Two of them also have words of their own, as the databases they are modelled on do ({{table}}).

Table: How each engine limits a QUERY to 10 rows

| Engine | You write |
| --- | --- |
| Any of the four | `QUERY * FROM prices LIMIT 10` |
| Midsoft IQL Server, besides | `QUERY TOP 10 * FROM prices` |
| Prophet Database, besides | `QUERY * FROM prices FETCH FIRST 10 ROWS ONLY` |

{{table}} shows the functions you can use on a value.

Table: The functions of a QUERY

| Functions | What they give |
| --- | --- |
| `ABS, ROUND, FLOOR, CEILING` | A number without its sign, or rounded. ROUND takes the number of decimal places after a comma. |
| `UPPER, LOWER, TRIM, LENGTH` | A text in capitals or in small letters, without the spaces at its ends, or how many letters it has. |
| `SUBSTRING, REPLACE, CONCAT` | A piece of a text, a text with one piece changed for another, or texts joined together. |
| `COALESCE, NULLIF` | The first of its values that is not empty, or nothing when two values are equal. |

SELECT takes items out of the network; it never reads rows. Use QUERY to read a table.

## If something goes wrong

> [!PROBLEM] The answer is "Invalid object name".
> No table of that name is in the database you use. Type USE and the database, or write the database first, as shop.prices.

> [!PROBLEM] The answer is "Violation of PRIMARY KEY constraint".
> A row with that key is in the table already. Change the key, or UPDATE the row that is there.

> [!PROBLEM] The answer is "Cannot insert the value NULL into column".
> Give that column a value; it is NOT NULL or part of the key.

> [!PROBLEM] The answer ends in "has that value", or in "references it".
> Two tables depend on each other. In the first case, put the value in the other table before this row. In the second, take out the rows that need it first.

> [!PROBLEM] The answer is "Column name or number of supplied values does not match".
> Give a value for each column, in the order of the table, or name the columns you give: INSERT INTO prices (item, price) VALUES ('coal', 0.1).

> [!PROBLEM] The answer is "Conversion failed for a value given for column".
> The value is not of the column's type, such as a word in a number's column.

> [!PROBLEM] The answer is "syntax: there is no column", followed by a word.
> The word is not a column of the tables after FROM. If it is a text, put it in quotes.

> [!PROBLEM] The answer is "SELECT takes items out of the network; to read rows, use QUERY."
> Write QUERY in place of SELECT.

> [!SEE] jsc:databases_items, jsc:databases_triggers

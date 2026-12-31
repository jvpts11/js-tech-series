---
section: iql_verbs
order: 365
---
# Names, quotes and columns

Every statement starts with a verb: the word for what the statement does, such as SELECT or QUERY. The verb is followed by the item or the object the statement works on. Clause words come after that. Each one adds a part: WHERE picks rows, ORDER BY sorts them and LIMIT cuts them short.

Verbs and clause words do not care about capitals, so query items and QUERY Items mean the same thing. A name with no colon is a vanilla item: cobblestone means minecraft:cobblestone. An item of a mod is written with the mod's name in front, such as jscore:tin_ingot. Read the three kinds of text below, because IQL reads each kind in its own way.

{{table}} shows the three kinds of text.

Table: The three kinds of text

| Kind | How you write it |
| --- | --- |
| Word | Any run of characters with no space, bracket, quote or comparison sign, such as iron_ingot or qty. |
| Number | A whole number, such as 64. A number with a percent sign is a percentage. |
| Quoted text | Text in single or double quotes, such as 'Old Faithful'. It may hold spaces. |

A comparison sign, such as = or <, always stands on its own, with spaces around it or without. So qty<100 and qty < 100 are the same three parts: qty, < and 100.

A semicolon does not. It belongs to the Management Studio, where one ends each statement ([](jsc:studio_queries)). At the prompt, and in a file you run with run, write none: IQL would read it as the last letter of your last word.

## Where each kind is accepted

{{table}} says which of the three each place in a statement takes.

Table: What each place in a statement takes

| Where it stands in the statement | What IQL takes there |
| --- | --- |
| The item after the verb | A plain word for its id, or quoted text for the name the game shows, such as "Oak Planks". |
| The name after FROM or TO | A plain word, or quoted text when the name has a space, such as 'Main Storage'. |
| The name of a bus, interface or router after SET or RENAME | A word or quoted text, so 'Ore in' works. |
| The item after WITH | A plain word for its id. |
| The name of an anvil after SET NAME | Quoted text, at most 50 characters. |
| The value in WHERE or IF | A word, a number or quoted text. |
| The field name in WHERE or IF | A plain word. |
| The name of a saved statement, after CREATE or DROP | A plain word, at most 64 characters. |

An item's id has no spaces, so you write it as a plain word: SELECT 32 oak_planks. The name the game shows can have spaces, so you put it in quotes: SELECT 32 "Oak Planks". Capitals do not matter in either.

The name is looked for among what the network holds first, then among every item there is, so CRAFT "Piston" works when the network holds no piston yet. Only the whole name counts: "Planks" is not Oak Planks. When the network holds nothing of that name and several items go by it, as two mods' tin ingots can, the statement is refused with their ids, so you write the id of the one you mean. The names are the ones the game shows on the server: English on a server of its own. Sigma's Operations calls take the shown name too.

A bus or a server can have spaces in its name as well, so it goes in quotes: SET BUS 'Ore in' ON, or SELECT 64 iron_ingot FROM 'Main Storage'.

## Columns and fields

A table is a list the network keeps, and its columns are what it knows of each row. These are the tables and their columns:

Table: The tables and their columns

| Table | Columns |
| --- | --- |
| `items` | item, qty, server, tag, enchant |
| `servers` | name, used, free, era |
| `disks` | disk, server, tier, size, used, free |
| `operations` | id, verb, state, item, moved, requested, priority, by, day, query |
| `recipes` | recipe, where, machine, chance |
| `computers` | name, kind, era, state, os |
| `events` | event, name, state, starts, ends |
| `power` | server, row, watts, on |
| `local` | item, qty, tag, enchant |
| `locks` | item, qty, tag, enchant, name, owner, left, warm, network |
| `models` | name, kind, parameters, bytes, window, file, host, loaded |
| `inventory` | item, qty, slot, tag, enchant |

The columns used, free and size count items. On a disk that a server's system runs from, free is less than size and used leave, since the system and its files take room too. In `operations`, state is pending, running, waiting, locked, done, partial, failed or discarded, by says who asked, day is the world's day it ended on, and query is the statement that started it. In `recipes`, where names the Crafting Computer that holds the recipe. In `events`, starts and ends are minutes of the world's clock from now.

The `local` table is what this computer holds in its own storage, where a SELECT brings things. The `locks` table lists every lock taken by hand, a row each ([](jsc:lock_unlock)). The `inventory` table is what you carry, and only a prompt you type at can read it ([](jsc:insert_delete_move_drop)). The network has a few system tables too, about its databases and its jobs ([](jsc:databases_master)).

An item has more fields than its table shows. A WHERE clause can compare any of these:

Table: Fields of an item

| Field | What it holds |
| --- | --- |
| `item` | The item's internal name, without its namespace, such as iron_ingot. |
| `name` | The display name the game shows. |
| `qty` | The quantity. count and amount mean the same. |
| `server` | The server the row belongs to. Only a QUERY compares it: a SELECT or a MOVE names its server after FROM. |
| `damaged` | true or false. |
| `durability` | The durability left as a percent, from 0 to 100. An item that cannot wear out gives 100. |
| `tag` | The first tag of the item. |
| `enchant` | The enchantments, written as text. |

## Comments

A comment is a note to yourself that the network skips. It starts with two dashes, --. In a script of the Management Studio it can stand anywhere, and runs to the end of the line. In a file you run with run, the dashes must open the line. The Management Studio can also ask you for a value when a script runs: its templates are in ([](jsc:studio_templates)).

> [!DEFINE] verb
> The word that starts a statement and says what it does, such as SELECT or QUERY.

> [!DEFINE] clause
> A word that adds a part to a statement, such as WHERE, ORDER BY or LIMIT. Clauses come after the item.

> [!DEFINE] column
> One field of a table that a QUERY shows. The same names work in WHERE and in ORDER BY.

## If something goes wrong

> [!PROBLEM] unknown item: Old Faithful
> No item shows that name or has that id. Check the spelling against what the game shows, or QUERY items for the item column.

> [!PROBLEM] unexpected token: Storage
> You wrote a name of two words with no quotes, as in FROM Main Storage. Put the whole name in quotes: FROM 'Main Storage'.

> [!PROBLEM] several things go by the name <name>: write the id of the one you mean, one of <ids>
> Two mods have an item of that name. Copy the id you want from the message.

> [!PROBLEM] A row you expect is missing from the answer.
> A field you typed does not exist in the table, so its comparison is false. Check the spelling against {{table:-2}} and {{table:-1}}.

> [!SEE] jsc:query_and_select, jsc:clauses_priority_if_with

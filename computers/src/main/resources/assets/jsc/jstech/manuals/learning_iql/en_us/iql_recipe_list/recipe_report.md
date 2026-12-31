---
section: iql_recipe_list
order: 414
icon: jsc:mainframe
---
# A saved report

A report is a query you save under a name, so you can read the same numbers again later. In IQL a saved query is a view ([](jsc:iql_views)). Each time you run it, the view reads the network again, so the numbers are current.

The Midsoft IQL Server, Prophet YourIQL from version 5.0 and the Prophet Database keep views. On a network whose engine is NextgreIQL, or YourIQL older than version 5.0, CREATE VIEW is refused.

> [!DEFINE] Row
> One line of a result. In the items table, one line is one kind of item.

Table: What the recipe needs

| Need | What it takes |
| --- | --- |
| Engine | One that keeps views, running on the Mainframe, such as the Midsoft IQL Server that comes with it |
| Program | None at the prompt; the IQL Server Management Studio for a grid you can save, from the Legacy on ([](jsc:studio_overview)) |

1. Type the CREATE VIEW line at the prompt, with iql in front. The reply reads "view stock_report created".
2. Type iql QUERY stock_report to read the report. The prompt shows the name of each item, where it lies and how many there are.
3. To see every column, open the IQL Server Management Studio and run QUERY stock_report; there. To keep the results in a file, choose Results to File in its Query menu before you run it.

{{table}} shows the lines for a report.

```table
{"caption": "Lines for a report", "rows": [[{"words": "Save it"}, {"literal": "CREATE VIEW stock_report AS QUERY items WHERE qty > 0 ORDER BY qty DESC LIMIT 20"}], [{"words": "Read it"}, {"literal": "QUERY stock_report"}], [{"words": "Drop it"}, {"literal": "DROP VIEW stock_report"}], [{"words": "One that adds up, by tag"}, {"literal": "CREATE VIEW by_tag AS QUERY tag, SUM(qty) AS total FROM items GROUP BY tag ORDER BY total DESC"}]]}
```

The view's name can be at most 64 characters long. Do not name a view after a table: QUERY items would then run your view, not the items table.

The last line of the table writes the query in full, with its columns and FROM, which can also add up, group and join tables ([](jsc:databases_tables)).

Results to File writes the grid of results as a comma-separated values (CSV) file, a plain text table that spreadsheets open. With no studio, EXPORT TABLE items TO 'stock.csv' at the prompt writes a whole table to such a file on your computer ([](jsc:upkeep_requests)).

{{table}} shows the tables a report most often reads. The others are in [QUERY and SELECT](jsc:query_and_select).

Table: The tables you can read

| Table | Columns |
| --- | --- |
| `items` | `item, qty, server, tag, enchant` |
| `servers` | `name, used, free, era` |
| `disks` | `disk, server, tier, size, used, free` |
| `operations` | `id, verb, state, item, moved, requested, priority, by, day, query` |
| `recipes` | `recipe, where, machine, chance` |
| `computers` | `name, kind, era, state, os` |

The items table also reads name, count, amount, damaged and durability in a WHERE or an ORDER BY, though they do not show as columns. The name is the item's name as the game shows it.

The tag column shows one tag: the first c: tag of the item, in alphabetical order. An item with two c: tags shows only one, so a WHERE on tag can miss the other. An item with no c: tag shows its first tag.

A job can run a query too, but it throws the rows away, so a job gives you no report. Run the view yourself. To see several at once, write one QUERY for each view in a file, with a semicolon after each, and type run and the name of the file: it prints every one in turn ([](jsc:where_to_type_iql)).

## If something goes wrong

> [!PROBLEM] The reply reads "No table is named stock_report".
> The view was not saved, or it has another name. Type iql QUERY views to see the ones you have, or type the CREATE VIEW line again.

> [!PROBLEM] The reply reads "the network's engine keeps no views or procedures".
> The network runs a YourIQL from before version 5.0 of it. Type the query itself each time, keep it in a file of the studio, or change the engine ([](jsc:engine_services)).

> [!PROBLEM] The reply reads "IQL recursion too deep (a procedure, a view or a trigger running itself?)".
> The view calls itself. Remove the reference to the view's own name.

> [!PROBLEM] The reply reads "a name is at most 64 characters long".
> Shorten the view's name.

> [!PROBLEM] The studio reads "There are no results to save."
> Run the query first, so there are results to save.

> [!SEE] jsc:iql_views, jsc:studio_overview, jsc:iql_limits, jsc:items_as_data

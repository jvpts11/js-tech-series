---
section: engine_programs
order: 411
---
# YourIQL Workbench

The YourIQL Workbench is YourIQL's own tool: you write statements in it, read and change rows with the mouse, and draw your databases as models, table by table.

> [!DEFINE] YourIQL Workbench
> The program for working with the databases of a network that runs Prophet YourIQL.

> [!DEFINE] Schema
> What YourIQL calls a database.

> [!DEFINE] Model
> A drawing of a schema: each table a box with its columns, and a line for each table that takes its values from another.

## What it needs

1. A computer on the network, of the Transition era or newer, with a system with windows ([](jsc:the_systems)).
2. Prophet YourIQL 5.0 or newer running on the network's Mainframe ([](jsc:prophet_youriql)). A Legacy Mainframe runs version 3.23, which has only the prompt.
3. The program itself. You get it as any program ([](jsc:programs)).

It works when the home page lists your network under Connections. If the Mainframe has no YourIQL in use, it says so there.

## Queries

1. On the home page, press your network. A query opens, with the schemas in the tree at the left.
2. Type a statement and press [[F5]], or the lightning button.
3. Read its rows in the Result Grid. Action Output, below, keeps what every statement did and how long it took.

To change a value, press Edit and then a cell, type, and press [[Enter]]. It writes the UPDATE for you. You can edit only the rows of one table, with its key among the columns you read, because without the key the engine cannot tell which row you mean.

Context help, at the right, explains the statement your caret is on, and Snippets keeps the statements used most.

## Models

1. On the home page, press New model for an empty one. To draw what you have already, press Draw a database as a model... and pick the schema.
2. Choose the table tool and press the drawing to put a table there. Pick it to add and change its columns in the panel at the foot.
3. Choose the relation tool, press a column, then the key of the table it takes its values from. A line joins the two.
4. Press Forward to server. A script opens in the network's tab, and nothing has changed yet.
5. Read the script, then run it as any query, with [[F5]].

{{table}} shows the tools of a model.

Table: The tools of a model

| Tool | What it does |
| --- | --- |
| Pick and move | Picks a table, and drags it. |
| Put a new table | Puts one where you press. |
| Show the keys alone | Hides the other columns, for a large model. |
| Take a table out | Takes it off the drawing. |
| Relation | Joins a column to the key it takes its values from. |
| Make a column the key | Marks the column that tells one row from another. |

The script holds what the server lacks: a new table, a new column, a new reference. It never drops a table or changes a column that is there, so what your tables hold is safe. Read from server does the opposite, and draws what the server has.

The triangle at the end of a line stands at the table with many rows, and the small bar at the one with a single row: one person, many orders. A model is saved as an .mwb file, which is plain text, so you can send it to another player or keep it in a Knot repository ([](jsc:knot)).

## Looking after the server

The tree has a MANAGEMENT part. Server Status shows how much each schema holds and what was run lately. Users and Privileges shows who has a session, and what the networks federated with yours may do. Dashboard draws how busy the network is.

Data Export writes a schema's tables and their rows as a script. Data Import runs such a script on this server, which is how you take a schema to another network. An item table's items stay where they are: the script makes the table without them ([](jsc:databases_items)).

## If something goes wrong

> [!PROBLEM] It says this network runs no YourIQL.
> The Mainframe runs another engine, or none. Install YourIQL there and put it in use ([](jsc:engine_services)).

> [!PROBLEM] Edit is greyed out.
> The rows come from more than one table, or the key is not among them. Read them with QUERY * FROM and the one table.

> [!PROBLEM] Forward to server says the server has everything drawn here.
> There is nothing to add. If you took something out of the drawing, drop it yourself with DROP or ALTER TABLE.

> [!PROBLEM] The new reference is refused.
> Some rows already hold a value the other table does not have. Read them, mend them, and send it forward again ([](jsc:databases_tables)).

> [!SEE] jsc:prophet_youriql, jsc:databases_tables, jsc:where_to_type_iql

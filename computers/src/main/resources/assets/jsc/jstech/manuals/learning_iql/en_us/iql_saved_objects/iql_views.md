---
section: iql_saved_objects
order: 378
---
# Views

> [!DEFINE] view
> A saved statement with a name. Each time you type the name, the network runs the saved statement again.

A view is a statement that you save under a name. You write it once, with CREATE VIEW. Then each time you type the name, the network runs the saved statement again, so the answer is what it is now. Use one for a question you ask often, such as what is running low.

The saved statement is kept exactly as you typed it. It can be any statement, though it is usually a QUERY.

```iql views.iql
CREATE VIEW low_iron AS QUERY items WHERE item = iron_ingot AND qty < 100
```

1. Type CREATE VIEW, a name, AS and the statement, all on one line. At a prompt, iql goes in front, as before any statement ([](jsc:where_to_type_iql)).
2. Press [[Enter]] to save the view. The reply reads "view low_iron created".
3. Type QUERY and the name to run it, such as QUERY low_iron.

Views are kept on the Mainframe, so every computer of the network can run them. A name is one word of at most 64 characters, and capitals do not matter. If you create a view under a name that a view already has, the new one takes its place. A view, a procedure and a job may share a name. Do not name a view after a table, such as items: QUERY items would run your view from then on.

What you write after the name works on the rows the view gives. QUERY low_iron WHERE qty < 20 ORDER BY qty LIMIT 5 runs the view, keeps the rows with fewer than 20 ingots, sorts them and shows the first five. They read the columns the view answers in, so a view with a LIMIT of its own takes its rows first, and your WHERE looks only at those. A view stands after FROM too, as a table does: QUERY item, qty FROM low_iron WHERE qty < 20, or joined with one of your own tables ([](jsc:databases_tables)). A view whose statement reads nothing, such as a CRAFT, cannot stand there.

Write a database's name in front to keep a view in it, as in CREATE VIEW scores.best AS QUERY MAX(points) FROM plays. Its statement then finds that database's tables by their own names. You read it as scores.best from anywhere, or as best while you use that database, and it goes when the database is dropped.

Views need an engine that keeps them: the Midsoft IQL Server, the Prophet Database, or Prophet YourIQL from version 5.0. NextgreIQL refuses them ([](jsc:iql_engines_overview)).

QUERY views lists the views you have, with the statement of each. The studio lists them too, in the Views folder of its Object Explorer ([](jsc:studio_explorer)). To remove a view, type DROP VIEW and its name, such as DROP VIEW low_iron.

Table: The replies for views

| Reply | What it means |
| --- | --- |
| `view <name> created` | The view is saved. |
| `view <name> dropped` | The view is gone. |
| `no view named <name>` | No view has that name. |

## If something goes wrong

> [!PROBLEM] The answer begins "CREATE makes a DATABASE, a TABLE, a VIEW".
> The word after CREATE is none of those the message lists. For a view, type VIEW.

> [!PROBLEM] CREATE VIEW needs a name and an AS body
> Type a name after VIEW, then AS and the statement. The same holds for PROCEDURE and JOB.

> [!PROBLEM] expected AS after the VIEW name
> Type the word AS after the name. The name is one word: a space in it ends it.

> [!PROBLEM] CREATE VIEW needs a body after AS
> Type the statement after AS.

> [!PROBLEM] a name is at most 64 characters long
> Shorten the name to 64 characters or fewer.

> [!PROBLEM] DROP VIEW needs a name
> Type the name after DROP VIEW.

> [!PROBLEM] the network's engine keeps no views or procedures
> Use an engine that keeps them, such as the Midsoft IQL Server ([](jsc:midsoft_iql_server)).

> [!PROBLEM] The view was created, and running it gives an error.
> The statement is not checked when you save it, only when it runs. Type the statement alone to see what is wrong with it, then create the view again.

> [!SEE] jsc:iql_procedures, jsc:iql_jobs, jsc:midsoft_iql_server

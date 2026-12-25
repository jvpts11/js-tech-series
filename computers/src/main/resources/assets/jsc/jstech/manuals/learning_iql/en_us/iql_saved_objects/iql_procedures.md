---
section: iql_saved_objects
order: 379
---
# Procedures and EXEC

> [!DEFINE] procedure
> A list of statements saved under one name. EXEC runs the statements in order.

A procedure is a list of statements saved under one name. When you run it with EXEC, the statements run one after another, so one name does several things for you: fetch everything for a build, or set up a row of buses.

```iql restock.iql
CREATE PROCEDURE restock AS { SELECT 64 iron_ingot; SELECT 64 gold_ingot }
```

1. Type CREATE PROCEDURE, a name, AS, and the statements in braces, with a semicolon after each statement but the last. At a prompt, iql goes in front, and it all has to fit on one line.
2. Press [[Enter]] to save the procedure. The reply reads "procedure restock created".
3. Type EXEC and the name to run it, such as EXEC restock.

A procedure can also hold a single statement, without braces. PROC means the same as PROCEDURE, and CALL means the same as EXEC. For a long procedure, use the studio, where a statement may run over several lines ([](jsc:studio_queries)).

The statements run in order. If one fails, the procedure stops there, and the statements before it have already run. Each statement only starts its work: a SELECT followed by a CRAFT does not wait for the items to arrive. To wait, put a WAIT between them, and to give a procedure values each time you run it, declare parameters ([](jsc:databases_procedures)).

Procedures need the same engines as views, so NextgreIQL refuses them ([](jsc:iql_views)). QUERY procedures lists the ones you have, and DROP PROCEDURE and a name removes one.

{{table}} shows the replies for procedures.

Table: The replies for procedures

| Reply | What it means |
| --- | --- |
| `procedure <name> created` | The procedure is saved. |
| `procedure <name> ran <n> statements` | Every statement ran, and the reply counts them. |
| `procedure <name> ran <n> statements and waits <n> seconds before the rest` | It reached a WAIT, and the rest runs when the time comes. |
| `procedure <name> stopped at statement <n>: <error>` | The statement with that number failed. The message after it says why. |
| `no procedure named <name>` | No procedure has that name. |
| `procedure <name> dropped` | The procedure is gone. |

A procedure can run another procedure or a view, up to 32 levels deep. One request may run at most 4,096 statements. Past either limit, the network stops and shows the message.

## If something goes wrong

> [!PROBLEM] CREATE PROCEDURE needs a name and an AS body
> Type a name after PROCEDURE, then AS and the statements.

> [!PROBLEM] procedure <name> stopped at statement <n>: <error>
> Fix the statement that failed, then run EXEC again. Its number is counted from the first statement in the braces.

> [!PROBLEM] The reply ends with "the procedure takes 0 values, not more".
> You typed something after the procedure's name, and it has no parameters. Run one procedure with each EXEC, and give values only to a procedure that declares parameters ([](jsc:databases_procedures)).

> [!PROBLEM] IQL recursion too deep (a procedure, a view or a trigger running itself?)
> A procedure runs itself, directly or through another. Remove the loop.

> [!PROBLEM] IQL stopped after 4096 statements for one request (procedures running others too many times?)
> Give the procedures fewer statements to run, or split the work into several requests.

> [!PROBLEM] EXEC needs a procedure name
> Type the name after EXEC.

> [!PROBLEM] no procedure named <name>
> Check the name, or create the procedure first.

> [!PROBLEM] DROP PROCEDURE needs a name
> Type the name after DROP PROCEDURE.

> [!SEE] jsc:iql_views, jsc:iql_jobs, jsc:midsoft_iql_server

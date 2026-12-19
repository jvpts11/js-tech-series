---
section: iql_databases
order: 385
---
# Procedures with parameters, and WAIT

A procedure can take values each time you run it, and it can wait between its statements without holding the world up.

```iql restock.iql
CREATE PROCEDURE restock @min INT, @item ITEM = 'diamond' AS { CRAFT @min @item; WAIT 30; QUERY * FROM items WHERE item = @item };
EXEC restock 64;
EXEC restock @min = 32, @item = 'iron_ingot';
```

1. After the procedure's name, write each parameter: an at sign, its name and its type, with = and a value for one that may be left out.
2. In its statements, write the parameter where its value goes.
3. Run it with EXEC and the values in order, or name them, as @min = 32.

A value goes in as a value, never as words of the statement: a text that holds a quote stays one text. A value of the wrong type, a parameter left without a value, or one the procedure does not have is refused before anything runs.

## WAIT

WAIT pauses a procedure, a trigger or a job, and the rest runs later, in the world's time. WAIT 30 waits 30 seconds, WAIT 100t waits 100 ticks, and WAIT 5m waits 5 minutes. The tick is never held: the Mainframe keeps the rest and runs it when the time comes, even after the world is saved and loaded again. At most 256 procedures wait on one Mainframe.

Typed alone, outside a body, WAIT is refused: it has nothing to pause.

A program written in Sigma# runs statements in a database with Iql.Connect, and gives a procedure its values the same way ([](jsc:sigma_iql_connect)).

> [!PROBLEM] The answer says the procedure needs a value for a parameter.
> Give the value, or declare the parameter with = and a value to leave it out.

> [!SEE] jsc:iql_procedures, jsc:databases_triggers

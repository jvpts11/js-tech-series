---
section: iql_databases
order: 385
---
# Procedures with parameters, and WAIT

A procedure is a list of statements saved under one name ([](jsc:iql_procedures)). It can take values each time you run it, so one procedure restocks any item you name, and it can wait between its statements without holding the world up. It needs an engine that keeps procedures, such as the Midsoft IQL Server.

```iql restock.iql
CREATE PROCEDURE restock @min INT, @item ITEM = 'diamond' AS { CRAFT @min @item; WAIT 30; QUERY * FROM items WHERE item = @item };
EXEC restock 64;
EXEC restock @min = 32, @item = 'iron_ingot';
```

1. After the procedure's name, write each parameter: an at sign, its name and its type, with = and a value for one that may be left out.
2. In its statements, write the parameter where its value goes.
3. Run it with EXEC and the values in order, with commas between them, or name them, as @min = 32.

The types are those of a table's columns, such as INT for a whole number, TEXT for words and ITEM for an item ([](jsc:databases_tables)). A value goes in as a value, never as words of the statement: a text that holds a quote stays one text. A value of the wrong type, a parameter left without a value, or one the procedure does not have is refused before anything runs.

## WAIT

WAIT pauses a procedure or a trigger, and so a job that runs a procedure, and the rest runs later, in the world's time. The tick is never held: the Mainframe keeps the rest and runs it when the time comes, even after the world is saved and loaded again. {{table}} shows what a WAIT can wait for.

Table: The forms of WAIT

| Statement | When the rest runs |
| --- | --- |
| `WAIT 30` | After 30 seconds. WAIT 100t waits 100 ticks, WAIT 5m waits 5 minutes and WAIT 2h waits 2 hours. |
| `WAIT FOR OPERATION @last` | Once the last Operation the procedure started has ended, however it ended. An id in place of @last names another one. |
| `WAIT UNTIL STOCK iron_ingot >= 64` | Once the network holds that much of the item. It takes >=, >, <=, < and =. |
| `WAIT UNTIL STOCK iron_ingot >= 64 TIMEOUT 5m` | The same, but after 5 minutes the procedure stops there and its rest never runs. The network's event log says so. TIMEOUT goes with WAIT FOR OPERATION too. |

So a procedure can craft, wait for the craft, and send what it made: { CRAFT 64 torch; WAIT FOR OPERATION @last; MOVE 64 torch FROM items TO shop.torches }.

What comes after a WAIT runs on the Mainframe, with nobody at a prompt. A SELECT there brings its items to the Mainframe's own storage, not to your computer, and no one sees the rows of a QUERY. At most 256 procedures wait on one Mainframe.

A program written in Sigma# runs statements in a database with Iql.Connect, and gives a procedure its values the same way ([](jsc:sigma_iql_connect)).

## If something goes wrong

> [!PROBLEM] The answer says the procedure needs a value for a parameter.
> Give the value, or declare the parameter with = and a value to leave it out.

> [!PROBLEM] The answer says a text is not a value of a type.
> The value does not fit the parameter, such as a word given to an INT. Look at the types in the CREATE PROCEDURE line: the studio's Modify shows it ([](jsc:studio_explorer)).

> [!PROBLEM] The answer is "cannot read the parameter", followed by what you typed.
> Write an at sign, the name and the type, as @min INT, with a comma between one parameter and the next.

> [!PROBLEM] WAIT is refused, typed alone.
> It only means something inside a procedure or a trigger: alone, it has nothing to pause.

> [!PROBLEM] The rest of the procedure never ran.
> Look in the network's event log: a WAIT with a TIMEOUT gives up when its time is over. With no TIMEOUT, it waits for as long as it takes.

> [!SEE] jsc:iql_procedures, jsc:databases_triggers

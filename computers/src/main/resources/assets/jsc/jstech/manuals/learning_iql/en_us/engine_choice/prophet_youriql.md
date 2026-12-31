---
section: engine_choice
order: 398
icon: jsc:mainframe
---
# Prophet YourIQL: the light engine

Prophet YourIQL is the light and popular engine. It speaks plain IQL, fast and with little weight on a Mainframe's memory: 24 MB, the same as the Midsoft IQL Server and half of what NextgreIQL holds. It gains its features version by version, as the engine it is modelled on did. Take it when you want a simple engine that writes its tables and its errors as the free databases of the web do.

{{table}} shows the versions of Prophet YourIQL by era, and the house that made each one. YourIQL began in a house of its own; Sun Mesosystems bought it from version 5.1 on, and Prophet from version 5.5 on. The Services tab of the Network Manager names the maker of the version you run.

Table: Prophet YourIQL versions by era

| Era of the Mainframe | Version | Made by | Views and procedures |
| --- | --- | --- | --- |
| Legacy | 3.23 | YourIQL AB | none |
| Transition | 5.1 | Sun Mesosystems | yes |
| Standard | 5.6 | Prophet | yes |
| Advanced | 9.0 | Prophet | yes |
| Exa | 11.0 | Prophet | yes |

To start using it, put its disc in a drive linked to the Mainframe, type install youriql at its prompt, and replace the engine you had ([](jsc:engine_services)). It worked when the Services tab says that Prophet YourIQL is Running. You type to it at any prompt, with iql in front ([](jsc:where_to_type_iql)), or send it statements from a Sigma program. From version 5.0 on it also has a program of its own, the YourIQL Workbench, where you query with the mouse and draw your tables ([](jsc:youriql_workbench)).

## What it keeps

From version 5.0 on, YourIQL keeps views and procedures as the Midsoft IQL Server does ([](jsc:iql_views)). Version 3.23 keeps none: on it, CREATE VIEW and CREATE PROCEDURE answer that the network's engine keeps no views or procedures.

It keeps databases and their tables in every version, and it writes their files on the servers with its own names: a folder for each database, with one `.ibd` file a server, and the log `ib_logfile0` ([](jsc:databases_master)).

## How it answers

A statement that was done answers "Query OK" with the rows it changed, as "Query OK, 3 rows affected", and USE answers "Database changed". Its refusals carry its own numbers, as "ERROR 1146: Invalid object name 'orders'." when you change the rows of a table that does not exist. A QUERY limits its rows with LIMIT, as `QUERY * FROM items LIMIT 10`.

YourIQL has no states of its own. To have a level kept for you, you run the Prophet Database instead ([](jsc:prophet_database)).

## If something goes wrong

> [!PROBLEM] CREATE VIEW answers that the network's engine keeps no views or procedures.
> Your Mainframe runs YourIQL 3.23. Use a newer era's Mainframe, or another engine.

> [!PROBLEM] KEEP answers "syntax: unknown verb: KEEP".
> KEEP belongs to the Prophet Database. Install it on the Mainframe and make it the running engine.

> [!PROBLEM] The IQL Server Management Studio opens, and says the network runs another engine.
> The ISMS works only with the Midsoft IQL Server. Use the prompt, or replace the engine.

> [!SEE] jsc:prophet_database, jsc:engine_services

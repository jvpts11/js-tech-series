---
section: engine_choice
order: 398
icon: jsc:mainframe
---
# Prophet YourIQL: the light engine

Prophet YourIQL is the light and popular engine. It speaks plain IQL, fast and light on a Mainframe's memory, and it gains its features version by version, as the engine it is modelled on did. You install it on a Mainframe in place of the Midsoft IQL Server when you want the network's work planned with the least memory.

{{table}} shows the versions of Prophet YourIQL by age, and the house that made each one. YourIQL began in a house of its own; Sun Mesosystems bought it from version 5.1 on, and Prophet from version 5.5 on. The Network Services window names the maker of the version you run.

Table: Prophet YourIQL versions by age

| Age of the Mainframe | Version | Made by | Views and procedures |
| --- | --- | --- | --- |
| Legacy | 3.23 | YourIQL AB | none |
| Transition | 5.1 | Sun Mesosystems | yes |
| Standard | 5.6 | Prophet | yes |
| Advanced | 9.0 | Prophet | yes |
| Exa | 11.0 | Prophet | yes |

## What it keeps

From version 5.0 on, YourIQL keeps views and procedures as the Midsoft IQL Server does ([](jsc:iql_views)). Version 3.23 keeps none: on it, CREATE VIEW and CREATE PROCEDURE answer that the network's engine keeps no views or procedures.

It keeps databases and their tables in every version, and it writes their files on the servers with its own names: a folder for each database, with one `.ibd` file a server, and the log `ib_logfile0` ([](jsc:databases_master)).

## How it answers

Its refusals carry its own numbers, as `ERROR 1146: ...` for a table that does not exist. A QUERY limits its rows with LIMIT, as `QUERY * FROM items LIMIT 10`.

YourIQL has no states of its own. To have a level kept for you, you run the Prophet Database instead ([](jsc:prophet_database)).

## If something goes wrong

> [!PROBLEM] CREATE VIEW answers that the network's engine keeps no views or procedures.
> Your Mainframe runs YourIQL 3.23. Use a newer age's Mainframe, or another engine.

> [!PROBLEM] KEEP answers with a syntax message.
> KEEP belongs to the Prophet Database. Install it on the Mainframe and make it the running engine.

> [!SEE] jsc:prophet_database, jsc:engine_services

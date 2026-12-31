---
section: operations
order: 139
icon: jsc:mainframe
---
# Engines

What reads IQL and plans the network's work is the engine. From the Vintage to the Advanced, a new Mainframe comes with one, the Midsoft IQL Server, installed and running, so you do not have to choose anything to use a network. This page is for the day you want what another engine offers. Each one speaks its own version of IQL with its own extras, and one engine at a time plans the work.

Table: The engines

| Engine | What it offers | Versions by era |
| --- | --- | --- |
| Midsoft IQL Server | IQL, with views and procedures. | Vintage 4.2, Legacy 2000, Transition 2008, Standard 2012, Advanced 2022, Exa 2025 |
| NextgreIQL | Shows the plan it made and how it ran, takes hints that change the plan, takes extras from other mods, and keeps views and procedures. | Legacy 7.0, Transition 8.3, Standard 9.0, Advanced 16, Exa 18 |
| Prophet YourIQL | Plain IQL, fast and light on memory, with views and procedures from version 5.0. | Legacy 3.23, Transition 5.1, Standard 5.6, Advanced 9.0, Exa 11.0 |
| Prophet Database | You declare the state the network keeps; it works out the Operations to hold it, answers subscriptions, and keeps pluggable catalogues and a standby. | Vintage 7, Legacy 9i, Transition 11g, Standard 12c, Advanced 23ai, Exa 26ai |

An engine installs only on a Mainframe of an era in its row, in the version of that era. Every new Mainframe comes with the Midsoft IQL Server of its era, and you change it for another when you want what that one does. Each engine answers in words of its own: where the Midsoft IQL Server says "Commands completed successfully", NextgreIQL says CREATE TABLE. Jobs work on any engine, because the Automation Engine is what keeps them ([](jsc:automation_engine)). The Prophet Database works differently from the others: you say what state the network must keep, and it does the work to keep it. The book Learning IQL explains each engine ([](jsc:iql_engines_overview)).

A program names the engine it needs. The IQL Server Management Studio needs the Midsoft IQL Server, version 2000 or newer. The Nextgre Planner Studio needs NextgreIQL, and the Prophet Reactive Console and Prophet IQL Developer need the Prophet Database.

## Changing the engine

1. Get the disc of the engine. You find discs in abandoned buildings ([](jsc:abandoned_buildings)), and a Programmer sells them ([](jsc:computer_villagers)).
2. Put it in a drive joined to the Mainframe, and install the engine there as any program ([](jsc:programs)).
3. In the Network Manager, open the Services tab, press Replace... and choose the new engine ([](jsc:engine_services)).

It worked when the card of the Services tab names the new engine and says Running.

Replacing an engine takes at least 2 seconds, and up to 2 minutes. A network with more kinds of item takes longer. While the engine is replaced, the work already running carries on, and new plans are refused.

Without a working engine, only the transfers still work, such as moving items with SELECT, INSERT, MOVE and DELETE. CRAFT, QUERY and UPDATE are refused.

## If something goes wrong

> [!PROBLEM] A program says that no compatible engine was found on this network.
> The engine is missing or stopped on this Mainframe. Install it or start it ([](jsc:engine_services)).

> [!PROBLEM] The result says Network Operations Service unavailable.
> No engine is running, or one is being replaced. If it is being replaced, wait until that ends; the work already running carries on. If it is stopped, start it in the Services tab ([](jsc:engine_services)).

> [!PROBLEM] A program says it needs an engine that offers a feature the network does not have.
> The engine on this Mainframe lacks that extra. Use an engine that has it ([](jsc:engine_problems)).

> [!SEE] jsc:iql, jsc:automation_engine

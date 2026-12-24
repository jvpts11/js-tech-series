---
section: engine_choice
order: 393
icon: jsc:mainframe
---
# What an engine is

When you type an IQL statement, something has to read it and decide how the network does the work. On the network, that something is an engine. It runs as a program on the Mainframe ([](jsc:mainframes)), reads the statement, plans the steps, and hands the plan to the part of the network that carries the work out.

> [!DEFINE] Engine
> A program on the Mainframe that reads IQL, plans how the network does the work, and hands the plan on. Only one installed program of this kind plans at a time.

> [!DEFINE] Mainframe
> The one computer of a network that runs the network's own software, such as the engine that plans its work.

A new Mainframe comes with the Midsoft IQL Server installed and running, in the version of its era, so you need not choose anything to begin. Three more engines exist: NextgreIQL, Prophet YourIQL and the Prophet Database. Each speaks its own dialect of the language, and each offers extras beyond the core.

> [!DEFINE] Dialect
> The flavour of IQL an engine speaks. Every dialect accepts the core language, so the same core statements work on every engine.

{{table}} shows the engines.

Table: The engines

| Engine | Dialect | Eras | Extras |
| --- | --- | --- | --- |
| Midsoft IQL Server | IQL | Vintage to Exa | procedures and views |
| NextgreIQL | NextgreIQL | Legacy to Exa | explain, planner hints, extensions |
| Prophet YourIQL | YourIQL | Legacy to Exa | procedures and views, from version 5.0 |
| Prophet Database | Prophet | Vintage to Exa | procedures and views, declared states, subscriptions, explain, processing near the data |

## Which one to choose

- Stay with the Midsoft IQL Server while you learn. It is there already, and the Management Studio works with it alone ([](jsc:midsoft_iql_server)).
- Take NextgreIQL when your crafts are slow or go wrong, and you want to see the plan of each one and change it. It keeps no views and no procedures ([](jsc:nextgre_iql)).
- Take Prophet YourIQL for the plain language and nothing more ([](jsc:prophet_youriql)).
- Take the Prophet Database when you want the network to keep your stock by itself: you say how much of an item there must be, and it crafts what is missing ([](jsc:prophet_database)).

Two of them hold 24 MB of the Mainframe's memory each, the Midsoft IQL Server and Prophet YourIQL. NextgreIQL holds 48 MB, and the Prophet Database 96 MB.

What you made stays when you change engines: your items, your databases and your jobs work with any of them. Views and procedures stay saved too, and wait for an engine that keeps them.

## What changes and what does not

You manage an engine in the Services tab of the Network Manager ([](jsc:network_manager)), and a program that needs a particular engine says so when you open it. Every engine answers the same core: transfers, crafts and the statements of the core language.

Only one engine plans at a time, the active engine. When you stop or replace it, the Operations already running keep going on the plans they started with. You can still browse, deposit and withdraw items with no engine running, in the Network program or with interac at the prompt ([](jsc:network_interactor)).

With no engine running, crafts and everything you type in IQL are refused, a plain SELECT too. You start an engine to plan again ([](jsc:engine_services)).

## If something goes wrong

> [!PROBLEM] A craft or a query says the Network Operations Service is unavailable.
> No engine runs. Start one in the Services tab ([](jsc:engine_services)).

> [!SEE] jsc:engines, jsc:engine_services

---
section: engine_choice
order: 395
icon: jsc:mainframe
---
# Midsoft IQL Server

The Midsoft IQL Server is the engine every new Mainframe starts with, installed and running. It speaks IQL, the language of the network, with nothing special to learn, and most of this book is written for it. It also keeps what you save: a query under a name as a view, or several statements as a procedure that you run by name with EXEC ([](jsc:iql_views), [](jsc:iql_procedures)).

{{table}} shows the Midsoft IQL Server.

```table
{"caption": "The Midsoft IQL Server", "rows": [[{"words": "Dialect"}, {"words": "IQL"}], [{"words": "Extras"}, {"words": "procedures and views"}], [{"words": "Memory"}, {"amount": 24, "unit": "MB"}], [{"words": "Eras"}, {"words": "Vintage to Exa"}]]}
```

The version depends on the era of the Mainframe it is installed on. The Services tab shows the version of the installed engine ([](jsc:engine_services)).

{{table}} shows the versions by the era of the Mainframe.

Table: Versions by the era of the Mainframe

| Era of the Mainframe | Midsoft IQL Server version |
| --- | --- |
| Vintage | 4.2 |
| Legacy | 2000 |
| Transition | 2008 |
| Standard | 2012 |
| Advanced | 2022 |
| Exa | 2025 |

Versions compare by their numbers, so version 4.2 is older than version 2000. Your Mainframe can only run the version made for its own era.

## Where you type to it

At any prompt of the network, type iql and a statement ([](jsc:where_to_type_iql)). On a Legacy or newer Mainframe, the IQL Server Management Studio (ISMS) works with the Midsoft too, and it is the comfortable way to write and save scripts ([](jsc:studio_overview)). The ISMS needs version 2000 or newer. A Vintage Mainframe has no studio, so you work with the Midsoft from the prompt.

To cut a list short, the Midsoft takes TOP as well as LIMIT, as in QUERY TOP 10 * FROM items.

## What it leaves to others

The Midsoft has no EXPLAIN, KEEP or WATCH. EXPLAIN belongs to NextgreIQL and the Prophet Database, and KEEP and WATCH to the Prophet Database. The Midsoft refuses them with a syntax message.

The Midsoft does not run jobs either. That is the work of the Automation Engine, a separate program on the Mainframe, which runs them whichever engine you use ([](jsc:automation_engine)).

## If something goes wrong

> [!PROBLEM] You type CREATE JOB, and the network says jobs are kept by the Automation Engine.
> Install the Automation Engine on the Mainframe first.

> [!PROBLEM] You type EXPLAIN, KEEP or WATCH, and the answer is "syntax: unknown verb".
> Those words belong to NextgreIQL or the Prophet Database. Use the engine that offers them.

> [!SEE] jsc:iql_procedures, jsc:engine_services

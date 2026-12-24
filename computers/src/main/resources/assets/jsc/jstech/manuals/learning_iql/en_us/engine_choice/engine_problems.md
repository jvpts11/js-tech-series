---
section: engine_choice
order: 405
icon: jsc:mainframe
---
# When an engine refuses

An engine answers a request it cannot do with a short message, and the Services tab shows its own messages. Find your message in {{table}} and {{table:+2}}, check when you see it, and follow what to do.

Table: Messages of the engines and the Services tab

| Message | When you see it | What to do |
| --- | --- | --- |
| `Network Operations Service unavailable` | A craft or an IQL statement is asked while no engine runs, or while one is being replaced. | Start an engine in the Services tab, or wait for the replacement to end. For the Midsoft IQL Server, iqlengine start does it too. |
| `No Network Operations Engine is running` | The Services tab, when no engine runs. | Press Start... and choose an engine. |
| `No engine is installed on this Mainframe. Install one from its disc to plan the network's work.` | The Services tab, when nothing is installed. | Install an engine from its disc in a drive linked to the Mainframe ([](jsc:engine_services)). |
| `No compatible <engine name> was found on this network.` | A program needs an engine that the network does not run. | Install that engine if it is missing, then start it so the network runs it. |
| `<program> needs an engine that offers <capability>.` | A program needs a capability that the running engine does not offer. | Run an engine that offers it. The capability names are EXPLAIN and PLANNER_HINTS, among others. |
| `No other engine is installed on this Mainframe. Install one from its disc to replace this one.` | The Replace dialog, when only one engine is installed. | Install another engine from its disc. |
| `the Midsoft IQL Server is already running` | iqlengine start, when there is nothing to start. When there is nothing to stop, it says already stopped. | Read the result of iqlengine status first. |
| `the network has no running Mainframe to host the Midsoft IQL Server` | iqlengine, when the network has no Mainframe. | Build a Mainframe on the network and turn it on. |
| `iqlengine needs its install disc in a linked drive` | An install is asked, and no matching disc is in a linked drive. The first word is the program you asked for. | Put the disc in a drive linked to the Mainframe. |

Some refusals show no message at all. A press on a Services button that the server does not accept does nothing, and the tab keeps showing the true state. Check the state the tab shows before you press again.

Table: Messages of NextgreIQL, Prophet YourIQL and the Prophet Database

| Message | When you see it | What to do |
| --- | --- | --- |
| `EXPLAIN needs a statement to explain` | EXPLAIN has nothing after it. | Write the CRAFT or the SELECT after EXPLAIN. |
| `EXPLAIN shows the plans of CRAFT, SELECT and a QUERY with FROM` | EXPLAIN comes before another statement. | Put EXPLAIN only before one of those three. |
| `hints change the plan of a CRAFT` | A hint follows another statement. | Remove the hint, or make the statement a CRAFT. |
| `MAX PARALLEL takes a whole number above nought` | What follows MAX PARALLEL is a word, or 0. | Write a whole number of 1 or more. |
| `no server on the network is called <name>` | A PREFER or AVOID SOURCE names no server on the network. | Write the server's name as the network shows it. |
| `no item is called <name>` | An item name is not known. | Check the spelling, such as iron_ingot. |
| `<name> is the name of several things: <ids>; write the id of the one you mean` | A KEEP or a WATCH names an item that two mods have. | Write it again with the full id. |
| `the network could not start the craft of <item>` | The planned craft cannot start. | Check the network's storage and machines. |
| `nothing on the network knows how to make <item>` | No recipe makes the item. | Choose an item that some recipe makes. |
| `every plan for <item> was set aside` | The planner's rules rejected every plan. | Look at the Rules tab of the Nextgre Planner Studio ([](jsc:nextgre_planner_studio)). |
| `the network's engine keeps no views or procedures` | CREATE, DROP or EXEC of a view or a procedure on NextgreIQL, or on Prophet YourIQL older than 5.0. | Use the Midsoft IQL Server, YourIQL 5.0 or newer, or the Prophet Database for views and procedures. |
| `jobs are kept by the Automation Engine; install it on the Mainframe first` | CREATE JOB, when the Automation Engine is not installed. | Install the Automation Engine on the Mainframe ([](jsc:automation_engine)). |
| `syntax: <the parser's message>` | A statement cannot be read; the message names the word it stopped at. | Fix the word the message names ([](jsc:iql_errors)). |
| `syntax: unknown verb: KEEP` | KEEP, WATCH, FORGET or EXPLAIN on an engine that has no such word, or typed after iql at a prompt. | Run the engine that has the word, and type it in that engine's own program. |
| `syntax: KEEP item >= n, or KEEP item BETWEEN a AND b` | A KEEP is malformed. | See ([](jsc:prophet_database)). |
| `syntax: WATCH item < n DO statement (the comparison one of <, <=, >, >=)` | A WATCH is malformed. | See ([](jsc:prophet_watch)). |
| `syntax: FORGET item, or FORGET WATCH n` | A FORGET is malformed. | See ([](jsc:prophet_watch)). |
| `<name> is not kept, or no watch is numbered <n>` | FORGET names an item or a watch that is not there. | Check the names and numbers with SHOW STATES. |
| `ORA-00439: feature not enabled: <feature>` | The Prophet Database of this Mainframe is older than the feature. | Read which version brought it ([](jsc:prophet_features)). |

> [!SEE] jsc:engine_services, jsc:nextgre_hints, jsc:prophet_youriql

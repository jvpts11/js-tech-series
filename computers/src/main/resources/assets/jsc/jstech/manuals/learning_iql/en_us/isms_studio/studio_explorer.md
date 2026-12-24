---
section: isms_studio
order: 403
---
# The Object Explorer

The Object Explorer is the tree at the side of the studio. Its top node is the network, and folders hang below it. When you open a folder, you see what the network holds. Use it to find a table's columns without typing, and to run the statements you use most from a menu.

Click the small arrow beside a node to open it, or click the node twice. A double-click on a table, a column, a view or a procedure writes its name into your query. Right-click a node, and you see the menu of that kind of node. On the Legacy look the tree is called Object Browser.

{{table}} names the folders.

Table: Folders of the network

| Folder | What it holds |
| --- | --- |
| Databases | System Databases, with master in it, then each database you made ([](jsc:databases_master)). |
| Tables | The tables of a database. Under master, System Tables holds the network's own tables. Each table has its columns below it. |
| Views | The views you saved with CREATE VIEW ([](jsc:iql_views)). |
| Stored Procedures | The procedures you saved with CREATE PROCEDURE, under Programmability ([](jsc:iql_procedures)). |
| Storage | One server for each storage server on the network. |
| Management | The Index, the Locks and the Operations Log. On the Legacy look this folder is called Maintenance. |
| Automation Agent | The Jobs folder. |
| Jobs | The jobs you made with CREATE JOB ([](jsc:iql_jobs)). A paused job shows (paused) beside its name. |

The tree is read again after each run. To read it again yourself, pick Refresh in the menu of any folder. The Index note tells you how healthy the Index is. {{table}} shows each note and the statement that fixes it.

Table: Index notes

| Note | What it means | Fix |
| --- | --- | --- |
| healthy | Consistent. | none |
| stale | Hot events left entries the index has not re-read. | `REINDEX;` |
| fragmented | Mass removals left ghost entries pointing at storage that is gone. | `VACUUM;` |

Each entry under Locks shows the item and its quantity, as an item name with x and a number.

> [!DEFINE] Index
> The network's record of what each storage holds. ANALYZE, REINDEX and VACUUM keep it fresh.

> [!DEFINE] Lock
> A hold on items, so that other Operations cannot take them.

{{table}} shows the menu of each node.

Table: The menu of each node

| Node | Menu items | Statement it runs |
| --- | --- | --- |
| Network (the root) | New Query, Refresh, Start, Stop and Restart the engine, Properties | none |
| Databases | New Database ([](jsc:studio_databases)), Refresh | none |
| Database | New Query in that database, Refresh, Properties | none |
| Table | Design, for a table of yours; Query Top 100 Rows, Count Rows, Script Table as, Properties, Refresh | `QUERY <table> LIMIT 100;` |
| View | Query View, Script View as, Properties | `QUERY <view>;` |
| Stored Procedure | Execute Stored Procedure, Modify, Script Procedure as, Properties | `EXEC <name>;` |
| Server | Query What It Holds, Properties | `QUERY items WHERE server = "<name>";` |
| Index | Analyze | `ANALYZE;` |
| Index | Rebuild | `REINDEX;` |
| Index | Vacuum | `VACUUM;` |
| Lock | Unlock | none |
| Operations Log | Activity Monitor, Query the Log | `QUERY operations LIMIT 100;` |
| Job | Start Job, Pause Job, Delete | none |
| Automation Agent | New Job | none |

Script Table as and Script View as open a submenu. Each item writes a statement into a new query tab, or copies it to the clipboard. Modify opens the CREATE PROCEDURE that made a procedure: change it and run it, and the new one takes the old one's place. Delete on a job asks first: "Delete the job <name>?" New Job opens a template to fill in ([](jsc:studio_templates)).

Object Explorer Details ([[F7]]) lists what is inside the picked node, with a Search box above. Its columns follow the folder: a folder of tables shows Name, Rows, Columns, What it holds and Last change, the jobs show their State and Trigger, and the locks their Quantity. Properties ([[F4]]) lists the facts of the picked node. A job that is not paused shows as running there.

## If something goes wrong

> [!PROBLEM] The details say "Nothing is picked in the explorer."
> Click a node in the tree, then open the details again with [[F7]].

> [!PROBLEM] Most items of a menu cannot be chosen.
> The studio is not connected. It is only when the network's Mainframe is on and has the Midsoft IQL Server as its engine ([](jsc:studio_overview)).

> [!PROBLEM] The Index says unavailable.
> The network has no Mainframe that runs. Turn it on, then pick Refresh.

> [!PROBLEM] Query What It Holds leaves out some of a server's items.
> In the studio's grid, an item kept on several servers shows a count of servers in the server column, so this query passes it by. Type the same query at a prompt, after iql: there it shows all that the server holds.

> [!SEE] jsc:maintenance_analyze_vacuum_reindex, jsc:iql_jobs

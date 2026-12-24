---
section: engine_programs
order: 410
icon: jsc:mainframe
---
# Prophet IQL Developer

Prophet IQL Developer is the Prophet Database's studio. You type the engine's own statements in it, which a prompt refuses, and look after what the engine keeps: its catalogues, views, states, vector indexes and standby. To keep levels of items and watch them held, the Prophet Reactive Console is the handier of the two ([](jsc:prophet_console)).

## What it needs

1. A computer on the network, with a system with windows, such as Frames XP or newer ([](jsc:the_systems)). It has to be of the Legacy era or newer, with 128 MB of memory for the program.
2. The Prophet Database running on the network's Mainframe ([](jsc:prophet_database)). Many pages need one of its newer versions ([](jsc:prophet_features)).
3. The program itself. It is made by Prophet and comes on a DVD: look in the chests of abandoned buildings of the Standard era ([](jsc:abandoned_buildings)), or buy it from a Programmer ([](jsc:computer_villagers)). Install it like any program ([](jsc:programs)).

It works when the Connections tree at its left names your network and the version of its engine. Below them are its pluggable catalogues, its views, vector indexes, states and PL/IQL procedures, its Data Guard and its reports. A click on an entry opens its page at the right. The status bar at the bottom says what the page is about.

## The worksheet

The worksheet is where you type. Open it from the File menu.

1. Type a statement, such as QUERY item, qty FROM items ORDER BY qty DESC LIMIT 10. With more than one, end each with a semicolon.
2. Press Run. The statements run in order, and the table and the answer of the last one show under them.
3. Press Explain Plan to see how the first statement, a query, was answered: a row for each step, with where it ran ([](jsc:near_data)).

In the plan, a step that ran on the drive is green, one in memory is blue, and one on the server is amber.

## Pluggable catalogues

The catalogues' page lists each catalogue with its team, how it is open, and how many views, states and procedures are its own ([](jsc:prophet_catalogues)). They came with version 12c. Click a row to pick it, then press Open or Close.

Two buttons only write statements in the worksheet, for you to read and run. Plug in... writes the one that plugs a catalogue in from its file: change the catalogue's name and the file's. Unplug... writes the two that close the catalogue you picked and unplug it into its file.

## Vector indexes

A vector index finds items that are alike ([](jsc:vector_search)). Its page shows its table and column, its model and the machine that model is loaded on, how many items it holds and its size. Rebuild makes it again, and Drop removes it. With no index yet, the page tells you the statement that makes one.

## Data Guard

The Data Guard page draws the primary Mainframe and its standby, and lists how far behind the standby is, the protection, the last switchover, and who takes over if the primary goes ([](jsc:prophet_features)). It needs version 9i and a second Mainframe set to failover ([](jsc:failover)).

Table: The buttons of the Data Guard page

| Button | What it does |
| --- | --- |
| Switchover... | Changes the two over, once no Operation is in flight. |
| Failover... | Changes them over at once. The Operations in flight are lost. |
| Validate | Tells you whether the standby is ready. |

The buttons act as soon as you press them, with no question first.

## The other pages

Views, States and PL/IQL list what the engine keeps of each. Reports lists the engine's features, with the version each came in and whether yours has it.

## If something goes wrong

> [!PROBLEM] The pages stay empty, or the status bar goes on saying "Asking the network...".
> Check that the Mainframe is on and runs the Prophet Database ([](jsc:engine_services)). With another engine there, this program has nothing to show.

> [!PROBLEM] A statement is answered with ORA-00439.
> Your engine's version is older than that feature. The answer says which version it came with.

> [!PROBLEM] The box of the standby says "none set to failover".
> The network has one Mainframe only, or its second one is not set to failover. Set it up first ([](jsc:failover)).

> [!PROBLEM] Switchover... answers with ORA-16467.
> Operations are still in flight. Wait until they settle, then press it again.

> [!PROBLEM] Plug in... or Unplug... changed nothing.
> They only write the statements. Press Run in the worksheet to run them.

> [!SEE] jsc:prophet_database, jsc:prophet_console, jsc:prophet_catalogues, jsc:vector_search

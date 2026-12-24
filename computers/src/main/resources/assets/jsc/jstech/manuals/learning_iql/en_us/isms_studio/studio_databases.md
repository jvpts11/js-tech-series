---
section: isms_studio
order: 407
---
# Databases in the studio

A database is a set of tables kept by the network's engine, such as a list of prices you wrote ([](jsc:databases_master)). The studio shows the network's databases in its Object Explorer and lets you make one, see what it weighs, and look at how a table is laid out, each in a window of its own. The database a query tab uses is in the picker of the toolbar: click it to choose another. The window's title names the network and that database.

## New Database

Right-click Databases in the Object Explorer and pick New Database...

1. Type the database's name on the General page.
2. Tick the servers to keep its data on; each shows how much of its disk is used. Dedicate starts ticked: it gives them to the database alone, so master stops writing there. Untick it to have the database share the network's disks.
3. Pick the server its log goes on.
4. Read the files the database will have, their paths on each server and their sizes, and press OK.

It worked when the new database stands under Databases in the tree. Script shows the statement the window will run, as CREATE DATABASE writes it, so you can copy it to a query tab instead.

## Database Properties

Right-click a database of yours and pick Properties. The window says its status, its size, how many tables and rows it has, and how many of those rows the Mainframe keeps in memory. Below, it lists each file with its server, path, size and growth, and a bar shows what fills them: item rows and table rows. A database that is Recovery Pending names the server that is away.

## Looking at a table

Right-click a table of yours and pick Design. A tab opens with its columns: each one's name, its type and whether it allows nulls, with its key marked. Under them, the table's properties say whether it holds items, how many rows it has and which triggers it fires ([](jsc:databases_tables)). The tab only shows the table: to change it, write ALTER TABLE in a query tab.

In the tree, a table opens into its columns, its triggers and its indexes. Query Top 100 Rows, in its menu, reads it.

## Messages

A statement the engine refuses shows in the Messages tab in red, numbered as the Midsoft IQL Server numbers it, such as Msg 208. The list of numbers is with the other messages ([](jsc:iql_errors)).

## If something goes wrong

> [!PROBLEM] New Database... cannot be chosen.
> The studio is not connected. Check that the Mainframe is on and runs the Midsoft IQL Server ([](jsc:studio_overview)).

> [!PROBLEM] The database is not made, and a message says it could not write its files.
> A server you ticked is off, or has no room. Choose others, or make room on it.

> [!PROBLEM] A query says "Invalid object name", or that there is no such table, and the table is in the tree.
> The tab uses another database. Choose the table's own in the picker of the toolbar, or write its name in front, as shop.prices.

> [!SEE] jsc:studio_explorer, jsc:databases_master

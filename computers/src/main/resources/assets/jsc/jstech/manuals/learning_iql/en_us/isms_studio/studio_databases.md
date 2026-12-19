---
section: isms_studio
order: 407
---
# Databases in the studio

The studio shows the network's databases in its Object Explorer and lets you make one, see what it weighs, and lay out a table, each in a window of its own. The database a query tab uses is in the picker of the toolbar, and the window's title names the network and that database.

## New Database

Right-click Databases in the Object Explorer and pick New Database..., or use the menu of the server's node.

1. Type the database's name on the General page.
2. Tick the servers to keep its data on; each shows how much of its disk is used. Tick Dedicate to give them to the database alone, so master stops writing there.
3. Pick the server its log goes on.
4. Read the files the database will have, their paths on each server and their sizes, and press OK.

Script shows the statement the window will run, as CREATE DATABASE writes it ([](jsc:databases_master)), so you can copy it to a query tab instead.

## Database Properties

Right-click a database and pick Properties. The General page says its status, its size, its rows and how many of them the Mainframe keeps in memory. The Files page lists each file with its server, path, size and growth, and a bar shows what fills them: table rows, item rows and kept files. A database that is Recovery Pending names the server that is away.

## Designing a table

Right-click a table and pick Design. A tab opens with its columns: each one's name, its type and whether it allows nulls, with its key marked. Under them, the table's properties say whether it holds items and where it comes from ([](jsc:databases_tables)).

## Messages

A statement the engine refuses shows in the Messages tab in red, numbered as the running engine numbers it: Msg on the Midsoft IQL Server, ERROR on NextgreIQL and Prophet YourIQL, ORA on the Prophet Database.

> [!SEE] jsc:studio_explorer, jsc:databases_master

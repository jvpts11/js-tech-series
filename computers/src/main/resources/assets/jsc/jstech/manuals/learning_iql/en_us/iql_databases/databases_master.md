---
section: iql_databases
order: 381
---
# Databases: master and your own

A database is a set of tables that the network's engine keeps. You already read one: the items, the servers and the Operations are tables of a database called master. You can make your own beside it, to keep what the network does not keep for you, such as a list of prices, a record of what you sold, or items set aside for one project.

You need a network with an engine running, whichever engine it is, and at least one server that is on, with room on its disks. Type the statements of this chapter after iql at a prompt, in the studio ([](jsc:studio_overview)), or from a Sigma program ([](jsc:sigma_iql_connect)). The run command does not take them.

> [!DEFINE] master
> The database every network has: its catalog of items, its Operations, its servers, and the system tables, which only the world changes.

master holds the tables you already read with QUERY: items, servers, disks, operations and the others. It also holds the system tables: tables, columns, views, procedures, jobs, hosts, dns, sessions, warnings and crafting. You read them from any database, and no statement writes them. You may keep tables of your own in master too, but a database of your own is easier to move, to empty and to drop.

## Making a database

```iql shop.iql
CREATE DATABASE shop;
CREATE DATABASE ores ON srv-1, srv-2 LOG ON srv-3;
USE shop;
```

1. Type CREATE DATABASE and a name. Its files go on the network's servers, beside master's, and the reply names those servers.
2. To give it servers of its own, add ON and their host names, which QUERY hosts lists. master stops writing on those servers, so they are the database's alone.
3. Add LOG ON and a server to choose where its log goes; without it, the log goes on the Mainframe, or on the first of its servers when the Mainframe runs a system without folders, such as MC-NET. If a server cannot take its files, the database is not made and the prompt says which servers to check.
4. Type USE and the name to work in it. The reply reads "Changed database context to 'shop'." Each player and each job keeps the database they use, until the server stops. USE master goes back.

QUERY tables lists every table of every database, with how many rows each has. In the next pages you make tables of your own ([](jsc:databases_tables)) and tables that hold real items ([](jsc:databases_items)).

A table of another database is named with the database first, as shop.prices. ALTER DATABASE shop ADD FILE ON srv-4 gives a database one more file, on that server.

- A database with servers of its own takes that server too: its items may lie there, and master stops writing on it. The last server master writes on cannot be given away.
- A database that shares the network's disks goes on sharing them. Its items stay where they are, and master goes on writing on that server.

## Where its files lie

Each engine writes a database's files in its own folder, with its own names ({{table}}). A data file grows in steps of 64 MB as the rows, items and files of the database grow.

Table: Each engine's files for a database named shop

| Engine | Data files | Log |
| --- | --- | --- |
| Midsoft IQL Server | `shop.mdf`, then `shop_2.ndf` on each further server | `shop_log.ldf` |
| NextgreIQL | `base/shop/16384.1`, then `16384.2` on each further server | a segment in `nx_wal` |
| Prophet YourIQL | `shop/shop.ibd`, then `shop_2.ibd` on each further server | `ib_logfile0` |
| Prophet Database | `shop/shop01.dbf`, then `shop02.dbf` on each further server | `shop/redo01.log` |

When a server with a file of a database is off or gone, the database is Recovery Pending: you cannot read it until the server is back. master never is; only that server's items wait.

A Mainframe set up on a network finds the databases whose files lie on its servers, and takes them with their tables and their items.

## Emptying and dropping

DROP DATABASE shop drops a database and deletes its files. TRUNCATE DATABASE shop empties its tables and keeps them. Both are refused while the database holds items, and the answer tells you how to move them out; add WITH ITEMS to destroy the items with it. master can be neither dropped, emptied nor altered.

> [!WARNING] DROP DATABASE and TRUNCATE DATABASE run as you type them, with no question, and nothing brings the rows back but a backup ([](jsc:backups)).

## If something goes wrong

> [!PROBLEM] The answer says a server "is no running server of this network".
> The name is wrong, or that server is off or has no system. QUERY hosts lists the names and says which are running.

> [!PROBLEM] The answer says the database could not write its files.
> A server it names is off, or its disks are full. A new database needs 64 MB for its data and 8 MB for its log.

> [!PROBLEM] The answer says a server is the last one master writes on.
> master needs one server at least. Add another server to the network, or make the database without ON.

> [!PROBLEM] The answer says the database cannot be opened and is Recovery Pending.
> Turn on, or put back, the server the answer names; a question mark there means the server left the network. The database opens by itself when it returns.

> [!PROBLEM] DROP DATABASE says the database holds items.
> Move them out first, as the answer writes it, or add WITH ITEMS to destroy them.

> [!SEE] jsc:databases_tables, jsc:databases_items, jsc:studio_databases

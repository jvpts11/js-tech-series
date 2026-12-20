---
section: iql_databases
order: 381
---
# Databases: master and your own

Every network with a running engine is an IQL server. Its engine keeps databases, and you make your own beside the one every network has.

> [!DEFINE] master
> The database every network has: its catalog of items, its Operations, its servers, and the system tables, which only the world changes.

master holds the tables you already read with QUERY: items, servers, disks, operations and the others. It also holds the system tables: tables, columns, views, procedures, jobs, hosts, dns, sessions, warnings and crafting. You read them from any database, and no statement writes them.

## Making a database

```iql shop.iql
CREATE DATABASE shop;
CREATE DATABASE ores ON srv-1, srv-2 LOG ON srv-3;
USE shop;
```

1. Type CREATE DATABASE and a name. Its files go on the network's servers, beside master's.
2. To give it servers of its own, add ON and their names. master stops writing on those servers, so they are the database's alone.
3. Add LOG ON and a server to choose where its log goes; without it, the log goes on the Mainframe, or on the first of its servers when the Mainframe runs a system without folders, such as MC-NET. If a server cannot take its files, the database is not made and the prompt says which servers to check.
4. Type USE and the name to work in it. Each player and each job keeps the database they use.

A table of another database is named with the database first, as shop.prices. ALTER DATABASE shop ADD FILE ON srv-4 gives a database one more server. The last server master writes on cannot be given away.

## Where its files lie

Each engine writes a database's files in its own folder, with its own names ({{table}}). A data file grows in steps of 64 MB as the rows, items and files of the database grow.

Table: Each engine's files for a database named shop

| Engine | Data files | Log |
| --- | --- | --- |
| Midsoft IQL Server | `shop.mdf`, then `shop_2.ndf` on each further server | `shop_log.ldf` |
| NextgreIQL | `base/shop/16384.1` on each server | a segment in `nx_wal` |
| Prophet YourIQL | `shop/shop.ibd` on each server | `ib_logfile0` |
| Prophet Database | `shop/shop01.dbf` on each server | `shop/redo01.log` |

When a server with a file of a database is off or gone, the database is Recovery Pending: you cannot read it until the server is back. master never is; only that server's items wait.

A Mainframe set up on a network finds the databases whose files lie on its servers, and takes them with their tables and their items.

## Emptying and dropping

DROP DATABASE shop drops a database and deletes its files. TRUNCATE DATABASE shop empties its tables and keeps them. Both are refused while the database holds items, and the answer tells you how to move them out; add WITH ITEMS to destroy the items with it. master can be neither dropped, emptied nor altered.

## If something goes wrong

> [!PROBLEM] The answer says the database cannot be opened and is Recovery Pending.
> Turn on, or put back, the server the answer names. The database opens by itself when it returns.

> [!PROBLEM] DROP DATABASE says the database holds items.
> Move them out first, as the answer writes it, or add WITH ITEMS to destroy them.

> [!SEE] jsc:databases_tables, jsc:databases_items, jsc:studio_databases

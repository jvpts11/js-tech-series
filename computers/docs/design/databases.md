# Databases

Every network as an IQL server: its databases, its tables, its engines and what they weigh. The network's catalogue of
items is read and written with IQL through its engine ([Operations](operations.md)); this page says how databases
and tables sit beside it. Every number on it is a first estimate.

## Every network is an IQL server

- The engine installed on the Mainframe (the Midsoft IQL Server or another network engine) is the server, and comes
  with the database **`master`**, the same name in every engine. Everything a network had before databases lives in
  master: the items and the system tables (servers, disks, operations, computers, events, power, locks, models,
  local, inventory, recipes, the other mods' state tables), and the system tables that describe the server itself: tables,
  columns, views, procedures, jobs, hosts, dns, sessions, warnings and crafting. System tables are read from any
  database and change only by the world.
- **The way a network works does not change**: a Mainframe, its engine, the Network Interactor, a server with its
  system; items put in go to master; `QUERY items`, every script, job and view works as before. The studio's Object
  Explorer shows Databases, the System Tables, master, and the player's databases beside it.
- Items spread over the servers as before. The last server master writes on cannot be given to a player's database.

## The player's databases

- `CREATE DATABASE shop` shares the network's disks; `CREATE DATABASE shop ON srv-3, srv-4 [LOG ON srv-5]` gives it
  those servers alone (master stops writing there). `ALTER DATABASE shop ADD FILE ON srv-6` gives it one more. Its
  log is on the Mainframe unless LOG ON puts it elsewhere, or on its first server when the Mainframe's system keeps
  no folders (MC-NET's flat disk). A database whose files could not all be written is not made, and says so.
- **ADD FILE by how a database stands.** One with servers of its own takes the new server too: its items may lie there
  and master stops writing on it, so master's last one is refused. One that shares the network's disks goes on sharing
  them: it gets a file on that server, its items stay where they lie, and master goes on writing there. Either way
  that server away leaves the database Recovery Pending, and a file that can't be written is not added.
- Each database has its own tables; `USE shop` (kept for each player and each job); `shop.prices` reads another
  database's table.
- **Items in tables**: `CREATE TABLE ores AS ITEMS [(price REAL)]` holds real items, a row a kind, with columns of its
  own if given. The items lie on the network's servers and the table holds them apart, so nothing else takes them, and
  `items`, master's own table, counts what is left (*added 2026-12-25*).
  The item verbs address tables: `SELECT 64 diamond FROM shop.ores`, `MOVE 64 diamond FROM items TO shop.ores`,
  `MOVE * FROM shop TO master.items`. `INSERT INTO` an item table is refused (it would invent items): its rows come and
  go only by the item verbs, and no item verb runs inside a transaction. The columns of its own are written by
  `UPDATE shop.ores SET price = 2.5 WHERE item = 'iron_ore'`, by their types and rules, and never `item` or `qty`; what
  was written for a kind goes with the last of it to leave the table (*added 2026-12-24*). A database with servers of
  its own takes only items lying on them.
- **The player's tables**, with the types INT, REAL, TEXT, BOOL, TIME (game time), ITEM (an item, written by its id or
  its shown name and kept as `items.item` writes it, so the two join) and **FILEPOINTER**, a whole file stored in the
  database, weighing on its disks what it weighs on a computer's (`INSERT INTO docs VALUES ('manual', FILE
  '/home/steve/manual.pdf')`); PRIMARY KEY, NOT NULL, UNIQUE (any number of rows may have no value there), DEFAULT,
  and **REFERENCES** a key or a UNIQUE column of another table of the same database, never of an item table: a value
  nobody has there is refused, and so is taking out a row, or a table, that others still need (*added 2026-12-29*);
  ALTER TABLE (ADD and DROP COLUMN), DROP TABLE, TRUNCATE, CREATE INDEX. The verbs on rows go by their shape: `INSERT
  INTO t VALUES` or `INSERT INTO t QUERY ...` against `INSERT <item>`; `UPDATE t SET` against `UPDATE <item> WITH
  <card>`; `DELETE FROM t WHERE` against `DELETE ... TO <dest>`.

## QUERY, in full

- Columns, FROM, JOIN (inner and left), GROUP BY and HAVING, COUNT, SUM, AVG, MIN and MAX, arithmetic, functions, CASE,
  DISTINCT, aliases, WITH; subqueries in WHERE (IN, EXISTS, a comparison) and in FROM.
- An item is found by its id, the end of its id, or the name the game shows: `WHERE item = 'Oak Planks'`, and LIKE
  over the same three. Every statement that names an item takes the shown name too, in single or double quotes
  (`DELETE 3 'AI Slop'`, `CRAFT 8 "Piston"`), and so do the AI's SAMPLE and INFER and Σ#'s Operations calls: the id
  is tried first, then what the network holds, then every item; the names are those the server reads (English on a
  server of its own). A name several items share, where the network holds none of it, is refused with their ids.
- **SELECT stays the verb that takes items**: `SELECT * FROM a_table` answers that SELECT takes items out of the
  network, and to read rows, use QUERY.
- **Transactions** (BEGIN TRANSACTION, COMMIT, ROLLBACK) over table rows only; an item verb inside one is refused.
  A player has one open at a time on a network, and each job one of its own. ROLLBACK undoes what its owner did in
  it, the last first: rows written, changed and taken out, tables made (while nobody else put anything in them) and
  tables dropped, back with their indexes and triggers. A row somebody else changed since is theirs and stays, and so
  is one whose key another row took: the answer counts them. Items moved before it began stay where they went, and
  so does whatever else a statement made in it (a database, an index, a trigger). DROP DATABASE, TRUNCATE DATABASE and
  ALTER TABLE, which no rollback could undo, are refused inside one. Others read the rows as they are written, before
  the COMMIT. One left open is undone when its player leaves the world, or when its job's run ends, a WAIT of the
  job's keeping it open. A `GO` in a script ends a batch and runs nothing, so a transaction goes on past it.
  **Triggers** (`CREATE TRIGGER n AFTER INSERT|UPDATE|DELETE ON t AS { ... }`, with the `inserted` and `deleted`
  tables), also on item tables (items coming in and going out), nesting at most 32 deep; a failing trigger undoes the
  statement that fired it. **Procedures with parameters** (`@min INT, @item TEXT = 'diamond'`), given by place or by
  name, as values and never as words of the statement. **WAIT** (`WAIT 30`, `WAIT 100t`, `WAIT 5m`) pauses a
  procedure, a trigger or a job in the world's time, never holding the tick, and the rest runs on after a save; at
  most 256 wait on a Mainframe.
- **One reading of a script** (*added 2026-12-24*): a semicolon ends a statement, except inside quotes, braces and a
  `BEGIN ... END`; in a text with none, each line is a statement where every line reads as one by itself. The prompt,
  `run`, a program's `RunFile`, a job and the studios all read by it. The whole text is looked over before any of it
  runs, so a mistake moves nothing; one that is refused as it runs stops the text there. A job's body may hold several
  statements and a WAIT, the job never starting again while its last run waits; one that stops writes in the network's
  event log at which statement and why, once for each reason.
- **COUNT** (*changed 2026-12-24*): after an item, how many of it the network holds, 0 when none; after a table, its
  rows.
- **What follows a view's name**, a WHERE, an ORDER BY and a LIMIT, works on the rows the view gives
  (*changed 2026-12-24*). **A view stands after FROM** as a table does, with its rows kept, sorted, joined and counted
  by the query round it; a view whose statement reads nothing is refused there. One made as `scores.best` is the
  database `scores`' own: its statement names that database's tables alone, it is found as `scores.best` or, with that
  database in use, as `best`, and it is dropped with it (*changed 2026-12-26*).
- **An operation's state** is one of pending, running, waiting, locked, done, partial, failed and discarded; a WHERE
  that asks the `operations` table for any other is refused and told these, where it answered no rows
  (*changed 2026-12-26*).
- **A table wider than the prompt** is turned on its side there, a row at a time with each column on a line of its own
  (*changed 2026-12-26*).
- **Each engine's touch of dialect**: TOP n in Midsoft's, LIMIT in NextgreIQL's and Prophet YourIQL's, FETCH FIRST n
  ROWS ONLY in the Prophet Database's; USE in every one. A refusal is numbered as each engine numbers it: Msg in
  Midsoft's, ERROR in NextgreIQL's and YourIQL's, ORA in the Prophet Database's.
- **What a statement may weigh**, so no query holds the server: 65,535 letters, brackets 64 deep, 512 values joined by
  signs, texts of 65,535 letters worked out, and 20 comparisons for each joined row its machine may read (2,000,000 on a
  machine alone). Past any of them the statement is refused and says which. ORDER BY puts numbers before texts.

## What may be dropped

- **TRUNCATE DATABASE** empties every table and keeps the structure; it is refused while the database holds items,
  saying how many and how to take them out; `WITH ITEMS` destroys them. DROP DATABASE removes the database and its
  files, refused the same way while it holds items.
- **master cannot be dropped**, truncated or altered (each engine says so in its original's words: "Cannot drop the
  database 'master' because it is a system database"). System tables refuse DROP, ALTER, TRUNCATE and row writes:
  they change only by the world. The player may keep tables of their own in master, and drop them freely.
- The items stay in the servers' data, and each database keeps its definitions in its own files: a new Mainframe
  finds those files on its servers and attaches the player's databases again, with their tables and items
  ([Computers](computers.md)).

## What a database weighs

- **On disk**, each engine writes its original's files on the servers' disks, in its own folder: Midsoft's `shop.mdf`,
  a `shop_2.ndf` per extra server and `shop_log.ldf`; NextgreIQL's `base/shop/16384.1` per server and a segment in
  `nx_wal/`; Prophet YourIQL's `shop/shop.ibd` per server and `ib_logfile0`; the Prophet Database's `shop/shop01.dbf`
  per server and `shop/redo01.log`. The data files weigh their rows, their items (the same 4 MB an item) and their
  files, growing in 64 MB steps. A database whose file is on a server that is off or gone is **Recovery Pending**
  until it comes back; master never is, only the items of that server wait.
- **The drives' speed**: items move at each drive's own pace, about 30 a second on a hard disk, 125 on an SSD and 875
  on NVMe, each item 4 MB as data; a server setting scales these for the whole world.
- **In memory, by row, not by unit**: the engine keeps each row of the catalogue in the Mainframe's memory (one row per
  item kind per server: 10,000 diamonds on a server are one row, an enchanted pickaxe another), and each row of the
  player's tables, 128 bytes a row. It is set so each era's stock Mainframe holds a normal base, and big networks
  press on it. When memory runs short nothing breaks: part of the index waits on disk, at the Mainframe's swap speed,
  and the network's work slows by the same share; htop on the Mainframe shows how much fits and what waits. The ways
  out: the Mainframe's **Memory Expansion Module** ([Computers](computers.md)); federating (each network its own
  index); **Subframes**, which lend their memory and split the index among the frames by item kind, a to z, each frame
  a run as wide as the memory it lends; an Operation whose item lies in another frame's part pays a hop over the data
  cable, shortest on fibre or HBW. The Network Manager's Map shows it in its Index view: each frame's run, rows and
  memory, and each link's hop in milliseconds of the world.
- **When the power fails**: a disk that loses power while it writes can lose what it was writing, as a thermal trip
  can; a journaling file system checks itself and recovers, a copy-on-write one needs nothing.

## Seeing where things are

- **The Network Interactor** has no database picker: it shows every database's items, summed, and each item's detail
  says where it lies, by table and server, with its quantities ("master.items · srv-1 · 1,200", "shop.ores · srv-3 ·
  64"). Its **Advanced request** picks the tables a request pulls from (an item a table holds is let go from it as the
  request takes it) and the computer the items go to ([Interface](interface.md)).
- **The Operations log keeps the exact statement** that made each Operation, as it was typed, the innermost one when
  a procedure, a trigger or a job ran it; one born of a click or of automation reads as the engine built it. It shows
  in the Operation's detail under QUERY, with "Copy query" and "Open in the studio", in the Network Interactor and in
  the studio; the system table `operations` has it in its `query` column, capped at 1,024 bytes. Only item Operations
  are in the Operations log (a trigger writing table rows is not an Operation) ([Operations](operations.md)).
- **The studio** shows the databases, their tables, triggers and indexes; New Database (servers, dedicated or shared,
  the log's server, the files it will make, and the script), Database Properties (state, size, rows, what is kept in
  memory, the files and what fills them) and a table's Design open in windows of their own; the toolbar's picker sets
  the database a query tab uses. The computer remembers a studio's open tabs, unsaved work included; a query too long
  for that is written every two seconds to a file of its own at the top of the computer's disk (`isms_recovery_1.iql`,
  `isms_recovery_2.iql`), read back into its tab, and deleted once the query is saved or thrown away. It is a script
  like any other, to be read and copied.
- **Σ# connects to a database** with a connection string: `Iql.Connect("Server=mainframe;Database=shop;User=clerk")`,
  the server by the word `mainframe` (the network's own, whatever its hostname, unless a computer truly has that
  name), by hostname or by address, with an optional port, Database defaulting to master, `User=` kept as the
  engine's log names it; `Run`, `Query` and `Exec` take `@parameters` as values, against injection. A network's sites
  use the same calls, as any program ([Σ and Σ#](sigma.md)).

## The engines

- **A fourth network engine, the Prophet Database** (Oracle's parody), the enterprise one, beside Prophet YourIQL. It
  takes the declarative states (KEEP, WATCH, CRAFT TO, FORGET, SHOW STATES) from YourIQL, and the features of its
  versions, each from its real one; a version without a feature answers ORA-00439, and SHOW FEATURES lists them:
  - PL/IQL (7): procedures and blocks written as Oracle writes them.
  - Partitioning (8): the catalogue split by mod; a query whose WHERE names one mod's items reads only that part.
  - Materialized Views (8i): a query's rows kept as a table, refreshed every so many minutes or by hand.
  - RMAN (8i): a database written whole into a backup set in the engine's folder, where the Backup Console and the
    tapes take it; an item table comes back empty, as items that left never come back from a backup. A set is named
    after its database and the day (`shop_12.bkp`), so a second one in a day takes the first one's place. One longer
    than a file holds goes on in the files beside it (`shop_12.bkp.2`, `shop_12.bkp.3`, 64 in all), and a restore
    reads them all; one that doesn't all fit is not made, and what was there stays. The engine lists its last 16 sets:
    with one more the oldest leaves the list, its files staying on the disk. A restore is refused while the database
    holds items, and leaves its blockchain tables as they are now. An unplugged catalogue is written in files the same
    way.
  - Advanced Queuing (8i): message queues between programs, at most 256 messages a queue.
  - RAC (9i): the Subframes act as full peers, a lookup on a Subframe's part of the index paying no hop; still one
    Mainframe a network.
  - Data Guard (9i): the failover Mainframe is the standby, brought up to date once a second (states, catalogues,
    queues, views, procedures), taking over with them; SWITCHOVER once no Operation is in flight, FAILOVER at once.
  - Flashback Query (9i): `... AS OF 10 MINUTES AGO`, the stock at a past moment, worked back from the Operations log;
    reading only, as rewinding the stock would duplicate items.
  - Smart Scan (11g): processing near the data, below.
  - GoldenGate (11g): the catalogue copied every 10 seconds to another network of the federation running the Prophet
    Database, read there as `items$<network>` without crossing the WAN; counts, never items.
  - Multitenant (12c): pluggable catalogues, one per team, say, each with its own views, states and procedures, opened,
    closed, unplugged into a file and plugged into another network's with their definitions and never their items.
  - In-Memory (12c): items chosen to be kept in memory, at most 256 kinds, whose Operations skip the disks' wait.
  - Autonomous (18c): how often it looks and how much it asks at a time, tuned by itself.
  - Blockchain Tables (21c): rows nobody can change or take out, each chained with its day, the newest Teracoin block
    and a hash with the row before; the table can be dropped only once its newest row is 16 days old.
  - Its versions, one an era: 7 (Vintage), 9i (Legacy), 11g (Transition), 12c (Standard), 23ai (Advanced), 26ai (Exa).
  - Its studio, **Prophet IQL Developer**, from the Standard: the connections tree, the pluggable catalogues, a
    worksheet with Explain Plan, and Data Guard's page with Switchover, Failover and Validate.
- **Prophet YourIQL** (MySQL's parody) is the light, popular engine: plain IQL, fast and light on memory, gaining
  features version by version as the real one: 3.23 (Legacy) with no views nor procedures, both from 5.0; 5.1
  (Transition), 5.6, 9.0 and 11.0 in the Exa. Its house's history: its own house first (YourIQL AB), then Sun
  Mesosystems from 5.1, then Prophet from 5.5; the Network Services window shows each version's owner.
- **Each engine answers in its own words**: what a statement did is told as the real one tells it ("Query OK, 3 rows
  affected", "Table created.", "3 rows updated."), and NextgreIQL keeps views and procedures as the others do.
- **Each engine has a studio of its own**: the IQL Server Management Studio, Nextgre Planner Studio (a statement's plan
  drawn step by step, reckoned and taken, two plans side by side, a dashboard), the YourIQL Workbench and Prophet IQL
  Developer ([Programs](programs.md)). The Workbench draws a database as a model, and Forward writes what the server
  lacks of it as a script, which the player reads and runs: nothing changes before that, and nothing is ever dropped.
- **Processing near the data**, the Exa's: a **computational drive** (the Vaultis Bolt NVMe CS, with its own
  processor) runs a query's scan, WHERE and sums on the drive, so only the result crosses the cable; **PIM memory**
  (the DDR6-PIM modules) runs a query's steps in memory (sort, group, join) in the module; moving items is unchanged.
  It is an engine capability, beside EXPLAIN and the planner's hints: the Prophet Database has it built in from 11g, as
  Oracle's Smart Scan; NextgreIQL gets it through an extension (`CREATE EXTENSION nearscan`); the Midsoft IQL Server
  and YourIQL have none. EXPLAIN PLAN FOR (Prophet) and EXPLAIN QUERY (NextgreIQL) say where each step ran ("on the
  drive", "in memory", "in memory (PIM)", "on the server") and how many rows crossed the cable. It is shown, not
  timed: an answer comes back as fast either way.

## AI Vector Search

The Prophet Database searches items by vector, "items like this one" by their recipes and their tags, as 23ai does
([AI](ai.md)). `CREATE VECTOR INDEX items_vec ON items (item) USING MODEL 'items-embed'` makes an index over an item
table's item column, naming the embedding model; only Prophet takes it. While that model is loaded on a machine of the
network, `VECTOR_DISTANCE(a, b)` says how far apart two items (or two `VECTOR` values) are, and a query ordered by it
shows each row's distance and what made it alike (its ingredients, its tags, its recipe's shape, one made from the
other): `QUERY item, qty FROM items ORDER BY VECTOR_DISTANCE(item, 'diamond_pickaxe') FETCH FIRST 6`
(Oracle's `ROWS ONLY` after it may be written or left out). `VECTOR_EMBEDDING(item)` gives the vector itself, a value
of the `VECTOR` type (384 numbers). With no model loaded no item has a vector, and the query is refused, saying so.
Prophet IQL Developer lists the vector indexes in its tree, each with its page (table, column, model and where it is
loaded, items, size, Rebuild with `ALTER INDEX ... REBUILD` and Drop with `DROP INDEX`). The vectors are read from the
game's recipes and tags; the model only has to be there.

## To build

- The databases' own procedures and jobs (today a network's procedures and jobs are its own, and a Prophet pluggable
  catalogue's are the catalogue's), and master's own files shown on each server (`master_srv-6.ndf` in Midsoft's).
- A table a view, a trigger or a job uses, as each engine's original treats it (Midsoft drops it and marks what
  depends on it broken, red in the explorer; NextgreIQL refuses and asks for CASCADE); a confirmation before WITH
  ITEMS destroys items; master's catalogue and log restored from a Backup Service backup before the engine starts
  again after its Mainframe is lost.
- Subqueries inside the item verbs (`CRAFT (QUERY item, qty FROM ...)`); window functions, recursive WITH, user
  functions and GRANT.
- Σ# connections to a federated network's engine by its full name.
- Near-data timing: a query that scans much and returns little bound by the drives' compute (more watts) rather than
  the cable, and the memory buffer counting double for PIM's steps.
- The Prophet Database's encryption and vault, with network security; a shop's item table with a `price` the Crypto
  Shop Terminal reads.

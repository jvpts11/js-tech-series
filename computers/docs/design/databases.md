# Databases

Every network as an IQL server: its databases, its tables, its engines and what they weigh. Today a network has one
catalogue of items, read and written with IQL through its engine ([Operations](operations.md)); this page is still to
build. Every number on it is a first estimate.

## To build

### Every network is an IQL server

- The engine installed on the Mainframe (the Midsoft IQL Server or another network engine) is the server, and comes
  with the database **`master`**, the same name in every engine. Everything that exists today lives in master: the
  items and the system tables (servers, disks, operations, computers, events, power, locks, local, inventory, recipes,
  the other mods' state tables, and new ones: tables, columns, views, procedures, jobs, hosts, dns, sessions, alerts,
  crafting).
- **The way a network works today does not change at all**: a Mainframe, its engine, the Network Interactor, a server
  with its system; items put in go to master; `QUERY items`, every script, job and view of today works unchanged. In
  the studio's Object Explorer: Databases, System Databases, master, and the player's databases beside it.
- **A new server joins master by itself** (the engine creates master's file on it, `master_srv-6.ndf` in Midsoft's),
  and items spread over the servers as today. The last server master writes on cannot be given to a player's database.

### The player's databases

- `CREATE DATABASE shop` shares the network's disks; `CREATE DATABASE shop ON srv-3, srv-4 [LOG ON srv-5]` gives it
  those servers alone (master stops writing there). A database made without ON also takes a new server; one with ON
  takes it only when told (`ALTER DATABASE shop ADD FILE ON srv-6`, or Add in its Properties' Files).
- Each database has its own `items` and its own tables, views, procedures, jobs and triggers; `USE shop`; `shop.keep`
  reads another database's table.
- **Items in tables**: `CREATE TABLE ores AS ITEMS` holds real items, with the items' columns, and may gain columns of
  its own (a `price` for a shop's table, which the Crypto Shop Terminal reads). The item verbs address tables: `SELECT
  64 diamond FROM shop.ores`, `MOVE 64 diamond FROM items TO shop.ores`; with no database named, master. `INSERT INTO`
  an item table is refused (it would invent items): an item table's rows change only by the item verbs. System tables
  are read only.
- **The player's tables**, with the types INT, REAL, TEXT, BOOL, TIME (game time), ITEM (an item, with its icon,
  comparable with `items.item`) and **FILEPOINTER**, a whole file stored in the database, weighing on its disks exactly
  what it weighs on a computer's (as FILESTREAM: `INSERT INTO docs VALUES ('manual', FILE
  '/home/steve/manual.pdf')`); PRIMARY KEY, NOT NULL, UNIQUE, DEFAULT; ALTER TABLE, DROP TABLE, TRUNCATE, CREATE INDEX.
  The verbs on rows go by their shape: `INSERT INTO t VALUES` or `INSERT INTO t QUERY ...` against `INSERT <item>`;
  `UPDATE t SET` against `UPDATE <item> WITH <card>`; `DELETE FROM t WHERE` against `DELETE ... TO <dest>`.

### QUERY, in full

- Columns, FROM, JOIN (inner and left), GROUP BY and HAVING, COUNT, SUM, AVG, MIN and MAX, arithmetic, functions, CASE,
  DISTINCT, aliases, WITH; subqueries in WHERE (IN, EXISTS, a comparison), in FROM and in the item verbs (`CRAFT (QUERY
  item, qty FROM ...)`).
- **SELECT stays the verb that takes items**: `SELECT * FROM a_table` answers "SELECT takes items out of the network;
  to read rows, use QUERY".
- **Transactions** (BEGIN, COMMIT, ROLLBACK) over table rows only; an item verb inside one is refused. **Triggers**
  (`CREATE TRIGGER n AFTER INSERT|UPDATE|DELETE ON t AS { ... }`), also on item tables (items coming in and going
  out), nesting at most 32 deep. **Procedures with parameters** (`@min INT`).
- **Each engine's touch of dialect**: LIMIT in every engine, TOP n in Midsoft's, FETCH FIRST n ROWS in the Prophet
  Database; USE in every one.
- Left out for now: window functions, recursive WITH, user functions, GRANT.

### What may be dropped

- **TRUNCATE DATABASE** empties every table and file and keeps the structure; it is refused while the database holds
  items (it says how many and points at `MOVE * FROM shop TO master`); `WITH ITEMS` destroys them, after a
  confirmation. DROP DATABASE removes the database. A database or an item table still holding items refuses DROP the
  same way.
- **master cannot be dropped**, renamed, truncated, taken offline or detached (each engine says so in its original's
  words: "Cannot drop the database 'master' because it is a system database"). System tables refuse DROP, ALTER,
  TRUNCATE, renaming and row writes ("items is a system table"): they change only by the world. The player may keep
  tables, views and procedures of their own in master, and drop them freely.
- A table a view, a trigger or a job uses: each engine as its original (Midsoft drops it and marks what depends on it
  broken, red in the explorer, an error when run; NextgreIQL refuses and asks for CASCADE).
- **master is damaged only by losing the Mainframe** (its catalogue and log): the engine does not start until it is
  restored from a Backup Service backup. The items stay in the servers' data files, and each database keeps its own
  definitions in its own files: a new Mainframe finds those files on the servers and attaches master and the player's
  databases again ([Computers](computers.md)).

### What a database weighs

- **On disk**, each engine creates its original's files on the servers' disks: Midsoft's `shop.mdf`, a `shop_2.ndf`
  per extra server and `shop_log.ldf`; NextgreIQL's `base/16384/`, one file per table, and 16 MB segments in
  `nx_wal/`; Prophet YourIQL's `shop/` with an `.ibd` per table, `ibdata1` and `ib_logfile0` and `1`; the Prophet
  Database's `shop01.dbf` per server, `redo01.log` and `control01.ctl`. The data files weigh their rows, their items
  (the same 4 MB an item of today) and their files, growing in 64 MB steps; the log grows with each change and empties
  at a checkpoint or a backup. Today's network uses the same disk, now shown as master's files. master's data lies on
  each server as today, its log on the Mainframe itself, so a server going down still loses only its items; a player
  database's log on the Mainframe or where LOG ON puts it. A database whose file is on a server that is offline is
  "Recovery Pending" until it comes back.
- **In memory, by row, not by unit**: one row per item kind per server (10,000 diamonds on a server are one row, an
  enchanted pickaxe another), the player's tables' rows (their bytes and a small header, about 50 bytes for three
  numbers, so a million rows about 50 MB), a FILEPOINTER's contents not counted (only its row). It is set so each era's
  stock Mainframe holds a normal base, and big networks press on it. When memory runs short nothing breaks: the engine
  keeps part of its index on disk, and operations slow to the disk's speed. It shows in the engine's process in the
  Mainframe's task manager. The ways out: the Mainframe's **Memory Expansion Module** ([Computers](computers.md));
  federating (each network its own index); **Subframes**, which add memory and processors and split the index among
  them by item kind, an Operation whose item lies in another frame's part paying a hop over the data cable, shorter on
  a faster cable, its latency shown in the Network Manager.

### Seeing where things are

- **The Network Interactor** has no database picker: by default it shows every database's items, summed, as today, and
  each item's detail says where it is, by database, table and server, with its quantities ("master.items · srv-1 ·
  1,200", "shop.ores · srv-3 · 64"). Its **Advanced mode** picks the database and table an item goes to and comes from;
  the Operations list gains a Database column ("master -> shop.ores") ([Interface](interface.md)).
- **The Operations log keeps the exact statement** that made each Operation: one typed as typed, with who, which
  computer and which program ("Steve, pc-3ee932, Query 1"); one born of a click or of automation, the statement the
  engine built (a request of the Interactor is `SELECT 64 diamond FROM master.items`, a bus's `DELETE 512 coal FROM
  master.items TO bus-3`, a trigger's or a job's its own, "from trigger log_diamonds"). It shows in the Operation's
  detail under the item, with "Copy query" and "Open in the studio"; each suboperation shows its part (`MOVE 40 diamond
  FROM master.items (srv-1) TO shop.ores (srv-3)`); the system table `operations` gains a `query` column, its text
  capped as the other saved texts. Only item Operations are in the Operations log (a trigger writing table rows is not
  an Operation) ([Operations](operations.md)).
- **Σ# connects to a database** with a connection string: `Iql.Connect("Server=mainframe.ores.com;Database=shop")`,
  the server by hostname, full name or address, an optional port (each engine's own by default), `@parameters` against
  injection, a federated network by its full name, `User=` kept for permissions later; a network's sites use the same
  string ([Σ and Σ#](sigma.md)).

### The engines

- **A fourth network engine, the Prophet Database** (Oracle's parody), the enterprise one, beside Prophet YourIQL.
  It takes the declarative states (KEEP, WATCH, CRAFT TO, FORGET, SHOW STATES) from YourIQL; Data Guard (a standby
  that takes over: the failover Mainframe); Flashback Query (`... AS OF`, reading the stock at a past moment from the
  saved Operations log; Flashback Table and Database are left out, as rewinding the stock would duplicate items); and
  Oracle's other features, each at its real version: PL/IQL (7, its procedural language), Partitioning (8, the
  catalogue split by rule across the storage volumes, queries skipping the partitions that do not matter),
  Materialized Views (8i, refreshed on a schedule), RMAN (8i, backups that know the engine, with the Backup Console and
  tapes), Advanced Queuing (8i, message queues between programs), RAC (9i, as Subframes acting as full peers in this
  engine only; still one Mainframe a network), Multitenant (12c: one Prophet Database holds several pluggable
  catalogues, one per team, say, each with its own views, states, procedures and rights, unplugged and plugged into
  another network's of the federation with their definitions and never their items), In-Memory (12c, a hot set of
  items held in memory, queries on it skipping the disk), Autonomous (18c, its statistics and hints tuned by itself),
  Blockchain Tables (21c, a record nobody can alter, with Teracoin), AI Vector Search (23ai, "items like this one" by
  recipe and tags, through the AI's models) and GoldenGate (the catalogue copied to another network of the federation,
  read there without crossing the WAN). Its versions by real date: 7 (Vintage), 8i and 9i (Legacy), 10g and 11g
  (Transition), 12c (Standard), 19c and 23ai (Advanced), 26ai (Exa). It is the heaviest engine on the Mainframe's
  memory. Its encryption and its vault come with network security later.
- **Prophet YourIQL** (MySQL's parody) is the light, popular engine: plain IQL, fast and light on memory, gaining
  features version by version as the real one (3.23 with no views nor procedures, both from 5.0), a 9 in the Advanced
  and an extrapolated Exa version. Its house's history: its own house first (MySQL AB), then Sun Mesosystems (2008),
  then Prophet (2010); each version's About shows its owner of the time.
- **Processing near the data**, the Exa's: a **computational drive** (a Vaultis NVMe line with its own processor) runs
  a SELECT's or a QUERY's WHERE and its sums (COUNT, SUM, GROUP BY) on the drive, so only the result crosses the cable
  and the memory buffer, and a query that scans much and returns little is bound by the drives' compute (more watts),
  not by the cable and the buffer; **PIM memory** (the DDR6-PIM modules) runs a query's steps in memory (sort, group,
  join) in the module, and for those steps the memory buffer counts double; moving items is unchanged. It is a new
  engine capability, beside EXPLAIN and the planner's hints: the Prophet Database has it built in, as Oracle's Smart
  Scan; NextgreIQL gets it through an extension; the Midsoft IQL Server has none. EXPLAIN says where each step ran: "on
  the drive", "in memory", "on the server".
- **Big queries in parallel**: on a supercomputer, a query splits across its nodes, as a massively parallel database
  ([Servers and racks](servers-and-racks.md)).

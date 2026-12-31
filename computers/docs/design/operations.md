# Operations

Everything the network does is an **Operation**. The network is treated as a distributed database: every interaction can
be traced, audited, and runs on its own time. An Operation says **what** to do; **how** is left to SubOperations, run
locally by each computer involved.

## What an Operation is

J's Core gives the framework: an **Operation type** (an id `namespace:path`, the class of its arguments, a category, a
minimum industrial tier, the network categories that may run it, and what handles it) in a registry of types that closes
at the end of loading (each mod registers its own), plus lifecycle events on J's Core's event bus (created, started,
completed, failed, discarded, with the network, the id and the type).

In J's Computers, an Operation under way has an id, a type, a priority, a step per tick with the throughput budget it
was given, `abandon()` (let go of what it holds and give it back), `cancel()` (cancelled by the player) and its
**record**:

- its type, its key (an item, a fluid or a chemical), the amount asked for and the amount moved;
- its status and its priority;
- its source lines (which server gave each part), its SubOperations, the ticks it waited and ran;
- the cause of a failure (translatable text with its values).

Every Operation keeps **who** asked for it (the player's id; a machine is nobody; a Σ# program acts for its operator)
and its **provenance**, with the means and the machine: `lab-pc (Interactor)`, `Import Bus "name"`,
`host (Σ#: Ns.Class)`, `IQL`, `host (CC #id)`. Persistent Operations are saved on the Mainframe.

### Status

Eight states, with stable ids from 1 to 8 (0 is unknown). Three are active and five are final:

| Status | Meaning |
| --- | --- |
| PENDING | created, waiting for a queue on the Mainframe |
| PROCESSING | running |
| WAITING | waiting for something: items held by another Operation, a busy machine (times out after 1,200 ticks by default) |
| COMPLETED | done |
| COMPLETED_PARTIAL | done with less than was asked (a partial craft) |
| FAILED | failed, and says why |
| RESOURCE_LOCKED | failed because WAITING timed out |
| DISCARDED | dropped before it finished: the Mainframe shut down, lost its system disk or went into conflict, or the player cancelled it |

The WAITING timeout is 1,200 ticks (60 seconds) by default, at least 1, set per server in `jstech-balance.toml`
(`operation_waiting_timeout_ticks`).

### Priority

LOW, MEDIUM_LOW, MEDIUM (the default), MEDIUM_HIGH and HIGH. A player's manual Operations are MEDIUM by default, the
same as automation. The player chooses the priority in the interface and can change it later (the Task Manager, Σ#).

**Aging:** an Operation that is ready but has no queue goes up one level every 600 ticks (the `priority_aging_ticks`
key; 0 turns it off), up to HIGH, so nothing waits forever. Ties keep the order of arrival.

### Queues

The Mainframe has 1 queue for its processors plus 1 per graphics card (plus the ones its Subframes lend). Each Operation
that gets a queue runs at **that** queue's speed ([Hardware](hardware.md)): queues don't share capacity, and the fastest
queues go to the Operations served first. A line of waiting Operations only exists when there are more Operations than
queues: the rest wait in PENDING. The practical limit is how many cards the Mainframe counts (6) and what they draw.

What happens to Operations when the Mainframe shuts down is in [Power](power.md); in a network conflict, in
[The network](network.md).

## The catalogue

J's Computers registers these types (namespace `jsc`): `select`, `insert`, `move`, `delete`, `drop`, `update`, `craft`,
`processing`, `multi_stage`, `analyze`, `reindex`, `vacuum`, `lock`, `unlock`, `send`, `receive`, `fetch`, `store`,
`backup`, `restore`, `migrate`, `scrub`, `export` and `composed`, the AI's (`sample`, `train`, `infer`, `load`,
[Artificial intelligence](ai.md)) and a quantum computer's (`optimize`, `crack`, [Quantum computing](quantum.md)). SELECT, INSERT, MOVE, DELETE, UPDATE, SEND, RECEIVE, the crafting ones, BACKUP,
RESTORE, MIGRATE, SCRUB, EXPORT and the composed ones are **timed** (accepted in PENDING and worked over ticks);
ANALYZE, REINDEX, VACUUM, DROP and UNLOCK are **instant**, and so is LOCK, except a LOCK IN MEMORY or ON NETWORK, which
takes its time. QUERY, COUNT and CHECK CRAFT are not Operations: they are questions.

### Storage

Items, fluids and chemicals are handled the same way: an Operation's key is an item, a fluid or a chemical.

**SELECT** (key, amount, destination) takes things out of the network to a destination that receives data: the local
storage of the computer that asked ([Storage](storage.md)), a terminal, a bus, a container. It never goes straight into
the player's own inventory. It reads first from the places with the shortest wait. By hand, the player asks for an item
in the Network Interactor with an amount and a priority; automatically, programs (Σ#, IQL, Automation) and ComputerCraft
do.

**INSERT** (key, amount, source) puts things into the network. By hand, the player hands it over at the computer or in
the Interactor (the window shows the player's real inventory; shift-click inserts), at the priority asked (MEDIUM by
default). Automatically, the Import Bus keeps an internal buffer and flushes it in batches ([Storage](storage.md)); if
the network is full, the bus holds on and keeps gathering.

**Handing things over by hand follows one rule:** a left click or a shift-click stores the item as it is (a full bucket
goes in as a bucket); a right click with a full container hands over its contents; a right click with an empty container
fills it from the fluid or chemical input (a bucket only with 1,000 mB).

**DELETE** (key, amount, external destination) takes items out of the network to an outside inventory, the one the
Export Bus faces. It destroys nothing, with one exception: AI Slop, junk, which a DELETE with no destination clears
([Artificial intelligence](ai.md)).

**DROP** (key, server or everything) **destroys** what is stored: one type (on the servers where that is allowed), one
server, or the whole network. It can't be undone. DROP doesn't drop items on the floor: it destroys them, for good.
Players who know SQL will understand at once what it does; the others will learn it once, probably in a way they will
remember. Who may run a DROP is decided with security ([Security](security.md)).

**MOVE** (key, amount, source, destination) takes items from where they are on the network to a place. Every part
records which server it came from. The items an Operation holds are out of the available count until it finishes.

**UPDATE** (key, action, amount [, with item]) is the network's door to the **personal-use cards** (the Crafting Table,
Furnace, Enchanting and Anvil Cards, [Peripherals](peripherals.md)) of the computer that asks. Its actions are SMELT,
ENCHANT (OFFER 1, 2 or 3), REPAIR, COMBINE (with another item) and NAME.

1. The UPDATE is issued by the Personal Computer that has the cards.
2. SUB_SELECT: the item leaves its server for a drawer no query sees.
3. SUB_UPDATE: the card applies the action to the item, by the Workshop's rule and price.
4. SUB_INSERT: the changed item goes back to its server, if it fits.

The one asking has to be present, and only the cards of the computer that asks will do, so an IQL job (which runs as the
Mainframe) can't. **No craft ever uses the personal-use cards:** CRAFT Operations never use them as part of an automated
recipe. In IQL: `UPDATE [amount] item [FROM server] SET action [args] [WITH item] [WHERE ...]`; in Σ#,
`Operations.Update`.

### Queries and the index

**QUERY** (an IQL question, not an Operation) reads the network's index, which lives in the Mainframe's memory. No disk
reads, no locks. QUERY or SHOW and what to look at (items, disks...), with WHERE, ORDER BY and LIMIT; COUNT. It is what
the Interactor's search and the programs use.

**ANALYZE** reconciles the index with the real state of the disks. It is **incremental**: it only reads again what
changed since the last one (every store counts its own changes). Instant. On NextgreIQL, it also gathers the planner's
statistics. ANALYZE is about the index; gathering data for the AI is SAMPLE ([Artificial intelligence](ai.md)).

**REINDEX** rebuilds the index from scratch. The rebuild runs on a virtual thread, without stopping the tick: reads see
the old catalogue until the swap, and the change count makes sure the next incremental pass misses no write. The network
does **not** go offline.

**VACUUM** frees the "ghost entries": index entries that point to items no longer on the disk. It deletes no real items.

**The index's health is visible**, in the Upkeep header of the Mainframe's terminal and in the ISMS explorer:

- **OK** (nothing highlighted): the index is consistent.
- **STALE** (yellow): hot removals and dirty events (taking a disk out of a rack bay with its server on, for example)
  left unconfirmed entries. It lists the item types affected and recommends REINDEX.
- **FRAGMENTED** (orange): mass removals left ghost entries. It recommends VACUUM. Ghost entries are listed before stale
  ones.

Every entry gives the item type, its source and how serious it is. This is the interface side of looking after the
network: the racks' hot-swap makes reindexing and vacuuming part of an operator's day.

### Concurrency

- **Automatic:** every Operation that uses items holds them (a table of locks by Operation, key and server) and lets
  them go when it finishes, fails or is discarded. Held items vanish from the available count (in the Interactor and in
  QUERY answers). A second Operation that needs them goes into WAITING, with the timeout. QUERY and LOCK are atomic:
  there is no race between reading the index and holding items.
- **LOCK and UNLOCK by hand:** a LOCK holds an amount of an item where it lies (all of what is free when no amount is
  given), for whoever asked for it (a player, or a job, which acts as the Mainframe), with a name and a time when they
  are given: `LOCK 64 iron_ingot AS 'rocket' FOR 30m`. When its time runs out the lock lets go by itself. `UNLOCK
  'rocket'` lets go of that lock alone, `UNLOCK iron_ingot` of every lock on the item. Locks are saved and restored with
  the Mainframe; the lock list (`SHOW LOCKS`, `interac locks`) gives each one's name, item, amount, owner and time
  left. A LOCK and an UNLOCK are Operations of the log like any other: their SubOperations are the servers whose items
  each one held or let go (SUB_LOCK, SUB_UNLOCK), with how many on each. Today any player with access to the prompt, to
  IQL or to the Interactor can lock and unlock; who may unlock what another locked will be decided in the directory
  ([Security](security.md)).
- **USING LOCK:** a request spends what a lock holds, and only a request that names the lock may:
  `CRAFT 1 rocket USING LOCK 'rocket'`. What it spends leaves the lock; a lock spent to nothing is gone.
- **LOCK IN MEMORY:** the lock also keeps a hot copy of its items in a machine's memory, the Mainframe's or the
  server's where they lie (`LOCK 256 iron_ingot IN MEMORY AS 'export'`, `LOCK 256 iron_ingot IN MEMORY ON 'srv-02'`).
  The items stay on their disks: memory never stores items as storage and never loses one ([Hardware](hardware.md)),
  so a power loss only empties the copy, which is warmed again after the boot. Warming reads the disks at their speed,
  so this LOCK takes its time, a SubOperation for each server warming. Each item in memory takes 4 MB of the machine's
  memory (1 GB holds 256 items), out of what its programs and the Mainframe's memory buffer use; it shows in the
  machine's Task Manager as the process `lockcache`. What the memory has no room for, as warming begins, stays cold on
  its disks, and the LOCK ends COMPLETED_PARTIAL saying how much is warm. A request using the lock skips the disks' wait
  and goes at the speed of the memory, the cable and its queue. `FOR NETWORK 'Base A'` sets it aside for that federated
  network, whose RECEIVE takes it first. The Predictive Cache stays the automatic way, for everyone; this is the reserved
  one. A LOCK IN MEMORY is taken on this network: its copy lies in a machine of the network that holds the items.
- **When items are held:** a request says what it does when what it needs is held by another Operation: it waits the
  server's time (the default, then RESOURCE_LOCKED), `WAIT 5m` waits a time of its own, `NOWAIT` fails at once, and
  `SKIP LOCKED` takes what is free and ends COMPLETED_PARTIAL. SKIP LOCKED is for what takes items piecemeal (SELECT,
  MOVE, DELETE, DROP, SEND); a CRAFT and a RECEIVE wait for all or fail at once.
- **Deadlocks:** two Operations each waiting on what the other holds are found at once (the Mainframe follows who waits
  on whom), and the one of lower priority, or the newer of the two at the same priority, ends RESOURCE_LOCKED with the
  other's id as the cause, while the other goes on. The network's event log says so (WARN).

### Between networks

Each port of a WAN Gateway Computer grants what a federated network may do on this one: see, take, send, craft, fill
its orders, craft for its orders and keep its overflow ([The network](network.md)). Each right has its request, in IQL
and in Σ#, the same the Interactor's Federated tab asks:

- **SEND** (key, amount, network) sends items to a federated network, by its send right. They leave storage as they
  start across the line; what the far network has no room for comes back. `SEND 64 iron_ingot TO NETWORK 'Base B'`,
  `SEND ALL TO NETWORK 'Base B'`. `MOVE ... TO NETWORK` is the same request in older words.
- **RECEIVE** (key, amount, network, destination) asks a federated network for items, by its take right: the far
  network plans its half in its own storage under its own locks and sends them down the line, into this network's
  storage or into the server of this network named after TO. `RECEIVE 64 iron_ingot FROM NETWORK 'Base B'`, `RECEIVE 16
  diamond FROM NETWORK 'Base B' TO 'srv-02'`. `FROM ANY NETWORK` takes from the first that holds it, in the order of the ports, as an
  order fills itself. The far network serves first what it keeps in memory for this one.
- **CRAFT ... ON NETWORK** has a federated network make items, by its craft right; they stay there:
  `CRAFT 64 torch ON NETWORK 'Base B'`.
- **QUERY ... ON NETWORK** reads a federated network's stock, by its see right, asked of its Mainframe when it is
  asked and never every tick: `QUERY items ON NETWORK 'Base B' WHERE qty > 100`, `COUNT diamond ON NETWORK 'Base B'`.
  `QUERY hosts ON NETWORK 'Base B'` lists its computers, by its call right, under their full names, which are what
  resolves from here, each with the address it answers at from outside.
- **LOCK ... ON NETWORK** holds items on a federated network before they are fetched, by its take right, with a name
  and a time like any LOCK: `LOCK 64 iron_ingot ON NETWORK 'Base B' AS 'rocket' FOR 10m`.

Each side logs its half, as every crossing does, and a network between them logs the relay.

**The other mods' networks** take SEND, RECEIVE and QUERY through the block that joins them, `AE2`, `RS` or `CREATE`
written in place of a network, with `VIA` where more than one block joins it: the Logistics Uplink's name for Create,
the position of the bridge (`VIA '120, 64, -30'`) for AE2 and RS, whose bridges have no name. `RECEIVE 64 copper_ingot
FROM RS`, `QUERY items ON AE2`. A SEND to Create is packed by the uplink's Packager out of this network alone, for the
address after `ADDRESS`, and Create's logistics carry the packages from there: `SEND 64 iron_ingot TO CREATE VIA
'Depot uplink' ADDRESS 'Smeltery'`; with no address the packages leave the Packager unaddressed. A RECEIVE from Create
is an order delivered to the uplink's own address. `ORDER ... FROM CREATE` is a RECEIVE from Create in older words.
Only our side logs them.

### An Operation's life

An Operation in flight can be paused, resumed, given another priority and cancelled, and one that failed can be tried
again, from the Interactor's detail, the Task Manager, IQL, Σ# and jobs alike:

- **PAUSE** and **RESUME:** a paused Operation gives up its queue and keeps what it holds, shown WAITING and paused,
  until it is resumed; a craft's machines are fed nothing new meanwhile. What moves items here, a craft, a composed
  Operation, a LOCK warming its copy, a MIGRATE and a SCRUB may be paused; what crosses to a federated network is on the
  line and cannot. `PAUSE OPERATION 1234`, `RESUME OPERATION 1234`.
- **SET PRIORITY:** `SET PRIORITY HIGH FOR OPERATION 1234`.
- **CANCEL:** `CANCEL OPERATION 1234`; it ends DISCARDED, with who cancelled it as the cause.
- **RETRY** runs a failed, locked, discarded or partial Operation's statement again, as a new Operation linked to the
  old one in the log: `RETRY OPERATION 1234`, or the Retry button in the Interactor's detail of a settled one.
- **WAIT FOR** and **WAIT UNTIL**, in a procedure's, a trigger's or a job's body, hold the rest of it without holding
  the tick: until an Operation settles (`WAIT FOR OPERATION @last`, `@last` being the last one the body started, and
  outside a body the last one whoever types started on that network, for the verbs above too, *changed 2026-12-24*) or
  until the stock reaches an amount (`WAIT UNTIL STOCK iron_ingot >= 64 TIMEOUT 10m`; the comparison may be `>=`, `>`,
  `<=`, `<` or `=`). With a `TIMEOUT`, a body whose wait does not come stops there and the event log says so (WARN); with
  none, it waits as long as it takes.

Only RETRY makes a new row in the log; the others are written in the Operation's own history.

### Composed Operations

A composed Operation is **one** Operation made of steps: one id, one row in the log, one status, one priority, one
cancel. Its steps are its SubOperations and run in order; what a step brings or makes is held for the next, so nothing
else takes it between them. That is what sets it apart from a procedure, whose statements are Operations of their own,
with no status in common and nothing held between them.

**Prepare, then act.** The verbs in front prepare what the last one uses, in the order they are written: LOCK holds
it, FETCH brings what is missing from the federated networks (and the other mods' networks joined to this one), CRAFT
makes what is still missing. The last verb is the action. For a final CRAFT, what is prepared is its ingredients; for
a final SELECT, MOVE, SEND or DELETE, the item itself.

| Written | What it does |
| --- | --- |
| `LOCK CRAFT 64 torch` | holds every ingredient of the whole tree, then crafts |
| `FETCH CRAFT 64 torch FROM NETWORK 'Base B'` | brings the missing ingredients from Base B (from any network without FROM), then crafts |
| `FETCH SELECT 64 iron_ingot FROM NETWORK 'Base B'` | brings what is missing from Base B, then delivers all 64 to the computer that asks |
| `CRAFT SELECT 64 torch` | delivers 64 to the computer that asks: what is in stock, and the rest crafted |
| `CRAFT SEND 64 torch TO NETWORK 'Base B'` | crafts what is missing, then sends all 64 |
| `LOCK SEND 1000 iron_ingot TO NETWORK 'Base B'` | the whole amount goes, or none of it |

**Different items** chain with THEN, still one Operation: `LOCK 128 coal THEN CRAFT 64 torch THEN SEND 64 torch TO
NETWORK 'Base B'`.

**When a step fails**, the composed Operation ends FAILED at that step, which it names. What the earlier steps did stays
done (a craft is not undone, fetched items stay in storage) and everything it held is let go. A step that ends partial
passes on less, and the composed Operation ends COMPLETED_PARTIAL. With LOCK in front, everything the chain will use is
held before the first step, on the federated network too (by its take right); when it can't be, the Operation waits,
or fails at once with NOWAIT, so nothing starts by halves.

Its SubOperations name each step (SUB_LOCK, SUB_FETCH, SUB_CRAFT, SUB_SELECT, SUB_SEND...) and how far it has got. In
Σ#, the statement as IQL writes it, chain and all: `Operations.Compose("LOCK FETCH CRAFT 64 torch")`,
`Operations.Compose("LOCK 128 coal THEN CRAFT 64 torch")`. Σ# asks the rest of this page the same way:
`Operations.Send`, `Receive`, `Lock`, `Unlock`, `Pause`, `Resume` and `Retry` ([Σ and Σ#](sigma.md)).

Two composed Operations each holding what the other waits for are a deadlock like any two Operations: one gives way
(see Concurrency) and lets go of everything it held.

**CHECK CRAFT** (a question, not an Operation) says what a craft would use: what is in stock, what is missing and
where it would come from (a federated network, another mod's), crafting nothing, on every engine:
`CHECK CRAFT 64 torch`. It is the reading LOCK CRAFT does first. EXPLAIN and EXPLAIN ANALYZE stay NextgreIQL's.

### Upkeep of the storage

- **MIGRATE** moves items between the network's servers by the kind of their disks: `MIGRATE 512 cobblestone TO TIER
  hdd`, `MIGRATE HOT 50 TO TIER nvme` (the 50 items most asked for in the last hour of the Operations log),
  `MIGRATE COLD 200 TO TIER hdd` (the 200 least asked for). It reads and writes at the disks' speeds as a MOVE does,
  one SubOperation per server.
- **SCRUB** reads every disk of the network's servers at its speed, one SubOperation per server. Corrupted items on an
  array that keeps a copy or parity (a bay's RAID 1 or RAID 5, a ZFS mirror) come back whole; those on a disk without one are
  left to the Defrag and counted ([Storage](storage.md)). The network's event log says what it repaired and what it
  could not (WARN, or ERROR for a disk past half corrupted).
- **BACKUP** runs the Backup Service's jobs, and **RESTORE** puts a backup back as the Backup Console does
  (`RESTORE BACKUP 'nightly'`): items by the ledger of losses, files, patterns and wallets, at the speed of the disk or
  the tape it reads ([Programs](programs.md)).
- **EXPORT** writes a table or a log to a file on the computer that asks: `EXPORT TABLE production.prices TO
  'C:\exports\prices.csv'`, `EXPORT LOG OPERATIONS TO 'ops.txt'`, `EXPORT LOG EVENTS TO 'events.txt'`.

### What the log shows

Every Operation reaches the Operations log with its own kind, however it was asked for: an ANALYZE typed in IQL as well
as one clicked in the terminal's Upkeep, a DROP as a DROP. What each one leaves:

| What | The Operations log | The network's event log |
| --- | --- | --- |
| SEND, RECEIVE, CRAFT ON NETWORK, LOCK ON NETWORK | a row on each network, each with its half; a network between logs the relay | a line falling mid-way (ERROR) |
| SEND and RECEIVE with AE2, RS or Create | a row on our side | |
| LOCK and UNLOCK | an instant row, with its owner and its time, its servers as SubOperations | a lock running out (INFO) |
| LOCK IN MEMORY | a row with its progress while it warms | the copy emptied by a power loss (WARN) |
| Composed Operations | one row, its steps as SubOperations | |
| MIGRATE, SCRUB | a row with its progress | what SCRUB repaired or could not (WARN, ERROR) |
| BACKUP, RESTORE, EXPORT | a row once done, with what it wrote or put back | a restore done (INFO) |
| RETRY | a new row, linked to the one that failed | |
| PAUSE, RESUME, SET PRIORITY, CANCEL | no new row: written in the Operation's history | |
| NOWAIT, SKIP LOCKED, a deadlock | the outcome on the row itself (FAILED, COMPLETED_PARTIAL, RESOURCE_LOCKED) with its cause | a deadlock (WARN) |
| QUERY, QUERY ON NETWORK, COUNT, CHECK CRAFT, WAIT FOR | nothing: questions and script steps | a WAIT that ran out of time (WARN) |

The **LOCKS** table lists every lock taken by hand, one row each: the item and how many, its name, its owner, the time
it has left, what of it is warm in memory and the network it is set aside for (`QUERY locks WHERE owner = 'Alex'`).
interac's `locks` shows the same, and `lock 64 iron_ingot --as rocket --for 30m` takes one with a name and a time.

A pause is no ninth state: the eight stay, and a paused Operation is WAITING with its cause.

### Crafting

**CRAFT** (key, amount, partial?, priority?) asks the network engine to make items: bench recipes, machine recipes, or
both in several stages. If only part can be made: COMPLETED_PARTIAL. **PROCESSING** is one machine recipe, at a Crafting
Interface. **MULTI_STAGE** is a pipeline of stages, which finds its stages by id. All of it is in
[Autocrafting](autocrafting.md).

### Choosing items

There are three ways to choose items: IQL's WHERE (it picks the variants of an item: a damaged tool, a name; with IF,
ORDER BY and LIMIT), the buses' filters (up to 5 items, only-these or all-but, amounts to keep and at most, by tag and
by loose matching in the Advanced), and the buses' conditions (stock under N of an item or a #tag, the time of day,
after another bus). There is no universal filter: each way stays at the level of whoever uses it, the bus in its window
and by its era, IQL and Σ# for whoever wants full expressions.

### A quantum computer's

**OPTIMIZE** is a planner's search answered by a quantum computer: the recipes of a craft, the servers its raw materials
are drawn from, or the order the waiting Operations run in. The Mainframe sends it by itself; no player asks for one.
**CRACK** is the search for a wallet's key, asked for with Quizkit. Both are the machine's work, so neither holds one of
the Mainframe's queues; an OPTIMIZE held for 20 seconds is given up, a CRACK is held for as long as whoever asked is on
([Quantum computing](quantum.md)).

### Other mods' Operations

There is no closed list of types: every mod registers its own in J's Core's registry (an id `namespace:path`, a
category, a minimum tier, who may run it). The categories already reserved are MILITARY, INDUSTRIAL, SPACE, TRANSPORT,
AGRICULTURE, GEOLOGICAL, OCEANIC, CONSTRUCTION, ROBOTICS and SECURITY. A machine of another mod is driven through J's
Core's capabilities; J's Computers never depends on the mod that brings it. Each mod's Operations are described by that
mod, which owns them; this design only describes the registry, the categories, the dispatch and the capabilities. The
AI's and the simulator's go with those systems.

## How an Operation runs

1. **It is received and queued.** All demand for work (the Interactor, terminals, buses, the Network Gateway, craft
   dialogs, programs, IQL) comes in through the **network's Operations service** and goes to the network engine the
   Mainframe runs. The Operation is queued with its priority.
2. **It is split into SubOperations.** The Mainframe looks at the index (in memory). For Operations that use items, it
   holds them before dispatching. It splits the Operation into parts, one per store involved. A SELECT of 1,000
   cobblestone with items on 2 servers becomes SUB_SELECT-1 (Server A sends 600 to PC-Steve) and SUB_SELECT-2 (Server B
   sends 400 to PC-Steve).
3. **It is dispatched with a budget.** The Mainframe's scheduler hands out queues by effective priority and feeds each
   Operation, every tick, a **throughput budget**: the smallest of its queue's speed, the memory buffer, the slowest
   cable to the server, the server's processor and memory capacity, and the disk.
4. **It runs locally.** Each store reads at its disk's wait (HDD 10, SSD 3, NVMe 1 ticks, configurable; the SSD moves 4
   times and NVMe 16 times faster than the HDD) and its memory's ([Hardware](hardware.md)). The waits are virtual
   threads (Java 21), one per disk, in parallel, which resume on a tick; everything that touches the world runs on the
   main thread.
5. **It progresses and finishes.** The Mainframe adds up the parts' progress. When they are all done, the Operation is
   COMPLETED (or COMPLETED_PARTIAL, or FAILED with the cause) and the locks are released.

SubOperation types in the log: SUB_SELECT, SUB_INSERT and SUB_UPDATE, with the line states SUB_READING and STREAMING.
The machine stages of a craft run under the Crafting Computer's threads and take no queue on the Mainframe
([Autocrafting](autocrafting.md)). A system that needs parts of its own (the AI, the simulator, security, robotics)
brings its own SubOperation types.

### Bottlenecks

Every Operation with a queue runs at that queue's speed, Operations beyond the queues wait in PENDING, and Subframes
lend capacity at 0.6 and their cards' queues ([Computers](computers.md)). The bottlenecks, from the most to the least
common in practice:

1. Too few queues, or slow queues (weak graphics cards), for the number of Operations.
2. A memory buffer smaller than the processors' capacity (processors idle, waiting for memory).
3. Slow disks (an HDD waits 10 ticks).
4. A weak processor or weak memory on the source or destination server.
5. A network cable with too little throughput (the slowest on the path).

What the Mainframe's log shows for the SELECT above:

```
[14:32:10.001] OPERATION START: SELECT (id=abc-123) src=PC-Steve FOR cobblestone×1000 → PC-Steve
[14:32:10.001] LOCK: cobblestone×600 on Server_A. cobblestone×400 on Server_B.
[14:32:10.001] DISPATCH SUB_SELECT abc-123-1 → Server_A (600 items)
[14:32:10.001] DISPATCH SUB_SELECT abc-123-2 → Server_B (400 items)
[14:32:12.340] PROGRESS abc-123-1: 420/600 (70%), Server_A
[14:32:13.100] PROGRESS abc-123-2: 280/400 (70%), Server_B
[14:32:14.210] SUB_COMPLETED abc-123-1, Server_A, 600 items in 4,209 ticks
[14:32:14.890] SUB_COMPLETED abc-123-2, Server_B, 400 items in 4,889 ticks
[14:32:14.891] OPERATION COMPLETED: SELECT abc-123, 4,890 ticks, 1000 items
[14:32:14.891] UNLOCK: cobblestone×1000
```

## The log and the statistics

- The Mainframe saves the **log** of the last 256 Operations and the persistent Operations. When it starts, it rebuilds
  them once booting has settled (the index analysed, the Crafting Computers recognised), with the time an orphaned
  Operation is kept (24 hours by default). A multi-stage finds its stages by id; the machine stages inside a recursive
  craft are not saved. The log prints on the printer ([Peripherals](peripherals.md)).
- The **IQL Server Profiler** records a trace (instructions, Operations, locks, plans, what the buses moved) and keeps
  it in a file on the computer.
- **Statistics**, per Operation type, for the last hour: Operations per hour, average wait, average run and failures
  (the Network Manager's Stats tab, the `stats` command, `Mainframe.Stats` in Σ#; [Interface](interface.md)).

## Network engines

The Mainframe doesn't plan on its own: it runs an **engine**, a program installed on it. All demand for work comes in
through the network's Operations service and goes to the running engine: computers connect to the **network**, not to
the engine.

| Engine | From | What it adds |
| --- | --- | --- |
| Midsoft IQL Server | every Mainframe | The default on every new Mainframe: IQL with views and procedures. Versions by era: 4.2 (Vintage), 2000 (Legacy), 2008 (Transition), 2012 (Standard), 2022 (Advanced), 2025 (Exa). |
| NextgreIQL | Legacy | An explicit plan by cost: EXPLAIN and EXPLAIN ANALYZE; hints after a statement (PREFER SOURCE, AVOID SOURCE, MAX PARALLEL, PREFER MACHINE, PREFER BENCH); rules, statistics and other mods' notes in the planner. Versions 7.0, 8.3, 9.0, 16 and 18 (Exa). |
| Prophet YourIQL | Legacy | Declarative: the player declares a state (KEEP item >= n, BETWEEN; WATCH ... DO; CRAFT item TO n; FORGET; SHOW STATES) and it finds the Operations that reach and keep it. Versions 3.23, 5.0, 5.6 and 8.0. |

- **Without an engine**, pulling, pushing, moving, exporting and filling still work, but crafts, plans and IQL are
  refused ("Network Operations Service unavailable").
- The engine is the Mainframe's choice. A Subframe has to run the **same** engine to lend capacity and queues
  ([Computers](computers.md)).
- **Changing or stopping** the engine: only new work goes to the new one; the Operations that already exist finish on
  the plan they had, even after a reload. The change takes from 2 seconds to 2 minutes, by the size of the catalogue.
- **Jobs** (EVERY, WHEN) belong only to the Automation Engine, the same for every engine.
- The engine's memory weighs on the Mainframe ([Hardware](hardware.md)).
- Add-ons register engines ([The API](api.md)).

Each house has its tools: the IQL Server Management Studio (ISMS) and the IQL Server Profiler (Midsoft), the Nextgre
Planner Studio, the Prophet Reactive Console, and the Automation Manager ([Programs](programs.md)). A program written
for one engine says so when it opens on a network running another.

## IQL, the Item Query Language

IQL is the network's language: a dialect of SQL made for the mod. It is used:

- at the prompt of any system (`iql`, which also answers to `operation`, `op` and `sql`, and `interac`, the Interactor's
  command-line client);
- in `.iql` files: one statement per line, `--` comments, `;` between statements, and parameters asked for when it runs:
  `CRAFT <count, number, 64> <item, name, torch>`;
- in Σ# programs (`Iql.Run`, `Query`, `Exec`, `RunFile`, [Σ and Σ#](sigma.md));
- to set up devices by name: `SET BUS 'name' ...`, `SET REDSTONE 'name' ...`, `SET INTERFACE ...`, `SET ROUTER ...`.

What is written:

- **Requests:** SELECT, INSERT, DELETE, MOVE, DROP, CRAFT, COUNT, LOCK, UNLOCK, SEND and RECEIVE, each with an amount
  and an item, and optionally FROM, TO, ON, WHERE, IF, ORDER BY, LIMIT and PRIORITY (LOW, MEDIUM_LOW, MEDIUM,
  MEDIUM_HIGH, HIGH); a network or another mod's after FROM, TO and ON (`NETWORK 'name'`, `ANY NETWORK`, `AE2`, `RS`,
  `CREATE`, with `VIA 'block'`); what to do with held items (`WAIT n`, `NOWAIT`, `SKIP LOCKED`); `USING LOCK 'name'`;
  a LOCK's `AS`, `FOR`, `IN MEMORY` and `FOR NETWORK`.
- **Composed:** the verbs that prepare (LOCK, FETCH, CRAFT) in front of the one that acts, and THEN between steps.
- **An Operation's life:** PAUSE, RESUME, RETRY and CANCEL OPERATION, SET PRIORITY ... FOR OPERATION; WAIT FOR and WAIT
  UNTIL in bodies.
- **Questions:** QUERY or SHOW and what to look at (items, disks, locks...), with WHERE, ORDER BY and LIMIT; CHECK
  CRAFT.
- **Upkeep:** ANALYZE, VACUUM, REINDEX, MIGRATE, SCRUB, BACKUP, RESTORE and EXPORT.
- **Changing items:** `UPDATE ... SET SMELT`, `ENCHANT [OFFER n]`, `REPAIR`, `COMBINE ... WITH ...`, `NAME '...'`.
- **Saved work** (on the engines that offer it): CREATE VIEW, CREATE PROCEDURE and EXEC; CREATE JOB with EVERY a time or
  WHEN a condition, for the network to run on its own.

```
SELECT 64 iron_ingot
CRAFT 64 torch
QUERY items WHERE qty > 100
QUERY items ORDER BY name LIMIT 2
QUERY disks
```

Every engine and every version has its own dialect. A line that is refused says where reading stopped.

## What came with Carbon

- **DROP without asking.** A DROP runs with no confirmation, no phrase to type and no question, as on a real database.
  A DELETE of ALL still asks first.
- **UPDATE costs energy**, taken from the computer that has the cards, and the cards draw their watts like any card
  ([Power](power.md)). Each action spends its own (estimates; 1 J is 1 FE): smelting, 2 kJ an item; enchanting, 10 kJ
  for every level the vanilla table would ask; repairing, 2 kJ for every 1% of durability given back; combining, 10 kJ
  for every level the vanilla anvil would ask; naming, 5 kJ. The server's settings (`jscomputers-server.toml`,
  `[update] cost`) choose what is paid: energy (the default), XP (half the vanilla levels of the one asking, at least
  1, and no lapis lazuli), both (the energy and that half), or nothing. The Workshop pays the same
  ([Programs](programs.md)).
- **The network's event log**, apart from the Operations log, records what happens to every machine, with **levels**:
  INFO (turned on, turned off), WARN (a degraded power supply, a UPS on battery, stock below a threshold) and ERROR (a
  network conflict, a power loss, items lost, corruption, a failed power supply, a WAN link going down). It is read in
  the Network Manager's Log tab ([Interface](interface.md)), with filters by level, machine and period; it prints, and
  it **exports** to a `.txt` file on a disk. A network keeps 7 days of it, 2,000 entries at most (estimates). The
  portable devices' notifications come from it ([Wireless](wireless.md)).
- **Operations of other mods:** the Mainframe dispatches the kinds of Operation other mods declare through J's Core,
  with `RUN <type> [ON <machine>] [WITH field = value]`.
- **BACKUP** runs the Backup Service's jobs, and an Automation Engine job waits on the time of day and the weekday with
  the `clock` and `weekday` fields of WHEN ([Programs](programs.md)).
- **TELL** `'words' [IN 'room']` has the network say something in its Messenger, in the first open room or the one
  named; it starts no Operation (*added 2026-12-30*).
- **Longer statistics:** see [Interface](interface.md).

## What a database and an item cost

- **Databases**: every network an IQL server with `master` and the player's own databases, item tables, the player's
  tables, the whole of QUERY, transactions, triggers, procedures, the fourth engine (the Prophet Database) and what a
  database weighs ([Databases](databases.md)).
- **The query in the Operations log**: every Operation keeps the exact statement that made it, typed or built, with who
  made it, and the Operations list gains its FROM and Database columns ([Databases](databases.md)).
- **Item work weighs**, as items are data (one item 4 MB): an item Operation writes and reads its disks at each disk's
  speed (a hard disk about 30 items a second, an SSD about 125, NVMe about 875; several disks add up,
  [Storage devices](storage-devices.md)), loads its cables and network cards, and costs the Mainframe's orchestration
  as processor time in its storage index's and IQL's processes; the storage index lies in memory, each distinct item
  kind costing index memory, with swap when it is short; crafting is the plan's load, its writes and its traffic. A
  chest on a bus costs no disk. It is worked out per batch of an Operation, never per tick, its numbers in the
  configuration.

## To build

- **Access control:** GRANT, REVOKE and AUTH are security's Operations. They are checked when the dispatch admits an
  Operation, in O(1); a network without a directory allows everything; permissions belong to players, and ID Cards serve
  physical access ([Security](security.md)).
- The **audit** log (who did what) belongs to security ([Security](security.md)).
- **SIMULATE** on the QPU, for J's Industrial's research ([Quantum computing](quantum.md)).
